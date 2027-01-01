// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.updates

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.StringRes
import androidx.core.content.FileProvider
import com.leanbitlab.leantype.gif.sha256Hex
import com.leanbitlab.leantype.voice.VoiceConstants
import helium314.keyboard.latin.BuildConfig
import helium314.keyboard.latin.R
import helium314.keyboard.latin.common.Links
import helium314.keyboard.latin.utils.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Downloads an APK of FlexyType from its GitHub release and hands it to the installer of Android, which asks the user. */
object ApkInstaller {
    private const val TAG = "ApkInstaller"
    /** Certificate of the published FlexyType and its voice plugin, the private key is not in the repository */
    const val CERTIFICATE = "ae2519be1eee0f606be6f0ad6f7d81ad98150601de88476db8a265819357e1e8"

    enum class App(val releasesApi: String, val packageName: String) {
        FLEXYTYPE(Links.GITHUB_RELEASES_API, BuildConfig.APPLICATION_ID),
        VOICE_PLUGIN(Links.VOICE_PLUGIN_RELEASES_API, VoiceConstants.VOICE_PLUGIN_PACKAGE);

        fun assetName(): String = when (this) {
            FLEXYTYPE -> "FlexyType.apk"
            VOICE_PLUGIN -> voiceAssetName(Build.SUPPORTED_ABIS.firstOrNull().orEmpty(), cpuFeatures())
        }
    }

    /**
     * Downloads the latest release of [app] and opens the installer.
     * @param onProgress 0..1, called on a background thread
     * @return the message of the error, null if the installer was opened
     */
    @StringRes
    suspend fun installLatest(context: Context, app: App, onProgress: (Float) -> Unit): Int? {
        val file = try {
            withContext(Dispatchers.IO) { download(context, app, onProgress) }
        } catch (e: IOException) {
            Log.w(TAG, "could not download $app", e)
            return R.string.updates_download_failed
        } catch (e: org.json.JSONException) {
            Log.w(TAG, "unexpected release of $app", e)
            return R.string.updates_download_failed
        }
        if (!withContext(Dispatchers.IO) { isGenuine(context.packageManager, file, app.packageName) }) {
            file.delete()
            return R.string.updates_not_genuine
        }
        return try {
            val uri = FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.fileprovider", file)
            context.startActivity(Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK))
            null
        } catch (e: Exception) { // no installer, or blocked by the administrator of the device
            Log.w(TAG, "could not open the installer", e)
            R.string.updates_install_failed
        }
    }

    private suspend fun download(context: Context, app: App, onProgress: (Float) -> Unit): File {
        val release = open(app.releasesApi).let { conn ->
            try { conn.inputStream.bufferedReader().use { it.readText() } } finally { conn.disconnect() }
        }
        val url = findAsset(release, app.assetName()) ?: throw IOException("no ${app.assetName()} in the release")
        // not cleaned up after the installation, as this app is replaced by it
        val dir = File(context.cacheDir, "updates")
        dir.deleteRecursively()
        if (!dir.mkdirs()) throw IOException("could not create $dir")
        val file = File(dir, app.assetName())
        val conn = open(url)
        try {
            val size = conn.contentLength
            var done = 0L
            conn.inputStream.use { input ->
                file.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        kotlinx.coroutines.currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        done += count
                        if (size > 0) onProgress(done.toFloat() / size)
                    }
                }
            }
            if (size > 0 && done != size.toLong()) throw IOException("download ended early")
        } finally {
            conn.disconnect()
        }
        return file
    }

    private fun open(url: String): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.setRequestProperty("User-Agent", Links.USER_AGENT)
        conn.connectTimeout = 15_000
        conn.readTimeout = 30_000
        if (conn.responseCode != HttpURLConnection.HTTP_OK) {
            conn.disconnect()
            throw IOException("HTTP ${conn.responseCode} for $url")
        }
        return conn
    }

    /** Address of the file [name] in the [release] as described by the GitHub API, only https */
    internal fun findAsset(release: String, name: String): String? {
        val assets = JSONObject(release).optJSONArray("assets") ?: return null
        return (0 until assets.length()).map { assets.getJSONObject(it) }
            .firstOrNull { it.optString("name") == name }
            ?.optString("browser_download_url")
            ?.takeIf { it.startsWith("https://") }
    }

    /** The fast arm64 build needs instructions that CPUs before about 2018 do not have, see CpuSupport in the plugin. */
    internal fun voiceAssetName(abi: String, cpuFeatures: Set<String>): String = when (abi) {
        "arm64-v8a" -> if (cpuFeatures.containsAll(listOf("asimddp", "asimdhp"))) "FlexyType-Voice-arm64-v8a.apk"
            else "FlexyType-Voice-arm64-v8a-compat.apk"
        else -> "FlexyType-Voice-$abi.apk"
    }

    /** What every core supports */
    private fun cpuFeatures(): Set<String> = try {
        parseCpuFeatures(File("/proc/cpuinfo").readText())
    } catch (_: IOException) {
        emptySet()
    }

    internal fun parseCpuFeatures(cpuInfo: String): Set<String> = cpuInfo.lineSequence()
        .filter { it.startsWith("Features") }
        .map { it.substringAfter(':').trim().split(' ').toSet() }
        .reduceOrNull { a, b -> a intersect b }.orEmpty()

    /** The installer only compares the key with an app that is already installed, the voice plugin may be new. */
    @Suppress("DEPRECATION") // the newer flag returns nothing for files on some Android versions
    private fun isGenuine(pm: PackageManager, file: File, packageName: String): Boolean {
        val info = pm.getPackageArchiveInfo(file.path, PackageManager.GET_SIGNATURES) ?: return false
        return info.packageName == packageName
            && info.signatures?.any { sha256Hex(it.toByteArray()) == CERTIFICATE } == true
    }
}
