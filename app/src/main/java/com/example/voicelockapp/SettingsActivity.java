package com.example.voicelockapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Set;

public class SettingsActivity extends AppCompatActivity {

    private LockedAppsManager mgr;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        mgr = new LockedAppsManager(this);

        Button btnLockWhatsapp = findViewById(R.id.btnLockWhatsapp);
        Button btnLockInstagram = findViewById(R.id.btnLockInstagram);
        Button btnViewLocked = findViewById(R.id.btnViewLocked);

        btnLockWhatsapp.setOnClickListener(v -> {
            mgr.addApp("com.whatsapp");
            showLockedApps();
        });

        btnLockInstagram.setOnClickListener(v -> {
            mgr.addApp("com.instagram.android");
            showLockedApps();
        });

        btnViewLocked.setOnClickListener(v -> showLockedApps());
    }

    private void showLockedApps() {
        Set<String> locked = mgr.getLockedApps();
        StringBuilder sb = new StringBuilder("Locked apps:\n");
        for (String s : locked) sb.append(s).append("\n");
        startActivity(new Intent(this, LockedAppsListActivity.class)
                .putExtra("locked_list", sb.toString()));
    }
}
