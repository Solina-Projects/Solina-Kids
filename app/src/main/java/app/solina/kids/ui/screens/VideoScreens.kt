package app.solina.kids.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.CustomiseSettings
import app.solina.kids.data.VideoLesson
import app.solina.kids.data.letterEmoji
import app.solina.kids.data.phonicsLettersFor
import app.solina.kids.data.videoDesc
import app.solina.kids.data.videoLessons
import app.solina.kids.data.videoTitle
import app.solina.kids.ui.components.KidTopBar
import app.solina.kids.ui.rememberSpeech
import app.solina.kids.ui.theme.SolinaPurple
import kotlinx.coroutines.launch

/** Video library: one sample lesson per main section (reading / writing / math). */
@Composable
fun VideoListScreen(s: AppStrings, language: AppLanguage, onBack: () -> Unit, onVideo: (VideoLesson) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(s.videos, onBack, worldEmoji = "🎬")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(videoLessons) { video ->
                Card(
                    onClick = { onVideo(video) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("▶️", fontSize = 48.sp)
                        Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                            Text(videoTitle(video, language), style = MaterialTheme.typography.titleLarge)
                            Text(videoDesc(video, language), style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "${video.durationSec / 60}:${(video.durationSec % 60).toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SolinaPurple,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Video player: ExoPlayer when a real .mp4 asset exists, else an animated lesson. */
@Composable
fun VideoPlayerScreen(
    video: VideoLesson,
    s: AppStrings,
    language: AppLanguage,
    customise: CustomiseSettings,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(videoTitle(video, language), onBack, worldEmoji = "🎬")
        if (video.assetFile != null) {
            ExoVideoPlayer(video.assetFile, Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(24.dp)))
        } else {
            AnimatedLessonVideo(video, s, language, customise, Modifier.fillMaxWidth().height(240.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(videoDesc(video, language), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ExoVideoPlayer(assetFile: String, modifier: Modifier) {
    val context = LocalContext.current
    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri("asset:///$assetFile"))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    AndroidView(
        factory = { ctx -> PlayerView(ctx).apply { this.player = player } },
        modifier = modifier,
    )
}

/**
 * Animated lesson video (Phase 1 — no .mp4 bundled yet): a Canvas/Compose
 * animation with big kid controls: play / pause, repeat, mute.
 * The animation follows the video's section and the chosen language.
 */
@Composable
private fun AnimatedLessonVideo(
    video: VideoLesson,
    s: AppStrings,
    language: AppLanguage,
    customise: CustomiseSettings,
    modifier: Modifier,
) {
    val speak = rememberSpeech(language, customise.soundEnabled, customise.speechRate)
    val scope = rememberCoroutineScope()
    var playing by remember { mutableStateOf(false) }
    var muted by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    val letters = remember(language) { phonicsLettersFor(language) }

    LaunchedEffect(playing) {
        if (playing) {
            progress.animateTo(
                1f,
                animationSpec = androidx.compose.animation.core.tween(
                    (video.durationSec * 1000 * (1f - progress.value)).toInt(),
                ),
            )
            playing = false
        } else {
            progress.stop()
        }
    }
    // Speak the lesson title when it starts playing.
    LaunchedEffect(playing) {
        if (playing && !muted) {
            speak("${videoTitle(video, language)}. ${videoDesc(video, language)}")
        }
    }

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFEDE7F6)),
            contentAlignment = Alignment.Center,
        ) {
            when (video.section) {
                app.solina.kids.data.VideoSection.READING -> {
                    val idx = (progress.value * letters.size).toInt().coerceIn(0, letters.size - 1)
                    val item = letters[idx]
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(letterEmoji(language, item.letter), fontSize = 64.sp)
                        Text(item.letter, fontSize = 96.sp, color = SolinaPurple)
                        Text(item.word, style = MaterialTheme.typography.headlineMedium)
                    }
                }
                app.solina.kids.data.VideoSection.WRITING -> {
                    val letter = letters.first()
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val x = size.width * (0.15f + 0.7f * progress.value)
                        val y = size.height * 0.5f
                        drawCircle(color = SolinaPurple, radius = 22f, center = Offset(x, y))
                        drawCircle(color = Color.White, radius = 10f, center = Offset(x, y))
                    }
                    Text(letter.letter, fontSize = 120.sp, color = SolinaPurple.copy(alpha = 0.25f))
                }
                app.solina.kids.data.VideoSection.MATH -> {
                    val count = (progress.value * 10).toInt()
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⭐".repeat(count.coerceAtLeast(1)), fontSize = 36.sp)
                        Text("$count", fontSize = 72.sp, color = SolinaPurple)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress.value },
            modifier = Modifier.fillMaxWidth(),
            color = SolinaPurple,
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { playing = !playing },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SolinaPurple),
            ) {
                Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, null)
                Text(if (playing) " ${s.pause}" else " ${s.play}")
            }
            Button(
                onClick = {
                    scope.launch {
                        progress.snapTo(0f)
                        playing = true
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9E9E9E)),
            ) {
                Icon(Icons.Filled.Replay, contentDescription = s.repeat)
            }
            Button(
                onClick = { muted = !muted },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9E9E9E)),
            ) {
                Icon(if (muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp, contentDescription = s.mute)
            }
        }
    }
}
