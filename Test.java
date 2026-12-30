package tr.akbayir.satirsaati;
import java.io.*;
import java.util.*;
public class Test {
 static String time(int t){return String.format(Locale.ROOT,"%02d:%02d",t/60,t%60);}
 static void require(boolean v,String message){if(!v)throw new AssertionError(message);}
 public static void main(String[] args)throws Exception{
    Shelf s=new Shelf(new FileInputStream("assets/books.txt"),new FileInputStream("assets/quotes.txt"));
    Set<String> texts=new HashSet<>(), works=new HashSet<>(), authors=new HashSet<>();
    for(Shelf.Page p:s.pages){
        require(texts.add(p.text)&&!p.text.substring(p.start,p.end).trim().isEmpty(),p.text);
        works.add(p.title);authors.add(p.author);
    }
    require(works.size()==s.books.size(),"Unreferenced book");
    int exact=0,options=0;
    try(PrintWriter out=new PrintWriter(new OutputStreamWriter(new FileOutputStream("Dakikalar.csv"),"UTF-8"))){
        out.println("\ufeffSaat;Ekran;Kitap;Yazar;Alıntı sayısı");
        for(int t=0;t<1440;t++){
            Shelf.Page first=s.at(t,0);
            List<Shelf.Page> choices=s.options(t);
            int expected=0;
            for(Shelf.Page p:s.pages)if(t==p.minute||(!p.strict&&Math.abs(p.minute-t)==720)){
                expected++; require(choices.contains(p),time(t));
            }
            require(choices.size()==expected&&(first==null)==(expected==0),time(t));
            if(first!=null){
                exact++; if(expected>1)options++;
                for(int j=0;j<=expected;j++)require(s.at(t,j)==choices.get(j%expected),time(t));
            }
            out.println(time(t)+";"+(first==null?"Piksel;;;0":"Author Clock;"+first.title+";"+first.author+";"+expected));
        }
        require(!out.checkError(),"CSV");
    }
    require(s.at(1439,0)==null&&s.at(0,0)!=null&&s.at(1,0)==null,"midnight");
    require(s.at(13*60+20,0)!=null&&s.at(13*60+21,0)==null,"fallback");
    require(s.at(11*60+14,0)!=null&&s.at(23*60+14,0)==null,"24 hour");
    Pixel panel=new Pixel();
    for(int i=0;i<1440;i++){
        int code=new int[]{-1,0,1,2,3,45,48,53,65,71,80,85,95,99}[i%14];
        panel.render(time(i),new String[]{"30 ARA","1 ŞUB","23 AĞU","3 EYL","12 OCA","14 TEM","23 NİS"}[i%7],
            new String[]{"PAZARTESİ","SALI","ÇARŞAMBA","PERŞEMBE","CUMA","CUMARTESİ","PAZAR"}[i%7],
            Place.PICKS[i%Place.PICKS.length],code<0?"--°C":"-14°C",code,i%3==0,i%5==1,i);
    }
    Set<Integer> scenes=new HashSet<>();
    List<Place> samples=new ArrayList<>(Arrays.asList(Place.PICKS));
    samples.add(Place.at("Eskişehir",39.77,30.52));
    int frames=0;
    int[] codes={-1,0,1,2,3,45,48,51,53,55,56,57,61,63,65,66,67,71,73,75,77,80,81,82,85,86,95,96,99};
    for(Place p:samples){
        require(Place.at(p.name,p.lat,p.lon).scene==p.scene,p.name);
        panel.render("16:19","30 ARA","ÇARŞAMBA",p,"10°C",0,false,false,75);
        require(scenes.add(Arrays.hashCode(Arrays.copyOfRange(panel.cells,40*128,panel.cells.length))),p.name);
        for(int code:codes)for(boolean night:new boolean[]{false,true}){
            for(int t:new int[]{0,7,23,88,147,542,999999}){
                panel.render("00:01","3 OCA","CUMA",p,code<0?"--°C":"-20°C",code,night,t==147,t);
                for(int rgb:panel.cells)require((rgb>>>24)==255,"opaque");
                frames++;
            }
        }
    }
    require(Place.at("Kadıköy",40.99,29.03).scene==Place.Scene.BOSPHORUS,"Kadıköy");
    require(Place.at("Çatalca",41.14,28.46).scene==Place.Scene.FIELDS,"Çatalca");
    require(Place.at("Berlin",52.52,13.4).scene==Place.Scene.CITY,"fallback");
    require(!Place.PICKS[0].key().equals(Place.PICKS[1].key()),"weather cache");
    require(Place.at(null,41.143,28.463).key().equals("41.14,28.46"),"rounding");
    for(String name:new String[]{"Afyonkarahisar","São Paulo","東京","Łódź","İÇEL","Bad Homburg vor der Höhe"}){
        for(int f=0;f<200;f+=7)panel.render("13:21","1 OCA","CUMA",Place.at(name,0,0),"12°C",1,false,false,f);
    }
    require(Pixel.condition(0,true).equals("AÇIK") && Pixel.condition(0,false).equals("GÜNEŞLİ"),"day/night");
    require(Pixel.condition(85,false).equals("KARLI") && Pixel.condition(99,false).equals("FIRTINA"),"precipitation");
    System.out.println("Scenes="+scenes.size()+", weather cases="+codes.length+", sampled frames="+frames);
    System.out.println("1440/1440; books="+works.size()+", authors="+authors.size()+", quotes="+texts.size()+", exact="+exact+", alternatives="+options+", pixel="+(1440-exact));
 }
}
