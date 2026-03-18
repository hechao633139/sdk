plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    id("maven-publish")
}

android {
    namespace = "com.sdk.core"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    flavorDimensions += "channel"

    productFlavors {

        create("oppo") {
            dimension = "channel"
            buildConfigField(
                "String",
                "SDK_IMPL_CLASS",
                "\"com.sdk.core.OppoChannelSdk\""
            )
        }

        create("vivo") {
            dimension = "channel"
            buildConfigField(
                "String",
                "SDK_IMPL_CLASS",
                "\"com.sdk.core.VivoChannelSdk\""
            )
        }

        create("huawei") {
            dimension = "channel"
            buildConfigField(
                "String",
                "SDK_IMPL_CLASS",
                "\"com.sdk.core.HuaweiChannelSdk\""
            )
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
        buildConfig = true
    }
    publishing {
        singleVariant("oppoRelease")
        singleVariant("vivoRelease")
        singleVariant("huaweiRelease")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    val oppoMaven = providers.gradleProperty("channel.oppo.dependency").orNull
    val vivoMaven = providers.gradleProperty("channel.vivo.dependency").orNull
    val huaweiMaven = providers.gradleProperty("channel.huawei.dependency").orNull

    if (!oppoMaven.isNullOrBlank()) {
        add("oppoImplementation", oppoMaven)
    }
    if (!vivoMaven.isNullOrBlank()) {
        add("vivoImplementation", vivoMaven)
    }
    if (!huaweiMaven.isNullOrBlank()) {
        add("huaweiImplementation", huaweiMaven)
    }
}

afterEvaluate {
    val publishGroupId = providers.gradleProperty("sdkCorePublishGroupId").orNull
        ?: System.getenv("JITPACK_GROUP")
        ?: "com.github.placeholder"
    val publishVersion = providers.gradleProperty("sdkCorePublishVersion").orNull
        ?: System.getenv("VERSION")
        ?: "1.0.0"
    publishing {
        publications {
            create<org.gradle.api.publish.maven.MavenPublication>("oppoRelease") {
                groupId = publishGroupId
                artifactId = "sdk-core-oppo"
                version = publishVersion
                from(components["oppoRelease"])
            }
            create<org.gradle.api.publish.maven.MavenPublication>("vivoRelease") {
                groupId = publishGroupId
                artifactId = "sdk-core-vivo"
                version = publishVersion
                from(components["vivoRelease"])
            }
            create<org.gradle.api.publish.maven.MavenPublication>("huaweiRelease") {
                groupId = publishGroupId
                artifactId = "sdk-core-huawei"
                version = publishVersion
                from(components["huaweiRelease"])
            }
        }
    }
}
