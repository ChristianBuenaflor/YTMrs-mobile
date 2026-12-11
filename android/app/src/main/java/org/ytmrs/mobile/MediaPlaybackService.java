package org.ytmrs.mobile;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;

public final class MediaPlaybackService extends Service {
    private static final String CHANNEL_ID = "media_playback";
    private static final int NOTIFICATION_ID = 1;
    private static final String ACTION_UPDATE = "org.ytmrs.mobile.MEDIA_UPDATE";
    private static final String ACTION_PLAY = "org.ytmrs.mobile.MEDIA_PLAY";
    private static final String ACTION_PAUSE = "org.ytmrs.mobile.MEDIA_PAUSE";
    private static final String ACTION_PREVIOUS = "org.ytmrs.mobile.MEDIA_PREVIOUS";
    private static final String ACTION_NEXT = "org.ytmrs.mobile.MEDIA_NEXT";

    private static MediaPlaybackService instance;
    private static MediaState pending;
    private static boolean startRequested;

    private MediaSession mediaSession;
    private PowerManager.WakeLock playbackWakeLock;
    private MediaState mediaState;
    private String artworkPath;
    private Bitmap artwork;

    static void publish(Context context, String title, String artist, String album, String cover,
            boolean playing, long positionMs, long durationMs) {
        MediaState next = new MediaState(title, artist, album, cover, playing, positionMs, durationMs);
        if (instance != null) {
            instance.update(next);
            return;
        }
        pending = next;
        if (!startRequested) {
            startRequested = true;
            Context app = context.getApplicationContext();
            app.startForegroundService(new Intent(app, MediaPlaybackService.class).setAction(ACTION_UPDATE));
        }
    }

    static void stop(Context context) {
        pending = null;
        if (instance != null) {
            instance.stopSelf();
        } else {
            startRequested = false;
            context.stopService(new Intent(context, MediaPlaybackService.class));
        }
    }

