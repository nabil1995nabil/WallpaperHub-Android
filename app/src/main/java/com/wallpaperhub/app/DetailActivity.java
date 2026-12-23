package com.wallpaperhub.app;
import android.app.Activity;
import android.app.DownloadManager;
import android.app.WallpaperManager;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.*;
import org.json.JSONObject;

public class DetailActivity extends Activity {
    private JSONObject w;
    private TextView favBtn;
    private final Handler ui = new Handler(Looper.getMainLooper());
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable round(int color, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(r)); return g; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        long id = getIntent().getLongExtra("id", -1);
        w = Store.byId(id);
        if (w == null) { // deep link before catalog loaded: fetch
            Toast.makeText(this, "جاري التحميل…", Toast.LENGTH_SHORT).show();
            new Thread(() -> {
                try {
                    byte[] d = Img.download(Store.SITE + "/api/wallpapers");
                    org.json.JSONArray arr = new org.json.JSONArray(new String(d, "UTF-8"));
                    java.util.List<JSONObject> list = new java.util.ArrayList<>();
                    for (int i = 0; i < arr.length(); i++) list.add(arr.getJSONObject(i));
                    Store.all = list; w = Store.byId(id);
                } catch (Exception ignored) {}
                ui.post(() -> { if (w == null) { Toast.makeText(this, "الخلفية غير موجودة", Toast.LENGTH_LONG).show(); finish(); } else build(); });
            }).start();
            return;
        }
        build();
    }

    private TextView btn(String text, int bg, int fg) {
        TextView t = new TextView(this);
        t.setText(text); t.setGravity(Gravity.CENTER); t.setTextSize(14);
        t.setTextColor(fg); t.setBackground(round(bg, 14));
        t.setPadding(dp(10), dp(12), dp(10), dp(12));
        return t;
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF8F7FC);
        root.setPadding(dp(14), dp(12), dp(14), dp(14));
        TextView back = btn("رجوع", 0xFFEDE9FE, 0xFF4C1D95);
        back.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(90), -2);
        blp.gravity = Gravity.START; back.setLayoutParams(blp);
        root.addView(back);
        ImageView iv = new ImageView(this);
        int width = getResources().getDisplayMetrics().widthPixels - dp(28);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(width, (int) (width * 1.5f));
        ilp.topMargin = dp(10); iv.setLayoutParams(ilp);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Img.load(this, iv, w.optString("image"));
        root.addView(iv);
        TextView title = new TextView(this);
        title.setText(w.optString("title"));
        title.setTextSize(19); title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF1F2937); title.setPadding(0, dp(12), 0, dp(2));
        root.addView(title);
        TextView meta = new TextView(this);
        meta.setText(Store.catLabel(w.optString("category")) + " • " + w.optString("resolution") + " • " + w.optString("size")
                + "\nتنزيلات " + w.optInt("downloads") + " • إعجاب " + w.optInt("likes") + " • " + w.optString("author"));
        meta.setTextSize(13); meta.setTextColor(0xFF6B7280);
        root.addView(meta);
        TextView set = btn("تعيين كخلفية", 0xFF7C3AED, Color.WHITE);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.topMargin = dp(14); set.setLayoutParams(slp);
        set.setOnClickListener(v -> chooseTarget());
        root.addView(set);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = dp(8); row.setLayoutParams(rlp);
        TextView dl = btn("تنزيل", 0xFFEDE9FE, 0xFF4C1D95);
        dl.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        dl.setOnClickListener(v -> download());
        favBtn = btn(favLabel(), 0xFFFCE7F3, 0xFF9D174D);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(0, -2, 1f);
        flp.setMarginStart(dp(8)); favBtn.setLayoutParams(flp);
        favBtn.setOnClickListener(v -> {
            boolean now = Store.toggleFav(this, w.optLong("id"));
            favBtn.setText(favLabel());
            Toast.makeText(this, now ? "أضيفت إلى المفضلة" : "أزيلت من المفضلة", Toast.LENGTH_SHORT).show();
        });
        TextView share = btn("مشاركة", 0xFFEDE9FE, 0xFF4C1D95);
        LinearLayout.LayoutParams shlp = new LinearLayout.LayoutParams(0, -2, 1f);
        shlp.setMarginStart(dp(8)); share.setLayoutParams(shlp);
        share.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, w.optString("title") + "\n" + Store.SITE + "/wallpaper.html?id=" + w.optLong("id"));
            startActivity(Intent.createChooser(i, "مشاركة"));
        });
        row.addView(dl); row.addView(favBtn); row.addView(share);
        root.addView(row);
        scroll.addView(root);
        setContentView(scroll);
    }

    private String favLabel() { return Store.isFav(this, w.optLong("id")) ? "في المفضلة ♥" : "المفضلة ♡"; }

    private void chooseTarget() {
        String[] opts = {"الشاشة الرئيسية", "شاشة القفل", "كلاهما"};
        new android.app.AlertDialog.Builder(this).setTitle("تعيين الخلفية على")
                .setItems(opts, (d, which) -> setWallpaper(which)).show();
    }

    private void setWallpaper(int which) {
        Toast.makeText(this, "جاري تعيين الخلفية…", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Bitmap bmp = Img.fetch(this, w.optString("image"), 1440);
            if (bmp == null) { ui.post(() -> Toast.makeText(this, "تعذر تحميل الصورة", Toast.LENGTH_LONG).show()); return; }
            try {
                WallpaperManager wm = WallpaperManager.getInstance(this);
                if (which == 0 || which == 2) wm.setBitmap(bmp, null, true, WallpaperManager.FLAG_SYSTEM);
                if (which == 1 || which == 2) wm.setBitmap(bmp, null, true, WallpaperManager.FLAG_LOCK);
                ui.post(() -> Toast.makeText(this, "تم تعيين الخلفية بنجاح", Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                ui.post(() -> Toast.makeText(this, "تعذر تعيين الخلفية", Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void download() {
        try {
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(w.optString("image")));
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "wallpaperhub-" + w.optLong("id") + ".jpg");
            ((DownloadManager) getSystemService(DOWNLOAD_SERVICE)).enqueue(req);
            Toast.makeText(this, "بدأ التنزيل", Toast.LENGTH_SHORT).show();
        } catch (Exception e) { Toast.makeText(this, "تعذر بدء التنزيل", Toast.LENGTH_LONG).show(); }
    }
}
