package com.miravolabs.mycompose.android_basic
/*
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.ContentFrame
import androidx.media3.ui.compose.material3.PlayerDefaults
import androidx.media3.ui.compose.material3.indicator.ProgressSlider
import androidx.media3.ui.compose.state.rememberPlayPauseButtonState
import androidx.media3.ui.compose.state.rememberSeekBackButtonState
import androidx.media3.ui.compose.state.rememberSeekForwardButtonState
import androidx.media3.ui.compose.material3.Player as MediaPlayer

// Media3 Online Video Play Learning // 06/12/2026
@UnstableApi
@Composable
fun OnlineVideoPlayer(){

    val context = LocalContext.current

    var showControls by remember(context) { mutableStateOf(true) }

    val lifecycleOwner = LocalLifecycleOwner.current

    val exoPlayer = remember{
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri("https://www.w3schools.com/html/mov_bbb.mp4")
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
        }
    }


    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    exoPlayer.pause()
                }

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer.release()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .statusBarsPadding()
    ) {
        MediaPlayer(
            player = exoPlayer,
            showControls = showControls,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clickable{ showControls = !showControls}
        )
    }
}

// Semi Custom Button
@UnstableApi
@Composable
fun SemiCustomVideoPlayer(){

    val context = LocalContext.current

    val lifecycleOwner = LocalLifecycleOwner.current

    var showControls by remember { mutableStateOf(true) }

    val exoPlayer = remember (context){
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri("https://www.w3schools.com/html/mov_bbb.mp4")
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
        }
    }


    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    exoPlayer.pause()
                }

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer.release()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .statusBarsPadding()
    ){
        MediaPlayer(
            player = exoPlayer,
            showControls = showControls,
            modifier = Modifier.fillMaxWidth()
                .aspectRatio(16f/9f)
                .clickable{showControls = !showControls},

            topControls = { _, _ ->
                Text(
                    text = "Big buck Bunny - HD",
                    color = Color.White,
                    modifier = Modifier.padding(12.dp)
                )
            },
            centerControls = { player, isVisible ->
                PlayerDefaults.CenterControls(
                    player = player,
                    visible = isVisible,
                    central = {
                        val state = rememberPlayPauseButtonState(exoPlayer)

                        IconButton(
                            onClick = state::onClick,
                            enabled = state.isEnabled,
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color.Red.copy(alpha = 0.8f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if(state.showPlay) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = "Play/Pause",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                )
            }
        )
    }
}

// Full Custom Button
@UnstableApi
@Composable
fun FullCustomVideoPlayer(){

    val context = LocalContext.current

    val lifecycleOwner = LocalLifecycleOwner.current

    var showControls by remember { mutableStateOf(true) }

    val exoPlayer = remember (context){
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri("https://www.w3schools.com/html/mov_bbb.mp4")
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
        }
    }


    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    exoPlayer.pause()
                }

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer.release()
        }
    }

    val playPauseState = rememberPlayPauseButtonState(exoPlayer)
    val seekBackState = rememberSeekBackButtonState(exoPlayer)
    val seekForwardState = rememberSeekForwardButtonState(exoPlayer)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .statusBarsPadding()
    ){
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f/9f)
                .background(Color.Black)
                .clickable{showControls = !showControls}
        ){
            ContentFrame(
                player = exoPlayer,
                modifier = Modifier.fillMaxSize()
            )

            if(showControls){
                Row(
                    modifier = Modifier.align(alignment = Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = seekBackState::onClick,
                        enabled = seekBackState.isEnabled,
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FastRewind,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Box(contentAlignment = Alignment.Center){
                        if (exoPlayer.playbackState == Player.STATE_BUFFERING){
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(64.dp)
                            )
                        }


                        IconButton(
                            onClick = playPauseState::onClick,
                            enabled = playPauseState.isEnabled,
                            modifier = Modifier
                                .size(58.dp)
                                .background(Color.White, CircleShape)
                        ) {
                            val icon = when{
                                exoPlayer.playerError != null -> Icons.Default.Refresh
                                exoPlayer.playbackState == Player.STATE_ENDED -> Icons.Default.Replay
                                playPauseState.showPlay -> Icons.Default.PlayArrow
                                else -> Icons.Default.Pause
                            }
                            Icon(
                                imageVector = icon,
                                contentDescription = "Play/Pause",
                                tint = Color.Black,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = seekForwardState::onClick,
                        enabled = seekForwardState.isEnabled,
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FastForward,
                            contentDescription = "Forward",
                            tint = Color.White
                        )
                    }
                }
            }

            ProgressSlider(
                player = exoPlayer,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )

        }
    }
}



@UnstableApi
@Composable
fun LocalVideoPlayerScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // ১. সিলেক্ট করা লোকাল ভিডিওর Uri এখানে জমা থাকবে
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var showControls by remember { mutableStateOf(true) }

    // ২. লোকাল ফাইল ম্যানেজার ওপেন করার লঞ্চার
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        // ইউজার ব্যাক বাটন চাপলে uri null আসে, তাই null না হলেই কেবল আপডেট করব
        if (uri != null) {
            selectedVideoUri = uri
        }
    }

    // ৩. ExoPlayer তৈরি (শুরুতে কোনো ভিডিও ছাড়া)
    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build()
    }

    // ৪. প্লেয়ারের বাফারিং, শেষ হওয়া ও এরর স্টেট সঠিকভাবে ট্র্যাক করার জন্য Compose State
    var playbackState by remember { mutableIntStateOf(exoPlayer.playbackState) }
    var hasError by remember { mutableStateOf(false) }

    // ৫. নতুন কোনো লোকাল ভিডিও সিলেক্ট করলেই সেটা লোড ও প্লে হবে
    LaunchedEffect(selectedVideoUri) {
        selectedVideoUri?.let { uri ->
            hasError = false
            exoPlayer.setMediaItem(MediaItem.fromUri(uri))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    // ৬. Lifecycle ও Player.Listener হ্যান্ডেল করা
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val playerListener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                playbackState = state
                if (state == Player.STATE_BUFFERING || state == Player.STATE_READY) {
                    hasError = false
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                hasError = true
            }
        }

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                exoPlayer.pause()
            }
        }

        exoPlayer.addListener(playerListener)
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            exoPlayer.removeListener(playerListener)
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            exoPlayer.release()
        }
    }

    val playPauseState = rememberPlayPauseButtonState(exoPlayer)
    val seekBackState = rememberSeekBackButtonState(exoPlayer)
    val seekForwardState = rememberSeekForwardButtonState(exoPlayer)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // ৭. ভিডিও সিলেক্ট করা থাকলে প্লেয়ার দেখাবে, না থাকলে খালি বক্স মেসেজ দেখাবে
        if (selectedVideoUri != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
                    .clickable { showControls = !showControls }
            ) {
                ContentFrame(
                    player = exoPlayer,
                    modifier = Modifier.fillMaxSize()
                )

                if (showControls) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = seekBackState::onClick,
                            enabled = seekBackState.isEnabled,
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FastRewind,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }

                        Box(contentAlignment = Alignment.Center) {
                            if (playbackState == Player.STATE_BUFFERING) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(64.dp)
                                )
                            }

                            IconButton(
                                onClick = playPauseState::onClick,
                                enabled = playPauseState.isEnabled,
                                modifier = Modifier
                                    .size(58.dp)
                                    .background(Color.White, CircleShape)
                            ) {
                                val icon = when {
                                    hasError -> Icons.Default.Refresh
                                    playbackState == Player.STATE_ENDED -> Icons.Default.Replay
                                    playPauseState.showPlay -> Icons.Default.PlayArrow
                                    else -> Icons.Default.Pause
                                }
                                Icon(
                                    imageVector = icon,
                                    contentDescription = "Play/Pause",
                                    tint = Color.Black,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = seekForwardState::onClick,
                            enabled = seekForwardState.isEnabled,
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FastForward,
                                contentDescription = "Forward",
                                tint = Color.White
                            )
                        }
                    }

                    ProgressSlider(
                        player = exoPlayer,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "কোনো ভিডিও সিলেক্ট করা হয়নি",
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ৮. ফাইল ম্যানেজার খোলার বাটন
        Button(
            onClick = {
                videoPickerLauncher.launch(arrayOf("video/*"))
            },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp)
        ) {
            Text(text = if (selectedVideoUri == null) "ফোন থেকে ভিডিও সিলেক্ট করো" else "অন্য ভিডিও সিলেক্ট করো")
        }
    }
}
*/