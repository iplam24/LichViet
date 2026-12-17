import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "vn.lichviet.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "vn.lichviet.android"
        minSdk = 26
        targetSdk = 35
        versionCode = (project.findProperty("appVersionCode") as? String)?.toIntOrNull() ?: 1
        versionName = (project.findProperty("appVersionName") as? String)?.takeIf { it.isNotBlank() } ?: "1.0.0"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    val keystorePropsFile = rootProject.file("keystore.properties")
    val keystoreProps = Properties().apply {
        if (keystorePropsFile.exists()) {
            val raw = Properties()
            keystorePropsFile.bufferedReader(Charsets.UTF_8).use { raw.load(it) }
            raw.stringPropertyNames().forEach { k ->
                setProperty(k.trimStart('\uFEFF').trim(), raw.getProperty(k)?.trim() ?: "")
            }
        }
    }
    val signingStorePath = keystoreProps.getProperty("storeFile")
        ?: System.getenv("SIGNING_STORE_FILE")?.takeIf { it.isNotBlank() }
    val signingStorePassword = keystoreProps.getProperty("storePassword")
        ?: System.getenv("SIGNING_STORE_PASSWORD")
    val signingKeyAlias = keystoreProps.getProperty("keyAlias")
        ?: System.getenv("SIGNING_KEY_ALIAS")
    val signingKeyPassword = keystoreProps.getProperty("keyPassword")
        ?: System.getenv("SIGNING_KEY_PASSWORD")
    val resolvedStoreFile = signingStorePath?.takeIf { it.isNotBlank() }?.let { path ->
        val f = file(path)
        if (f.exists()) f else rootProject.file(path).takeIf { it.exists() }
    }
    val hasReleaseSigning = resolvedStoreFile != null &&
        !signingStorePassword.isNullOrBlank() &&
        !signingKeyAlias.isNullOrBlank() &&
        !signingKeyPassword.isNullOrBlank()

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = resolvedStoreFile
                storePassword = signingStorePassword
                keyAlias = signingKeyAlias
                keyPassword = signingKeyPassword
            }
        }
    }

    buildTypes {
        release {
            signingConfig = if (hasReleaseSigning) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.icons.extended)
    implementation(libs.kotlinx.coroutines.android)

    debugImplementation(libs.compose.ui.tooling)
}
