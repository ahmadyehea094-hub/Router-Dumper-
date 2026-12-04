package com.routerdumper.app;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
  final int BG=0xFF080D18, CARD=0xFF111C2E, CARD2=0xFF16243A, CYAN=0xFF35D7F2, MUTED=0xFF91A4BD, WHITE=0xFFF4F8FF;
  LinearLayout root, body, nav;
  WifiManager wifi;
  int selected=0;
  ArrayList<ScanResult> networks=new ArrayList<>();

  public void onCreate(Bundle b){super.onCreate(b); wifi=(WifiManager)getApplicationContext().getSystemService(Context.WIFI_SERVICE); render();}
  GradientDrawable bg(int c,int r,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);if(stroke!=0)d.setStroke(1,stroke);return d;}
  TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setGravity(Gravity.CENTER_VERTICAL);t.setPadding(4,7,4,7);return t;}
  LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
  void card(String title,String detail){LinearLayout c=col();c.setPadding(15,10,15,10);c.setBackground(bg(CARD,22,0xFF263750));c.addView(txt(title,16,WHITE,true));c.addView(txt(detail,12,MUTED,false));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,6,0,6);body.addView(c,p);}
  Button btn(String label,Runnable run){Button b=new Button(this);b.setText(label);b.setTextColor(WHITE);b.setAllCaps(false);b.setTextSize(14);b.setBackground(bg(0xFF123C59,18,CYAN));b.setOnClickListener(v->run.run());return b;}
  void render(){root=col();root.setBackgroundColor(BG);
    LinearLayout header=new LinearLayout(this);header.setPadding(18,18,18,12);header.setGravity(Gravity.CENTER_VERTICAL);
    TextView brand=txt("◈  ROUTER DUMPER",20,WHITE,true);header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));TextView ver=txt("v1.2",12,CYAN,true);header.addView(ver);root.addView(header);
    ScrollView scroll=new ScrollView(this);body=col();body.setPadding(16,8,16,18);scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    if(selected==0)home();else if(selected==1)networkPage();else if(selected==2)historyPage();else settingsPage();
    nav=new LinearLayout(this);nav.setPadding(5,5,5,8);nav.setBackgroundColor(0xFF0D1524);
    String[] labels={"الرئيسية","الشبكات","السجل","الإعدادات"};
    for(int i=0;i<4;i++){final int n=i;TextView t=txt((selected==i?"● ":"")+labels[i],11,selected==i?CYAN:MUTED,selected==i);t.setGravity(Gravity.CENTER);t.setOnClickListener(v->{selected=n;render();});nav.addView(t,new LinearLayout.LayoutParams(0,55,1));}
    root.addView(nav);setContentView(root);
  }
  void home(){body.addView(txt("مركز الشبكة",24,WHITE,true));body.addView(txt("مراقبة وتشخيص اتصال Wi‑Fi",13,MUTED,false));
    LinearLayout hero=col();hero.setGravity(Gravity.CENTER);hero.setPadding(16,24,16,24);hero.setBackground(bg(CARD2,26,0xFF28506B));
    hero.addView(txt("WI‑FI MONITOR",12,CYAN,true));hero.addView(txt(wifi!=null&&wifi.isWifiEnabled()?"متصل بخدمة Wi‑Fi":"خدمة Wi‑Fi متوقفة",21,WHITE,true));hero.addView(txt("فحص معلومات الشبكات المحيطة بك",12,MUTED,false));
    body.addView(hero);body.addView(txt("إجراءات سريعة",18,WHITE,true));body.addView(btn("⌕   بدء مسح الشبكات",()->scan()));
    body.addView(txt("ملخص الفحص",18,WHITE,true));card("عدد الشبكات المكتشفة",String.valueOf(networks.size()));card("نطاق الفحص","عرض معلومات البث والحماية المتاحة من نظام Android");
    body.addView(txt("تنبيه الخصوصية",16,CYAN,true));card("فحص آمن فقط","لا يجرب أرقام PIN أو كلمات مرور، ولا يتجاوز حماية الشبكات. استخدم أدوات الإدارة الرسمية للشبكات التي تملكها.");
  }
  void scan(){if(Build.VERSION.SDK_INT>=23&&checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION},71);return;} if(wifi==null){Toast.makeText(this,"Wi‑Fi غير متاح",Toast.LENGTH_SHORT).show();return;}wifi.startScan();networks=new ArrayList<>(wifi.getScanResults());selected=1;render();}
  String vendor(String mac){if(mac==null||mac.length()<8)return "غير معروف";String p=mac.substring(0,8).toUpperCase(Locale.ROOT);if(p.startsWith("50:C7:BF")||p.startsWith("14:CC:20")||p.startsWith("C0:25:E9"))return "TP-Link محتملة";if(p.startsWith("00:1E:58")||p.startsWith("1C:7E:E5"))return "D-Link محتملة";if(p.startsWith("00:E0:FC")||p.startsWith("AC:CF:85"))return "Huawei محتملة";return "شركة غير محددة";}
  void networkPage(){body.addView(txt("الشبكات القريبة",23,WHITE,true));body.addView(txt("النتائج مرتبة حسب قوة الإشارة عند آخر مسح.",12,MUTED,false));body.addView(btn("إعادة المسح",()->scan()));
    if(networks.isEmpty()){card("لا توجد نتائج بعد","ابدأ مسح Wi‑Fi من الصفحة الرئيسية.");return;}
    Collections.sort(networks,(a,b)->Integer.compare(b.level,a.level));
    for(ScanResult r:networks){String name=(r.SSID==null||r.SSID.isEmpty())?"شبكة مخفية":r.SSID;String security=r.capabilities==null?"غير معروف":r.capabilities;card(name,vendor(r.BSSID)+"  •  "+r.level+" dBm\n"+security+"\nBSSID: "+r.BSSID);}
  }
  void historyPage(){body.addView(txt("سجل الفحوصات",23,WHITE,true));card("سجل محلي","لا يتم إرسال أسماء الشبكات إلى خادم في هذه النسخة.");}
  void settingsPage(){body.addView(txt("الإعدادات",23,WHITE,true));card("المظهر","واجهة داكنة عالية التباين.");card("اللغة","العربية — دعم الإنجليزية قيد التطوير.");card("الخصوصية","الفحص يعرض معلومات البث التي يوفرها Android فقط.");card("الإصدار","Router Dumper 1.2");}
  public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==71&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)scan();else Toast.makeText(this,"يلزم منح الإذن لمسح الشبكات",Toast.LENGTH_LONG).show();}
}