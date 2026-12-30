package tr.akbayir.satirsaati;

import java.util.*;

// The display is drawn at one logical pixel per LED, independent of the phone.
final class Pixel {
    static final int W=128,H=60;
    final int[] cells=new int[W*H];
    static final int WHITE=0xfff8f4de, AQUA=0xff62e4db, SUN=0xffffc34d, BLUE=0xff72baff,
        SKY=0xff0c1625, CORAL=0xffff805a, DIM=0xff7299b9, ICE=0xffc4ddff;
    private static final String ABC="0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-:.°/ ";
    // Five columns with the least significant bit at the top.
    private static final String[] FONT={
        "3e4141413e","00427f4000","6251494946","2241494936","1814127f10",
        "2745454539","3e49494932","0101710907","3649494936","264949493e",
        "7e0909097e","7f49494936","3e41414122","7f4141221c","7f49494941","7f09090901",
        "3e4141497a","7f0808087f","00417f4100","2040413f01","7f08142241","7f40404040",
        "7f020c027f","7f0408107f","3e4141413e","7f09090906","3e4151215e","7f09192946",
        "2649494932","01017f0101","3f4040403f","1f2040201f","7f2018207f","6314081463",
        "0708700807","6151494543","0808080808","0000360000","0000400000","0205020000","6010080403","0000000000"};
    private static final int[][] GLYPHS=new int[FONT.length][5];
    static {
        for(int i=0;i<FONT.length;i++)for(int j=0;j<5;j++)
            GLYPHS[i][j]=Integer.parseInt(FONT[i].substring(2*j,2*j+2),16);
    }
    void dot(int x,int y,int col){
        if(x>=0 && y>=0 && x<W && y<H)cells[y*W+x]=col;
    }
    void box(int x,int y,int w,int h,int col){
        for(int i=y;i<y+h;i++)for(int j=x;j<x+w;j++)dot(j,i,col);
    }
    void disk(int cx,int cy,int r,int col){
        for(int y=-r;y<=r;y++)for(int x=-r;x<=r;x++)
            if(x*x+y*y<=r*r+r/2)dot(cx+x,cy+y,col);
    }
    private void glyph(char ch,int x,int y,int scale,int col){
        char k=ch;
        int p="ÇĞİÖŞÜ".indexOf(ch);
        if(p>=0)k="CGIOSU".charAt(p);
        int i=ABC.indexOf(k);
        if(i<0)throw new IllegalArgumentException("Unsupported "+ch);
        for(int a=0;a<5;a++)for(int b=0;b<7;b++)
            if((GLYPHS[i][a]&(1<<b))!=0)box(x+a*scale,y+b*scale,scale,scale,col);
        if(ch=='İ')dot(x+2,y-2,col);
        if(ch=='Ç'||ch=='Ş')dot(x+2,y+7,col);
        if(ch=='Ö'||ch=='Ü'||ch=='Ğ'){dot(x+1,y-2,col);dot(x+3,y-2,col);}
        if(ch=='Ğ')dot(x+2,y-1,col);
    }
    private void word(String s,int cx,int y,int col){
        int x=cx-3*s.length()+1;
        for(int i=0;i<s.length();i++,x+=6)glyph(s.charAt(i),x,y,1,col);
    }
    private void cloud(int x,int y,int shade,int light){
        disk(x-6,y,3,shade);disk(x,y-2,5,shade);disk(x+6,y,3,shade);
        box(x-6,y,13,4,shade);
        disk(x-6,y-1,2,light);disk(x-1,y-3,4,light);disk(x+5,y-1,3,light);
        box(x-6,y-1,12,3,light);
    }
    static String condition(int c,boolean night){
        if(c<0)return "VERİ YOK";
        if(c==0)return night?"AÇIK":"GÜNEŞLİ";
        if(c<=2)return "PARÇALI";
        if(c==3)return "BULUTLU";
        if(c<=48)return "SİSLİ";
        if(c>=95)return "FIRTINA";
        if(c>=71&&c<=77||c==85||c==86)return "KARLI";
        if(c>=80)return "SAĞANAK";
        return "YAĞMUR";
    }
    private void weather(int c,boolean night,int frame){
        int x=90,y=12;
        if(c<0){
            cloud(x,y,0xff486783,DIM);
            box(x-1,7,3,3,SKY);box(x+1,9,2,3,SKY);dot(x,12,SKY);dot(x,14,SKY);
            return;
        }
        if(c<3){
            int a=c==0?x:x-1,b=c==0?y:y-1;
            if(night){
                disk(a,b,7,ICE);disk(a+3,b-3,6,SKY);dot(a+6,b-5,WHITE);dot(a+4,b-1,BLUE);
            }else{
                for(int i=0;i<8;i++){
                    double angle=(frame/6%16)*Math.PI/64+i*Math.PI/4;
                    dot(a+(int)Math.round(Math.cos(angle)*8),b+(int)Math.round(Math.sin(angle)*8),SUN);
                }
                disk(a,b,6,0xffff9131);disk(a,b-1,5,SUN);box(a-3,b-4,4,1,WHITE);
            }
        }
        if(c==0)return;
        boolean wet=c>=50;
        int xx=x+(c<3?1:-1)+(int)Math.round(Math.sin(frame*.09));
        cloud(xx,wet?10:14,c<=3?DIM:0xff456e9b,c<=3?ICE:0xff99b7d9);
        if(c==45||c==48)for(int i=0;i<3;i++)box(x-9+((frame/6+i*7)%5),17+i*2,16,1,DIM);
        if(!wet)return;
        boolean snow=c>=71&&c<=77||c==85||c==86;
        for(int i=0;i<5;i++){
            int r=((snow?frame/2:frame)+i*3)%8;
            int u=x-8+i*4+(snow?(r+i)%3:-r/3);
            box(u,15+r%6,1,snow?1:2,snow?WHITE:BLUE);
        }
        if(c>=95&&frame%24<9)for(int i=0;i<8;i++)box(x+1-i/2+(i>=4?2:0),13+i,3,1,SUN);
    }
    void shore(int t,boolean night){
        int water=night?0xff102c49:0xff123854, line=night?0xff4968ad:0xff478fac;
        for(int i=0;i<32;i++){
            int x=i*4,h=1+(i*31+i*i*7)%5;
            box(x,53-h,4,h,0xff203b58);
            if(i%3!=0)dot(x+1,54-h,night?SUN:BLUE);
        }
        // Domes, minarets and Galata tower.
        int roof=night?0xff776eb2:0xff439eb2;
        disk(16,51,6,roof);disk(9,52,3,line);disk(23,52,3,line);
        box(16,43,1,4,SUN);box(9,50,15,4,0xff284c76);
        for(int x=10;x<24;x+=3)box(x,51,1,2,SUN);
        for(int x:new int[]{5,27}){
            box(x,44,2,10,line);box(x-1,46,4,1,ICE);box(x,41,1,3,SUN);
        }
        box(37,45,6,9,line);box(36,45,8,2,0xffce805b);
        for(int j=0;j<4;j++)box(39-j,41+j,2+2*j,1,0xff6990cb);
        box(39,39,1,2,SUN);
        for(int j=37;j<=42;j+=2)dot(j,45,WHITE);
        box(39,49,2,2,SUN);
        for(int x=61;x<=127;x++){
            double a=(x-94)/18.0;
            int y=x<76?42+(76-x)/3:x>112?42+(x-112)/3:(int)Math.round(48-6*a*a);
            if(x%3==1)box(x,y,1,50-y,0xff264664);
            dot(x,y,line);dot(x,50,x%4==0?SUN:0xff446796);
        }
        for(int x:new int[]{76,112}){
            box(x-1,41,2,13,line);box(x-1,40,2,1,t%20<12?CORAL:0xff763d46);
        }
        box(0,54,W,6,water);
        for(int i=0;i<42;i++){
            int x=(i*43+t/(3+i%4))%W;
            box(x,54+(i*7)%6,1+i%4,1,i%8==0?0xffbe805e:i%3==1?line:0xff225074);
        }
        int boat=t/3%150-12;
        box(boat,53,12,2,ICE);box(boat+1,55,9,1,CORAL);box(boat+2,51,7,2,WHITE);
        box(boat+4,49,2,2,CORAL);dot(boat+4-t/4%3,48-t/6%2,DIM);
        for(int x=3;x<=7;x+=2)dot(boat+x,52,SKY);
        box(boat-4,56,5,1,BLUE);
    }
    private final Skyline landscape=new Skyline(this);
    private void placeName(String label,int frame){
        if(label.length()<=8){word(label,103,32,0xff91b6d1);return;}
        int span=label.length()*6-48;
        int offset=Math.max(0,Math.min(span,(frame/2)%(span+36)-16));
        for(int i=0;i<label.length();i++){
            int x=80+i*6-offset;
            if(x>=75&&x<128)glyph(label.charAt(i),x,32,1,0xff91b6d1);
        }
        box(75,30,5,10,SKY);
    }
    void render(String clock,String date,String weekday,Place city,String temp,int code,boolean night,boolean stale,int frame){
        Arrays.fill(cells,SKY);
        int t=frame%1000000;
        for(int i=0;i<18;i++){
            int xx=(i*73+5)%128,yy=39+i%9;
            dot(xx,yy,(i*7+t/4)%11==0?WHITE:0xff2a4968);
        }
        landscape.draw(city,t,night,code);
        int dx=t/96%3-3;
        for(int i=0;i<4;i++)glyph(clock.charAt(i<2?i:i+1),5+dx+i*18+(i>1?6:0),5,3,i<2?WHITE:AQUA);
        int pulse=t%8<4?CORAL:0xff9c514c;
        box(40+dx,10,3,3,pulse);box(40+dx,18,3,3,pulse);
        word(date,20,31,WHITE);
        box(43,33,2,2,CORAL);
        word(weekday.substring(0,3),61,31,AQUA);
        weather(code,night,t);
        int col=stale?CORAL:SUN;
        int n=temp.length()-2;
        int x=n==3?101:n==2?103:106;
        for(int i=0;i<n;i++){
            char ch=temp.charAt(i);
            if(ch=='-'){box(x,13,3,1,col);x+=4;}
            else{glyph(ch,x,10,1,col);x+=6;}
        }
        glyph('°',x,10,1,col);
        glyph('C',x+4,10,1,col);
        word(stale?"SON VERİ":condition(code,night),103,22,stale?CORAL:ICE);
        placeName(city.label,t);
    }
}
