package in.apnatarget.demo;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
  final int navy=Color.rgb(15,31,58), navy2=Color.rgb(25,48,83), orange=Color.rgb(244,145,45);
  final int ink=Color.rgb(28,42,64), muted=Color.rgb(105,117,135), bg=Color.rgb(246,248,252), white=Color.WHITE;
  LinearLayout root,body;
  boolean admin=false;

  public void onCreate(Bundle b){super.onCreate(b);show();}
  GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
  TextView label(String s,int size,int color,boolean bold){
    TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
    if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
    t.setIncludeFontPadding(true);return t;
  }
  LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
  LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
  void space(LinearLayout parent,int h){View v=new View(this);parent.addView(v,lp(1,h));}
  void pill(LinearLayout parent,String s,int color){
    TextView t=label(s,12,color,true);t.setPadding(13,8,13,8);t.setBackground(shape(Color.rgb(255,244,231),40));
    LinearLayout.LayoutParams p=lp(-2,-2);p.setMargins(0,0,8,8);parent.addView(t,p);
  }
  void actionCard(String icon,String title,String sub,String tag){
    LinearLayout c=column();c.setPadding(16,15,16,15);c.setBackground(shape(white,22));
    c.setElevation(2);LinearLayout.LayoutParams cp=lp(-1,-2);cp.setMargins(0,0,0,12);body.addView(c,cp);
    LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);c.addView(top);
    TextView badge=label(icon,22,orange,true);badge.setGravity(Gravity.CENTER);badge.setBackground(shape(Color.rgb(255,244,231),16));badge.setPadding(10,9,10,9);top.addView(badge,lp(48,48));
    LinearLayout info=column();LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(0,-2,1);ip.setMargins(12,0,0,0);top.addView(info,ip);
    info.addView(label(title,17,ink,true));space(info,3);info.addView(label(sub,13,muted,false));
    TextView go=label("›",28,orange,true);go.setGravity(Gravity.CENTER);top.addView(go,lp(28,42));
    space(c,12);
    TextView footer=label(tag+"     •     खोलें",13,navy2,true);footer.setPadding(12,10,12,10);footer.setBackground(shape(Color.rgb(240,244,250),12));c.addView(footer);
    c.setOnClickListener(v->Toast.makeText(this,"डेमो: "+title,Toast.LENGTH_SHORT).show());
  }
  void heading(String s){TextView t=label(s,19,ink,true);LinearLayout.LayoutParams p=lp(-1,-2);p.setMargins(0,4,0,11);body.addView(t,p);}
  void show(){
    root=column();root.setBackgroundColor(bg);setContentView(root);
    LinearLayout head= new LinearLayout(this);head.setPadding(20,17,18,17);head.setGravity(Gravity.CENTER_VERTICAL);head.setBackgroundColor(navy);root.addView(head,lp(-1,-2));
    LinearLayout brand=column();head.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
    brand.addView(label("APNA TARGET",21,white,true));brand.addView(label("RAJASTHAN EXAM PREPARATION",9,Color.rgb(190,204,225),true));
    TextView switcher=label(admin?"STUDENT":"ADMIN",12,white,true);switcher.setGravity(Gravity.CENTER);switcher.setPadding(14,11,14,11);switcher.setBackground(shape(navy2,30));head.addView(switcher);
    switcher.setOnClickListener(v->{admin=!admin;show();});
    ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    body=column();body.setPadding(17,18,17,18);scroll.addView(body);
    if(!admin) student(); else adminScreen();
    LinearLayout nav=new LinearLayout(this);nav.setPadding(8,9,8,9);nav.setGravity(Gravity.CENTER);nav.setBackgroundColor(white);nav.setElevation(8);root.addView(nav,lp(-1,-2));
    String[] names={"⌂  होम","▤  नोट्स","✓  टेस्ट","●  प्रोफाइल"};
    for(int i=0;i<names.length;i++){final int n=i;TextView item=label(names[i],12,i==0?orange:muted,true);item.setGravity(Gravity.CENTER);item.setPadding(3,11,3,11);nav.addView(item,new LinearLayout.LayoutParams(0,-2,1));item.setOnClickListener(v->Toast.makeText(this,"डेमो सेक्शन: "+names[n],Toast.LENGTH_SHORT).show());}
  }
  void hero(String eyebrow,String title,String subtitle){
    LinearLayout h=column();h.setPadding(19,19,19,19);h.setBackground(shape(navy2,24));body.addView(h,lp(-1,-2));
    h.addView(label(eyebrow,11,Color.rgb(255,190,112),true));space(h,7);h.addView(label(title,24,white,true));space(h,5);h.addView(label(subtitle,14,Color.rgb(220,229,242),false));
  }
  void student(){
    hero("आपकी तैयारी, आपकी रफ़्तार","नमस्ते विद्यार्थी! 👋","राजस्थान की प्रतियोगी परीक्षाओं की तैयारी अब एक ही जगह।");
    space(body,17);heading("अपनी परीक्षा चुनें");
    LinearLayout chips=new LinearLayout(this);chips.setOrientation(LinearLayout.HORIZONTAL);chips.setPadding(0,0,0,2);body.addView(chips);
    pill(chips,"RSSB",orange);pill(chips,"RPSC",orange);pill(chips,"POLICE",orange);pill(chips,"REET",orange);pill(chips,"CET",orange);
    space(body,12);heading("पढ़ाई शुरू करें");
    actionCard("▣","स्टडी मटेरियल","हिंदी नोट्स, PDF और पिछले वर्षों के प्रश्नपत्र","NOTES");
    actionCard("✓","मॉक टेस्ट","विषयवार और पूर्ण लंबाई के अभ्यास टेस्ट","PRACTICE");
    actionCard("↗","भर्ती अपडेट","भर्ती, एडमिट कार्ड, रिजल्ट और आंसर की लिंक","LATEST");
    actionCard("▥","मेरी तैयारी","टेस्ट हिस्ट्री और आपका प्रदर्शन","MY PROGRESS");
    TextView note=label("सीखें • अभ्यास करें • सफलता की ओर बढ़ें",12,muted,true);note.setGravity(Gravity.CENTER);body.addView(note);
  }
  void adminScreen(){
    hero("ADMIN CONTROL PANEL","स्वागत है, एडमिन!","कंटेंट, टेस्ट और विद्यार्थियों का प्रबंधन एक जगह से करें।");
    space(body,17);heading("मैनेजमेंट");
    actionCard("＋","नोट्स / PDF अपलोड","स्टडी मटेरियल जोड़ें और व्यवस्थित करें","CONTENT");
    actionCard("✎","टेस्ट सीरीज़","प्रश्न बैंक और मॉक टेस्ट तैयार करें","QUESTION BANK");
    actionCard("₹","पेमेंट सत्यापन","विद्यार्थियों के UPI अनुरोध जाँचें","PAYMENTS");
    actionCard("♙","विद्यार्थी प्रबंधन","विद्यार्थी और उनकी खरीद देखें","STUDENTS");
    actionCard("⚙","ऐप सेटिंग्स","ऐप का नाम, टैगलाइन और लोगो बदलें","BRANDING");
    TextView note=label("डेमो मोड • अभी सर्वर या लाइव डेटा से जुड़ा नहीं है।",12,muted,false);body.addView(note);
  }
}