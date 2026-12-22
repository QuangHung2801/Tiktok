plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "vn.tiktask.assistant"
    compileSdk = 35
    defaultConfig {
        applicationId = "vn.tiktask.assistant"
        minSdk = 23
        targetSdk = 32
        versionCode = 1
        versionName = "1.0"
    }
}
