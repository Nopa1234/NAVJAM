package id.navgelang;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 96, 48, 48);
        TextView info = new TextView(this);
        info.setText("1. Izinkan akses notifikasi.\n2. Di Mi Fitness, aktifkan notifikasi untuk Nav Gelang.\n3. Tekan tes, lalu kunci layar.\n4. Mulai navigasi di Google Maps.");
        info.setTextSize(17);
        box.addView(info);
        Button allow = new Button(this);
        allow.setText("Izinkan akses notifikasi");
        allow.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        box.addView(allow);
        Button test = new Button(this);
        test.setText("Tes ke gelang (5 detik)");
        test.setOnClickListener(v -> new Handler(Looper.getMainLooper()).postDelayed(
                () -> NavService.send(getApplicationContext(), "200 m", "Belok kanan (tes)"), 5000));
        box.addView(test);
        setContentView(box);
    }
}
