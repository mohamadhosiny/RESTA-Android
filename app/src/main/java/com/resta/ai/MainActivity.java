

package com.resta.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.media.MediaRecorder;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import java.io.File;
import java.io.IOException;

public class MainActivity extends Activity {

    private LinearLayout layout;
    private TextView status;
    private Button recordButton;
    private MediaRecorder recorder;
    private File audioFile;
    private boolean recording = false;

    private static final int AUDIO_PERMISSION = 100;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = getSharedPreferences("RESTA_SETTINGS", MODE_PRIVATE);

        showHome();
    }

    private void showHome() {
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(35, 35, 35, 35);
        layout.setBackgroundColor(Color.rgb(15, 23, 42));

        TextView title = new TextView(this);
        title.setText("رستا");
        title.setTextSize(38);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        TextView description = new TextView(this);
        description.setText(
            "دستیار هوشمند فارسی شما\n\n" +
            "در این مرحله صدای صاحب گوشی ثبت می‌شود.\n" +
            "برای ادامه، اجازه دسترسی به میکروفون لازم است."
        );
        description.setTextSize(18);
        description.setTextColor(Color.WHITE);
        description.setGravity(Gravity.CENTER);
        description.setPadding(10, 35, 10, 35);

        status = new TextView(this);
        status.setTextColor(Color.rgb(125, 211, 252));
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        status.setText(
            preferences.getBoolean("voice_recorded", false)
            ? "نمونه صدای اولیه قبلاً ثبت شده است."
            : "هنوز صدایی ثبت نشده است."
        );

        recordButton = new Button(this);
        recordButton.setText("شروع ثبت صدا");

        recordButton.setOnClickListener(v -> {
            if (recording) {
                stopRecording();
            } else {
                checkPermission();
            }
        });

        layout.addView(title);
        layout.addView(description);
        layout.addView(status);
        layout.addView(recordButton);

        setContentView(layout);
    }

    private void checkPermission() {
        if (Build.VERSION.SDK_INT >= 23 &&
            checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO},
                AUDIO_PERMISSION
            );

        } else {
            startRecording();
        }
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] grantResults
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        );

        if (requestCode == AUDIO_PERMISSION &&
            grantResults.length > 0 &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startRecording();
        } else {
            Toast.makeText(
                this,
                "دسترسی میکروفون داده نشد.",
                Toast.LENGTH_LONG
            ).show();
        }
    }

    private void startRecording() {
        try {
            audioFile = new File(getFilesDir(), "owner_voice.m4a");

            if (recorder != null) {
                recorder.release();
            }

            if (Build.VERSION.SDK_INT >= 31) {
                recorder = new MediaRecorder(this);
            } else {
                recorder = new MediaRecorder();
            }

            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setOutputFile(audioFile.getAbsolutePath());

            recorder.prepare();
            recorder.start();

            recording = true;
            status.setText("در حال ضبط صدای شما...");
            recordButton.setText("پایان ضبط");

        } catch (IOException | RuntimeException e) {
            recording = false;
            status.setText("ضبط صدا انجام نشد.");
            Toast.makeText(this, "خطا در ضبط صدا", Toast.LENGTH_LONG).show();
            releaseRecorder();
        }
    }

    private void stopRecording() {
        try {
            recorder.stop();

            preferences.edit()
                .putBoolean("voice_recorded", true)
                .apply();

            status.setText(
                "نمونه صدا ذخیره شد.\n" +
                "توجه: شناسایی هویت صوتی هنوز فعال نیست."
            );

            Toast.makeText(
                this,
                "نمونه صدا ذخیره شد.",
                Toast.LENGTH_LONG
            ).show();

        } catch (RuntimeException e) {
            status.setText("ضبط کامل نشد. دوباره تلاش کنید.");
        } finally {
            recording = false;
            releaseRecorder();
            recordButton.setText("ضبط دوباره صدا");
        }
    }

    private void releaseRecorder() {
        if (recorder != null) {
            recorder.release();
            recorder = null;
        }
    }

    @Override
    protected void onDestroy() {
        if (recording) {
            try {
                recorder.stop();
            } catch (Exception ignored) {
            }
        }
        releaseRecorder();
        super.onDestroy();
    }
}
