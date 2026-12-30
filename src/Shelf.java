package tr.akbayir.satirsaati;

import java.io.*;
import java.util.*;

final class Shelf {
    final Map<String,String[]> books=new LinkedHashMap<>();
    final List<Page> pages=new ArrayList<>();
    private final List<List<Page>> minutes=new ArrayList<>(1440);

    static final class Page {
        final String text,title,author,time;
        final int start,end,minute;
        final boolean strict;
        Page(String[] row,String[] book) {
            if(book==null || row.length!=4 || !row[0].matches("([01][0-9]|2[0-3]):[0-5][0-9]")
                    || !(row[2].equals("12") || row[2].equals("24")))
                throw new IllegalArgumentException(Arrays.toString(row));
            time=row[0];
            minute=Integer.parseInt(time.substring(0,2))*60+Integer.parseInt(time.substring(3));
            title=book[1]; author=book[2]; strict=row[2].equals("24");
            start=row[3].indexOf('*'); end=row[3].lastIndexOf('*')-1;
            text=row[3].replace("*","");
            if(start<0 || end<=start || row[3].length()-text.length()!=2)
                throw new IllegalArgumentException(row[3]);
        }
    }
    Shelf(InputStream titles,InputStream quotes) throws IOException {
        for(int t=0;t<1440;t++)minutes.add(new ArrayList<>());
        try(BufferedReader r=new BufferedReader(new InputStreamReader(titles,"UTF-8"))){
            String s;
            while((s=r.readLine())!=null){
                String[] row=s.split("[|]");
                if(row.length!=3 || books.put(row[0],row)!=null)throw new IOException(s);
            }
        }
        try(BufferedReader r=new BufferedReader(new InputStreamReader(quotes,"UTF-8"))){
            String s;
            while((s=r.readLine())!=null){
                String[] row=s.split("[|]");
                if(row.length!=4)throw new IOException(s);
                Page p=new Page(row,books.get(row[1]));
                pages.add(p);
                minutes.get(p.minute).add(p);
            }
        }
        for(Page p:pages)if(!p.strict)minutes.get((p.minute+720)%1440).add(p);
    }
    List<Page> options(int t){return minutes.get(t);}
    Page at(int t,int choice){
        List<Page> list=options(t);
        return list.isEmpty()?null:list.get(choice%list.size());
    }
}
