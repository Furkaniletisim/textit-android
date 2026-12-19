package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.snapResDrawable
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.GlassBlack
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SubtleBorder
import java.io.File

private data class DemoScene(val key: String, val label: String)

private val DemoScenes = listOf(
    DemoScene("neon_city", "Neon"),
    DemoScene("sunset_roof", "Rooftop"),
    DemoScene("coffee", "Cafe"),
    DemoScene("gradient_cyber", "Blue"),
    DemoScene("gradient_sunset", "Sunset"),
    DemoScene("gradient_emerald", "Mint")
)

@Composable
fun CameraScreen(
    onMediaCaptured: (resKey: String?, uri: String?) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var selectedFallbackScene by remember { mutableStateOf("neon_city") }
    var cameraError by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) cameraError = false
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onMediaCaptured(null, uri.toString())
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MatteBlack)
    ) {
        if (hasCameraPermission && !cameraError) {
            val previewView = remember { PreviewView(context) }

            LaunchedEffect(lensFacing) {
                runCatching {
                    val provider = ProcessCameraProvider.getInstance(context).get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()
                    imageCapture = capture
                    val selector = CameraSelector.Builder()
                        .requireLensFacing(lensFacing)
                        .build()
                    provider.unbindAll()
                    provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                }.onFailure {
                    cameraError = true
                }
            }

            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Graceful rich fallback viewfinder (works seamlessly in emulator / no-permission states)
            val resId = snapResDrawable(selectedFallbackScene)
            if (resId != null) {
                Image(
                    painter = painterResource(resId),
                    contentDescription = "Demo snap scene",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                val colors = when (selectedFallbackScene) {
                    "gradient_sunset" -> listOf(Color(0xFF2E1437), Color(0xFFFF5E62), Color(0xFF1A1025))
                    "gradient_emerald" -> listOf(Color(0xFF0A2424), Color(0xFF00C9A7), Color(0xFF09141C))
                    else -> listOf(Color(0xFF071926), Color(0xFF006F96), Color(0xFF0B0B14))
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(colors))
                )
            }

            // Soft vignette + subtle permission prompt pill
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(GlassBlack)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(22.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Rounded.Videocam, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (cameraError) "Live camera unavailable" else "Demo Canvas Active",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tap Shutter to snap this scene, pick a photo from gallery, or enable the camera.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
                if (!hasCameraPermission) {
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = MatteBlack),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.testTag("enable_camera_button")
                    ) {
                        Text("Enable Camera", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Top controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .testTag("camera_close_button")
                    .clip(CircleShape)
                    .background(GlassBlack)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close camera", tint = InkPrimary)
            }

            IconButton(
                onClick = {
                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                        CameraSelector.LENS_FACING_FRONT
                    } else {
                        CameraSelector.LENS_FACING_BACK
                    }
                },
                modifier = Modifier
                    .testTag("camera_flip_button")
                    .clip(CircleShape)
                    .background(GlassBlack)
            ) {
                Icon(Icons.Rounded.Cameraswitch, contentDescription = "Flip camera", tint = InkPrimary)
            }
        }

        // Bottom scene selector + shutter
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC0B0B0D)))
                )
                .padding(bottom = 112.dp, top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!hasCameraPermission || cameraError) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(DemoScenes) { scene ->
                        val active = selectedFallbackScene == scene.key
                        Box(
                            modifier = Modifier
                                .testTag("demo_scene_${scene.key}")
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) CyberBlue else GlassBlack)
                                .border(1.dp, if (active) CyberBlue else SubtleBorder, RoundedCornerShape(999.dp))
                                .clickable { selectedFallbackScene = scene.key }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                scene.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) MatteBlack else InkPrimary
                            )
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                // Zero-permission Photo Picker button
                IconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .testTag("camera_gallery_button")
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(GlassBlack)
                        .border(1.dp, SubtleBorder, CircleShape)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Upload photo", tint = InkPrimary)
                }

                // Shutter button
                Box(
                    modifier = Modifier
                        .testTag("camera_shutter_button")
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(4.dp, Color.White, CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(CyberBlue)
                        .clickable {
                            val cap = imageCapture
                            if (hasCameraPermission && !cameraError && cap != null) {
                                val file = File(context.cacheDir, "snap_${System.currentTimeMillis()}.jpg")
                                val opts = ImageCapture.OutputFileOptions.Builder(file).build()
                                cap.takePicture(
                                    opts,
                                    ContextCompat.getMainExecutor(context),
                                    object : ImageCapture.OnImageSavedCallback {
                                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                            onMediaCaptured(null, Uri.fromFile(file).toString())
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            onMediaCaptured(selectedFallbackScene, null)
                                        }
                                    }
                                )
                            } else {
                                onMediaCaptured(selectedFallbackScene, null)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .border(2.dp, MatteBlack.copy(alpha = 0.25f), CircleShape)
                    )
                }

                // Quick demo canvas button
                IconButton(
                    onClick = { onMediaCaptured(selectedFallbackScene, null) },
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(CharcoalSurface.copy(alpha = 0.85f))
                        .border(1.dp, SubtleBorder, CircleShape)
                ) {
                    Text(
                        "FX",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = CyberBlue
                    )
                }
            }
        }
    }
}
