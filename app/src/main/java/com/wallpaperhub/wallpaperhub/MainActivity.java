package com.wallpaperhub.wallpaperhub;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean moved = false;
    private final Runnable goHome = this::goHome;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        FrameLayout root = new FrameLayout(this);
        root.addView(new SplashView(this), new FrameLayout.LayoutParams(-1,-1));

        TextView skip = new TextView(this);
        skip.setText("تخطي");
        skip.setTextSize(15);
        skip.setTextColor(Color.rgb(120,120,140));
        skip.setGravity(Gravity.CENTER);
        skip.setPadding(dp(22), dp(10), dp(22), dp(10));
        android.graphics.drawable.GradientDrawable pill = new android.graphics.drawable.GradientDrawable();
        pill.setColor(Color.argb(200,255,255,255));
        pill.setCornerRadius(dp(30));
        pill.setStroke(dp(1), Color.rgb(225,222,240));
        skip.setBackground(pill);
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(-2,-2);
        sp.gravity = Gravity.TOP | Gravity.END;
        sp.topMargin = dp(18); sp.setMarginEnd(dp(18));
        skip.setOnClickListener(v -> goHome());
        root.addView(skip, sp);

        TextView title = new TextView(this);
        title.setText("WallpaperHub");
        title.setTextSize(26);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setTextColor(Color.rgb(35,35,60));
        title.setGravity(Gravity.CENTER);
        title.setLetterSpacing(0.04f);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-1,-2);
        tp.gravity = Gravity.BOTTOM; tp.bottomMargin = dp(78);
        root.addView(title, tp);

        TextView sub = new TextView(this);
        sub.setText("PREMIUM WALLPAPERS");
        sub.setTextSize(12);
        sub.setTextColor(Color.rgb(120,125,150));
        sub.setGravity(Gravity.CENTER);
        sub.setLetterSpacing(0.32f);
        FrameLayout.LayoutParams sb = new FrameLayout.LayoutParams(-1,-2);
        sb.gravity = Gravity.BOTTOM; sb.bottomMargin = dp(48);
        root.addView(sub, sb);

        setContentView(root);
        handler.postDelayed(goHome, 2000);
    }

    private int dp(int v){ return Math.round(v * getResources().getDisplayMetrics().density); }

    private void goHome(){
        if (moved) return; moved = true;
        handler.removeCallbacks(goHome);
        startActivity(new Intent(this, HomeActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
    @Override protected void onDestroy(){ handler.removeCallbacks(goHome); super.onDestroy(); }

    static class SplashView extends View {
        SplashView(android.content.Context c){ super(c); }
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);
            int w=getWidth(), h=getHeight();
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setShader(new RadialGradient(w*0.5f,h*0.42f,Math.max(w,h)*0.75f,
                new int[]{Color.rgb(244,242,255),Color.rgb(255,255,255),Color.rgb(250,245,255)},
                new float[]{0f,0.55f,1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0,0,w,h,p);
            float cx=w/2f, cy=h*0.47f, r=Math.min(w,h)*0.36f;
            p.setShader(null); p.setStyle(Paint.Style.STROKE);
            for(int i=0;i<3;i++){
                p.setStrokeWidth(1.4f);
                p.setColor(Color.argb(70-i*14,170,160,230));
                canvas.drawCircle(cx,cy,r-i*r*0.07f,p);
            }
            // Big rounded W, violet -> blue
            float ww=r*1.25f, hh=r*0.78f;
            Path path=new Path();
            path.moveTo(cx-ww/2, cy-hh/2);
            path.lineTo(cx-ww*0.27f, cy+hh/2);
            path.lineTo(cx, cy-hh*0.18f);
            path.lineTo(cx+ww*0.27f, cy+hh/2);
            path.lineTo(cx+ww/2, cy-hh/2);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStrokeWidth(r*0.24f);
            p.setShader(new LinearGradient(cx-ww/2,cy-hh/2,cx+ww/2,cy+hh/2,
                Color.rgb(150,60,240), Color.rgb(55,80,235), Shader.TileMode.CLAMP));
            canvas.drawPath(path,p);
        }
    }
}
