package com.soren.app;
import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;
public class MainActivity extends Activity {
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        TextView t = new TextView(this);
        t.setText("Soren");
        t.setTextSize(32);
        t.setGravity(Gravity.CENTER);
        setContentView(t);
    }
}
