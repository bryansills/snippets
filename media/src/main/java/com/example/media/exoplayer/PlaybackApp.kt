/*
 * Copyright 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.media.exoplayer

import android.content.ComponentName
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionToken

private fun createExoPlayer(context: Context) {
    // [START android_media_playback_app_create_exoplayer]
    val player = ExoPlayer.Builder(context).build()
    // [END android_media_playback_app_create_exoplayer]
}

private fun createMediaSession(context: Context) {
    // [START android_media_playback_app_create_media_session]
    val player = ExoPlayer.Builder(context).build()
    val mediaSession = MediaSession.Builder(context, player).build()
    // [END android_media_playback_app_create_media_session]
}

// [START android_media_playback_app_implement_service]
class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this).build()
        mediaSession = MediaSession.Builder(this, player).build()
    }

    // Remember to release the player and media session in onDestroy
    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }

    // @@@ Bryan: omit this chunk in android_media_playback_app_implement_service @@@
    // [START android_media_playback_app_on_get_session]
    // This example always accepts the connection request.
    override fun onGetSession(
        controllerInfo: MediaSession.ControllerInfo
    ): MediaSession? = mediaSession
    // [END android_media_playback_app_on_get_session]
}
// [END android_media_playback_app_implement_service]

/**
 * @@@ Bryan: update the following lines @@@
 * Change: "In the onStart() method of the Activity or Fragment with your UI, create a SessionToken..."
 * To: "When your lifecycle component receives the ON_START lifecycle event, create a SessionToken for your MediaSession, then use the SessionToken to build a MediaController."
 * Change: "Similar to other components, remember to release the MediaController when..."
 * To: "Similar to other components, remember to release the MediaController when your lifecycle component receives the ON_STOP lifecycle event, by calling MediaController.releaseFuture()."
 */
// [START android_media_playback_app_media_controller]
@Composable
fun rememberMediaController(): MediaController? {
    val context = LocalContext.current
    var mediaController by remember(context) { mutableStateOf<MediaController?>(null) }

    LifecycleStartEffect(context) {
        val sessionToken = SessionToken(
            context,
            ComponentName(
                context,
                PlaybackService::class.java,
            ),
        )
        val controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture.addListener(
            {
                mediaController = controllerFuture.get()
            },
            ContextCompat.getMainExecutor(context)
        )

        onStopOrDispose {
            MediaController.releaseFuture(controllerFuture)
        }
    }

    return mediaController
}
// [END android_media_playback_app_media_controller]
