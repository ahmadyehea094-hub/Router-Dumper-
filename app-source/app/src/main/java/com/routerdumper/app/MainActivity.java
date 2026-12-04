package com.routerdumper.app;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.*;
import android.text.TextWatcher;
import android.text.Editable;
import java.util.*;

public class MainActivity extends Activity {
  final int BG=0xFF080D18, CARD=0xFF111C2E, CARD2=0xFF16243A, CYAN=0xFF35D7F2, MUTED=0xFF91A4BD, WHITE=0xFFF4F8FF, GREEN=0xFF48D6A0;
  LinearLayout root, body, nav;
  WifiManager wifi;
  SharedPreferences prefs;
  int selected=0;
  ScanResult focused=null;
  ArrayList<ScanResult> networks=new ArrayList<>();
  ArrayList<String> history=new ArrayList<>();
  String filter="";

  public void onCreate(Bundle b){
    super.onCreate(b);
    Window w=getWindow(); w.setStatusBarColor(BG); w.setNavigationBarColor(BG);
    if(Build.VERSION.SDK_INT>=21) w.getDecorView().setSystemUiVisibility(0);
    wifi=(WifiManager)getApplicationContext().getSystemService(Context.WIFI_SERVICE);
    prefs=getSharedPreferences("router_dumper",MODE_PRIVATE);
    Set<String> saved=prefs.getStringSet("history",new LinkedHashSet<String>());
    history=new ArrayList<>(saved);
    render();
  }
  GradientDrawable shape(int c,int r,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);if(stroke!=0)d.setStroke(1,stroke);return d;}
  TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setGravity(Gravity.CENTER_VERTICAL);t.setPadding(3,5,3,5);return t;}
  LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
  LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
  void heading(String s){TextView t=text(s,21,WHITE,true);t.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);t.setTextDirection(View.TEXT_DIRECTION_RTL);LinearLayout.LayoutParams p=lp(-1,-2);p.setMargins(0,14,0,5);body.addView(t,p);}
  void card(String title,String detail){
    LinearLayout c=column();c.setPadding(15,10,15,10);c.setBackground(shape(CARD,20,0xFF263750));
    TextView a=text(title,16,WHITE,true);a.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);a.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG_RTL);c.addView(a);
    TextView b=text(detail,13,MUTED,false);b.setTextDirection(View.TEXT_DIRECTION_LTR);b.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);c.addView(b);
    LinearLayout.LayoutParams p=lp(-1,-2);p.setMargins(0,5,0,5);body.addView(c,p);
  }
  Button button(String label,Runnable action){Button b=new Button(this);b.setText(label);b.setTextColor(WHITE);b.setAllCaps(false);b.setTextSize(14);b.setBackground(shape(0xFF123C59,17,CYAN));b.setOnClickListener(v->action.run());return b;}
  void render(){
    root=column();root.setBackgroundColor(BG);root.setPadding(0,8,0,0);
    LinearLayout header=new LinearLayout(this);header.setPadding(18,10,18,10);header.setGravity(Gravity.CENTER_VERTICAL);
    TextView brand=text("◈  ROUTER DUMPER",18,WHITE,true);brand.setTextDirection(View.TEXT_DIRECTION_LTR);header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
    TextView ver=text("1.4",13,CYAN,true);header.addView(ver);root.addView(header);
    ScrollView scroll=new ScrollView(this);body=column();body.setPadding(16,6,16,18);scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    if(focused!=null)detailPage();else if(selected==0)home();else if(selected==1)networkPage();else if(selected==2)historyPage();else settingsPage();
    nav=new LinearLayout(this);nav.setPadding(5,5,5,8);nav.setBackgroundColor(0xFF0D1524);
    String[] labels={"الرئيسية","الشبكات","السجل","الإعدادات"};
    for(int i=0;i<4;i++){final int n=i;TextView t=text((selected==i?"● ":"")+labels[i],11,selected==i?CYAN:MUTED,selected==i);t.setGravity(Gravity.CENTER);t.setTextDirection(View.TEXT_DIRECTION_RTL);t.setOnClickListener(v->{focused=null;selected=n;render();});nav.addView(t,new LinearLayout.LayoutParams(0,54,1));}
    root.addView(nav);setContentView(root);
  }
  void home(){
    heading("مركز الشبكة");TextView sub=text("مراقبة وتشخيص اتصال Wi‑Fi",13,MUTED,false);sub.setGravity(Gravity.RIGHT);body.addView(sub);
    LinearLayout hero=column();hero.setGravity(Gravity.CENTER);hero.setPadding(16,20,16,20);hero.setBackground(shape(CARD2,24,0xFF28506B));
    hero.addView(text("WI‑FI MONITOR",12,CYAN,true));hero.addView(text(wifi!=null&&wifi.isWifiEnabled()?"خدمة Wi‑Fi مفعّلة":"خدمة Wi‑Fi متوقفة",21,WHITE,true));hero.addView(text("تشخيص محلي لمعلومات الشبكات القريبة",12,MUTED,false));body.addView(hero);
    heading("إجراءات سريعة");body.addView(button("⌕   بدء مسح الشبكات",()->scan()));
    heading("ملخص الفحص");card("الشبكات المكتشفة",String.valueOf(networks.size()));card("آخر فحص",history.isEmpty()?"لم يبدأ الفحص بعد":history.get(0));
    heading("الخصوصية");card("فحص آمن","يعرض التطبيق بيانات البث المتاحة من Android فقط. لا يجرب PIN أو كلمات مرور ولا يتجاوز حماية الشبكات.");
  }
  void scan(){
    if(Build.VERSION.SDK_INT>=23&&checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION},71);return;}
    if(wifi==null){Toast.makeText(this,"Wi‑Fi غير متاح",Toast.LENGTH_SHORT).show();return;}
    try{
      wifi.startScan();networks=new ArrayList<>(wifi.getScanResults());
      String stamp=new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.getDefault()).format(new Date());
      history.add(0,networks.size()+" شبكة • "+stamp);
      while(history.size()>40)history.remove(history.size()-1);
      prefs.edit().putStringSet("history",new LinkedHashSet<>(history)).apply();
      focused=null;filter="";selected=1;render();
    }catch(SecurityException e){Toast.makeText(this,"تحقق من أذونات الموقع وWi‑Fi",Toast.LENGTH_LONG).show();}
  }
  String security(ScanResult r){String c=r.capabilities==null?"":r.capabilities;if(c.contains("WPA3"))return "WPA3";if(c.contains("WPA2"))return "WPA2";if(c.contains("WPA"))return "WPA";if(c.contains("WEP"))return "WEP";return "مفتوحة أو غير محددة";}
  String vendor(ScanResult r){
    if(r.BSSID==null||r.BSSID.length()<8)return "الشركة المصنّعة غير معروفة";
    String p=r.BSSID.substring(0,8).toUpperCase(Locale.ROOT);
    if(p.equals("50:C7:BF")||p.equals("14:CC:20")||p.equals("C0:25:E9")||p.equals("B0:BE:76"))return "TP-Link (تطابق بادئة MAC)";
    if(p.equals("00:1E:58")||p.equals("1C:7E:E5")||p.equals("14:D6:4D"))return "D-Link (تطابق بادئة MAC)";
    return "الشركة المصنّعة غير معروفة";
  }
  int signal(ScanResult r){return WifiManager.calculateSignalLevel(r.level,100);}
  void networkPage(){
    heading("الشبكات القريبة");TextView hint=text("اضغط على أي شبكة لعرض تفاصيلها التقنية.",12,MUTED,false);hint.setGravity(Gravity.RIGHT);body.addView(hint);
    body.addView(button("إعادة المسح",()->scan()));
    EditText search=new EditText(this);search.setSingleLine(true);search.setHint("ابحث باسم الشبكة");search.setHintTextColor(MUTED);search.setTextColor(WHITE);search.setTextSize(14);search.setPadding(14,4,14,4);search.setBackground(shape(CARD,16,0xFF263750));LinearLayout.LayoutParams sp=lp(-1,48);sp.setMargins(0,10,0,8);body.addView(search,sp);
    LinearLayout list=column();body.addView(list);
    Runnable fill=()->{
      list.removeAllViews();ArrayList<ScanResult> sorted=new ArrayList<>(networks);Collections.sort(sorted,(a,b)->Integer.compare(b.level,a.level));int count=0;
      for(ScanResult r:sorted){String name=(r.SSID==null||r.SSID.isEmpty())?"شبكة مخفية":r.SSID;if(!name.toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT)))continue;count++;
        LinearLayout c=column();c.setPadding(14,10,14,10);c.setBackground(shape(CARD,19,0xFF263750));
        TextView title=text(name,16,WHITE,true);title.setGravity(Gravity.RIGHT);title.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG_RTL);c.addView(title);
        int level=signal(r);
        TextView sig=text("قوة الإشارة: "+level+"%   |   "+String.format(Locale.US,"%d dBm",r.level),12,CYAN,true);sig.setTextDirection(View.TEXT_DIRECTION_RTL);sig.setGravity(Gravity.RIGHT);c.addView(sig);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setProgress(level);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(level>65?GREEN:CYAN));bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF263750));c.addView(bar,lp(-1,7));
        TextView sec=text("الحماية: "+security(r)+"     "+(r.capabilities!=null&&r.capabilities.contains("WPS")?"يدعم WPS":"WPS غير معلن"),12,MUTED,false);sec.setTextDirection(View.TEXT_DIRECTION_RTL);sec.setGravity(Gravity.RIGHT);c.addView(sec);
        TextView bssid=text("BSSID: "+(r.BSSID==null?"غير متاح":r.BSSID),11,MUTED,false);bssid.setTextDirection(View.TEXT_DIRECTION_LTR);c.addView(bssid);
        c.setOnClickListener(v->{focused=r;render();});
        LinearLayout.LayoutParams cp=lp(-1,-2);cp.setMargins(0,5,0,7);list.addView(c,cp);
      }
      if(count==0){TextView empty=text(networks.isEmpty()?"لا توجد نتائج بعد. ابدأ المسح.":"لا توجد شبكات تطابق البحث.",13,MUTED,false);list.addView(empty);}
    };
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){filter=s.toString();fill.run();}public void afterTextChanged(Editable e){}});
    fill.run();
  }
  void detailPage(){
    ScanResult r=focused;String name=(r.SSID==null||r.SSID.isEmpty())?"شبكة مخفية":r.SSID;
    body.addView(button("← العودة إلى الشبكات",()->{focused=null;selected=1;render();}));
    heading("تفاصيل الشبكة");TextView n=text(name,22,WHITE,true);n.setGravity(Gravity.RIGHT);n.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG_RTL);body.addView(n);
    int level=signal(r);
    LinearLayout gauge=column();gauge.setPadding(15,15,15,15);gauge.setBackground(shape(CARD2,22,0xFF28506B));
    TextView percent=text(level+"%",30,CYAN,true);percent.setGravity(Gravity.CENTER);gauge.addView(percent);
    TextView db=text(String.format(Locale.US,"%d dBm",r.level),16,WHITE,true);db.setGravity(Gravity.CENTER);gauge.addView(db);
    ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setProgress(level);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(level>65?GREEN:CYAN));gauge.addView(bar,lp(-1,8));body.addView(gauge);
    heading("معلومات البث");card("الشركة المصنّعة",vendor(r));card("نوع الحماية",security(r));card("WPS",r.capabilities!=null&&r.capabilities.contains("WPS")?"معلن ضمن بيانات الشبكة":"غير معلن ضمن بيانات الشبكة");card("عنوان BSSID",r.BSSID==null?"غير متاح":r.BSSID);card("التردد",r.frequency+" MHz");card("قناة تقريبية",channel(r.frequency));card("معايير البث",r.capabilities==null?"غير متاحة":r.capabilities);
    card("ملاحظة","اسم الشركة تقديري عند تطابق بادئة MAC فقط؛ وقد لا تتوفر بيانات الشركة لكل الأجهزة. معلومات WPS هنا وصفية ولا تعني إمكانية الاتصال أو اختبار PIN.");
  }
  String channel(int f){if(f>=2412&&f<=2484)return "2.4 GHz • قناة "+(f==2484?14:(f-2407)/5);if(f>=5000&&f<5900)return "5 GHz • قناة "+((f-5000)/5);if(f>=5925)return "6 GHz • قناة تقريبية "+((f-5950)/5);return "غير محددة";}
  void historyPage(){heading("سجل الفحوصات");if(history.isEmpty())card("لا يوجد سجل","ستظهر هنا عمليات المسح التي تجريها.");else{body.addView(button("مسح السجل",()->{history.clear();prefs.edit().remove("history").apply();render();}));for(String h:history)card("اكتمل مسح الشبكات",h);}}
  void settingsPage(){heading("الإعدادات");card("المظهر","واجهة داكنة عالية التباين.");card("اللغة","العربية.");card("الخصوصية","المعالجة محلية على الهاتف ولا تُرسل أسماء الشبكات إلى خادم.");card("الإصدار","Router Dumper 1.4");}
  public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==71&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)scan();else Toast.makeText(this,"يلزم منح الإذن لمسح الشبكات",Toast.LENGTH_LONG).show();}
}