import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Properties
import java.util.concurrent.TimeUnit

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.compiler) apply false
}

val versionProps = Properties().apply {
    val file = rootProject.file("version.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

val troveVersionName: String = (versionProps.getProperty("VERSION_NAME") ?: "0.1.0").trim()
val troveVersionCode: Int = (versionProps.getProperty("VERSION_CODE") ?: "1").trim().toIntOrNull() ?: 1
val trovePreReleaseSuffix: String = (versionProps.getProperty("PRE_RELEASE_SUFFIX") ?: "").trim()

val troveGitSha: String = try {
    val proc = ProcessBuilder("git", "rev-parse", "--short", "HEAD")
        .directory(rootProject.projectDir)
        .redirectErrorStream(true)
        .start()
    proc.waitFor(2, TimeUnit.SECONDS)
    proc.inputStream.bufferedReader().readText().trim()
        .takeIf { it.isNotEmpty() && !it.contains(" ") } ?: "nogit"
} catch (_: Exception) {
    "nogit"
}

val troveBuildTimestamp: String = SimpleDateFormat("yyMMddHHmmss", Locale.US).format(Date())
val troveBuildId: String = "b$troveVersionCode-$troveGitSha-$troveBuildTimestamp"

extra["troveVersionName"] = troveVersionName
extra["troveVersionCode"] = troveVersionCode
extra["trovePreReleaseSuffix"] = trovePreReleaseSuffix
extra["troveBuildId"] = troveBuildId

val keystoreFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystoreFile.exists()) {
        keystoreFile.inputStream().use { load(it) }
    }
}
val troveKeystoreFile: String? = listOfNotNull(
    System.getenv("ANDROID_KEYSTORE_PATH")?.trim()?.takeIf { it.isNotEmpty() },
    keystoreProps.getProperty("storeFile")?.trim()?.takeIf { it.isNotEmpty() }
).firstOrNull { rootProject.file(it).exists() }
val troveKeystorePassword: String? = (
    System.getenv("ANDROID_KEYSTORE_PASSWORD")
        ?: keystoreProps.getProperty("storePassword")
    )?.takeIf { it.isNotEmpty() }
val troveKeyAlias: String? = (
    System.getenv("ANDROID_KEY_ALIAS")
        ?: keystoreProps.getProperty("keyAlias")
    )?.trim()?.takeIf { it.isNotEmpty() }
val troveKeyPassword: String? = (
    System.getenv("ANDROID_KEY_PASSWORD")
        ?: keystoreProps.getProperty("keyPassword")
    )?.takeIf { it.isNotEmpty() }

extra["troveHasReleaseSigning"] =
    troveKeystoreFile != null && troveKeystorePassword != null && troveKeyAlias != null && troveKeyPassword != null
extra["troveKeystoreFile"] = troveKeystoreFile ?: ""
extra["troveKeystorePassword"] = troveKeystorePassword ?: ""
extra["troveKeyAlias"] = troveKeyAlias ?: ""
extra["troveKeyPassword"] = troveKeyPassword ?: ""
