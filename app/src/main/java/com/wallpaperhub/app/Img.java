package com.wallpaperhub.app;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.concurrent.*;
public class Img {
    private static final ExecutorService POOL = Executors.newFixedThreadPool(6);
    private static final Handler UI = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> MEM = new LruCache<String, Bitmap>(24 * 1024 * 1024) {
        protected int sizeOf(String k, Bitmap b) { return b.getByteCount(); }
    };
    public static void load(Context ctx, ImageView iv, String url) {
        if (url == null || url.isEmpty()) return;
        iv.setTag(url);
        Bitmap hit = MEM.get(url);
        if (hit != null) { iv.setImageBitmap(hit); return; }
        iv.setImageBitmap(null);
        iv.setBackgroundColor(0xFFEDE9FE);
        final Context app = ctx.getApplicationContext();
        POOL.execute(() -> {
            Bitmap b = fetch(app, url, 720);
            if (b != null) { MEM.put(url, b); UI.post(() -> { if (url.equals(iv.getTag())) iv.setImageBitmap(b); }); }
        });
    }
    public static Bitmap fetch(Context ctx, String url, int maxW) {
        try {
            File f = new File(new File(ctx.getCacheDir(), "imgs"), sha(url));
            byte[] data;
            if (f.exists() && f.length() > 0) data = readAll(new FileInputStream(f));
            else {
                data = download(url);
                if (data == null) return null;
                f.getParentFile().mkdirs();
                try (FileOutputStream o = new FileOutputStream(f)) { o.write(data); } catch (Exception ignored) {}
            }
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, o);
            int sample = 1;
            while (o.outWidth / (sample * 2) >= maxW) sample *= 2;
            o.inJustDecodeBounds = false; o.inSampleSize = sample;
            return BitmapFactory.decodeByteArray(data, 0, data.length, o);
        } catch (Exception e) { return null; }
    }
    public static byte[] download(String url) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(15000); c.setReadTimeout(30000);
            c.setRequestProperty("User-Agent", "WallpaperHub-Android");
            if (c.getResponseCode() != 200) return null;
            return readAll(c.getInputStream());
        } catch (Exception e) { return null; }
    }
    static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[16384]; int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close(); return out.toByteArray();
    }
    private static String sha(String s) {
        try { byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder(); for (byte b : d) sb.append(String.format("%02x", b)); return sb.toString();
        } catch (Exception e) { return String.valueOf(s.hashCode()); }
    }
}
