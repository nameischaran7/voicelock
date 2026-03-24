package com.example.voicelockapp;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class LockedAppsListActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView tv = new TextView(this);
        setContentView(tv);
        String lockedList = getIntent().getStringExtra("locked_list");
        tv.setText(lockedList != null ? lockedList : "No apps locked");
        tv.setTextSize(18f);
        tv.setPadding(16,16,16,16);
    }
}
