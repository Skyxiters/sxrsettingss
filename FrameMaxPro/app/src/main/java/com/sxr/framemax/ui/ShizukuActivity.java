package com.sxr.framemax.ui;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sxr.framemax.shizuku.Shell;
import com.sxr.framemax.shizuku.ShizukuManager;

public class ShizukuActivity extends Activity {
    private TextView status, out;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.col(this);
        root.addView(Ui.title(this, "Shizuku Connection"));
        status = Ui.text(this, "", Ui.DIM, 15);
        root.addView(status);
        root.addView(Ui.label(this, "Pairing guide"));
        root.addView(Ui.text(this,
                "1. Install Shizuku dari Play Store\n"
                        + "2. Aktifkan Developer Options\n"
                        + "3. Wireless debugging: Pair device with pairing code\n"
                        + "4. Masukkan kode pairing di app Shizuku\n"
                        + "5. Start Shizuku, lalu kembali ke sini dan tekan Grant",
                Ui.DIM, 13));

        Button grant = Ui.button(this, "Grant Permission", Ui.RED, 0xFFFFFFFF);
        grant.setOnClickListener(v -> ShizukuManager.get().request(() -> runOnUiThread(this::refresh)));
        root.addView(grant);

        Button test = Ui.button(this, "Test Shell (id)", Ui.CARD, Ui.TXT);
        test.setOnClickListener(v -> Shell.exec("id", (ok, code, output) ->
                out.setText((ok ? "[OK] " : "[FAIL] ") + output)));
        root.addView(test);

        out = Ui.text(this, "", 0xFF00E676, 13);
        root.addView(out);
        setContentView(Ui.scroll(this, root));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        ShizukuManager m = ShizukuManager.get();
        status.setText("Installed: " + (m.installed() ? "YES" : "NO")
                + "\nPermission: " + (m.granted() ? "GRANTED" : "DENIED")
                + "\nUserService: " + (m.ready() ? "CONNECTED" : "NOT CONNECTED"));
    }
}
