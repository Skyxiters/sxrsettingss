package com.sxr.framemax.ui;

import android.app.Activity;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sxr.framemax.util.Prefs;
import com.sxr.framemax.view.TouchTestView;

public class CalibratorActivity extends Activity implements SensorEventListener {
    private TouchTestView touch;
    private TextView tvTouch, tvGyro;
    private SensorManager sm;
    private float gx, gy, gz;
    private double gyroVarSum;
    private int gyroN;
    private final Handler h = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.col(this);
        root.addView(Ui.title(this, "Touch & Gyro Calibrator"));

        touch = new TouchTestView(this);
        touch.setMinimumHeight(Ui.dp(this, 260));
        root.addView(touch);

        tvTouch = Ui.text(this, "Touch Jitter: - px | Deadzone: - px", Ui.TXT, 14);
        root.addView(tvTouch);

        Button reset = Ui.button(this, "Reset Measurement", Ui.CARD, Ui.TXT);
        reset.setOnClickListener(v -> {
            touch.reset();
            gyroVarSum = 0; gyroN = 0;
        });
        root.addView(reset);

        Button save = Ui.button(this, "Save Calibration Profile", Ui.RED, 0xFFFFFFFF);
        save.setOnClickListener(v -> {
            Prefs.put("calib_jitter", String.valueOf(touch.jitterPx()));
            Prefs.put("calib_deadzone", String.valueOf(touch.deadzonePx()));
            Ui.toast(this, "Profile saved");
        });
        root.addView(save);

        root.addView(Ui.label(this, "Gyro Stability"));
        tvGyro = Ui.text(this, "reading...", Ui.TXT, 14);
        root.addView(tvGyro);

        setContentView(Ui.scroll(this, root));

        h.post(new Runnable() {
            @Override public void run() {
                tvTouch.setText(String.format("Touch Jitter: %.2f px | Deadzone Radius: %.2f px",
                        touch.jitterPx(), touch.deadzonePx()));
                double var = gyroN == 0 ? 0 : gyroVarSum / gyroN;
                double stability = Math.max(0, 100 - var * 5000);
                tvGyro.setText(String.format(
                        "Stability: %.1f%%\nDrift XYZ: %.4f / %.4f / %.4f rad/s",
                        stability, gx, gy, gz));
                h.postDelayed(this, 500);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        sm = (SensorManager) getSystemService(SENSOR_SERVICE);
        Sensor gyro = sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        if (gyro == null) {
            tvGyro.setText("Not Supported");
        } else {
            sm.registerListener(this, gyro, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    protected void onPause() {
        if (sm != null) sm.unregisterListener(this);
        super.onPause();
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        gx = e.values[0]; gy = e.values[1]; gz = e.values[2];
        double mag = Math.sqrt(gx * gx + gy * gy + gz * gz);
        gyroVarSum += mag * mag;
        gyroN++;
    }

    @Override
    public void onAccuracyChanged(Sensor s, int a) { }
}
