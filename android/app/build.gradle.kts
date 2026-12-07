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

android {
    namespace = "com.ascendfit.ascend"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.ascendfit.ascend"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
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
