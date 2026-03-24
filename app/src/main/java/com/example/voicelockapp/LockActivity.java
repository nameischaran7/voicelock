package com.example.voicelockapp;

import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Random;

public class LockActivity extends AppCompatActivity {

    private TFLiteModel model;
    private Storage storage;
    private AppLockManager mgr;

    private TextView txtPrompt, txtStatus;
    private EditText edtPin;
    private Button btnVoice, btnPin;

    private String[] phrases = new String[]{"open sesame","blue moon","hello world","unlock now"};
    private float THRESH = 0.70f; // similarity threshold

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN |
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_lock_screen);

        storage = new Storage(this);
        mgr = new AppLockManager(this);

        // Load TFLite model
        try {
            model = new TFLiteModel(this, "speaker_embedder.tflite");
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Model load failed", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        txtPrompt = findViewById(R.id.txtPrompt);
        txtStatus = findViewById(R.id.txtStatus);
        edtPin = findViewById(R.id.edtPin);
        btnVoice = findViewById(R.id.btnVoice);
        btnPin = findViewById(R.id.btnPin);

        // Start first challenge
        newChallenge();

        // ---------------- Voice button ----------------
        btnVoice.setOnClickListener(v -> {
            txtStatus.setText("Recording...");
            new Thread(() -> {
                // Record 3 seconds
                short[] raw = AudioRecorder.record(this, 3);

                float[] floats = AudioRecorder.toFloatArray(raw);

                // Extract embedding
                float[] emb = model.getEmbedding(floats);

                // Compare with all enrolled embeddings
                List<Storage.Enrollment> enrollments = storage.getEnrollments();
                float bestScore = -1f;
                for (Storage.Enrollment e : enrollments) {
                    float s = cosine(emb, e.embedding);
                    if (s > bestScore) bestScore = s;
                }

                final float scoreF = bestScore;
                runOnUiThread(() -> {
                    if (scoreF >= THRESH) {
                        txtStatus.setText("Access Granted!");
                        mgr.setUnlocked(true);
                        finish(); // Unlock app
                    } else {
                        txtStatus.setText("Access Denied! Score: " + String.format("%.2f", scoreF));
                        newChallenge(); // ask user to repeat
                    }
                });
            }).start();
        });

        // ---------------- PIN button ----------------
        btnPin.setOnClickListener(v -> {
            String p = edtPin.getText().toString().trim();
            List<Storage.Enrollment> enrollments = storage.getEnrollments();
            boolean ok = false;
            for (Storage.Enrollment e : enrollments) {
                if (e.pin != null && e.pin.equals(p)) {
                    ok = true;
                    break;
                }
            }
            if (ok) {
                txtStatus.setText("PIN correct — unlocking");
                mgr.setUnlocked(true);
                finish();
            } else {
                txtStatus.setText("Incorrect PIN");
            }
        });
    }

    // ------------------- Helper Methods -------------------

    // Cosine similarity
    private float cosine(float[] a, float[] b) {
        if (a.length != b.length) return 0f;
        float dot = 0f, normA = 0f, normB = 0f;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0f || normB == 0f) return 0f;
        return dot / ((float)(Math.sqrt(normA) * Math.sqrt(normB)));
    }

    // Start a new voice challenge
    private void newChallenge() {
        Random r = new Random();
        String phrase = phrases[r.nextInt(phrases.length)];
        txtPrompt.setText("Say: \"" + phrase + "\"");
        txtStatus.setText("Ready");
    }

    // Optional: load saved voice model from file
    private float[] loadVoiceModel() {
        try {
            FileInputStream fis = openFileInput("voice_model.bin");
            int size = fis.available();
            float[] data = new float[size / 4];
            byte[] buffer = new byte[4];
            for (int i = 0; i < data.length; i++) {
                fis.read(buffer);
                int bits = ((buffer[0] & 0xFF) << 24) |
                        ((buffer[1] & 0xFF) << 16) |
                        ((buffer[2] & 0xFF) << 8) |
                        (buffer[3] & 0xFF);
                data[i] = Float.intBitsToFloat(bits);
            }
            fis.close();
            return data;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
