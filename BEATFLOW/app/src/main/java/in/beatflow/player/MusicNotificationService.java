package in.beatflow.player;

import android.app.*;
import android.content.*;
import android.graphics.BitmapFactory;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.IBinder;
import android.os.SystemClock;

public class MusicNotificationService extends Service {
  public static final String ACTION_UPDATE="in.beatflow.player.UPDATE";
  public static final String ACTION_PLAY="in.beatflow.player.PLAY";
  public static final String ACTION_PAUSE="in.beatflow.player.PAUSE";
  public static final String ACTION_NEXT="in.beatflow.player.NEXT";
  public static final String ACTION_PREV="in.beatflow.player.PREV";
  static final String CHANNEL="beatflow_playback";
  static final int NOTIFICATION_ID=41;
  MediaSession session;
  String title="MUSIC HAVEN", artist="Music player";
  boolean playing=false;
  String ui(String english,String hindi){return "hi".equals(getSharedPreferences("beatflow",0).getString("language","en"))?hindi:english;}

  @Override public void onCreate(){
    super.onCreate();
    if(Build.VERSION.SDK_INT>=26){
      NotificationChannel ch=new NotificationChannel(CHANNEL,ui("Music playback","म्यूज़िक प्लेबैक"),NotificationManager.IMPORTANCE_LOW);
      ch.setDescription(ui("Playback controls for MUSIC HAVEN","MUSIC HAVEN के प्लेबैक कंट्रोल"));
      ch.setShowBadge(false);
      ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
    }
    session=new MediaSession(this,"MUSIC HAVEN");
    session.setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS|MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS);
    session.setCallback(new MediaSession.Callback(){
      @Override public void onPlay(){control(ACTION_PLAY);}
      @Override public void onPause(){control(ACTION_PAUSE);}
      @Override public void onSkipToNext(){control(ACTION_NEXT);}
      @Override public void onSkipToPrevious(){control(ACTION_PREV);}
    });
    session.setActive(true);
  }

  void control(String action){
    MainActivity host=MainActivity.instance;
    if(host==null)return;
    if(ACTION_PLAY.equals(action))host.notificationPlay();
    else if(ACTION_PAUSE.equals(action))host.notificationPause();
    else if(ACTION_NEXT.equals(action))host.notificationNext();
    else if(ACTION_PREV.equals(action))host.notificationPrevious();
  }

  @Override public int onStartCommand(Intent intent,int flags,int startId){
    if(intent!=null){
      String action=intent.getAction();
      if(ACTION_PLAY.equals(action)||ACTION_PAUSE.equals(action)||ACTION_NEXT.equals(action)||ACTION_PREV.equals(action)){
        control(action);
      }
      if(intent.hasExtra("title"))title=intent.getStringExtra("title");
      if(intent.hasExtra("artist"))artist=intent.getStringExtra("artist");
      if(intent.hasExtra("playing"))playing=intent.getBooleanExtra("playing",false);
    }
    publish();
    return START_STICKY;
  }

  void publish(){
    if(session==null)return;
    long actions=PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_SKIP_TO_NEXT|PlaybackState.ACTION_SKIP_TO_PREVIOUS;
    session.setMetadata(new android.media.MediaMetadata.Builder()
      .putString(android.media.MediaMetadata.METADATA_KEY_TITLE,title)
      .putString(android.media.MediaMetadata.METADATA_KEY_ARTIST,artist)
      .putString(android.media.MediaMetadata.METADATA_KEY_ALBUM,"MUSIC HAVEN").build());
    session.setPlaybackState(new PlaybackState.Builder().setActions(actions)
      .setState(playing?PlaybackState.STATE_PLAYING:PlaybackState.STATE_PAUSED,0,playing?1f:0f,SystemClock.elapsedRealtime()).build());

    Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,CHANNEL):new Notification.Builder(this);
    b.setSmallIcon(android.R.drawable.ic_media_play)
      .setContentTitle(title).setContentText(artist)
      .setSubText("MUSIC HAVEN").setShowWhen(false).setOngoing(playing)
      .setVisibility(Notification.VISIBILITY_PUBLIC)
      .setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE))
      .addAction(action(android.R.drawable.ic_media_previous,ui("Previous","पिछला"),ACTION_PREV,1))
      .addAction(action(playing?android.R.drawable.ic_media_pause:android.R.drawable.ic_media_play,playing?ui("Pause","रोकें"):ui("Play","चलाएँ"),playing?ACTION_PAUSE:ACTION_PLAY,2))
      .addAction(action(android.R.drawable.ic_media_next,ui("Next","अगला"),ACTION_NEXT,3));
    if(Build.VERSION.SDK_INT>=21)b.setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0,1,2));
    startForeground(NOTIFICATION_ID,b.build());
  }

  Notification.Action action(int icon,String label,String action,int request){
    Intent i=new Intent(this,MusicNotificationService.class).setAction(action);
    PendingIntent p=PendingIntent.getService(this,request,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    return new Notification.Action.Builder(icon,label,p).build();
  }

  @Override public void onTaskRemoved(Intent rootIntent){super.onTaskRemoved(rootIntent);MainActivity host=MainActivity.instance;if(host!=null)host.stopPlaybackForTaskRemoval();stopForeground(true);stopSelf();}
  @Override public void onDestroy(){if(session!=null){session.setActive(false);session.release();}super.onDestroy();}
  @Override public IBinder onBind(Intent intent){return null;}
}