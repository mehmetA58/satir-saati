package tr.akbayir.satirsaati;

import static tr.akbayir.satirsaati.Pixel.*;

// All landscape primitives fit below the place label, on rows 40–59.
final class Skyline {
    private final Pixel p;
    private int t,stone,shade,light,leaf;
    private static final int ROOF=0xffce6248, DARK=0xff17263f, GOLD=0xffef9c54;
    Skyline(Pixel p){this.p=p;}
    private void dot(int x,int y,int c){p.dot(x,y,c);}
    private void box(int x,int y,int w,int h,int c){p.box(x,y,w,h,c);}
    private void triangle(int x,int y,int w,int h,int c){
        for(int j=0;j<h;j++){int r=(j+1)*w/h;box(x-r,y+j,2*r+1,1,c);}
    }
    private void hills(int shift,int base,int height,int color){
        for(int x=0;x<W;x++){
            int y=base-(int)(height*(1+Math.sin((x+shift)*.102))*.5);
            box(x,y,1,60-y,color);
        }
    }
    private void sea(){
        box(0,54,W,6,0xff10334d);
        for(int i=0;i<34;i++)box((i*37+t/(3+i%3))%W,54+i%6,i%3+1,1,i%9==0?GOLD:stone);
    }
    private void boat(){
        int x=t/3%152-12;
        box(x,55,10,1,CORAL);box(x+1,56,8,1,WHITE);box(x+4,47,1,8,WHITE);
        for(int j=0;j<6;j++)box(x+5,48+j,1+j*2/3,1,ICE);
        box(x-4,57,6,1,BLUE);
    }
    private void hill(int x,int base,int w,int h,boolean snow){
        triangle(x,base-h,w,h,shade);
        for(int j=0;j<h;j++)box(x,base-h+j,w*(j+1)/h+1,1,stone);
        if(snow)triangle(x,base-h,w/3,Math.max(3,h/3),ICE);
    }
    private void tree(int x,int base,int h){
        box(x,base-h,1,h,GOLD);triangle(x,base-h,2,h-2,leaf);
    }
    private void windows(int x,int y,int width,int height){
        for(int j=y;j<y+height;j+=3)for(int i=x;i<x+width;i+=3)
            dot(i,j,((i*7+j*5+t/38)%7)<2?DARK:light);
    }
    private void house(int x,int y,int color){
        box(x,y,8,54-y,color);triangle(x+3,y-4,5,5,ROOF);
        windows(x+2,y+2,5,54-y-2);
    }
    private void wind(int x,int y,int r){
        box(x,y,1,56-y,ICE);
        for(int b=0;b<3;b++){
            double angle=t*.065+b*Math.PI*2/3;
            for(int j=1;j<=r;j++)dot(x+(int)Math.round(Math.cos(angle)*j),y+(int)Math.round(Math.sin(angle)*j),WHITE);
        }
        dot(x,y,CORAL);
    }
    private void tower(int x,int top){
        box(x-2,top,5,54-top,stone);
        triangle(x,top-3,3,4,ROOF);
        box(x-3,top+5,7,1,GOLD);box(x-1,top+1,3,3,WHITE);
        dot(x,top+2,DARK);box(x-1,top+7,3,54-top-7,shade);
    }
    private void palm(int x){
        box(x,47,1,7,GOLD);
        for(int i=-5;i<=5;i++)dot(x+i,46+i*i/10,leaf);
        for(int i=-3;i<=3;i++)dot(x+i,46-Math.abs(i),AQUA);
    }
    private void balloon(int x,int y,int col){
        p.disk(x,y,4,col);box(x-1,y-4,3,8,WHITE);
        box(x-2,y+3,5,2,col);dot(x,y+5,SUN);box(x-1,y+6,3,1,GOLD);
    }
    private void tram(){
        int x=128-t/2%156;
        box(x,54,23,4,ROOF);box(x,53,23,1,WHITE);
        for(int i=1;i<22;i+=3)box(x+i,54,2,2,ICE);
        box(x-1,56,2,1,SUN);dot(x+3,58,DARK);dot(x+19,58,DARK);
    }
    private void city(int seed){
        for(int x=0;x<128;){
            seed=seed*1664525+1013904223;
            int w=4+(seed>>>29),h=4+((seed>>>18)%10);
            box(x,54-h,w, h, (seed&1)==0?shade:stone);
            windows(x+1,55-h,w-2,h-1);
            if(h>11){box(x+1,52-h,1,2,stone);dot(x+1,51-h,CORAL);}
            x+=w+1;
        }
    }
    void draw(Place place,int frame,boolean night,int code){
        t=frame;
        stone=night?0xff5960a0:0xff4096b0;shade=night?0xff323564:0xff245375;
        light=night?SUN:ICE;leaf=night?0xff298479:0xff4aba81;
        if(place.scene==Place.Scene.BOSPHORUS)p.shore(t,night);
        else{
            box(0,54,W,6,DARK);
            switch(place.scene){
                case FIELDS:
                    hills(40,54,7,shade);hills(3,56,5,leaf);hills(39,59,4,0xff237358);
                    wind(14,46,6);wind(33,48,5);wind(47,47,5);
                    house(79,49,GOLD);house(91,48,WHITE);
                    for(int x=102;x<128;x+=6)tree(x,55,7+x%5);
                    for(int j=0;j<22;j++)dot((j*31+t/14)%128,56+j%4,SUN);
                    break;
                case CAPITAL:
                    hills(1,54,5,shade);
                    box(14,44,42,3,GOLD);box(16,47,38,6,DARK);
                    for(int x=16;x<55;x+=4)box(x,47,2,7,WHITE);
                    for(int i=0;i<3;i++)box(13-i*2,53+i,44+i*4,1,GOLD);
                    box(93,40,1,15,ICE);box(92,47,3,8,stone);box(88,44,11,3,stone);box(89,45,9,1,SUN);
                    dot(93,40,t%18<8?CORAL:WHITE);tram();break;
                case AEGEAN:
                    hills(2,55,5,shade);sea();tower(40,43);box(34,53,13,1,GOLD);
                    palm(14);palm(61);palm(106);boat();break;
                case ULUDAG:
                    hill(33,55,35,15,true);hill(76,55,33,11,true);
                    for(int x=0;x<77;x++)dot(x,52-x/7,DIM);
                    int car=t/2%88-6;
                    box(car,53-car/7,7,4,CORAL);box(car+1,54-car/7,5,1,WHITE);
                    for(int x=78;x<128;x+=6)tree(x,56,8+x%6);
                    break;
                case BALLOONS:
                    hills(29,55,6,0xff934e57);hills(0,58,4,0xffc97952);
                    for(int x=7;x<128;x+=13){
                        int y=48+x%6;
                        triangle(x,y,4,57-y,GOLD);triangle(x,y-3,3,4,ROOF);dot(x,54,DARK);
                    }
                    balloon(23,45+(int)(Math.sin(t*.07)*2),CORAL);
                    balloon(67,46+(int)(Math.sin(t*.05)*2),AQUA);
                    balloon(102,44+(int)(Math.sin(t*.06)*2),SUN);break;
                case MARINA:
                    hill(86,54,37,13,false);hill(118,54,24,10,false);sea();
                    for(int x=2;x<48;x+=9)house(x,49+x%3,WHITE);
                    box(29,43,3,11,ROOF);triangle(30,40,2,4,GOLD);box(28,47,5,1,WHITE);
                    palm(57);palm(70);boat();break;
                case HIGHLANDS:
                    hill(19,58,34,16,false);hill(94,58,40,18,true);
                    hills(2,56,6,leaf);hills(32,60,6,0xff225b59);
                    house(60,49,GOLD);
                    for(int i=0;i<5;i++)box(44+i*5,55-i%2,13,1,0xff8cd370);
                    for(int i=0;i<3;i++)box((i*47+t/4)%150-16,45+i,17,1,ICE);
                    break;
                case CANALS:
                    sea();
                    for(int x=1;x<125;x+=10)house(x,45+(x/10)%4,x%3==0?stone:x%3==1?GOLD:shade);
                    for(int x=49;x<78;x++)box(x,51+(x-63)*(x-63)/52,1,2,WHITE);
                    boat();break;
                case PARIS:
                    hills(5,54,4,shade);sea();
                    for(int i=0;i<14;i++){
                        int j=i*i/18;
                        box(63-j,40+i,2,1,GOLD);box(63+j,40+i,2,1,GOLD);
                    }
                    box(59,47,10,1,SUN);box(56,50,16,1,SUN);dot(64,40,t%8<4?WHITE:CORAL);
                    for(int x=0;x<40;x+=10){house(x,49,stone);house(88+x,49,stone);}
                    boat();break;
                case LONDON:
                    sea();tower(19,43);
                    for(int x=25;x<57;x+=4)box(x,48,3,6,stone);
                    box(24,49,35,1,SUN);box(71,50,51,2,ICE);
                    tower(82,46);tower(110,46);box(82,46,28,1,stone);boat();break;
                case TOKYO:
                    hill(87,54,34,14,true);box(83,40,9,2,ICE);
                    for(int i=0;i<15;i++){int w=i*i/30;box(24-w,40+i,2*w+1,1,i%3==0?WHITE:CORAL);}
                    for(int x=40;x<128;x+=8)box(x,51-x%4,6,4+x%4,shade);
                    tram();break;
                default: city(place.seed);tram();
            }
        }
        if(code==45||code==48){
            for(int i=0;i<5;i++)box((t/4+i*29)%153-25,46+i*2,23,1,DIM);
        }else if(code>=50){
            boolean snow=(code>=71&&code<=77)||code==85||code==86;
            for(int i=0;i<(code>=80?38:24);i++){
                int y=(i*13+(snow?t/2:t*2))%20;
                int x=(i*41+(snow?(int)(2*Math.sin((t+i)*.18)):-y/3)+128)%128;
                box(x,40+y,1,snow?1:2,snow?WHITE:BLUE);
            }
        }
    }
}
