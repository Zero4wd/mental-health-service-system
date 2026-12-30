plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.mentalhealth.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.mentalhealth.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        debug {
            isDebuggable = true
            // BASE_URL 由 Gradle 注入，不再硬编码常量。
            // 默认指向已部署的 HTTPS 后端域名；
            // 本地联调可传 -PdebugBaseUrl=http://10.0.2.2:8080/api/ 覆盖
            val debugBaseUrl = project.findProperty("debugBaseUrl") as? String
                ?: "https://yxx345.xyz:8443/api/"
            buildConfigField("String", "BASE_URL", "\"$debugBaseUrl\"")
        }
        release {
            isMinifyEnabled = false
            isDebuggable = false
            // 默认指向已部署的 HTTPS 后端域名；
            // 打其他环境包用 -PreleaseBaseUrl=https://你的域名/api/ 覆盖。
            val releaseBaseUrl = project.findProperty("releaseBaseUrl") as? String
                ?: "https://yxx345.xyz:8443/api/"
            buildConfigField("String", "BASE_URL", "\"$releaseBaseUrl\"")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    lint {
        // ApiResult.Success<T>.data 在基类 ApiResult 中声明为 T?，
        // lint 无法跨泛型层级证明其非空，对每个 `_xxx.value = r.data` 误报
        // "Expected non-nullable value [NullSafeMutableLiveData]"，
        // 该误报会在 release 的 lintVital 阶段直接阻断打包（debug 不跑 lintVital，故不易发现）。
        // 这里只禁用这一条误报检查，其余 lint 规则保持生效。
        disable += "NullSafeMutableLiveData"
    }
}

dependencies {
    // AndroidX 基础
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.13.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.fragment:fragment-ktx:1.6.2")
    implementation("androidx.activity:activity-ktx:1.8.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")

    // 网络层：Retrofit + OkHttp + Gson
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")

    // 本地存储：Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // 图片加载：Coil
    implementation("io.coil-kt:coil:2.6.0")
}
