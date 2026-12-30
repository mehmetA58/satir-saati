package tr.akbayir.satirsaati;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.location.*;
import android.os.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.net.URLEncoder;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

final class PlacePicker implements LocationListener {
    static final int REQUEST=19;
    private final ClockActivity owner;
    private final LocationManager manager;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private AlertDialog pending;
    private int generation;
    private boolean locating;
    private final Runnable timeout=()->failed("Konum alınamadı. Şehir veya ilçe adıyla arayabilirsin.");
    PlacePicker(ClockActivity a){
        owner=a;
        manager=(LocationManager)a.getSystemService(Context.LOCATION_SERVICE);
    }
    void show(){
        String[] items=new String[Place.PICKS.length+2];
        items[0]="Şehir veya ilçe ara";
        items[1]="Yaklaşık konumumu kullan";
        for(int i=0;i<Place.PICKS.length;i++)items[i+2]=Place.PICKS[i].name;
        owner.dialog().setTitle("Hava durumu ve silüet").setItems(items,(d,i)->{
            if(i==0)search();
            else if(i==1)owner.dialog().setTitle("Yaklaşık konum")
                .setMessage("Telefonun konumu bir kez okunur. İki ondalığa yuvarlanan koordinatlar hava durumu için Open-Meteo’ya gönderilir. Seçimin telefonda saklanır.")
                .setPositiveButton("Konumu bul",(a,b)->locate()).setNegativeButton("Vazgeç",null).show();
            else owner.choosePlace(Place.PICKS[i-2]);
        }).setNegativeButton("Kapat",null).show();
    }
    private void search(){
        EditText input=new EditText(owner);
        input.setHint("Ör. Eskişehir, Berlin");
        input.setSingleLine();input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        AlertDialog dialog=owner.dialog().setTitle("Şehir veya ilçe ara").setView(input)
            .setPositiveButton("Ara",null).setNegativeButton("Vazgeç",null).show();
        Runnable submit=()->{
            String text=input.getText().toString().trim();
            if(text.length()<2||text.length()>80){input.setError("2 ile 80 karakter gir.");return;}
            dialog.dismiss();lookup(text);
        };
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->submit.run());
        input.setOnEditorActionListener((v,id,e)->{if(id!=EditorInfo.IME_ACTION_SEARCH)return false;submit.run();return true;});
    }
    private void waitFor(String status){
        stop();
        pending=owner.dialog().setMessage(status).setNegativeButton("Vazgeç",(d,i)->stop())
                .setOnCancelListener(d->stop()).show();
    }
    private void lookup(String query){
        waitFor("Konumlar aranıyor…");
        final int id=generation;
        worker.execute(()->{
            List<Place> found=new ArrayList<>();
            List<String> titles=new ArrayList<>();
            try{
                JSONArray results=Weather.get("https://geocoding-api.open-meteo.com/v1/search?name="+
                    URLEncoder.encode(query,"UTF-8")+"&count=12&language=tr&format=json").optJSONArray("results");
                if(results!=null)for(int i=0;i<results.length();i++){
                    JSONObject r=results.getJSONObject(i);
                    String name=r.getString("name"),region=r.optString("admin1",""),country=r.optString("country","");
                    found.add(Place.at(name,r.getDouble("latitude"),r.getDouble("longitude")));
                    titles.add(name+(region.isEmpty()||region.equals(name)?"":" · "+region)+(country.isEmpty()?"":" · "+country));
                }
                main.post(()->{
                    if(id!=generation)return;
                    stop();
                    if(found.isEmpty()){retry("Sonuç bulunamadı. Farklı bir ad dene.");return;}
                    owner.dialog().setTitle("Konum seç").setItems(titles.toArray(new String[0]),
                        (d,i)->owner.choosePlace(found.get(i))).setNegativeButton("Vazgeç",null).show();
                });
            }catch(Exception e){
                main.post(()->{if(id==generation){stop();retry("Arama başarısız. İnternet bağlantını kontrol et.");}});
            }
        });
    }
    private void retry(String why){
        owner.dialog().setMessage(why).setPositiveButton("Yeniden ara",(d,i)->search())
            .setNegativeButton("Kapat",null).show();
    }
    private void failed(String text){
        stop();
        Toast.makeText(owner,text,Toast.LENGTH_LONG).show();
    }
    void locate(){
        if(owner.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED){
            owner.requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION},REQUEST);
            return;
        }
        waitFor("Yaklaşık konum alınıyor…");
        locating=true;
        try{
            String provider=LocationManager.NETWORK_PROVIDER;
            if(manager==null||!manager.isProviderEnabled(provider)){
                if(Build.VERSION.SDK_INT>=31&&manager!=null&&manager.isProviderEnabled("fused"))provider="fused";
                else{failed("Konum servisi kapalı veya kullanılamıyor. Şehir adıyla arayabilirsin.");return;}
            }
            Location cached=manager.getLastKnownLocation(provider);
            if(cached!=null&&SystemClock.elapsedRealtimeNanos()-cached.getElapsedRealtimeNanos()<300000000000L){
                onLocationChanged(cached);return;
            }
            manager.requestSingleUpdate(provider,this,Looper.getMainLooper());
            main.postDelayed(timeout,20000);
        }catch(RuntimeException e){failed("Konum alınamadı. Elle seçim yapabilirsin.");}
    }
    @Override public void onLocationChanged(Location loc){
        if(!locating)return;
        stop();
        Place p=Place.at(null,loc.getLatitude(),loc.getLongitude());
        owner.choosePlace(p);
    }
    @Override public void onStatusChanged(String p,int s,Bundle b){}
    @Override public void onProviderEnabled(String p){}
    @Override public void onProviderDisabled(String p){if(locating)failed("Konum servisi kapalı.");}
    void stop(){
        generation++;
        main.removeCallbacks(timeout);
        if(pending!=null){pending.dismiss();pending=null;}
        if(locating&&manager!=null)try{manager.removeUpdates(this);}catch(RuntimeException ignored){}
        locating=false;
    }
    void close(){stop();worker.shutdownNow();}
}
