package com.example.myapplication.ui.components

import android.widget.FrameLayout
import android.widget.VideoView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File

@Composable
fun CarruselBanner(modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            val videoView = VideoView(context)

            val assetVideoName = runCatching {
                context.assets.list("")?.firstOrNull {
                    it.contains("inicio", ignoreCase = true) && it.endsWith(".mp4", ignoreCase = true)
                } ?: context.assets.list("")?.firstOrNull { it.endsWith(".mp4", ignoreCase = true) }
            }.getOrNull() ?: "iniciovideo.mp4"

            val videoFile = File(context.cacheDir, assetVideoName)
            if (!videoFile.exists() || videoFile.length() == 0L) {
                runCatching {
                    context.assets.open(assetVideoName).use { input ->
                        videoFile.outputStream().use { output -> input.copyTo(output) }
                    }
                }
            }

            videoView.apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
                setOnPreparedListener { player ->
                    player.isLooping = true
                    player.setVolume(0f, 0f)
                    player.start()
                }
                setOnErrorListener { _, _, _ -> true }
                if (videoFile.exists() && videoFile.length() > 0L) {
                    setVideoPath(videoFile.absolutePath)
                }
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
            .clip(RoundedCornerShape(16.dp))
    )
}
