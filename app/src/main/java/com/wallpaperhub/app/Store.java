package com.wallpaperhub.app;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;
public class Store {
    public static final String SITE = "https://wallpaperhub-morocco.vercel.app";
    public static final String SUPABASE = "https://etuayfsoldimixslaqxx.supabase.co";
    public static final String ANON = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImV0dWF5ZnNvbGRpbWl4c2xhcXh4Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODgxODgzNTksImV4cCI6MjEwMzc2NDM1OX0.Fq2UxDG8pSdxvStSkEeokeXxwP57AbEKy17WFhvKHRw";
    public static List<JSONObject> all = new ArrayList<>();
    public static SharedPreferences prefs(Context c) { return c.getSharedPreferences("wh", Context.MODE_PRIVATE); }
    public static Set<String> favorites(Context c) {
        return new HashSet<>(prefs(c).getStringSet("favs", new HashSet<>()));
    }
    public static boolean isFav(Context c, long id) { return favorites(c).contains(String.valueOf(id)); }
    public static boolean toggleFav(Context c, long id) {
        Set<String> s = favorites(c); String k = String.valueOf(id);
        boolean now = !s.contains(k);
        if (now) s.add(k); else s.remove(k);
        prefs(c).edit().putStringSet("favs", s).apply();
        return now;
    }
    public static JSONObject byId(long id) {
        for (JSONObject w : all) if (w.optLong("id") == id) return w;
        return null;
    }
    public static final Map<String, String> CAT_AR = new LinkedHashMap<>();
    static {
        CAT_AR.put("all", "الكل"); CAT_AR.put("nature", "طبيعة"); CAT_AR.put("religious", "ديني");
        CAT_AR.put("anime", "أنمي"); CAT_AR.put("cars", "سيارات"); CAT_AR.put("space", "فضاء");
        CAT_AR.put("minimal", "بسيط"); CAT_AR.put("games", "ألعاب"); CAT_AR.put("ai", "ذكاء اصطناعي");
        CAT_AR.put("city", "مدينة"); CAT_AR.put("amoled", "أموليد"); CAT_AR.put("animals", "حيوانات");
        CAT_AR.put("dark", "داكن"); CAT_AR.put("4k", "4K"); CAT_AR.put("sports", "رياضة");
        CAT_AR.put("snow", "ثلج"); CAT_AR.put("aurora", "شفق"); CAT_AR.put("cyberpunk", "سايبربانك");
        CAT_AR.put("gradients", "تدرجات"); CAT_AR.put("neon", "نيون"); CAT_AR.put("abstract", "تجريدي");
        CAT_AR.put("colors", "ألوان"); CAT_AR.put("deep-space", "فضاء عميق"); CAT_AR.put("architecture", "عمارة");
    }
    public static String catLabel(String key) { String v = CAT_AR.get(key); return v != null ? v : key; }
}
