package com.example.voicelockapp;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Storage {

    private static final String PREF = "vl_prefs";
    private static final String KEY_ENROLL = "enroll_v1";
    private SharedPreferences prefs;
    private Gson gson = new Gson();

    public Storage(Context ctx) {
        prefs = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void saveEnrollments(List<Enrollment> list) {
        prefs.edit().putString(KEY_ENROLL, gson.toJson(list)).apply();
    }

    public List<Enrollment> getEnrollments() {
        String raw = prefs.getString(KEY_ENROLL, null);
        if (raw == null) return new ArrayList<>();
        Type t = new TypeToken<List<Enrollment>>(){}.getType();
        return gson.fromJson(raw, t);
    }

    public void addEnrollment(Enrollment e) {
        List<Enrollment> list = getEnrollments();
        list.add(e);
        saveEnrollments(list);
    }

    public static class Enrollment {
        public String id;
        public float[] embedding;
        public String pin;
        public String phrase;

        public Enrollment(String id, float[] emb, String pin, String phrase) {
            this.id = id;
            this.embedding = emb;
            this.pin = pin;
            this.phrase = phrase;
        }
    }
}
