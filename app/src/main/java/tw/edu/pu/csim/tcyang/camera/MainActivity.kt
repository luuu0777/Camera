package tw.edu.pu.csim.tcyang.camera

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.camera.core.CameraSelector
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import tw.edu.pu.csim.tcyang.camera.ui.theme.CameraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CameraTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CameraPermission(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraPermission(modifier: Modifier = Modifier) {


    // 宣告權限狀態
    val cameraPermissionState = rememberPermissionState(
        android.Manifest.permission.CAMERA
    )

    val context = LocalContext.current

    // 記錄 App 這次或過去是否在 UI 上發動過權限請求
    var hasRequestedPermission by remember {
        mutableStateOf(false)
    }


    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        when {
            // 情況 A：已授權
            cameraPermissionState.status.isGranted -> {
                // Text("✅ 權限已允許，可以使用相機！")
                CameraPreview()
            }

            // 情況 B：使用者點過拒絕 (Rationale = true)
            // 代表需要向使用者解釋為什麼需要這個權限，再讓他們點一次
            cameraPermissionState.status.shouldShowRationale -> {
                Text("⚠️ 需要相機權限才能自拍及辨識。")
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        hasRequestedPermission = true
                        cameraPermissionState.launchPermissionRequest() }
                ) {
                    Text("再次請求授權")
                }
            }


            // 情況 C：初次開啟 App 或是其他未授權狀態
            else -> {
                if (!hasRequestedPermission) {
                    // C-1：初次開啟 App
                    Button(
                        onClick = {
                            hasRequestedPermission = true
                            cameraPermissionState.launchPermissionRequest()
                        }
                    ) {
                        Text("請求相機權限")
                    }
                }

                else {
                    // C-2：點擊過請求但 shouldShowRationale 仍為 false -> 代表被「永久拒絕」
                    Text("❌ 相機權限已被永久關閉，請前往系統設定手動開啟。")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            // 開啟手機系統設定頁面
                            val intent = Intent().apply {
                                action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                                data = Uri.fromParts(
                                    "package",
                                    context.packageName,
                                    null
                                )
                            }
                            context.startActivity(intent)
                        }
                    ) {
                        Text("前往系統設定開啟")
                    }
                }





            }


        }

    }

}

@Composable
fun CameraPreview() {
    val context = LocalContext.current

    // 取得當前 Composable 的生命週期擁有者
    // (Activity / Fragment / NavBackStackEntry)
    val lifecycleOwner = LocalLifecycleOwner.current

    // 影像分析結果
    var msg by remember { mutableStateOf("") }

    // 建立相機控制器，並以context 與 lifecycleOwner 為 key
    val cameraController = remember(context, lifecycleOwner) {
        // 創建 CameraX 的相機控制器（Controller）
        LifecycleCameraController(context).apply {
            // 切換為前置鏡頭，後置鏡頭為 CameraSelector.DEFAULT_BACK_CAMERA
            cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
            // 處理即時影像分析：為相機控制器設定一個影像分析器
            setImageAnalysisAnalyzer(
                // 指定影像分析的執行緒（Executor）為 Android 主執行緒
                // 若寫入較耗時的演算法，建議改用 Executors.newSingleThreadExecutor() 在背景處理
                ContextCompat.getMainExecutor(context)
            ) { imageProxy ->  //相機傳給你的影格資料包
                msg = "解析度: ${imageProxy.width} x ${imageProxy.height}"
                msg += "；旋轉角度： ${imageProxy.imageInfo.rotationDegrees}"

                // CameraX 內部的圖片緩衝區（Buffer）空間有限（通常只有 1~2 幀）。
                // 釋放這幀影像資源，才會再傳送新影格過來分析
                imageProxy.close()
            }

        }
    }

    // 使用 DisposableEffect 管理相機綁定與銷毀，防止記憶體洩漏
    DisposableEffect(lifecycleOwner, cameraController) {
        // 綁定生命週期：背景時自動暫停並釋放相機，回到前台自動重啟預覽
        cameraController.bindToLifecycle(lifecycleOwner)

        onDispose {
            // 移除目前在相機控制器上設定的影像分析器，並停止發送影像影格
            cameraController.clearImageAnalysisAnalyzer()

            // 當 CameraPreview 離開 Compose UI 樹時，主動解除綁定與釋放資源
            cameraController.unbind()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 透過 AndroidView 嵌入原生 PreviewView 顯示畫面
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    // 將控制器的畫面綁定到 View 上
                    controller = cameraController
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // 顯示分析結果
        if (msg.isNotEmpty()) {
            Text(
                text = msg,
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier
                    .padding(16.dp)
                    .background(Color(0x4a1D1B20))
                    .padding(12.dp)
            )
        }

    }

}



