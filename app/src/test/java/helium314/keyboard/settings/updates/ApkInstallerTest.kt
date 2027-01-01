// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.updates

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class ApkInstallerTest {
    @Test fun comparesBuildNumbersNotVersions() {
        assertTrue(AppUpdatesManager.isNewerBuild(9, "build-10"))
        assertFalse(AppUpdatesManager.isNewerBuild(10, "build-10"))
        assertFalse(AppUpdatesManager.isNewerBuild(10, "build-9"))
        // a LeanType version remembered by an earlier version of the app
        assertFalse(AppUpdatesManager.isNewerBuild(0, "v4.4.8"))
    }

    @Test fun findsOnlyTheNamedFile() {
        val release = """{"tag_name":"build-10","assets":[
            {"name":"other.apk","browser_download_url":"https://example.com/other.apk"},
            {"name":"FlexyType.apk","browser_download_url":"https://example.com/FlexyType.apk"},
            {"name":"plain.apk","browser_download_url":"http://example.com/plain.apk"}]}"""
        assertEquals("https://example.com/FlexyType.apk", ApkInstaller.findAsset(release, "FlexyType.apk"))
        assertNull(ApkInstaller.findAsset(release, "plain.apk"))
        assertNull(ApkInstaller.findAsset(release, "missing.apk"))
        assertNull(ApkInstaller.findAsset("{}", "FlexyType.apk"))
    }

    @Test fun choosesTheVoicePluginForTheCpu() {
        val old = "Features\t: fp asimd aes\n"
        val new = "Features\t: fp asimd aes asimdhp asimddp\n"
        assertEquals("FlexyType-Voice-arm64-v8a.apk", ApkInstaller.voiceAssetName("arm64-v8a", ApkInstaller.parseCpuFeatures(new + new)))
        assertEquals("FlexyType-Voice-arm64-v8a-compat.apk", ApkInstaller.voiceAssetName("arm64-v8a", ApkInstaller.parseCpuFeatures(new + old)))
        assertEquals("FlexyType-Voice-arm64-v8a-compat.apk", ApkInstaller.voiceAssetName("arm64-v8a", ApkInstaller.parseCpuFeatures("")))
        assertEquals("FlexyType-Voice-armeabi-v7a.apk", ApkInstaller.voiceAssetName("armeabi-v7a", emptySet()))
    }
}
