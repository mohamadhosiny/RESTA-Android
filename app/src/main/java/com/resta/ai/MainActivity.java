package com.resta.ai;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView text = new TextView(this);
        text.setText("سلام! من رستا هستم.");
        text.setTextSize(24);
        text.setGravity(17);

        setContentView(text);
    }
}
