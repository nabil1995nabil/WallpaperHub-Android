package com.wallpaperhub.app;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class MainActivity extends Activity {
    static final String BANNER = "ca-app-pub-8383296220423056/7585776006";
    static final String WEB_CLIENT_ID = "844433543047-c75qe07ui3add0lelicttjinthpnipnn.apps.googleusercontent.com";
    private GridView grid;
    private TextView status;
    private LinearLayout chips, nav;
    private List<JSONObject> shown = new ArrayList<>();
    private String category = "all", query = "", tab = "home";
    private final Handler ui = new Handler(Looper.getMainLooper());

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable round(int color, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(r)); return g; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        try { buildUi(); } catch (Throwable e) { crashUi(e); return; }
        try { loadCatalog(); } catch (Throwable ignored) {}
    }
    private void crashUi(Throwable e) {
        TextView t = new TextView(this);
        t.setText("WallpaperHub\n\n" + e);
        t.setPadding(dp(20), dp(20), dp(20), dp(20));
        setContentView(t);
    }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); handlePush(i); }
    @Override protected void onResume() { super.onResume(); if (tab.equals("favs")) refresh(); }

    private void handlePush(Intent i) {
        if (i == null) return;
        String url = i.getStringExtra("url");
        if (url == null) return;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("id=(\\d+)").matcher(url);
        if (m.find()) { long id = Long.parseLong(m.group(1)); ui.postDelayed(() -> openDetail(id), 700); }
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF8F7FC);
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setPadding(dp(16), dp(14), dp(16), dp(8));
        TextView title = new TextView(this);
        title.setText("WallpaperHub");
        title.setTextSize(24); title.setTypeface(Typeface.DEFAULT_BOLD); title.setTextColor(0xFF4C1D95);
        TextView sub = new TextView(this);
        sub.setText("خلفيات هاتف 4K مجانية");
        sub.setTextSize(13); sub.setTextColor(0xFF6B7280);
        head.addView(title); head.addView(sub);
        EditText search = new EditText(this);
        search.setHint("ابحث عن خلفية…");
        search.setSingleLine(true); search.setTextSize(14);
        search.setPadding(dp(14), dp(10), dp(14), dp(10));
        search.setBackground(round(Color.WHITE, 14));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(10); search.setLayoutParams(sp);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) { query = s.toString().trim(); refresh(); }
            public void afterTextChanged(Editable s) {}
        });
        head.addView(search);
        root.addView(head);
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setPadding(dp(12), dp(2), dp(12), dp(8));
        hsv.addView(chips);
        root.addView(hsv);
        status = new TextView(this);
        status.setText("جاري تحميل الخلفيات…");
        status.setGravity(Gravity.CENTER); status.setTextColor(0xFF6B7280); status.setPadding(0, dp(6), 0, dp(6));
        root.addView(status);
        grid = new GridView(this);
        grid.setNumColumns(3); grid.setHorizontalSpacing(dp(6)); grid.setVerticalSpacing(dp(6));
        grid.setPadding(dp(8), 0, dp(8), dp(8));
        grid.setClipToPadding(false);
        root.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1f));
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((p, v, pos, id) -> openDetail(shown.get(pos).optLong("id")));
        nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Color.WHITE);
        nav.setPadding(dp(8), dp(6), dp(8), dp(6));
        root.addView(nav);
        buildNav();
        setContentView(root);
    }

    private void buildNav() {
        nav.removeAllViews();
        String[][] items = {{"home", "الرئيسية"}, {"favs", "المفضلة"}, {"account", "حسابي"}};
        for (String[] it : items) {
            TextView t = new TextView(this);
            t.setText(it[1]); t.setGravity(Gravity.CENTER); t.setTextSize(14);
            t.setPadding(0, dp(9), 0, dp(9));
            boolean active = tab.equals(it[0]);
            t.setTextColor(active ? Color.WHITE : 0xFF4C1D95);
            if (active) t.setBackground(round(0xFF7C3AED, 14));
            t.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
            t.setOnClickListener(v -> {
                if (it[0].equals("account")) { showAccount(); return; }
                tab = it[0]; buildNav(); refresh();
            });
            nav.addView(t);
        }
    }

    private final BaseAdapter adapter = new BaseAdapter() {
        public int getCount() { return shown.size(); }
        public Object getItem(int p) { return shown.get(p); }
        public long getItemId(int p) { return shown.get(p).optLong("id"); }
        public View getView(int p, View cv, ViewGroup parent) {
            ImageView iv;
            if (cv instanceof ImageView) iv = (ImageView) cv;
            else {
                iv = new ImageView(MainActivity.this);
                int w = (getResources().getDisplayMetrics().widthPixels - dp(28)) / 3;
                iv.setLayoutParams(new GridView.LayoutParams(w, (int) (w * 1.55f)));
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            }
            JSONObject w = shown.get(p);
            String thumb = w.optString("thumbnail");
            if (thumb.isEmpty()) thumb = w.optString("image");
            Img.load(MainActivity.this, iv, thumb);
            return iv;
        }
    };

    private void loadCatalog() {
        new Thread(() -> {
            try {
                byte[] data = Img.download(Store.SITE + "/api/wallpapers");
                if (data == null) throw new Exception("net");
                parseCatalog(new String(data, StandardCharsets.UTF_8));
                Store.prefs(this).edit().putString("catalog", new String(data, StandardCharsets.UTF_8)).apply();
                ui.post(() -> { buildChips(); refresh(); });
            } catch (Exception e) {
                String cached = Store.prefs(this).getString("catalog", null);
                boolean ok = false;
                if (cached != null) { try { parseCatalog(cached); ok = true; } catch (Exception ignored) {} }
                if (ok) ui.post(() -> { buildChips(); refresh(); });
                else ui.post(() -> {
                    status.setText("تعذر التحميل، تحقق من الإنترنت واضغط هنا للمحاولة");
                    status.setOnClickListener(v -> { status.setText("جاري التحميل…"); loadCatalog(); });
                });
            }
        }).start();
    }
    private void parseCatalog(String json) throws Exception {
        JSONArray arr = new JSONArray(json);
        List<JSONObject> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) list.add(arr.getJSONObject(i));
        Store.all = list;
    }

    private void buildChips() {
        chips.removeAllViews();
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put("all", Store.all.size());
        for (JSONObject w : Store.all) counts.merge(w.optString("category"), 1, Integer::sum);
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            TextView t = new TextView(this);
            t.setText(Store.catLabel(e.getKey()) + " " + e.getValue());
            t.setTextSize(13); t.setPadding(dp(14), dp(7), dp(14), dp(7));
            boolean active = category.equals(e.getKey());
            t.setTextColor(active ? Color.WHITE : 0xFF4C1D95);
            t.setBackground(round(active ? 0xFF7C3AED : 0xFFEDE9FE, 16));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.setMarginEnd(dp(6)); t.setLayoutParams(lp);
            t.setOnClickListener(v -> { category = e.getKey(); tab = "home"; buildNav(); buildChips(); refresh(); });
            chips.addView(t);
        }
    }

    private void refresh() {
        shown = new ArrayList<>();
        Set<String> favs = Store.favorites(this);
        String q = query.toLowerCase();
        for (JSONObject w : Store.all) {
            if (tab.equals("favs") && !favs.contains(String.valueOf(w.optLong("id")))) continue;
            if (tab.equals("home") && !category.equals("all") && !category.equals(w.optString("category"))) continue;
            if (!q.isEmpty()) {
                String hay = (w.optString("title") + " " + w.optString("category") + " " + w.optJSONArray("tags")).toLowerCase();
                if (!hay.contains(q)) continue;
            }
            shown.add(w);
        }
        adapter.notifyDataSetChanged();
        status.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
        if (shown.isEmpty()) status.setText(Store.all.isEmpty() ? "جاري تحميل الخلفيات…" :
                tab.equals("favs") ? "لا مفضلة بعد — افتح خلفية واضغط المفضلة" : "لا نتائج");
    }

    private void openDetail(long id) {
        Intent i = new Intent(this, DetailActivity.class);
        i.putExtra("id", id);
        startActivity(i);
    }

    private void showAccount() {
        new android.app.AlertDialog.Builder(this).setTitle("حسابي")
            .setMessage("تسجيل الدخول والإشعارات غادي يرجعو في نسخة جاية بعد ما نتأكدو التطبيق كيفتح مزيان.")
            .setPositiveButton("إغلاق", null).show();
    }
}
