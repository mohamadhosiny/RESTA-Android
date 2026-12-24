package com.resta.ai;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

public class MainActivity extends Activity {

    private static final int AUDIO_PERMISSION_CODE = 1001;

    private MediaRecorder recorder;
    private boolean recording = false;

    private TextView status;
    private Button recordButton;

    private File tempFile;
    private File voiceFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        createInterface();

        voiceFile = new File(getFilesDir(), "owner_voice.m4a");
        tempFile = new File(getFilesDir(), "owner_voice_temp.m4a");
    }

    private void createInterface() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(32, 32, 32, 32);

        layout.setBackgroundColor(0xFF101820);

        TextView title = new TextView(this);
        title.setText("رستا");
        title.setTextSize(32);
        title.setTextColor(0xFFFFFFFF);
        title.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("برای ضبط صدای نمونه آماده‌ام.");
        status.setTextSize(18);
        status.setTextColor(0xFFFFFFFF);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 40, 0, 40);

        recordButton = new Button(this);
        recordButton.setText("شروع ضبط صدا");

        recordButton.setOnClickListener(v -> {

            if (recording) {
                stopRecording();
            } else {
                checkPermissionAndStart();
            }

        });

        layout.addView(title);
        layout.addView(status);
        layout.addView(recordButton);

        setContentView(layout);
    }

    private void checkPermissionAndStart() {

        if (Build.VERSION.SDK_INT >= 23 &&
                checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    AUDIO_PERMISSION_CODE
            );

        } else {
            startRecording();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == AUDIO_PERMISSION_CODE) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                startRecording();

            } else {

                status.setText("مجوز ضبط صدا داده نشد.");
            }
        }
    }

    private void startRecording() {

        releaseRecorder();

        try {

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

            status.setText("شروع ضبط با خطا مواجه شد.");

            Toast.makeText(
                    this,
                    "خطا در شروع ضبط صدا.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void stopRecording() {

        if (!recording || recorder == null) {
            return;
        }

        boolean saved = false;

        try {

            recorder.stop();
            saved = tempFile.exists() && tempFile.length() > 1024;

        } catch (RuntimeException e) {

            saved = false;

        } finally {

            recording = false;
            releaseRecorder();
        }

        if (saved) {

            if (voiceFile.exists()) {
                voiceFile.delete();
            }

            boolean renamed = tempFile.renameTo(voiceFile);

            if (renamed) {

                status.setText("صدای نمونه با موفقیت ذخیره شد.");

                Toast.makeText(
                        this,
                        "ضبط صدا ذخیره شد.",
                        Toast.LENGTH_LONG
                ).show();

            } else {

                status.setText("خطا در ذخیره فایل صدا.");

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
