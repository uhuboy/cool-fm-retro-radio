package com.thaibizsoftware.coolfm;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;



import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private Button powerButton;
    private TextView statusText;

    private final BroadcastReceiver stateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateUi();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        powerButton = findViewById(R.id.power_button);
        statusText = findViewById(R.id.status_text);

        powerButton.setOnClickListener(v -> {
            Intent service = new Intent(MainActivity.this, RadioService.class);
            service.setAction(RadioService.ACTION_TOGGLE);
            ContextCompat.startForegroundService(MainActivity.this, service);
        });

        IntentFilter filter = new IntentFilter(RadioService.ACTION_STATE);
        ContextCompat.registerReceiver(this, stateReceiver, filter,
                ContextCompat.RECEIVER_NOT_EXPORTED);

        askNotificationPermission();
    }
    @Override
    protected void onResume() {
        super.onResume();
        updateUi();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(stateReceiver);
    }

    private void updateUi() {
        if (RadioService.playing) {
            statusText.setText("● ON AIR");
            statusText.setTextColor(0xffffb347);
            powerButton.setText("STOP");
        } else if (RadioService.preparing) {
            statusText.setText("··· TUNING");
            statusText.setTextColor(0xff7dd87d);
            powerButton.setText("STOP");
        } else {
            statusText.setText("○ STANDBY");
            statusText.setTextColor(0xff7dd87d);
            powerButton.setText("POWER");
        }
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)!= PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }
    }
}