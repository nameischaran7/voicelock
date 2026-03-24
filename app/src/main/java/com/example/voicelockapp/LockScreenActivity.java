package com.example.voicelockapp;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.IOException;
import java.util.List;

public class LockScreenActivity extends AppCompatActivity {

    private TextView txtStatus;
    private Button btnUnlock;
    private Storage storage;
    private TFLiteModel tflite;

    private final float MATCH_THRESHOLD = 0.85f; // cosine similarity threshold

    // Permission launcher
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startVoiceUnlock();
                } else {
                    Toast.makeText(this, "Microphone permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lock_screen);

        txtStatus = findViewById(R.id.txtStatusLock);
        btnUnlock = findViewById(R.id.btnUnlock);

        storage = new Storage(this);

        try {
            tflite = new TFLiteModel(this, "speaker_embedded_fp16.tflite"); // make sure this is in assets
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Model load failed!", Toast.LENGTH_SHORT).show();
        }

        btnUnlock.setOnClickListener(v -> {
            // Check microphone permission
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {
                startVoiceUnlock();
            } else {
                requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
            }
        });
    }

    private void startVoiceUnlock() {
        txtStatus.setText("Recording...");

        new Thread(() -> {
            try {
                // 3 seconds recording
                short[] rawAudio = AudioRecorder.record(this, 3);
                float[] audio = AudioRecorder.toFloatArray(rawAudio);

                // Get embedding
                float[] recordedEmbedding = tflite.getEmbedding(audio);

                // Compare with enrolled voices
                List<Storage.Enrollment> enrollments = storage.getEnrollments();
                boolean matched = false;

                for (Storage.Enrollment e : enrollments) {
                    float similarity = cosineSimilarity(recordedEmbedding, e.embedding);
                    if (similarity > MATCH_THRESHOLD) {
                        matched = true;
                        break;
                    }
                }

                boolean finalMatched = matched;
                runOnUiThread(() -> {
                    if (finalMatched) {
                        txtStatus.setText("Unlocked!");
                        Toast.makeText(this, "Voice matched!", Toast.LENGTH_SHORT).show();
                    } else {
                        txtStatus.setText("Voice not recognized");
                        Toast.makeText(this, "Voice not recognized!", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    txtStatus.setText("Error during voice unlock");
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    // Cosine similarity function
    private float cosineSimilarity(float[] a, float[] b) {
        float dot = 0f;
        float normA = 0f;
        float normB = 0f;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        return dot / ((float) (Math.sqrt(normA) * Math.sqrt(normB)));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tflite != null) tflite.close();
    }
}
