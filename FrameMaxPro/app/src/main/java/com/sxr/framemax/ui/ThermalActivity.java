package com.sxr.framemax.ui;

import android.app.Activity;
import android.os.BatteryManager;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sxr.framemax.core.Metrics;

public class ThermalActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.col(this);
        root.addView(Ui.title(this, "Thermal Diagnostics"));
        TextView body = Ui.text(this, "reading...", Ui.TXT, 14);
        body.setTypeface(android.graphics.Typeface.MONOSPACE);
        root.addView(body);
        setContentView(Ui.scroll(this, root));

        new Thread(() -> {
            BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE);
            float bt = Metrics.batteryTemp(this);
            int status = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_STATUS);
            String power = (status == BatteryManager.BATTERY_STATUS_CHARGING) ? "Charging" : "Discharging";
            String freqs = Metrics.cpuFreqs();
            String zones = Metrics.thermalZones();
            StringBuilder sb = new StringBuilder();
            sb.append("Battery temp : ").append(String.format("%.1f C", bt)).append('\n');
            sb.append("Power status : ").append(power).append("\n\n");
            sb.append("CPU clock per core (kHz):\n").append(freqs.isEmpty() ? "not readable" : freqs).append("\n\n");
            sb.append("Thermal zones:\n").append(zones.isEmpty() ? "not readable" : zones);
            runOnUiThread(() -> body.setText(sb.toString()));
        }).start();
    }
}
