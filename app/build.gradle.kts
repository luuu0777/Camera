plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "tw.edu.pu.csim.tcyang.camera"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "tw.edu.pu.csim.tcyang.camera"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation("com.google.accompanist:accompanist-permissions:0.37.3")  //確保使用最新版

    // CameraX 相關
    val cameraxVersion = "1.6.2" // 請檢查最新的穩定版本

    // 相機核心底層：提供 CameraX 的基礎架構、資料結構與核心介面
    // 如 ImageProxy、ImageAnalysis 畫面幀處理等
    implementation("androidx.camera:camera-core:$cameraxVersion")

    // 系統相機引擎適配器：讓 CameraX 能夠呼叫 Android 原生的 Camera2 API
    // 負責與手機硬體溝通與底層控制（如對焦、曝光、硬體相容性處理
    implementation("androidx.camera:camera-camera2:$cameraxVersion")

    // 生命週期綁定器：提供 bindToLifecycle 相關功能，自動管理相機的開啟與關閉。
    // 當 App 進入背景時自動停用相機、返回前台自動重啟，避免記憶體洩漏
    implementation("androidx.camera:camera-lifecycle:$cameraxVersion")

    // UI 預覽與控制器高階元件：提供畫面繪製元件 PreviewView
    // 以及高階控制器 LifecycleCameraController
    // 能直接在 Compose 的 AndroidView 中貼上預覽畫面
    implementation("androidx.camera:camera-view:$cameraxVersion")

    // ML Kit 人臉檢測
    implementation("com.google.mlkit:face-detection:16.1.7")


}