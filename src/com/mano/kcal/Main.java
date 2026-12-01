package com.mano.kcal;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#160C06"), CARD = Color.parseColor("#2B190E"), ACC = Color.parseColor("#FB923C"),
            TXT = Color.parseColor("#FFF3E8"), SUB = Color.parseColor("#BFA38C"), GRN = Color.parseColor("#4ADE80"), RD = Color.parseColor("#F87171"), DEEP = Color.parseColor("#5A2A10");
    SharedPreferences sp; JSONObject log; LinearLayout body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String day(int back) { Calendar c = Calendar.getInstance(); c.add(Calendar.DAY_OF_YEAR, -back); return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime()); }
    int goal() { return sp.getInt("goal", 2000); }
    int total(String d) { JSONArray a = log.optJSONArray(d); int s = 0; if (a != null) for (int i = 0; i < a.length(); i++) s += a.optJSONObject(i).optInt("k"); return s; }
    void save() { sp.edit().putString("log", log.toString()).apply(); render(); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { log = new JSONObject(sp.getString("log", "{}")); } catch (Exception e) { log = new JSONObject(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🍽️ سعراتي", 30, ACC, true));
        c.addView(tv("سجل أكلك واعرف سعراتك النهارده مقابل هدفك", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    @Override protected void onResume() { super.onResume(); if (body != null) render(); }

    void render() {
        body.removeAllViews(); String today = day(0); int t = total(today), g = goal();
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setGravity(Gravity.CENTER); s.setPadding(dp(16), dp(18), dp(16), dp(18)); s.setBackground(bg(DEEP, 24));
        s.addView(tv("سعرات النهارده", 13, SUB, false)); s.addView(tv(String.valueOf(t), 46, t > g ? RD : ACC, true), lp(2));
        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(Math.max(1, g)); pb.setProgress(Math.min(t, g)); s.addView(pb, lp(4));
        s.addView(tv(t <= g ? "باقي " + (g - t) + " من هدف " + g : "زيادة " + (t - g) + " عن هدف " + g, 14, t <= g ? GRN : RD, true), lp(4)); body.addView(s);
        LinearLayout r = new LinearLayout(this); TextView add = tv("＋ وجبة", 16, Color.BLACK, true), gl = tv("🎯 الهدف", 14, TXT, true);
        add.setGravity(Gravity.CENTER); add.setPadding(dp(8), dp(14), dp(8), dp(14)); add.setBackground(bg(ACC, 14)); gl.setGravity(Gravity.CENTER); gl.setPadding(dp(8), dp(14), dp(8), dp(14)); gl.setBackground(bg(CARD, 14));
        LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(0, -2, 2); p1.setMarginEnd(dp(8)); r.addView(add, p1); r.addView(gl, new LinearLayout.LayoutParams(0, -2, 1)); body.addView(r, lp(12));
        add.setOnClickListener(v -> addM()); gl.setOnClickListener(v -> setGoal());
        JSONArray a = log.optJSONArray(today);
        if (a == null || a.length() == 0) body.addView(tv("لسه مسجلتش حاجة النهارده. سجل الوجبة باسمها وسعراتها التقريبية.", 14, SUB, false), lp(14));
        else for (int i = a.length() - 1; i >= 0; i--) { final int k = i; final JSONArray fa = a; JSONObject o = a.optJSONObject(i);
            LinearLayout c = new LinearLayout(this); c.setGravity(Gravity.CENTER_VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(12)); c.setBackground(bg(CARD, 12));
            TextView l = tv(o.optString("n"), 15, TXT, true); l.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); c.addView(l); c.addView(tv(o.optInt("k") + " سعر", 15, ACC, true));
            c.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف الوجبة؟").setPositiveButton("حذف", (y, w) -> { fa.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(c, lp(7)); }
        body.addView(tv("آخر ٧ أيام", 16, TXT, true), lp(16)); int sum = 0, cnt = 0;
        SimpleDateFormat f = new SimpleDateFormat("EEE d/M", new Locale("ar"));
        for (int d = 0; d < 7; d++) { String ds = day(d); int tt = total(ds); if (tt > 0) { sum += tt; cnt++; } Calendar cc = Calendar.getInstance(); cc.add(Calendar.DAY_OF_YEAR, -d);
            LinearLayout c = new LinearLayout(this); c.setGravity(Gravity.CENTER_VERTICAL); c.setPadding(dp(14), dp(9), dp(14), dp(9)); c.setBackground(bg(CARD, 10)); TextView l = tv(d == 0 ? "النهارده" : f.format(cc.getTime()), 13, SUB, false); l.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); c.addView(l);
            c.addView(tv(tt == 0 ? "—" : tt + "", 14, tt == 0 ? SUB : tt > g ? RD : GRN, true)); body.addView(c, lp(5)); }
        if (cnt > 0) body.addView(tv("متوسط الأيام المسجلة: " + (sum / cnt) + " سعر", 13, ACC, true), lp(8));
        body.addView(tv("السعرات تقديرية من عندك. هدف ٢٠٠٠ افتراضي، احسب احتياجك الحقيقي (من تطبيق حاسبة صحتي) أو من أخصائي تغذية. ضغطة طويلة تحذف وجبة.", 12, SUB, false), lp(14));
    }

    void addM() {
        final EditText n = new EditText(this); n.setHint("الوجبة (مثال: فطار فول وعيش)"); n.setSingleLine(true);
        final EditText k = new EditText(this); k.setHint("السعرات الحرارية (تقريباً)"); k.setInputType(InputType.TYPE_CLASS_NUMBER); k.setSingleLine(true);
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); f.addView(n); f.addView(k);
        new AlertDialog.Builder(this).setTitle("وجبة جديدة").setView(f).setPositiveButton("حفظ", (x, w) -> { int kv; try { kv = Integer.parseInt(k.getText().toString().trim()); } catch (Exception e) { kv = 0; }
            if (kv <= 0 || kv > 10000) { Toast.makeText(this, "اكتب سعرات بين ١ و١٠٠٠٠", Toast.LENGTH_SHORT).show(); return; } String s = n.getText().toString().trim(); if (s.isEmpty()) s = "وجبة";
            try { String d = day(0); JSONArray a = log.optJSONArray(d); if (a == null) { a = new JSONArray(); log.put(d, a); } JSONObject o = new JSONObject(); o.put("n", s); o.put("k", kv); a.put(o); save(); } catch (Exception e) {} }).setNegativeButton("إلغاء", null).show();
    }

    void setGoal() {
        final EditText e = new EditText(this); e.setHint("هدف السعرات اليومي"); e.setInputType(InputType.TYPE_CLASS_NUMBER); e.setSingleLine(true);
        LinearLayout f = new LinearLayout(this); f.setPadding(dp(20), dp(10), dp(20), 0); f.addView(e, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this).setTitle("هدف السعرات").setView(f).setPositiveButton("حفظ", (x, w) -> { try { int g = Integer.parseInt(e.getText().toString().trim()); if (g < 500 || g > 8000) throw new Exception(); sp.edit().putInt("goal", g).apply(); render(); } catch (Exception ex) { Toast.makeText(this, "اكتب رقم بين ٥٠٠ و٨٠٠٠", Toast.LENGTH_SHORT).show(); } }).setNegativeButton("إلغاء", null).show();
    }
}
