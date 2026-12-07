import java.util.Base64

plugins {
    id("com.android.application")
}

// Every build is signed with the same key, so a new APK installs over the old one.
val ascendKeystore = layout.buildDirectory.get().asFile.resolve("ascend.p12")
ascendKeystore.parentFile.mkdirs()
ascendKeystore.writeBytes(
    Base64.getDecoder().decode(file("signing/ascend.p12.b64").readText().trim())
)

// The launcher icon is the same image the website uses, downloaded at build time.
val generatedRes = layout.buildDirectory.get().asFile.resolve("generated-res")
val iconDir = generatedRes.resolve("mipmap-xxxhdpi")
iconDir.mkdirs()
java.net.URL("https://raw.githubusercontent.com/ascendfit/ascend/main/icon-maskable-512.png")
    .openStream().use { input ->
        iconDir.resolve("ic_launcher.png").outputStream().use { out -> input.copyTo(out) }
    }

android {
    namespace = "com.ascendfit.ascend"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.ascendfit.ascend"
        minSdk = 26
        targetSdk = 34
        versionCode = 3
        versionName = "1.2"
    }

    sourceSets {
        getByName("main") { res.srcDir(generatedRes) }
    }

    signingConfigs {
        create("ascend") {
            storeFile = ascendKeystore
            storeType = "pkcs12"
            storePassword = "ascend123"
            keyAlias = "ascend"
            keyPassword = "ascend123"
        }
    }

    buildTypes {
        getByName("debug") { signingConfig = signingConfigs.getByName("ascend") }
        release { isMinifyEnabled = false }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("com.google.androidbrowserhelper:androidbrowserhelper:2.5.0")
}
