package com.example.a209895_tanzubin_drnazatul_lab05.ui

import android.Manifest
import android.os.Handler
import android.os.Looper
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.a209895_tanzubin_drnazatul_lab05.model.PlantData
import com.example.a209895_tanzubin_drnazatul_lab05.utils.ImageFileHelper
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import java.util.concurrent.Executors

/**
 * SCANNER SCREEN — SENSOR INTEGRATION (CAMERA)
 *
 * Replaces the old hardcoded "fake scan" with a real CameraX preview + capture.
 * On capture:
 *   1. The frame is converted to a Bitmap and saved to internal storage (imagePath).
 *   2. A new "unidentified" PlantData is created with that imagePath and a
 *      placeholder name.
 *   3. The ViewModel stores it as the current scannedPlant and navigates to
 *      DetailsScreen, where the user can tap "Ask AI to Identify" to send the
 *      photo to Gemini.
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScannerScreen(
    viewModel: NatureLensViewModel,
    onScanComplete: () -> Unit,
    onCancelScan: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    var isCapturing by remember { mutableStateOf(false) }
    var captureError by remember { mutableStateOf<String?>(null) }

    // ImageCapture use case is remembered so the capture button can reference it.
    val imageCapture = remember { ImageCapture.Builder().build() }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    // Shut down the executor when leaving ScannerScreen to avoid memory leaks.
    DisposableEffect(Unit) {
        onDispose { cameraExecutor.shutdown() }
    }

    // Handler for posting results back to the main thread (navigation must happen on main).
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        when {
            cameraPermissionState.status.isGranted -> {
                // --- Live camera preview fills the background ---
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()

                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }

                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    imageCapture
                                )
                            } catch (e: Exception) {
                                captureError = "Camera failed to start: ${e.localizedMessage}"
                            }
                        }, ContextCompat.getMainExecutor(ctx))

                        previewView
                    }
                )

                // --- Overlay controls ---
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    captureError?.let { msg ->
                        Text(
                            text = msg,
                            color = Color.Red,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    Button(
                        enabled = !isCapturing,
                        onClick = {
                            isCapturing = true
                            captureError = null

                            imageCapture.takePicture(
                                cameraExecutor,
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        try {
                                            val bitmap = ImageFileHelper.imageProxyToBitmap(image)
                                            val path = ImageFileHelper.saveBitmapToInternalStorage(context, bitmap)
                                            image.close()

                                            // Build a fresh "unidentified" plant entry from the photo.
                                            val capturedPlant = PlantData(
                                                name = "Unidentified Plant",
                                                description = "Captured photo — tap 'Ask AI to Identify' for details.",
                                                history = "",
                                                appearance = "",
                                                biology = "",
                                                imageResId = 0,
                                                imagePath = path
                                            )

                                            // Post to main thread — navigation and state updates
                                            // must happen on the main thread.
                                            mainHandler.post {
                                                viewModel.setScannedPlant(capturedPlant)
                                                isCapturing = false
                                                onScanComplete()
                                            }
                                        } catch (e: Exception) {
                                            mainHandler.post {
                                                isCapturing = false
                                                captureError = "Failed to save photo: ${e.localizedMessage}"
                                            }
                                        }
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        mainHandler.post {
                                            isCapturing = false
                                            captureError = "Capture failed: ${exception.localizedMessage}"
                                        }
                                    }
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            if (isCapturing) "CAPTURING..." else "CAPTURE PHOTO",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = onCancelScan,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White)
                    ) {
                        Text("Cancel & Return")
                    }
                }
            }

            cameraPermissionState.status.shouldShowRationale -> {
                PermissionRequestContent(
                    message = "NatureLens needs camera access to scan plants. Please grant the permission to continue.",
                    onRequestPermission = { cameraPermissionState.launchPermissionRequest() },
                    onCancel = onCancelScan
                )
            }

            else -> {
                // Initial state — request permission immediately.
                LaunchedEffect(Unit) {
                    cameraPermissionState.launchPermissionRequest()
                }
                PermissionRequestContent(
                    message = "Requesting camera permission...",
                    onRequestPermission = { cameraPermissionState.launchPermissionRequest() },
                    onCancel = onCancelScan
                )
            }
        }
    }
}

@Composable
private fun PermissionRequestContent(
    message: String,
    onRequestPermission: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        Button(onClick = onRequestPermission) {
            Text("Grant Camera Permission")
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onCancel,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            border = BorderStroke(1.dp, Color.White)
        ) {
            Text("Cancel & Return")
        }
    }
}
