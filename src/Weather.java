package tr.akbayir.satirsaati;

import android.content.SharedPreferences;
import android.os.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import org.json.JSONObject;

final class Weather {
    private static final long MINUTE=60000L;
    private final SharedPreferences prefs;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService pool=Executors.newFixedThreadPool(2);
    private long retryAt;
    private int token;
    private Future<?> job;
    Place place;
    int code,temp;
    boolean daylight;
    long stamp;

    Weather(SharedPreferences prefs){
        this.prefs=prefs;
        Place previous=Place.PICKS[prefs.getInt("city",1)==0?0:1];
        try{
            if(prefs.contains("placeName"))previous=Place.at(prefs.getString("placeName",null),
                prefs.getInt("lat100",0)/100.0,prefs.getInt("lon100",0)/100.0);
        }catch(IllegalArgumentException ignored){}
        select(previous);
    }
    void select(Place next){
        token++;
        if(job!=null)job.cancel(true);
        job=null; retryAt=0;
        place=next;
        boolean same=place.key().equals(prefs.getString("weatherAt",""));
        stamp=same?prefs.getLong("time",0):0;
        code=same?prefs.getInt("code",-1):-1;
        temp=same?prefs.getInt("temp",0):0;
        daylight=prefs.getBoolean("day",true);
        prefs.edit().putString("placeName",next.name)
            .putInt("lat100",(int)Math.round(next.lat*100)).putInt("lon100",(int)Math.round(next.lon*100))
            .putString("weatherAt",next.key()).putLong("time",stamp).putInt("code",code).putInt("temp",temp).apply();
    }
    boolean available(long now){return code>=0 && now-stamp>=-5*MINUTE && now-stamp<180*MINUTE;}
    boolean stale(long now){return available(now)&&now-stamp>=35*MINUTE;}
    void refresh(Runnable changed){
        long now=System.currentTimeMillis();
        if(job!=null || SystemClock.elapsedRealtime()<retryAt || pool.isShutdown())return;
        if(available(now)&&now-stamp<15*MINUTE)return;
        final Place target=place;
        final int request=++token;
        job=pool.submit(()->{
            try{
                JSONObject value=get("https://api.open-meteo.com/v1/forecast?latitude="+target.lat+
                    "&longitude="+target.lon+"&current=temperature_2m,weather_code,is_day&timeformat=unixtime").getJSONObject("current");
                final long when=value.getLong("time")*1000L;
                final int w=value.getInt("weather_code"), day=value.getInt("is_day");
                double raw=value.getDouble("temperature_2m");
                final int temperature=(int)Math.round(raw);
                if(w<0||w>99||day<0||day>1||!(raw>=-90&&raw<=70)||when<=0)throw new IOException();
                main.post(()->{
                    if(request!=token)return;
                    stamp=when;temp=temperature;code=w;daylight=day==1;
                    prefs.edit().putInt("temp",temp).putInt("code",w).putLong("time",when)
                            .putBoolean("day",daylight).apply();
                    finish(changed);
                });
            }catch(Exception e){
                main.post(()->{if(request==token)finish(changed);});
            }
        });
    }
    private void finish(Runnable changed){
        job=null;retryAt=SystemClock.elapsedRealtime()+3*MINUTE;
        changed.run();
    }
    static JSONObject get(String endpoint)throws Exception{
        HttpURLConnection conn=(HttpURLConnection)new URL(endpoint).openConnection();
        try{
            conn.setConnectTimeout(12000);conn.setReadTimeout(15000);conn.setUseCaches(false);
            conn.setInstanceFollowRedirects(false);
            if(conn.getResponseCode()!=200)throw new IOException();
            try(BufferedReader in=new BufferedReader(new InputStreamReader(conn.getInputStream(),"UTF-8"))){
                StringBuilder data=new StringBuilder();String line;
                while((line=in.readLine())!=null){
                    if(line.length()+data.length()>65536)throw new IOException();
                    data.append(line);
                }
                return new JSONObject(data.toString());
            }
        }finally{conn.disconnect();}
    }
    void close(){token++;pool.shutdownNow();main.removeCallbacksAndMessages(null);}
}
