plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "kz.srsp.shoppinglist"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "kz.srsp.shoppinglist"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    androidResources {
        generateLocaleConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity.ktx)
    testImplementation(libs.junit)
    testImplementation("org.json:json:20240303")
}
