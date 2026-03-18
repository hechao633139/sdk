plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.sun.sdk2"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.sun.sdk2"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        buildConfigField(
            "String",
            "CHANNEL",
            "\"default\""
        )
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // 定义渠道维度
    flavorDimensions += "channel"

    productFlavors {

        create("oppo") {
            dimension = "channel"
            applicationId = "com.sun.sdk2.oppo"

            buildConfigField(
                "String",
                "CHANNEL",
                "\"oppo\""
            )
            resValue("string", "app_name", "SDK2 OPPO")

            manifestPlaceholders["channel"] = "oppo"
        }

        create("vivo") {
            dimension = "channel"
            applicationId = "com.sun.sdk2.vivo"

            buildConfigField(
                "String",
                "CHANNEL",
                "\"vivo\""
            )
            resValue("string", "app_name", "SDK2 VIVO")

            manifestPlaceholders["channel"] = "vivo"
        }

        create("huawei") {
            dimension = "channel"
            applicationId = "com.sun.sdk2.huawei"

            buildConfigField(
                "String",
                "CHANNEL",
                "\"huawei\""
            )
            resValue("string", "app_name", "SDK2 HUAWEI")

            manifestPlaceholders["channel"] = "huawei"
        }

    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(project(":sdk-core"))


}
