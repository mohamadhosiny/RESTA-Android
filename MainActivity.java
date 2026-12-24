package com.resta.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.Color;
import android.text.InputType;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout messages;
    private EditText input;
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private static final int REQ_AUDIO = 41;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(15, 23, 42));
        getWindow().setNavigationBarColor(Color.rgb(15, 23, 42));
        buildUi();
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) tts.setLanguage(new Locale("fa", "IR"));
        });
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new android.speech.RecognitionListener() {
                public void onReadyForSpeech(Bundle p) { addMessage("در حال شنیدن…", false); }
                public void onBeginningOfSpeech() {}
                public void onRmsChanged(float r) {}
                public void onBufferReceived(byte[] b) {}
                public void onEndOfSpeech() {}
                public void onError(int e) { Toast.makeText(MainActivity.this, "تشخیص صدا انجام نشد؛ دوباره امتحان کن.", Toast.LENGTH_SHORT).show(); }
                public void onResults(Bundle b) {
                    ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (r != null && !r.isEmpty()) { input.setText(r.get(0)); sendMessage(); }
                }
                public void onPartialResults(Bundle b) {}
                public void onEvent(int t, Bundle p) {}
            });
        }
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 18, 18, 14);
        root.setBackgroundColor(Color.rgb(10, 16, 30));

        TextView title = new TextView(this);
        title.setText("رستا  |  دستیار هوشمند");
        title.setTextColor(Color.WHITE);
        title.setTextSize(23);
        title.setGravity(Gravity.CENTER);
        title.setPadding(8, 18, 8, 18);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView subtitle = new TextView(this);
        subtitle.setText("سلام! من رستا هستم. چطور می‌تونم کمکت کنم؟");
        subtitle.setTextColor(Color.rgb(180, 195, 220));
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(8, 4, 8, 14);
        root.addView(subtitle);

        ScrollView scroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(messages);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("پیامت رو بنویس…");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.LTGRAY);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        bar.addView(input, new LinearLayout.LayoutParams(0, 54, 1));

        Button mic = new Button(this);
        mic.setText("🎙");
        mic.setOnClickListener(v -> startListening());
        bar.addView(mic);

        Button send = new Button(this);
        send.setText("ارسال");
        send.setOnClickListener(v -> sendMessage());
        bar.addView(send);
        root.addView(bar);
        setContentView(root);
        addMessage("برای شروع، پیامت رو بنویس یا دکمه میکروفون رو بزن.", false);
    }

    private void addMessage(String text, boolean user) {
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextColor(Color.WHITE);
        bubble.setTextSize(16);
        bubble.setPadding(14, 11, 14, 11);
        bubble.setBackgroundColor(user ? Color.rgb(35, 91, 135) : Color.rgb(39, 48, 66));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 7, 0, 7);
        bubble.setGravity(user ? Gravity.RIGHT : Gravity.LEFT);
        messages.addView(bubble, lp);
    }

    private void sendMessage() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        addMessage(text, true);
        input.setText("");
        String answer = localReply(text);
        addMessage(answer, false);
        if (tts != null) tts.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "resta_reply");
    }

    private String localReply(String text) {
        String q = text.toLowerCase(Locale.ROOT);
        if (q.contains("سلام")) return "سلام! خوش اومدی. من رستا هستم. فعلاً در نسخه آزمایشی کار می‌کنم.";
        if (q.contains("اسمت") || q.contains("نامت")) return "اسم من رستاست.";
        if (q.contains("ساعت")) return "برای دیدن ساعت دقیق، ساعت گوشی رو بررسی کن.";
        return "پیامت رو دریافت کردم. برای پاسخ‌های هوشمند واقعی باید سرویس هوش مصنوعی امن به رستا متصل بشه. این نسخه فعلاً نمونه اولیه است.";
    }

    private void startListening() {
        if (recognizer == null) {
            Toast.makeText(this, "تشخیص گفتار روی این دستگاه در دسترس نیست.", Toast.LENGTH_LONG).show();
            return;
        }
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, REQ_AUDIO);
            return;
        }
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "با رستا صحبت کن");
        recognizer.startListening(intent);
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQ_AUDIO && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) startListening();
    }

    @Override protected void onDestroy() {
        if (recognizer != null) recognizer.destroy();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
