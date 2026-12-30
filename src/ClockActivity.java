package tr.akbayir.satirsaati;

import android.app.*;
import android.content.*;
import android.os.*;
import android.graphics.*;
import android.text.*;
import android.text.style.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public final class ClockActivity extends Activity {
    private static final Locale TR=new Locale("tr","TR");
    private static final String[] THEMES={"Otomatik (21.00–07.00 gece)","Kâğıt","Gece","Siyah","Kitap sayfası"};
    private static final String[] LIGHT={"Telefon ayarı","Loş","Orta","Aydınlık"};
    private static final float[] VALUES={-1f,.08f,.32f,.65f};
    private SharedPreferences prefs;
    private Shelf shelf;
    private Weather weather;
    private PlacePicker picker;
    private boolean active;
    private Face face;
    private int theme,brightness;
    private final Runnable tick=new Runnable(){
        public void run(){
            weather.refresh(()->{if(active)face.update();});
            face.update();
            face.postDelayed(this,60000-System.currentTimeMillis()%60000+45);
        }
    };
    private final BroadcastReceiver changed=new BroadcastReceiver(){
        public void onReceive(Context c, Intent i){restart();}
    };
    private void restart(){ face.removeCallbacks(tick);tick.run(); }
    private void immersive(){
        getWindow().getDecorView().setSystemUiVisibility(
          View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_LAYOUT_STABLE|
          View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|
          View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_FULLSCREEN);
    }
    private void light(){
        WindowManager.LayoutParams p=getWindow().getAttributes();
        p.screenBrightness=VALUES[brightness];
        getWindow().setAttributes(p);
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getPreferences(MODE_PRIVATE);
        // The new edition opens on the light page even after updating v1.0.
        theme=prefs.getInt("editionTheme",4);
        brightness=prefs.getInt("light",0);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if(Build.VERSION.SDK_INT>=28){
            WindowManager.LayoutParams params=getWindow().getAttributes();
            params.layoutInDisplayCutoutMode=Build.VERSION.SDK_INT>=30
                ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(params);
        }
        if(Build.VERSION.SDK_INT>=29){
            getWindow().getDecorView().setForceDarkAllowed(false);
            getWindow().setNavigationBarContrastEnforced(false);
            getWindow().setStatusBarContrastEnforced(false);
        }
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        light();
        immersive();
        try {shelf=new Shelf(getAssets().open("books.txt"),getAssets().open("quotes.txt"));}
        catch(IOException ex){throw new IllegalStateException(ex);}
        weather=new Weather(prefs);
        picker=new PlacePicker(this);
        face=new Face(this);
        if(Build.VERSION.SDK_INT>=29)face.setForceDarkAllowed(false);
        if(Build.VERSION.SDK_INT>=28)face.setOnApplyWindowInsetsListener((v,insets)->{
            DisplayCutout cut=insets.getDisplayCutout();
            face.margin=cut==null ? 0 : Math.max(cut.getSafeInsetLeft(),cut.getSafeInsetRight());
            face.compose(v.getWidth(),v.getHeight());
            v.invalidate();
            return insets;
        });
        setContentView(face);
        face.setOnLongClickListener(v->{
            if(face.page==null){
                info();
            }else if(shelf.options(face.minute).size()>1){
                face.choice++;
                face.update();
            }else{
                Toast.makeText(this,"Bu dakika için tek alıntı var.",Toast.LENGTH_SHORT).show();
            }
            return true;
        });
        face.setOnClickListener(v->settings());
        if(!prefs.getBoolean("seen",false)){
            Toast.makeText(this,"Tema ve parlaklık için ekrana dokun",Toast.LENGTH_LONG).show();
            prefs.edit().putBoolean("seen",true).apply();
        }
    }
    @Override public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)immersive();}
    @Override protected void onResume(){
        super.onResume();
        active=true;
        IntentFilter filter=new IntentFilter(Intent.ACTION_TIME_CHANGED);
        filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        filter.addAction(Intent.ACTION_DATE_CHANGED);
        registerReceiver(changed,filter);
        restart();
    }
    @Override protected void onPause(){
        active=false;
        face.removeCallbacks(tick);
        unregisterReceiver(changed);
        super.onPause();
    }
    @Override protected void onStop(){picker.stop();super.onStop();}
    @Override protected void onDestroy(){picker.close();weather.close();super.onDestroy();}
    @Override public void onRequestPermissionsResult(int id,String[] permissions,int[] results){
        super.onRequestPermissionsResult(id,permissions,results);
        if(id==PlacePicker.REQUEST){
            if(results.length>0&&results[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)picker.locate();
            else Toast.makeText(this,"Konum izni verilmedi. Şehir adıyla arayabilirsin.",Toast.LENGTH_LONG).show();
        }
    }
    void choosePlace(Place place){
        weather.select(place);
        if(active)restart();
        Toast.makeText(this,place.name,Toast.LENGTH_SHORT).show();
    }
    AlertDialog.Builder dialog(){
        return new AlertDialog.Builder(this,face.dark ? android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert);
    }
    private void settings(){
        dialog().setTitle("Satır Saati  ·  1.3").setItems(new String[]{
            "Kitap teması   ·   "+THEMES[theme],"Parlaklık   ·   "+LIGHT[brightness],
            "Konum   ·   "+weather.place.name,"Ekran ve kaynaklar"},
            (d,i)->{
                if(i<2)choose(i==0);
                else if(i==2)picker.show();
                else info();
            }).setNegativeButton("Kapat",null).show();
    }
    private void info(){
        Shelf.Page page=face.page;
        String source=page==null?"Bu dakika için alıntı yok.":page.title+" · "+page.author;
        String report=weather.available(System.currentTimeMillis())?
            "Veri saati "+new SimpleDateFormat("HH:mm",TR).format(new Date(weather.stamp)):
            "Güncel veri bekleniyor";
        dialog().setTitle(page==null?"Piksel saati":"Kitap saati").setMessage(source+"\n\n"+
            shelf.books.size()+" Türkçe kitaptan "+shelf.pages.size()+" alıntı var. Saat ve dakika eşleşince alıntı görünür. Aynı dakikadaki diğer alıntılar için ekrana uzun bas.\n\n"+
            weather.place.name+" · "+report+"\nHava durumu Open-Meteo, yer araması GeoNames verilerini kullanır. Yaklaşık konum yalnızca isteğinle okunur.")
            .setNeutralButton("Open-Meteo",(d,i)->{
                try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://open-meteo.com/")));}
                catch(ActivityNotFoundException ex){Toast.makeText(this,"open-meteo.com",Toast.LENGTH_SHORT).show();}
            }).setPositiveButton("Tamam",null).show();
    }
    private void choose(boolean color){
        dialog().setTitle(color?"Tema":"Uygulama parlaklığı")
            .setSingleChoiceItems(color?THEMES:LIGHT,color?theme:brightness,(d,i)->{
                if(color)theme=i;else brightness=i;
                prefs.edit().putInt("editionTheme",theme).putInt("light",brightness).apply();
                light();face.update();d.dismiss();
            }).setNegativeButton("Vazgeç",null).show();
    }
    private final class Face extends View {
        private final Typeface serif=Typeface.SERIF, bold=Typeface.create(serif,Typeface.BOLD);
        private final Typeface italic=Typeface.create(serif,Typeface.ITALIC);
        private final Typeface sans=Typeface.create("sans-serif-medium",Typeface.NORMAL);
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
        private final TextPaint type=new TextPaint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
        private int bg,ink,muted,accent,minute=-1,choice,margin;
        private boolean dark;
        private Shelf.Page page;
        private String day,clock,date,weekday,temp;
        private int weatherCode;
        private boolean night,stale;
        private final Panel panel=new Panel();
        private StaticLayout body;
        private float side,top,bottom,available,unit,header;
        Face(Context c){super(c);setFocusable(true);setClickable(true);}
        private String format(Calendar cal,String pattern){
            SimpleDateFormat f=new SimpleDateFormat(pattern,TR); f.setTimeZone(cal.getTimeZone());return f.format(cal.getTime());
        }
        void update(){
            Calendar cal=Calendar.getInstance();
            int hour=cal.get(Calendar.HOUR_OF_DAY);
            int now=hour*60+cal.get(Calendar.MINUTE);
            if(now!=minute)choice=0;
            minute=now;
            page=shelf.at(minute,choice);
            day=format(cal,"d MMMM  ·  EEEE").toUpperCase(TR);
            clock=format(cal,"HH:mm");
            if(page==null){
                body=null; dark=true;
                long millis=cal.getTimeInMillis();
                boolean available=weather.available(millis);
                stale=weather.stale(millis);
                night=available&&!stale?!weather.daylight:hour<7||hour>=19;
                weatherCode=available?weather.code:-1;

                temp=available?weather.temp+"°C":"--°C";
                date=cal.get(Calendar.DAY_OF_MONTH)+" "+format(cal,"MMMM").substring(0,3).toUpperCase(TR);
                weekday=format(cal,"EEEE").toUpperCase(TR);
                setContentDescription(day+", "+clock+". "+weather.place.name+", "+(stale?"son veri ":"")+
                    (available?temp+" ":"")+Pixel.condition(weatherCode,night)+". Ayarlar için dokun.");
                invalidate();
                return;
            }
            dark=theme==2||theme==3||(theme==0&&(hour>=21||hour<7));
            bg=theme==4?0xfffbf6ea:theme==3?0xff000000:dark?0xff101b2b:0xfff7f1e4;
            ink=theme==4?0xff211f1a:dark?0xffe6e1d8:0xff24241f;
            muted=theme==4?0xff5c5449:dark?0xffafbac7:0xff635e54;
            accent=theme==4?0xff772e1e:dark?0xffffbd94:0xff8e341f;
            setContentDescription(day+", "+clock+". "+page.text+" "+page.title+", "+page.author+". Ayarlar için dokun.");
            compose(getWidth(),getHeight());
            invalidate();
        }
        @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){compose(w,h);}
        private StaticLayout layout(CharSequence text,int width,int size){
            type.setTextSize(size);
            return StaticLayout.Builder.obtain(text,0,text.length(),type,width)
              .setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(false)
              .setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY)
              .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE)
              .setLineSpacing(0,1.09f).build();
        }
        private void compose(int w,int h){
            if(w<1||h<1||page==null)return;
            unit=Math.min(h,w*.65f);
            side=Math.max(w*.064f,margin+unit*.036f);
            available=w-2*side;
            header=h*.16f;
            top=header+.042f*unit;
            bottom=h-.235f*unit;
            int width=Math.max(1,(int)available);
            SpannableString txt=new SpannableString(page.text);
            txt.setSpan(new StyleSpan(Typeface.BOLD),page.start,page.end,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            txt.setSpan(new ForegroundColorSpan(accent),page.start,page.end,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            type.setTypeface(serif);type.setColor(ink);
            int lo=1,hi=(int)(unit*.132f);
            while(lo<hi){
                int test=(lo+hi+1)/2;
                StaticLayout l=layout(txt,width,test);
                boolean fits=l.getHeight()<=bottom-top;
                for(int i=0;i<l.getLineCount()&&fits;i++)fits=l.getLineWidth(i)<=width+.5f;
                if(fits)lo=test;else hi=test-1;
            }
            body=layout(txt,width,lo);
            // Avoid leaving a very short last line at the end of a paragraph.
            int count=body.getLineCount();
            if(count>2&&body.getLineWidth(count-1)<width*.24f){
                for(int i=lo-1;i>=lo*.91f;i--){
                    StaticLayout alt=layout(txt,width,i);
                    if(alt.getLineCount()<count){lo=i;break;}
                }
                body=layout(txt,width,lo);
            }
        }
        private void label(Canvas c,String text,float x,float base,Typeface font,int col,float size,float max,float track,boolean right){
            paint.setStyle(Paint.Style.FILL);paint.setColor(col);
            paint.setTextAlign(right?Paint.Align.RIGHT:Paint.Align.LEFT);paint.setTypeface(font);
            paint.setLetterSpacing(track);paint.setTextSize(size);
            float width=paint.measureText(text);
            if(width>max)paint.setTextSize(size*max/width);
            c.drawText(text,x,base,paint);
        }
        private void book(Canvas c,float right,float base,float size){
            c.save(); c.translate(right-size,base-size*.75f);c.scale(size/60,size/60);
            paint.setColor(muted);paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.7f);paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeCap(Paint.Cap.ROUND);
            Path p=new Path();
            p.moveTo(30,12);p.quadTo(20,4,5,5);p.lineTo(5,34);p.quadTo(20,33,30,41);
            p.quadTo(40,33,55,34);p.lineTo(55,5);p.quadTo(40,4,30,12);p.lineTo(30,41);
            p.moveTo(1,10);p.lineTo(1,39);p.quadTo(20,38,30,43);p.quadTo(40,38,59,39);p.lineTo(59,10);
            c.drawPath(p,paint);
            paint.setStyle(Paint.Style.FILL);paint.setColor(accent);p.reset();
            p.moveTo(39,6);p.lineTo(46,4);p.lineTo(46,23);p.lineTo(42.5f,20);p.lineTo(39,25);p.close();
            c.drawPath(p,paint);c.restore();
        }
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);
            if(page==null && clock!=null){
                panel.draw(c,getWidth(),getHeight(),margin,clock,date,weekday,weather.place,temp,weatherCode,night,stale);
                if(active)postInvalidateDelayed(125);
                return;
            }
            c.drawColor(bg);if(body==null)return;
            float w=getWidth(),h=getHeight(),right=w-side;
            c.save();
            c.translate(((minute*3)%7-3)*unit*.0025f,((minute*7)%11-5)*unit*.0015f);
            label(c,day,side,header-unit*.065f,sans,muted,unit*.044f,available*.45f,.085f,false);
            label(c,clock,right,header-unit*.046f,bold,ink,unit*.097f,available*.32f,0,true);
            paint.setColor(muted);paint.setAlpha(93);paint.setStrokeWidth(Math.max(1f,unit*.0023f));
            if(theme==4){
                float mid=w*.5f, radius=unit*.008f;
                c.drawLine(side,header,mid-3*radius,header,paint);
                c.drawLine(mid+3*radius,header,right,header,paint);
                c.save(); c.rotate(45f,mid,header); paint.setColor(accent);
                c.drawRect(mid-radius,header-radius,mid+radius,header+radius,paint); c.restore();
            }else c.drawLine(side,header,right,header,paint);
            c.save(); c.translate(side,top+(bottom-top-body.getHeight())*.5f);body.draw(c);c.restore();
            paint.setColor(accent);paint.setStrokeWidth(unit*.005f);
            c.drawLine(side,bottom+unit*.024f,side+unit*.112f,bottom+unit*.024f,paint);
            label(c,page.title,side,h-unit*.116f,italic,ink,unit*.065f,available-unit*.21f,0,false);
            label(c,page.author,side,h-unit*.046f,sans,muted,unit*.046f,available-unit*.21f,.03f,false);
            book(c,right,h-unit*.052f,unit*.137f);
            c.restore();
        }
    }
}
