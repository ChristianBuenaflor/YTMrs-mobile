package org.ytmrs.mobile;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;

import com.google.androidgamesdk.GameActivity;

public final class YtmActivity extends GameActivity {
    private static final int REQUEST_NOTIFICATIONS = 1;
    private boolean notificationPermissionRequested;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(0);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(true);
        }
    }

    public void updateMedia(String title, String artist, String album, String cover,
            boolean playing, long positionMs, long durationMs) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                && !notificationPermissionRequested) {
            notificationPermissionRequested = true;
            requestPermissions(new String[] { Manifest.permission.POST_NOTIFICATIONS }, REQUEST_NOTIFICATIONS);
        }
        MediaPlaybackService.publish(this, title, artist, album, cover, playing, positionMs, durationMs);
    }

    public void stopMedia() {
        MediaPlaybackService.stop(this);
    }

    public void updateMediaMetadata(String title, String artist, String album, long durationMs) {
        MediaPlaybackService.updateMetadata(title, artist, album, durationMs);
    }

    public static native void onMediaAction(int action, long positionMs);
}
