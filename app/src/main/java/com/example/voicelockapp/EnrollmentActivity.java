package com.example.voicelockapp;


import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;


import java.io.IOException;
import java.util.UUID;


public class EnrollmentActivity extends AppCompatActivity {
    private static final int REQ = 1111;

    // FINAL FIX: Must be 1024 samples to satisfy the 4096-byte input size demanded by the TFLite model.
    private static final int CLIP_SAMPLES = 1024;


    private TFLiteModel model;
    private Storage storage;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enrollment);


        storage = new Storage(this);
        try {
            // The model input size will be dynamically read here (should be 1024)
            model = new TFLiteModel(this, "speaker_embedded_fp16.tflite");
        }
        catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Model error", Toast.LENGTH_LONG).show();
            finish();
            return;
        }


        final EditText edtPin = findViewById(R.id.edtPin);
        final Button btnEnroll = findViewById(R.id.btnEnroll);
        final TextView status = findViewById(R.id.txtStatus);


        btnEnroll.setOnClickListener(v -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, REQ);
                return;
            }
            final String pin = edtPin.getText().toString().trim();
            if (pin.length() < 4) { Toast.makeText(this, "Set a 4+ digit PIN", Toast.LENGTH_SHORT).show(); return; }
            status.setText("Recording 3s... keep a steady voice");

            new Thread(() -> {
                // Record 3 seconds
                short[] raw = AudioRecorder.record(this, 3);

                float[] fullWf = AudioRecorder.toFloatArray(raw);

                // Crop to 1024 samples
                float[] clipWf = new float[CLIP_SAMPLES];
                int copyLength = Math.min(fullWf.length, CLIP_SAMPLES);
                System.arraycopy(fullWf, 0, clipWf, 0, copyLength);

                float[] emb = model.getEmbedding(clipWf);

                Storage.Enrollment e = new Storage.Enrollment(UUID.randomUUID().toString(), emb, pin, "open sesame");
                storage.addEnrollment(e);
                runOnUiThread(() -> status.setText("Enrollment saved."));
            }).start();
        });
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ) {
            if (grantResults.length>0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                recreate();
            }
        }
    }
}