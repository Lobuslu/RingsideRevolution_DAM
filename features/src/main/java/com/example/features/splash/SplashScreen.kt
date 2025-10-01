package com.example.features.splash

import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: SplashViewModel = viewModel()
) {
    val shouldNavigateToLogin by viewModel.shouldNavigateToLogin.collectAsStateWithLifecycle()

    LaunchedEffect(shouldNavigateToLogin) {
        if (shouldNavigateToLogin) {
            onNavigateToLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f)),
        contentAlignment = Alignment.Center
    ) {
        WrestlerVideoPlayer(onVideoEnd = viewModel::onVideoFinished)
    }
}

@Composable
private fun WrestlerVideoPlayer(onVideoEnd: () -> Unit) {
    val context = LocalContext.current

    AndroidView(
        factory = { ctx ->
            VideoView(ctx).apply {
                val resourceId = ctx.resources.getIdentifier(
                    "wrestler_animation", "raw", ctx.packageName
                )

                if (resourceId != 0) {
                    val videoUri = Uri.parse("android.resource://${ctx.packageName}/$resourceId")
                    setVideoURI(videoUri)
                    setOnPreparedListener { mediaPlayer ->
                        mediaPlayer.isLooping = false
                        start()
                    }
                    // Se ejecuta cuando el video termina.
                    setOnCompletionListener {
                        onVideoEnd()
                    }
                    setOnErrorListener { _, _, _ ->
                        // Si hay un error, también navegamos para no bloquear al usuario.
                        onVideoEnd()
                        true
                    }
                } else {
                    // Si no se encuentra el video, navegamos inmediatamente.
                    onVideoEnd()
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .padding(32.dp)
    )
}