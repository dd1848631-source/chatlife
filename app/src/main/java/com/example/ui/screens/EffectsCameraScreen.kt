package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asAndroidColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.media.MediaAdjustments
import com.example.ui.media.MediaFilterCatalog
import com.example.ui.media.MediaFilterPreset
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

enum class StudioMediaTarget(val label: String) {
    STORY("Story"),
    POST("Post"),
    REEL("Reel")
}

/**
 * Full-screen CameraX Effects & Filters Camera with 18 free live filters,
 * Flash, Front/Back flip, Grid, Timer (3s/10s), Beauty Glow slider,
 * and zero-permission Photo/Video picker fallback.
 */
@Composable
fun EffectsCameraScreen(
    initialTarget: StudioMediaTarget = StudioMediaTarget.STORY,
    onClose: () -> Unit,
    onMediaReadyForEditor: (uri: Uri, target: StudioMediaTarget, initialFilter: MediaFilterPreset, beautyGlow: Float) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    var activeTarget by remember { mutableStateOf(initialTarget) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var flashMode by remember { mutableIntStateOf(ImageCapture.FLASH_MODE_OFF) }
    var showGrid by remember { mutableStateOf(false) }
    var timerSec by remember { mutableIntStateOf(0) }
    var countdownLeft by remember { mutableIntStateOf(0) }
    var selectedFilter by remember { mutableStateOf(MediaFilterCatalog.filters.first()) }
    var beautyGlow by remember { mutableStateOf(0f) }
    var showBeautySlider by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onMediaReadyForEditor(uri, activeTarget, selectedFilter, beautyGlow)
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onMediaReadyForEditor(uri, StudioMediaTarget.REEL, selectedFilter, beautyGlow)
        }
    }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    BackHandler(onBack = onClose)

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(flashMode) {
        imageCapture.flashMode = flashMode
    }

    val composeMatrix = remember(selectedFilter, beautyGlow) {
        MediaFilterCatalog.buildComposeColorMatrix(
            filter = selectedFilter,
            adj = MediaAdjustments(beautyGlow = beautyGlow)
        )
    }

    fun takePhotoNow() {
        if (isCapturing) return
        isCapturing = true
        val dir = File(context.cacheDir, "camera_shots").apply { mkdirs() }
        val photoFile = File(dir, "shot_${UUID.randomUUID()}.jpg")
        val opts = ImageCapture.OutputFileOptions.Builder(photoFile).build()
        imageCapture.takePicture(
            opts,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    isCapturing = false
                    onMediaReadyForEditor(
                        Uri.fromFile(photoFile),
                        if (activeTarget == StudioMediaTarget.REEL) StudioMediaTarget.STORY else activeTarget,
                        selectedFilter,
                        beautyGlow
                    )
                }

                override fun onError(exception: ImageCaptureException) {
                    isCapturing = false
                    cameraError = exception.localizedMessage ?: "Capture failed — pick from gallery."
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        if (hasCameraPermission) {
            // Live CameraX preview with real-time Compose ColorMatrix filter effect
            val previewView = remember {
                PreviewView(context).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            }

            DisposableEffect(useFrontCamera, hasCameraPermission) {
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                val executor = ContextCompat.getMainExecutor(context)
                cameraProviderFuture.addListener({
                    runCatching {
                        val provider = cameraProviderFuture.get()
                        provider.unbindAll()
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        val selector = if (useFrontCamera) {
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        } else {
                            CameraSelector.DEFAULT_BACK_CAMERA
                        }
                        provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
                        cameraError = null
                    }.onFailure { err ->
                        cameraError = "Camera preview unavailable on this device. Use Gallery!"
                    }
                }, executor)
                onDispose {
                    runCatching { cameraProviderFuture.get().unbindAll() }
                }
            }

            AndroidView(
                factory = { previewView },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        colorFilter = ColorFilter.colorMatrix(composeMatrix)
                    }
            )

            // Live Filter Tint Overlay
            if (selectedFilter.tintHex != null && selectedFilter.tintAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(selectedFilter.tintHex!!).copy(alpha = selectedFilter.tintAlpha))
                )
            }
            if (beautyGlow > 0.02f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = (beautyGlow * 0.22f).coerceIn(0f, 0.16f)))
                )
            }
            if (selectedFilter.vignette > 0.02f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = selectedFilter.vignette)),
                            radius = size.maxDimension * 0.72f
                        )
                    )
                }
            }

            // Optional Rule-of-Thirds Grid
            if (showGrid) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val lineColor = Color.White.copy(alpha = 0.35f)
                    drawLine(lineColor, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), 1.5f)
                    drawLine(lineColor, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), 1.5f)
                    drawLine(lineColor, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), 1.5f)
                    drawLine(lineColor, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), 1.5f)
                }
            }
        } else {
            // Permission denied / fallback UI
            Column(
                modifier = Modifier.align(Alignment.Center).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                Text(
                    "Allow Camera for Live Effects",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Or pick any photo/video directly from your gallery to apply all 18 free filters & edit tools.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(0.75f),
                    textAlign = TextAlign.Center
                )
                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                    Text("Enable Camera")
                }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    Text("Open Gallery Editor", color = Color.White)
                }
            }
        }

        // Countdown overlay
        if (countdownLeft > 0) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.35f)), contentAlignment = Alignment.Center) {
                Text(
                    "$countdownLeft",
                    fontSize = 86.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Top Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(0.6f), Color.Transparent)))
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onClose, modifier = Modifier.size(48.dp).testTag("camera_close_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        flashMode = when (flashMode) {
                            ImageCapture.FLASH_MODE_OFF -> ImageCapture.FLASH_MODE_AUTO
                            ImageCapture.FLASH_MODE_AUTO -> ImageCapture.FLASH_MODE_ON
                            else -> ImageCapture.FLASH_MODE_OFF
                        }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = when (flashMode) {
                            ImageCapture.FLASH_MODE_ON -> Icons.Rounded.FlashOn
                            ImageCapture.FLASH_MODE_AUTO -> Icons.Rounded.FlashAuto
                            else -> Icons.Rounded.FlashOff
                        },
                        contentDescription = "Flash",
                        tint = if (flashMode == ImageCapture.FLASH_MODE_OFF) Color.White else Color(0xFFFFD600)
                    )
                }
                IconButton(onClick = { showGrid = !showGrid }, modifier = Modifier.size(48.dp)) {
                    Icon(
                        Icons.Rounded.GridOn,
                        contentDescription = "Grid",
                        tint = if (showGrid) Color(0xFFFFD600) else Color.White
                    )
                }
                IconButton(
                    onClick = {
                        timerSec = when (timerSec) {
                            0 -> 3
                            3 -> 10
                            else -> 0
                        }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Timer,
                            contentDescription = "Timer",
                            tint = if (timerSec > 0) Color(0xFFFFD600) else Color.White
                        )
                        if (timerSec > 0) {
                            Text("${timerSec}s", color = Color(0xFFFFD600), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.BottomEnd))
                        }
                    }
                }
                IconButton(onClick = { showBeautySlider = !showBeautySlider }, modifier = Modifier.size(48.dp)) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = "Beauty Glow",
                        tint = if (showBeautySlider || beautyGlow > 0f) Color(0xFFFF66C4) else Color.White
                    )
                }
            }
        }

        // Camera Error Banner
        if (!cameraError.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.Black.copy(0.75f),
                modifier = Modifier.align(Alignment.Center).padding(24.dp)
            ) {
                Text(cameraError.orEmpty(), color = Color.White, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(14.dp))
            }
        }

        // Bottom Controls (Beauty Slider + 18 Live Filters + Shutter + Mode Tabs)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.82f))))
                .padding(bottom = 14.dp, top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (showBeautySlider) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Beauty", color = Color.White, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.width(10.dp))
                    Slider(
                        value = beautyGlow,
                        onValueChange = { beautyGlow = it },
                        valueRange = 0f..0.5f,
                        modifier = Modifier.weight(1f)
                    )
                    Text("${(beautyGlow * 200).toInt()}%", color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
            }

            // 18 Live Filters Carousel
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(MediaFilterCatalog.filters, key = { it.id }) { filter ->
                    val isSelected = filter.id == selectedFilter.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { selectedFilter = filter }
                            .testTag("camera_filter_${filter.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 54.dp else 48.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            filter.tintHex?.let { Color(it) } ?: Color(0xFF7C3AED),
                                            if (filter.isSepia) Color(0xFFB45309) else Color(0xFFEC4899)
                                        )
                                    )
                                )
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) Color.White else Color.White.copy(0.4f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter.name.take(2).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = filter.name,
                            color = if (isSelected) Color.White else Color.White.copy(0.75f),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // Shutter Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (activeTarget == StudioMediaTarget.REEL) {
                            videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        } else {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    },
                    modifier = Modifier.size(52.dp).clip(CircleShape).background(Color.White.copy(0.2f))
                ) {
                    Icon(
                        if (activeTarget == StudioMediaTarget.REEL) Icons.Rounded.VideoLibrary else Icons.Rounded.PhotoLibrary,
                        contentDescription = "Pick media",
                        tint = Color.White
                    )
                }

                // Shutter button
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .border(4.dp, Color.White, CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(if (isCapturing) Color.Gray else Color.White)
                        .clickable(enabled = !isCapturing && countdownLeft == 0) {
                            if (activeTarget == StudioMediaTarget.REEL) {
                                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            } else if (!hasCameraPermission) {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            } else if (timerSec > 0) {
                                scope.launch {
                                    for (t in timerSec downTo 1) {
                                        countdownLeft = t
                                        delay(1000L)
                                    }
                                    countdownLeft = 0
                                    takePhotoNow()
                                }
                            } else {
                                takePhotoNow()
                            }
                        }
                        .testTag("camera_shutter_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCapturing) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp), color = Color.Black, strokeWidth = 3.dp)
                    }
                }

                IconButton(
                    onClick = { useFrontCamera = !useFrontCamera },
                    modifier = Modifier.size(52.dp).clip(CircleShape).background(Color.White.copy(0.2f))
                ) {
                    Icon(Icons.Rounded.Cameraswitch, contentDescription = "Flip camera", tint = Color.White)
                }
            }

            // Mode switcher: Story | Post | Reel
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                StudioMediaTarget.entries.forEach { target ->
                    val selected = target == activeTarget
                    Text(
                        text = target.label.uppercase(),
                        color = if (selected) Color(0xFFFFD600) else Color.White.copy(0.65f),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { activeTarget = target }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
