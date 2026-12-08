package in.beatflow.player;

import android.Manifest;
import android.app.Activity;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.provider.MediaStore;
import android.media.MediaPlayer;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
  int bg=Color.rgb(9,12,25), panel=Color.rgb(21,26,47), panel2=Color.rgb(31,38,65), white=Color.WHITE, muted=Color.rgb(157,166,194), violet=Color.rgb(150,112,255), cyan=Color.rgb(75,222,220);
  LinearLayout root, list; TextView nowTitle, nowArtist, playBtn, count; ArrayList<Song> songs=new ArrayList<>(); MediaPlayer player; int current=-1; boolean playing=false;
  static class Song { long id; String title,artist; Song(long i,String t,String a){id=i;title=t;artist=a;} }
  int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
  GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
  GradientDrawable grad(int a,int b,int r){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});d.setCornerRadius(dp(r));return d;}
  LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
  LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,1);return t;}
  void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
  LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
  void gap(LinearLayout l,int h){View v=new View(this);l.addView(v,lp(1,h));}
  public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);show(); if(hasPermission())loadSongs();else requestAudioPermission();}
  boolean hasPermission(){if(Build.VERSION.SDK_INT>=33)return checkSelfPermission(Manifest.permission.READ_MEDIA_AUDIO)==PackageManager.PERMISSION_GRANTED;return Build.VERSION.SDK_INT<23||checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)==PackageManager.PERMISSION_GRANTED;}
  void requestAudioPermission(){if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{Manifest.permission.READ_MEDIA_AUDIO},7);else if(Build.VERSION.SDK_INT>=23)requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},7);}
  public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==7&&g.length>0&&g[0]==0)loadSongs();else {count.setText("गाने दिखाने के लिए Audio permission दें");}}
  void show(){
    ScrollView sc=new ScrollView(this);sc.setFillViewport(true);root=col();root.setBackgroundColor(bg);sc.addView(root);setContentView(sc);
    LinearLayout top=row();pad(top,22,18,22,10);root.addView(top,lp(-1,60));
    LinearLayout brand=col();top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));brand.addView(txt("BEATFLOW",21,white,true));brand.addView(txt("SOUND • MOOD • MOMENT",9,muted,true));
    TextView avatar=txt("♫",22,white,true);avatar.setGravity(Gravity.CENTER);avatar.setBackground(grad(0xff9b6cff,0xff35cfc9,18));top.addView(avatar,lp(44,44));
    LinearLayout intro=col();pad(intro,22,18,22,8);root.addView(intro);intro.addView(txt("YOUR SOUNDTRACK",10,cyan,true));gap(intro,7);intro.addView(txt("Feel every\nfrequency.",32,white,true));gap(intro,7);intro.addView(txt("Your music. Your universe.",14,muted,false));
    LinearLayout feature=col();pad(feature,17,17,17,17);feature.setBackground(grad(0xff30265f,0xff172b49,28));LinearLayout.LayoutParams fp=lp(-1,-2);fp.setMargins(dp(18),dp(18),dp(18),dp(8));root.addView(feature,fp);
    TextView over=txt("NOW PLAYING  ✦  YOUR LIBRARY",10,0xffd5c8ff,true);feature.addView(over);gap(feature,12);
    LinearLayout art=row();art.setGravity(Gravity.CENTER);art.setBackground(grad(0xff795bdb,0xff22b9b4,24));feature.addView(art,lp(-1,170));TextView note=txt("♫",76,white,true);note.setShadowLayer(22,0,5,0x887b51ff);art.addView(note);
    gap(feature,15);nowTitle=txt("Choose your first track",19,white,true);feature.addView(nowTitle);gap(feature,3);nowArtist=txt("The vibe starts with you",12,0xffc6c7df,false);feature.addView(nowArtist);
    gap(feature,13);LinearLayout controls=row();controls.setGravity(Gravity.CENTER);feature.addView(controls);
    TextView prev=txt("◀|",21,white,true);controls.addView(prev,lp(58,48));prev.setGravity(Gravity.CENTER);prev.setOnClickListener(v->playAt(Math.max(0,current-1)));
    playBtn=txt("▶",24,bg,true);playBtn.setGravity(Gravity.CENTER);playBtn.setBackground(grad(0xffb69aff,0xff64e5dc,30));LinearLayout.LayoutParams pp=lp(58,58);pp.setMargins(dp(16),0,dp(16),0);controls.addView(playBtn,pp);playBtn.setOnClickListener(v->toggle());
    TextView next=txt("|▶",21,white,true);next.setGravity(Gravity.CENTER);controls.addView(next,lp(58,48));next.setOnClickListener(v->playAt(Math.min(songs.size()-1,current+1)));
    LinearLayout lib=row();pad(lib,22,18,22,9);root.addView(lib);LinearLayout title=col();lib.addView(title,new LinearLayout.LayoutParams(0,-2,1));title.addView(txt("Your library",22,white,true));title.addView(txt("ON-DEVICE MUSIC",9,muted,true));count=txt("Scanning songs…",11,cyan,true);lib.addView(count);
    list=col();pad(list,18,4,18,24);root.addView(list);
    TextView footer=txt("MADE FOR THE WAY YOU FEEL  •  BEATFLOW",9,0xff707b9e,true);footer.setGravity(Gravity.CENTER);pad(footer,0,18,0,24);root.addView(footer);
  }
  void loadSongs(){
    songs.clear();Uri uri=MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;String[] proj={MediaStore.Audio.Media._ID,MediaStore.Audio.Media.TITLE,MediaStore.Audio.Media.ARTIST};String sel=MediaStore.Audio.Media.IS_MUSIC+" != 0";
    try(Cursor c=getContentResolver().query(uri,proj,sel,null,MediaStore.Audio.Media.TITLE+" COLLATE NOCASE ASC")){if(c!=null)while(c.moveToNext())songs.add(new Song(c.getLong(0),c.getString(1),c.getString(2)));}catch(Exception e){}
    count.setText(songs.size()+" TRACKS");list.removeAllViews();
    if(songs.isEmpty()){TextView empty=txt("अभी आपके फोन में कोई लोकल म्यूज़िक फ़ाइल नहीं मिली।\nMP3 या दूसरे audio गाने जोड़कर फिर खोलें।",14,muted,false);pad(empty,18,22,18,22);empty.setBackground(shape(panel,20));list.addView(empty,lp(-1,-2));return;}
    for(int i=0;i<songs.size();i++){final int index=i;Song s=songs.get(i);LinearLayout item=row();pad(item,12,11,12,11);item.setBackground(shape(panel,18));LinearLayout.LayoutParams ip=lp(-1,-2);ip.setMargins(0,0,0,dp(9));list.addView(item,ip);
      TextView art=txt(new String[]{"♫","♪","♬","♩"}[i%4],21,white,true);art.setGravity(Gravity.CENTER);art.setBackground(grad(i%2==0?0xff7056cb:0xff197f88,i%2==0?0xff2e5b91:0xff414a85,14));item.addView(art,lp(48,48));
      LinearLayout info=col();LinearLayout.LayoutParams ii=new LinearLayout.LayoutParams(0,-2,1);ii.setMargins(dp(12),0,dp(6),0);item.addView(info,ii);info.addView(txt(s.title,14,white,true));info.addView(txt(s.artist==null||s.artist.equals("<unknown>")?"Unknown artist":s.artist,11,muted,false));
      TextView more=txt("•••",17,muted,true);item.addView(more);item.setOnClickListener(v->playAt(index));
    }
  }
  void playAt(int i){if(i<0||i>=songs.size())return;try{if(player!=null){player.release();player=null;}Song s=songs.get(i);Uri u=ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,s.id);player=new MediaPlayer();player.setDataSource(this,u);player.setOnPreparedListener(mp->{mp.start();playing=true;current=i;updateNow();});player.setOnCompletionListener(mp->playAt((current+1)%songs.size()));player.prepareAsync();nowTitle.setText(s.title);nowArtist.setText(s.artist);playBtn.setText("…");}catch(Exception e){Toast.makeText(this,"यह गाना नहीं चल पाया",Toast.LENGTH_SHORT).show();}}
  void updateNow(){playBtn.setText(playing?"Ⅱ":"▶");nowTitle.setText(songs.get(current).title);nowArtist.setText(songs.get(current).artist);}
  void toggle(){if(player==null){if(!songs.isEmpty())playAt(0);else Toast.makeText(this,"पहले फोन में गाने जोड़ें",Toast.LENGTH_SHORT).show();return;}if(playing){player.pause();playing=false;}else{player.start();playing=true;}updateNow();}
  protected void onDestroy(){if(player!=null){player.release();player=null;}super.onDestroy();}
}
