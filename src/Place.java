package tr.akbayir.satirsaati;

import java.text.Normalizer;
import java.util.Locale;

final class Place {
    enum Scene { FIELDS, BOSPHORUS, CAPITAL, AEGEAN, ULUDAG, BALLOONS, MARINA, HIGHLANDS,
        CANALS, PARIS, LONDON, TOKYO, CITY }
    private static final Locale TR=new Locale("tr","TR");
    final String name, label;
    final double lat,lon;
    final Scene scene;
    final int seed;
    private final int radius;
    static final Place[] PICKS={
        new Place("Çatalca",41.14,28.46,Scene.FIELDS,21),
        new Place("İstanbul",41.01,28.98,Scene.BOSPHORUS,46),
        new Place("Ankara",39.93,32.86,Scene.CAPITAL,36),
        new Place("İzmir",38.42,27.14,Scene.AEGEAN,45),
        new Place("Bursa",40.19,29.06,Scene.ULUDAG,40),
        new Place("Göreme",38.64,34.83,Scene.BALLOONS,38),
        new Place("Antalya",36.89,30.71,Scene.MARINA,44),
        new Place("Rize",41.02,40.52,Scene.HIGHLANDS,48),
        new Place("Amsterdam",52.37,4.90,Scene.CANALS,22),
        new Place("Paris",48.86,2.35,Scene.PARIS,32),
        new Place("Londra",51.51,-0.13,Scene.LONDON,35),
        new Place("Tokyo",35.68,139.69,Scene.TOKYO,47)
    };
    private Place(String name,double lat,double lon,Scene scene,int radius){
        if(!(Math.abs(lat)<=90 && Math.abs(lon)<=180))throw new IllegalArgumentException("coordinates");
        this.name=name.trim();
        this.lat=Math.round(lat*100)/100.0; this.lon=Math.round(lon*100)/100.0;
        this.scene=scene;this.radius=radius;
        seed=(int)Math.round(this.lat*100)*7919+(int)Math.round(this.lon*100);
        label=led(this.name);
    }
    static Place near(double lat,double lon){
        Place nearest=null;
        double best=Double.MAX_VALUE;
        for(Place p:PICKS){
            double x=(lon-p.lon)*Math.cos(Math.toRadians(lat)),y=lat-p.lat;
            double distance=Math.sqrt(x*x+y*y)*111.2;
            if(distance<=p.radius && distance<best){nearest=p;best=distance;}
        }
        return nearest;
    }
    static Place at(String name,double lat,double lon){
        Place closest=near(lat,lon);
        if(name==null || name.trim().isEmpty())name=closest==null?"Konumum":closest.name;
        return new Place(name,lat,lon,closest==null?Scene.CITY:closest.scene,0);
    }
    // Keep Turkish glyphs, transliterate other Latin accents and skip unsupported scripts.
    static String led(String s){
        StringBuilder out=new StringBuilder();
        String upper=s.toUpperCase(TR);
        for(int i=0;i<upper.length() && out.length()<50;i++){
            char c=upper.charAt(i);
            if("ÇĞİÖŞÜ".indexOf(c)<0)c=Normalizer.normalize(String.valueOf(c),Normalizer.Form.NFD).charAt(0);
            if(c>='A'&&c<='Z'||c>='0'&&c<='9'||c=='-'||"ÇĞİÖŞÜ".indexOf(c)>=0)out.append(c);
            else if(out.length()>0&&out.charAt(out.length()-1)!=' ')out.append(' ');
        }
        String clean=out.toString().trim();
        return clean.isEmpty()?"KONUM":clean;
    }
    String key(){return Double.toString(lat)+","+Double.toString(lon);}
}
