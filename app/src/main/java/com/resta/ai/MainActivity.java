package com.resta.ai;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.MediaRecorder;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

public class MainActivity extends Activity {

    private TextView status;
    private Button recordButton;

    private MediaRecorder recorder;
    private boolean recording = false;

    private File tempFile;
    private File audioFile;

    private SharedPreferences preferences;

    private static final int AUDIO_PERMISSION = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = getSharedPreferences(
            "RESTA_SETTINGS",
            MODE_PRIVATE
        );

        audioFile = new File(getFilesDir(), "owner_voice.m4a");
        tempFile = new File(getFilesDir(), "owner_voice_temp.m4a");

        showHome();
    }

    private void showHome() {

        LinearLayout layout = new LinearLayout(this);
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
            "برای ثبت نمونه صدا، دکمه زیر را بزنید.\n" +
            "دسترسی میکروفون لازم است."
        );
        description.setTextSize(18);
        description.setTextColor(Color.WHITE);
        description.setGravity(Gravity.CENTER);
        description.setPadding(10, 35, 10, 35);

        status = new TextView(this);
        status.setTextColor(Color.rgb(125, 211, 252));
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);

        updateStatus();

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

    private void updateStatus() {

        if (status == null) return;

        boolean saved = preferences.getBoolean(
            "voice_recorded",
            false
        );

        status.setText(
            saved
                ? "نمونه صدای اولیه ذخیره شده است."
                : "هنوز نمونه صدایی ثبت نشده است."
        );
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
            requestCode,
            permissions,
            grantResults
        );

        if (requestCode == AUDIO_PERMISSION) {

            if (grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                startRecording();

            } else {

                Toast.makeText(
                    this,
                    "اجازه دسترسی به میکروفون داده نشد.",
                    Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    private void startRecording() {

        try {

            if (recorder != null) {
                releaseRecorder();
            }

            if (tempFile.exists()) {
                tempFile.delete();
            }

            if (Build.VERSION.SDK_INT >= 31) {
                recorder = new MediaRecorder(this);
            } else {
                recorder = new MediaRecorder();
            }

            recorder.setAudioSource(
                MediaRecorder.AudioSource.MIC
            );

            recorder.setOutputFormat(
                MediaRecorder.OutputFormat.MPEG_4
            );

            recorder.setAudioEncoder(
                MediaRecorder.AudioEncoder.AAC
            );

            recorder.setAudioOutputFormat(
                MediaRecorder.OutputFormat.MPEG_4
            );

            recorder.setOutputFile(
                tempFile.getAbsolutePath()
            );

            recorder.prepare();
            recorder.start();

            recording = true;

            status.setText("در حال ضبط صدا...");
            recordButton.setText("پایان ضبط");

        } catch (Exception e) {

            recording = false;

            releaseRecorder();

            if (tempFile.exists()) {
                tempFile.delete();
            }

            status.setText("ضبط صدا شروع نشد.");

            Toast.makeText(
                this,
                "خطا در شروع ضبط. مجوز میکروفون را بررسی کنید.",
                Toast.LENGTH_LONG
            ).show();
        }
    }

    private void stopRecording() {

        if (!recording || recorder == null) {
            return;
        }

        boolean success = false;

        try {

            recorder.stop();
            success = true;

        } catch (RuntimeException e) {

            success = false;

        } finally {

            recording = false;
            releaseRecorder();
        }

        if (success &&
            tempFile.exists() &&
            tempFile.length() > 1024) {

            if (audioFile.exists()) {
                audioFile.delete();
            }

            boolean renamed = tempFile.renameTo(audioFile);

            if (renamed) {

                preferences.edit()
                    .putBoolean("voice_recorded", true)
                    .apply();

                status.setText(
                    "نمونه صدا با موفقیت ذخیره شد.\n" +
                    "شناسایی هویت صوتی هنوز فعال نیست."
                );

                Toast.makeText(
                    this,
                    "نمونه صدا ذخیره شد.",
                    Toast.LENGTH_LONG
                ).show();

            } else {

                status.setText("ذخیره فایل انجام نشد.");

                Toast.makeText(
                    this,
                    "خطا در ذخیره فایل صدا.",
                    Toast.LENGTH_LONG
                ).show();
            }

        } else {

            if (tempFile.exists()) {
                tempFile.delete();
            }

            status.setText(
                "ضبط کامل نشد. دوباره تلاش کنید."
            );
        }

        recordButton.setText("ضبط دوباره صدا");
    }

    private void releaseRecorder() {

        if (recorder != null) {

            try {
                recorder.reset();
            } catch (Exception ignored) {
            }

            try {
                recorder.release();
            } catch (Exception ignored) {
            }

            recorder = null;
        }
    }

    @Override
    protected void onStop() {

        if (recording) {
            stopRecording();
        }

        super.onStop();
    }

    @Override
    protected void onDestroy() {

        releaseRecorder();

        super.onDestroy();
    }
}
