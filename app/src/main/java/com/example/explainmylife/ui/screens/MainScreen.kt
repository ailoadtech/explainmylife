package com.example.explainmylife.ui.screens

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import com.example.explainmylife.R
import com.example.explainmylife.data.model.UiState
import com.example.explainmylife.handlers.CameraHandler
import com.example.explainmylife.handlers.FilePickerHandler
import com.example.explainmylife.handlers.FileProviderHelper
import com.example.explainmylife.handlers.PermissionHandler
import com.example.explainmylife.ui.components.ActionButtons
import com.example.explainmylife.ui.components.CategoryBadge
import com.example.explainmylife.ui.components.LoadingScreen
import com.example.explainmylife.ui.components.ResultCard
import com.example.explainmylife.ui.viewmodel.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    activity: Activity,
    viewModel: MainViewModel,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var selectedImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showPermissionDeniedDialog by remember { mutableStateOf(false) }

    val filePickerHandler = remember { FilePickerHandler(context) }

    // Camera launcher
    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }
    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraImageUri != null) {
            launchIO {
                val bytes = filePickerHandler.loadImageFromUri(cameraImageUri!!)
                if (bytes != null) {
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    selectedImageBitmap = bitmap
                    viewModel.processImage(bitmap)
                }
            }
        }
    }

    // Gallery launcher
    val pickMediaLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            launchIO {
                val bytes = filePickerHandler.loadImageFromUri(it)
                if (bytes != null) {
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    selectedImageBitmap = bitmap
                    viewModel.processImage(bitmap)
                }
            }
        }
    }

    // Document picker launcher (PDF and images)
    val pickDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            launchIO {
                val isPdf = filePickerHandler.isPdf(it, context)
                val isImage = filePickerHandler.isImage(it, context)

                if (isPdf) {
                    val pdfBytes = filePickerHandler.loadPdfFromUri(it)
                    if (pdfBytes != null) {
                        viewModel.processPdf(pdfBytes)
                    }
                } else if (isImage) {
                    val imageBytes = filePickerHandler.loadImageFromUri(it)
                    if (imageBytes != null) {
                        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                        selectedImageBitmap = bitmap
                        viewModel.processImage(bitmap)
                    }
                }
            }
        }
    }

    BackHandler(enabled = uiState is UiState.Success) {
        viewModel.resetState()
        selectedImageBitmap = null
    }

    // Check permissions on startup
    LaunchedEffect(Unit) {
        if (!PermissionHandler.hasPermissions(context)) {
            showPermissionDeniedDialog = true
        }
    }

    // Permission denied dialog
    if (showPermissionDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDeniedDialog = false },
            title = { Text("Permission Required") },
            text = { Text("Camera and storage permissions are needed to capture and process documents.") },
            confirmButton = {
                Button(onClick = {
                    showPermissionDeniedDialog = false
                    PermissionHandler.requestPermissions(activity)
                }) {
                    Text("Grant Permissions")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showPermissionDeniedDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Explain My Life",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        val isDarkMode = MaterialTheme.colorScheme.background.luminance() < 0.5f
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Background image
            Image(
                painter = painterResource(id = R.drawable.background),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Semi-transparent overlay for readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isDarkMode) {
                            MaterialTheme.colorScheme.background.copy(alpha = 0.85f)
                        } else {
                            MaterialTheme.colorScheme.background.copy(alpha = 0.3f)
                        }
                    )
            )

            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (uiState) {
                    is UiState.Loading -> {
                        LoadingScreen()
                    }

                    is UiState.Success -> {
                        val result = (uiState as UiState.Success).result
                        ResultCard(
                            result = result,
                            onCopy = { text ->
                                com.example.explainmylife.utils.ClipboardUtils.copyToClipboard(context, text)
                            },
                            onShare = { text ->
                                com.example.explainmylife.utils.ShareUtils.shareText(context, text)
                            },
                            onNewScan = {
                                viewModel.resetState()
                                selectedImageBitmap = null
                            }
                        )
                    }

                    is UiState.Error -> {
                        ErrorScreen(
                            message = (uiState as UiState.Error).message,
                            onRetry = {
                                // Retry the last operation if we have a bitmap
                                selectedImageBitmap?.let { viewModel.processImage(it) }
                            }
                        )
                    }

                    else -> {
                        Text(
                            text = "Capture or upload a document to get AI-powered explanations and summaries",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                            modifier = Modifier.padding(vertical = 24.dp)
                        )

                        // Image preview if selected
                        selectedImageBitmap?.let { bitmap ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                shape = RoundedCornerShape(12.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Selected Image",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        // Circular action buttons at the bottom
                        Spacer(modifier = Modifier.weight(1f))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            // Camera Button
                            FloatingActionButton(
                                onClick = {
                                    if (PermissionHandler.hasPermissions(context)) {
                                        val imageFile = CameraHandler.createImageFile(context)
                                        cameraImageUri = FileProviderHelper.getUriForFile(context, imageFile)
                                        takePictureLauncher.launch(cameraImageUri)
                                    } else {
                                        PermissionHandler.requestPermissions(activity)
                                    }
                                },
                                containerColor = MaterialTheme.colorScheme.primary,
                                shape = CircleShape,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Icon(
                                    Icons.Default.CameraAlt,
                                    contentDescription = "Take Photo",
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            // Gallery Button
                            FloatingActionButton(
                                onClick = {
                                    pickMediaLauncher.launch("image/*")
                                },
                                containerColor = MaterialTheme.colorScheme.secondary,
                                shape = CircleShape,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Icon(
                                    Icons.Default.PhotoLibrary,
                                    contentDescription = "Choose from Gallery",
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            // File Upload Button
                            FloatingActionButton(
                                onClick = {
                                    pickDocumentLauncher.launch(arrayOf("application/pdf", "image/*"))
                                },
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                shape = CircleShape,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Icon(
                                    Icons.Default.FileUpload,
                                    contentDescription = "Upload File",
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorScreen(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Oops! Something went wrong",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Retry")
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = {
                // Reset state to allow new scan
            },
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Start Over")
        }
    }
}

private fun launchIO(block: suspend () -> Unit) {
    GlobalScope.launch(Dispatchers.Main) {
        withContext(Dispatchers.IO) {
            block()
        }
    }
}
