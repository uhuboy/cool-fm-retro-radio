package com.thaibizsoftware.coolfm;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;

public class RadioService extends Service {

    public static final String ACTION_TOGGLE = "com.example.coolfm.TOGGLE";
    public static final String ACTION_STOP = "com.example.coolfm.STOP";
    public static final String ACTION_STATE = "com.example.coolfm.STATE";
    public static final String EXTRA_PLAYING = "playing";
    public static final String EXTRA_PREPARING = "preparing";

    public static volatile boolean playing = false;
    public static volatile boolean preparing = false;

    private static final String STREAM_URL = "https://coolism-web.cdn.byteark.com/;stream/1";
    private static final String CHANNEL_ID = "coolfm_channel";
    private static final int NOTIFICATION_ID = 1;

    private MediaPlayer player;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForegroundWithState();
        String action = intent != null ? intent.getAction() : null;
        if (ACTION_STOP.equals(action)) {
            stopStream();
        } else if (ACTION_TOGGLE.equals(action)) {
            if (playing || preparing) {
                stopStream();
            } else {
                startStream();
            }
        }
        return START_NOT_STICKY;
    }

    private void startStream() {
        preparing = true;
        startForegroundWithState();
        broadcastState();
        player = new MediaPlayer();
        player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
        try {
            player.setDataSource(STREAM_URL);
        } catch (Exception e) {
            stopStream();
            return;
        }
        player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                preparing = false;
                playing = true;
                mp.start();
                startForegroundWithState();
                broadcastState();
            }
        });
        player.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer mp, int what, int extra) {
                stopStream();
                return true;
            }
        });
        player.prepareAsync();
    }

    private void stopStream() {
        playing = false;
        preparing = false;
        if (player != null) {
            player.release();
            player = null;
        }
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE);
        stopSelf();
        broadcastState();
    }

    private void startForegroundWithState() {
        createChannel();
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pOpen = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String status;
        if (playing) {
            status = "ON AIR - coolism.net";
        } else if (preparing) {
            status = "TUNING...";
        } else {
            status = "STANDBY";
        }
        Notification n = new NotificationCompat.Builder(this, CHANNEL_ID).setContentTitle("Cool FM").setContentText(status).setSmallIcon(android.R.drawable.ic_media_play).setContentIntent(pOpen).setOngoing(playing || preparing).addAction(android.R.drawable.ic_media_pause, "STOP", actionPending(ACTION_STOP)).build();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIFICATION_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(NOTIFICATION_ID, n);
        }
    }

    private PendingIntent actionPending(String action) {
        Intent i = new Intent(this, RadioService.class);
        i.setAction(action);
        return PendingIntent.getService(this, action.hashCode(), i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm =
                    (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID,
                    "Cool FM Playback", NotificationManager.IMPORTANCE_LOW);
            nm.createNotificationChannel(ch);
        }
    }

    private void broadcastState() {
        Intent i = new Intent(ACTION_STATE);
        i.setPackage(getPackageName());
        i.putExtra(EXTRA_PLAYING, playing);
        i.putExtra(EXTRA_PREPARING, preparing);
        sendBroadcast(i);
    }

    @Override
    public void onDestroy() {
        if (player != null) {
            player.release();
            player = null;
        }
        super.onDestroy();
    }
}