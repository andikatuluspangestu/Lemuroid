plugins {
    id("com.android.library")
    id("kotlin-android")
}

android {
    namespace = "com.swordfish.lemuroid.j2me"

    kotlinOptions {
        jvmTarget = "17"
    }

    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    implementation(deps.libs.androidx.appcompat.appcompat)

    // Converts the classes of a MIDlet jar to dex at install time. Needs Android 8 or newer.
    implementation("com.android.tools:r8:8.5.35")
}
