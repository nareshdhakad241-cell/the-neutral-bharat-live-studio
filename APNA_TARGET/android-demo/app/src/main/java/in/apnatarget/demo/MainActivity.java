package in.apnatarget.demo;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
  int navy=Color.rgb(18,35,67), blue=Color.rgb(35,91,180), pale=Color.rgb(242,246,252);
  LinearLayout root, body;
  boolean admin=false;
  public void onCreate(Bundle b){super.onCreate(b); show();}
  TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);t.setPadding(0,5,0,5);return t;}
  void card(String title,String sub,String action){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(18,14,18,14);c.setBackgroundColor(Color.WHITE);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,12);body.addView(c,p);c.addView(text(title,17,navy,true));c.addView(text(sub,13,Color.DKGRAY,false));Button b=new Button(this);b.setText(action);b.setOnClickListener(v->Toast.makeText(this,"डेमो: "+title,Toast.LENGTH_SHORT).show());c.addView(b);}
  void show(){root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(pale);setContentView(root);
    LinearLayout head=new LinearLayout(this);head.setPadding(20,18,20,18);head.setGravity(Gravity.CENTER_VERTICAL);head.setBackgroundColor(navy);root.addView(head);
    TextView brand=text("APNA TARGET",22,Color.WHITE,true);head.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
    Button mode=new Button(this);mode.setText(admin?"STUDENT":"ADMIN DEMO");mode.setOnClickListener(v->{admin=!admin;show();});head.addView(mode);
    ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));body=new LinearLayout(this);body.setOrientation(1);body.setPadding(18,18,18,18);scroll.addView(body);
    body.addView(text(admin?"Admin Dashboard":"नमस्ते विद्यार्थी! 👋",23,navy,true));
    body.addView(text(admin?"कंटेंट और टेस्ट मैनेजमेंट का डेमो":"राजस्थान प्रतियोगी परीक्षाओं की तैयारी एक ही जगह",14,Color.DKGRAY,false));
    if(admin){card("नोट्स / PDF अपलोड","Study material जोड़ें और manage करें","UPLOAD DEMO");card("टेस्ट सीरीज़","प्रश्न बैंक और mock test बनाएं","CREATE TEST");card("पेमेंट सत्यापन","UPI requests review करें","VIEW REQUESTS");card("विद्यार्थी प्रबंधन","Students और purchases देखें","MANAGE STUDENTS");card("ऐप सेटिंग्स","नाम, tagline और logo बदलें","OPEN SETTINGS");}
    else {card("परीक्षा चुनें","RSSB • RPSC • Rajasthan Police • REET • CET • Patwar","सभी परीक्षाएँ देखें");card("स्टडी मटेरियल","हिंदी नोट्स, PDF और पिछले वर्षों के पेपर","NOTES खोलें");card("मॉक टेस्ट","विषयवार और पूर्ण लंबाई के अभ्यास टेस्ट","TEST शुरू करें");card("भर्ती अपडेट","भर्ती, एडमिट कार्ड, रिजल्ट और आंसर की के लिंक","अपडेट देखें");card("मेरी तैयारी","टेस्ट हिस्ट्री और प्रदर्शन","प्रोफाइल देखें");}
    body.addView(text("यह UI demo है • Login, database, payment और live content अभी जुड़े नहीं हैं।",12,Color.GRAY,false));
    LinearLayout nav=new LinearLayout(this);nav.setPadding(8,8,8,8);nav.setBackgroundColor(Color.WHITE);root.addView(nav);String[] items={"होम","नोट्स","टेस्ट","प्रोफाइल"};for(String s:items){Button x=new Button(this);x.setText(s);nav.addView(x,new LinearLayout.LayoutParams(0,-2,1));}
  }
}
