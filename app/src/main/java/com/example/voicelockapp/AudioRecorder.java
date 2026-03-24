package com.example.voicelockapp;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;

import androidx.core.app.ActivityCompat;

public class AudioRecorder {

    public static final int SAMPLE_RATE = 16000;

    // Record for X seconds — returns 16-bit PCM audio
    public static short[] record(Context ctx, int seconds) {

        // Check mic permission
        if (ActivityCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            throw new SecurityException("Microphone permission not granted");
        }

        int minBuf = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
        );

        int bufferSize = Math.max(minBuf, SAMPLE_RATE * 2);

        AudioRecord recorder = null;
        short[] audio = new short[SAMPLE_RATE * seconds];

        try {
            recorder = new AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize
            );

            recorder.startRecording();

            int offset = 0;
            while (offset < audio.length) {
                int read = recorder.read(audio, offset, audio.length - offset);
                if (read <= 0) break;
                offset += read;
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        } finally {
            if (recorder != null) {
                try {
                    recorder.stop();
                } catch (IllegalStateException ignored) {}
                recorder.release();
            }
        }

        return audio;
    }

    // Convert PCM → normalized float[] (-1.0 to 1.0)
    public static float[] toFloatArray(short[] input) {
        float[] out = new float[input.length];
        for (int i = 0; i < input.length; i++) {
            out[i] = input[i] / (float) Short.MAX_VALUE;
        }
        return out;
    }
}
