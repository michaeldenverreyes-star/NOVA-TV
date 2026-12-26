
package com.novatv.app;

import android.app.Activity;
import android.os.Bundle;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

@UnstableApi
public class PlayerActivity extends Activity {

    private ExoPlayer player;
    private PlayerView playerView;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        getWindow().getDecorView().setSystemUiVisibility(
                android.view.View.SYSTEM_UI_FLAG_FULLSCREEN |
                android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        String title = getIntent().getStringExtra("title");
        String url = getIntent().getStringExtra("url");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);

        TextView heading = new TextView(this);
        heading.setText(title == null ? "NOVA TV Player" : title);
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(18);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setPadding(24, 12, 24, 12);

        root.addView(heading,
                new LinearLayout.LayoutParams(-1, -2));

        playerView = new PlayerView(this);
        playerView.setUseController(true);
        playerView.setShowBuffering(
                PlayerView.SHOW_BUFFERING_ALWAYS
        );
        playerView.setFocusable(true);
        playerView.setFocusableInTouchMode(true);

        root.addView(playerView,
                new LinearLayout.LayoutParams(-1, 0, 1));

        status = new TextView(this);
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        status.setPadding(16, 10, 16, 10);

        root.addView(status,
                new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);

        if (url == null || !url.startsWith("https://")) {
            status.setText(
                    "No valid HTTPS video stream was provided."
            );
            return;
        }

        try {
            initializePlayer(url);
        } catch (Exception e) {
            status.setText("Unable to start the video player.");
        }
    }

    private void initializePlayer(String url) {

        player = new ExoPlayer.Builder(this).build();

        playerView.setPlayer(player);

        MediaItem.Builder mediaBuilder =
                new MediaItem.Builder().setUri(Uri.parse(url));

        String lowerUrl = url.toLowerCase();

        if (lowerUrl.contains(".m3u8")) {
            mediaBuilder.setMimeType(
                    androidx.media3.common.MimeTypes.APPLICATION_M3U8
            );
        }

        player.addListener(new Player.Listener() {

            @Override
            public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_BUFFERING) {
                    status.setText("Loading video...");
                } else if (playbackState == Player.STATE_READY) {
                    status.setText("");
                } else if (playbackState == Player.STATE_ENDED) {
                    status.setText("Playback finished.");
                }
            }

            @Override
            public void onPlayerError(PlaybackException error) {
                status.setText(
                        "Playback failed. This video may be unavailable " +
                        "or may not support direct playback."
                );
            }
        });

        player.setMediaItem(mediaBuilder.build());
        player.prepare();
        player.play();
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (player != null) {
            player.release();
            player = null;
        }

        if (playerView != null) {
            playerView.setPlayer(null);
        }
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}
