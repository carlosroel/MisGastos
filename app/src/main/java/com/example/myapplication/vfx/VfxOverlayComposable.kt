package com.example.myapplication.vfx

import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.VideoView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File
import kotlin.math.roundToInt

@Composable
fun VfxOverlayComposable(
    teamNames: List<String> = TeamNames.names,
    onExit: () -> Unit
) {
    AndroidView(
        factory = { context ->
            val density = context.resources.displayMetrics.density
            fun dp(value: Int): Int = (value * density).roundToInt()

            val root = FrameLayout(context).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            }

            val assetVideoName = runCatching {
                context.assets.list("")?.firstOrNull { it.endsWith(".mp4", ignoreCase = true) }
            }.getOrNull() ?: "character_dance_vertical.mp4"

            val videoFile = File(context.cacheDir, assetVideoName)
            if (!videoFile.exists() || videoFile.length() == 0L) {
                runCatching {
                    context.assets.open(assetVideoName).use { input ->
                        videoFile.outputStream().use { output -> input.copyTo(output) }
                    }
                }
            }

            var finaleVisible = false

            val danceView = VideoView(context).apply {
                setZOrderMediaOverlay(true)
                visibility = View.GONE
                translationX = dp(0).toFloat()
                setOnPreparedListener { player ->
                    player.isLooping = true
                    player.setVolume(0.75f, 0.75f)
                    if (finaleVisible) start()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e("LimpiarVFX", "Error reproducir video: $what / $extra")
                    true
                }
                if (videoFile.exists() && videoFile.length() > 0L) {
                    setVideoPath(videoFile.absolutePath)
                }
            }

            val animationView = VfxSequenceView(context, teamNames) { showFinale ->
                finaleVisible = showFinale
                danceView.visibility = if (showFinale) View.VISIBLE else View.GONE
                if (showFinale) {
                    danceView.bringToFront()
                    danceView.start()
                } else {
                    if (danceView.isPlaying) danceView.pause()
                    danceView.seekTo(0)
                }
            }.apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
                setOnExitListener {
                    if (danceView.isPlaying) danceView.stopPlayback()
                    onExit()
                }
            }

            root.addView(animationView)

            val danceLayout = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                dp(980)
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                bottomMargin = dp(0)
            }
            root.addView(danceView, danceLayout)

            root.addOnLayoutChangeListener { _, left, top, right, bottom, _, _, _, _ ->
                val measuredWidth = right - left
                val measuredHeight = bottom - top
                if (measuredWidth > 0 && measuredHeight > 0) {
                    val desiredHeight = (measuredWidth * 674f / 612f).roundToInt()
                    val cappedHeight = minOf(desiredHeight, (measuredHeight * 0.62f).roundToInt())
                    val params = danceView.layoutParams as FrameLayout.LayoutParams
                    if (params.height != cappedHeight) {
                        params.height = cappedHeight
                        danceView.layoutParams = params
                    }
                }
            }

            animationView.startSequence()

            root
        },
        modifier = Modifier.fillMaxSize()
    )
}
