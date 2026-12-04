
package com.desosirri.iptv;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.JavascriptInterface;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;
import android.view.ViewGroup;

import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import java.util.Locale;

public class MainActivity extends Activity {

    private WebView webView;
    private PlayerView playerView;
    private ExoPlayer player;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);

        webView = new WebView(this);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowContentAccess(true);
        webView.getSettings().setMixedContentMode(
            android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        );

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());

        webView.addJavascriptInterface(new AndroidPlayer(), "AndroidPlayer");

        playerView = new PlayerView(this);
        playerView.setUseController(true);
        playerView.setVisibility(View.GONE);

        root.addView(webView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));

        root.addView(playerView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));

        setContentView(root);

        webView.loadUrl("file:///android_asset/index.html");
    }

    private class AndroidPlayer {

        @JavascriptInterface
        public void play(String url, String title) {
            runOnUiThread(() -> startPlayer(url));
        }
    }

    private void startPlayer(String url) {
        try {
            if (player == null) {
                player = new ExoPlayer.Builder(this).build();
                playerView.setPlayer(player);

                player.addListener(new Player.Listener() {
                    @Override
                    public void onPlayerError(PlaybackException error) {
                        Toast.makeText(
                            MainActivity.this,
                            "Error al reproducir: " + error.getMessage(),
                            Toast.LENGTH_LONG
                        ).show();
                    }
                });
            }

            MediaItem.Builder item = new MediaItem.Builder()
                .setUri(url);

            if (url.toLowerCase(Locale.ROOT).contains(".m3u8")) {
                item.setMimeType(MimeTypes.APPLICATION_M3U8);
            }

            playerView.setVisibility(View.VISIBLE);
            webView.setVisibility(View.GONE);

            player.setMediaItem(item.build());
            player.prepare();
            player.play();

        } catch (Exception e) {
            Toast.makeText(this,
                "No se pudo iniciar el reproductor",
                Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onBackPressed() {
        if (playerView != null &&
            playerView.getVisibility() == View.VISIBLE) {

            playerView.setVisibility(View.GONE);
            webView.setVisibility(View.VISIBLE);

            if (player != null) {
                player.stop();
            }
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (player != null) {
            player.release();
            player = null;
        }

        if (webView != null) {
            webView.destroy();
        }

        super.onDestroy();
    }
}
