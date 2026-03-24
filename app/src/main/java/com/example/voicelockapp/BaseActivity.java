package com.example.voicelockapp;


import android.content.Intent;
import android.os.Bundle;


import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;


public class BaseActivity extends AppCompatActivity {
    private AppLockManager lockManager;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        lockManager = new AppLockManager(this);
    }


    @Override
    protected void onResume() {
        super.onResume();
        if (!lockManager.isUnlocked()) {
            Intent i = new Intent(this, LockActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        }
    }


    @Override
    protected void onPause() {
        super.onPause();
// require re-auth on resume
        lockManager.setUnlocked(false);
    }
}