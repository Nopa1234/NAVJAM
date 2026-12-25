package id.navgelang;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NavService extends NotificationListenerService {
    private static final String MAPS = "com.google.android.apps.maps";
    private static final Pattern DIST = Pattern.compile("([0-9]+(?:[.,][0-9]+)?)\\s*(km|m)\\b");
    private String last = "";

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        Notification n = sbn.getNotification();
        if (!MAPS.equals(sbn.getPackageName()) || (n.flags & Notification.FLAG_ONGOING_EVENT) == 0) return;
        CharSequence t = n.extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence b = n.extras.getCharSequence(Notification.EXTRA_TEXT);
        String title = t == null ? "" : t.toString();
        String body = b == null ? "" : b.toString();
        if (title.isEmpty() && body.isEmpty()) return;
        // Kirim hanya saat petunjuk berubah atau jarak melewati 500, 200, atau 60 m
        String key = DIST.matcher(title).replaceAll("") + "|" + body + "|" + step(title + " " + body);
        if (key.equals(last)) return;
        last = key;
        send(this, title, body);
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        if (MAPS.equals(sbn.getPackageName())) last = "";
    }

    private static int step(String s) {
        Matcher m = DIST.matcher(s);
        if (!m.find()) return 3;
        double v = Double.parseDouble(m.group(1).replace(',', '.'));
        if (m.group(2).equals("km")) v *= 1000;
        return v <= 60 ? 0 : v <= 200 ? 1 : v <= 500 ? 2 : 3;
    }

    static void send(Context c, String title, String body) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel ch = new NotificationChannel("nav", "Navigasi ke gelang", NotificationManager.IMPORTANCE_DEFAULT);
        ch.setSound(null, null);
        nm.createNotificationChannel(ch);
        nm.cancel(1);
        nm.notify(1, new Notification.Builder(c, "nav")
                .setSmallIcon(android.R.drawable.ic_menu_directions)
                .setContentTitle(title)
                .setContentText(body)
                .setTimeoutAfter(20000)
                .build());
    }
}