    static void updateMetadata(String title, String artist, String album, long durationMs) {
        if (instance == null || instance.mediaState == null) {
            return;
        }
        MediaState current = instance.mediaState;
        instance.update(new MediaState(
                title, artist, album, current.cover, current.playing, 0, durationMs));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        createNotificationChannel();
        PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
        playbackWakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "ytm-rs:playback");
        playbackWakeLock.setReferenceCounted(false);
        mediaSession = new MediaSession(this, "YT Music");
        mediaSession.setCallback(new MediaSession.Callback() {
            @Override
            public void onPlay() {
                sendAction(0, 0);
            }

            @Override
            public void onPause() {
                sendAction(1, 0);
            }

            @Override
            public void onStop() {
                sendAction(5, 0);
            }

            @Override
            public void onSkipToPrevious() {
                sendAction(2, 0);
            }

            @Override
            public void onSkipToNext() {
                sendAction(3, 0);
            }

            @Override
            public void onSeekTo(long positionMs) {
                sendAction(4, positionMs);
            }
        });
        mediaSession.setActive(true);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            if (ACTION_PLAY.equals(action)) {
                sendAction(0, 0);
                return START_NOT_STICKY;
            } else if (ACTION_PAUSE.equals(action)) {
                sendAction(1, 0);
                return START_NOT_STICKY;
            } else if (ACTION_PREVIOUS.equals(action)) {
                sendAction(2, 0);
                return START_NOT_STICKY;
            } else if (ACTION_NEXT.equals(action)) {
                sendAction(3, 0);
                return START_NOT_STICKY;
            }
        }
        MediaState next = pending;
        pending = null;
        if (next != null) {
            update(next);
        }
        return START_NOT_STICKY;
    }

    private void update(MediaState next) {
        mediaState = next;
        if (next.playing) {
            if (!playbackWakeLock.isHeld()) {
                playbackWakeLock.acquire();
            }
        } else if (playbackWakeLock.isHeld()) {
            playbackWakeLock.release();
        }

        if (!next.cover.equals(artworkPath)) {
            artworkPath = next.cover;
            artwork = loadArtwork(next.cover);
        }

        MediaMetadata.Builder metadata = new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, next.title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, next.artist);
        if (!next.album.isEmpty()) {
            metadata.putString(MediaMetadata.METADATA_KEY_ALBUM, next.album);
        }
        if (next.durationMs > 0) {
            metadata.putLong(MediaMetadata.METADATA_KEY_DURATION, next.durationMs);
        }
        if (artwork != null) {
            metadata.putBitmap(MediaMetadata.METADATA_KEY_ART, artwork);
            metadata.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, artwork);
        }
        mediaSession.setMetadata(metadata.build());

        long position = Math.max(0, next.positionMs);
        if (next.durationMs > 0) {
            position = Math.min(position, next.durationMs);
        }
        long actions = PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE
                | PlaybackState.ACTION_PLAY_PAUSE | PlaybackState.ACTION_SKIP_TO_PREVIOUS
                | PlaybackState.ACTION_SKIP_TO_NEXT | PlaybackState.ACTION_SEEK_TO
                | PlaybackState.ACTION_STOP;
        PlaybackState playbackState = new PlaybackState.Builder()
                .setActions(actions)
                .setState(next.playing ? PlaybackState.STATE_PLAYING : PlaybackState.STATE_PAUSED,
                        position, next.playing ? 1f : 0f)
                .build();
        mediaSession.setPlaybackState(playbackState);

        Notification notification = buildNotification(next, position);
        startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
    }

    private Notification buildNotification(MediaState next, long positionMs) {
        PendingIntent previous = actionIntent(ACTION_PREVIOUS, 2);
        PendingIntent playPause = actionIntent(next.playing ? ACTION_PAUSE : ACTION_PLAY, 1);
        PendingIntent nextTrack = actionIntent(ACTION_NEXT, 3);
        Intent launch = new Intent(this, YtmActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent content = PendingIntent.getActivity(this, 0, launch,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder = new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_media_notification)
                .setContentTitle(next.title)
                .setContentText(next.artist)
                .setSubText(next.album.isEmpty() ? null : next.album)
                .setContentIntent(content)
                .setCategory(Notification.CATEGORY_TRANSPORT)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setOnlyAlertOnce(true)
                .setOngoing(next.playing)
                .addAction(new Notification.Action.Builder(
                        android.R.drawable.ic_media_previous, "Previous", previous).build())
                .addAction(new Notification.Action.Builder(
                        next.playing ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play,
                        next.playing ? "Pause" : "Play", playPause).build())
                .addAction(new Notification.Action.Builder(
                        android.R.drawable.ic_media_next, "Next", nextTrack).build())
                .setStyle(new Notification.MediaStyle()
                        .setMediaSession(mediaSession.getSessionToken())
                        .setShowActionsInCompactView(0, 1, 2));
        if (artwork != null) {
            builder.setLargeIcon(artwork);
        }
        if (next.durationMs > 0) {
            builder.setProgress((int) Math.min(next.durationMs, Integer.MAX_VALUE),
                    (int) Math.min(positionMs, Integer.MAX_VALUE), false);
        }
        return builder.build();
    }

    private Bitmap loadArtwork(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        Uri uri = Uri.parse(path);
        if ("file".equals(uri.getScheme())) {
            return BitmapFactory.decodeFile(uri.getPath());
        }
        if (uri.getScheme() == null) {
            return BitmapFactory.decodeFile(path);
        }
        return null;
    }

    private PendingIntent actionIntent(String action, int requestCode) {
        Intent intent = new Intent(this, MediaPlaybackService.class).setAction(action);
        return PendingIntent.getService(this, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void sendAction(int action, long positionMs) {
        YtmActivity.onMediaAction(action, positionMs);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    getString(R.string.media_controls_channel_name), NotificationManager.IMPORTANCE_LOW);
            channel.setDescription(getString(R.string.media_controls_channel_description));
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    @Override
    public void onDestroy() {
        if (mediaSession != null) {
            mediaSession.setActive(false);
            mediaSession.release();
        }
        if (playbackWakeLock != null && playbackWakeLock.isHeld()) {
            playbackWakeLock.release();
        }
        stopForeground(STOP_FOREGROUND_REMOVE);
        instance = null;
        pending = null;
        mediaState = null;
        startRequested = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private static final class MediaState {
        final String title;
        final String artist;
        final String album;
        final String cover;
        final boolean playing;
        final long positionMs;
        final long durationMs;

        MediaState(String title, String artist, String album, String cover,
                boolean playing, long positionMs, long durationMs) {
            this.title = title == null ? "" : title;
            this.artist = artist == null ? "" : artist;
            this.album = album == null ? "" : album;
            this.cover = cover == null ? "" : cover;
            this.playing = playing;
            this.positionMs = positionMs;
            this.durationMs = durationMs;
        }
    }
}
