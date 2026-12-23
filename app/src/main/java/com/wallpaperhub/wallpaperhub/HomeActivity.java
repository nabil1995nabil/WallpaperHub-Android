package com.wallpaperhub.wallpaperhub;
import android.app.Activity;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.*;
import android.widget.*;
public class HomeActivity extends Activity {
 int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
 TextView tv(String s,float sz,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(sz);t.setTextColor(color);t.setGravity(Gravity.CENTER);if(bold)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));return t;}
 GradientDrawable bg(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;}
 @Override protected void onCreate(Bundle b){super.onCreate(b);
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.rgb(250,250,253));
  // TOP BAR - fixed, independent
  LinearLayout top=new LinearLayout(this);top.setOrientation(LinearLayout.HORIZONTAL);top.setGravity(Gravity.CENTER_VERTICAL);top.setBackgroundColor(Color.WHITE);top.setPadding(dp(16),dp(10),dp(16),dp(10));top.setElevation(dp(2));
  TextView w=tv("W",30,Color.rgb(139,61,240),true);w.setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD|Typeface.ITALIC));top.addView(w,new LinearLayout.LayoutParams(-2,-2));
  SpannableString name=new SpannableString(" WallpaperHub");name.setSpan(new ForegroundColorSpan(Color.rgb(35,35,60)),0,10,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);name.setSpan(new ForegroundColorSpan(Color.rgb(139,61,240)),10,name.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  TextView title=tv("",21,Color.BLACK,true);title.setText(name);title.setGravity(Gravity.CENTER_VERTICAL);top.addView(title,new LinearLayout.LayoutParams(0,-2,1f));
  TextView bell=tv("🔔",22,Color.rgb(160,170,185),false);bell.setAlpha(.65f);top.addView(bell,new LinearLayout.LayoutParams(dp(48),dp(48)));
  TextView menu=tv("☰",28,Color.rgb(35,35,60),true);top.addView(menu,new LinearLayout.LayoutParams(dp(48),dp(48)));
  root.addView(top,new LinearLayout.LayoutParams(-1,dp(68)));
  // MIDDLE - empty, vertically scrollable only
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(Color.rgb(250,250,253));
  LinearLayout middle=new LinearLayout(this);middle.setOrientation(LinearLayout.VERTICAL);
  View spacer=new View(this);middle.addView(spacer,new LinearLayout.LayoutParams(-1,dp(1600)));
  scroll.addView(middle,new ScrollView.LayoutParams(-1,-2));
  root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1f));
  // BOTTOM NAV - fixed, independent, floating pill like screenshot (RTL order)
  FrameLayout bottomWrap=new FrameLayout(this);bottomWrap.setPadding(dp(12),dp(6),dp(12),dp(12));bottomWrap.setBackgroundColor(Color.rgb(250,250,253));
  LinearLayout nav=new LinearLayout(this);nav.setOrientation(LinearLayout.HORIZONTAL);nav.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);nav.setGravity(Gravity.CENTER);nav.setPadding(dp(6),dp(6),dp(6),dp(6));nav.setBackground(bg(Color.WHITE,28));nav.setElevation(dp(8));
  String[][] items={{"⌂","الرئيسية"},{"◎","استكشاف"},{"▦","المنشورات"},{"♡","المفضلة"},{"👤","حسابي"}};
  for(int i=0;i<items.length;i++){
   LinearLayout item=new LinearLayout(this);item.setOrientation(LinearLayout.VERTICAL);item.setGravity(Gravity.CENTER);item.setPadding(dp(4),dp(6),dp(4),dp(6));
   boolean active=i==0;
   if(active){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{Color.rgb(168,55,247),Color.rgb(217,70,239)});g.setCornerRadius(dp(22));item.setBackground(g);}
   TextView icon=tv(items[i][0],20,active?Color.WHITE:Color.rgb(100,116,139),active);
   TextView label=tv(items[i][1],11,active?Color.WHITE:Color.rgb(100,116,139),active);
   item.addView(icon);item.addView(label);
   nav.addView(item,new LinearLayout.LayoutParams(0,-2,1f));
  }
  bottomWrap.addView(nav,new FrameLayout.LayoutParams(-1,-2));
  root.addView(bottomWrap,new LinearLayout.LayoutParams(-1,-2));
  setContentView(root);
 }
}
