package com.example.voicelockapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnEnrollLauncher = findViewById(R.id.btnEnrollLauncher);
        Button btnToLock = findViewById(R.id.btnToLock);

        btnEnrollLauncher.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, EnrollmentActivity.class));
        });

        btnToLock.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, LockScreenActivity.class));
        });
    }
}
