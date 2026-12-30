package tr.akbayir.satirsaati;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;

public final class Preview {
    static final Pixel pixels=new Pixel();
    static final int[] weather={2,0,71,0,75,1,0,61,45,2,95,0};
    static final int[] temp={11,15,-1,24,-3,14,27,9,8,12,6,18};
    static final String[] times={"10:23","21:26","16:27","14:33","11:22","08:12","12:51","17:32","09:18","16:18","18:42","22:16"};
    static final Color ink=new Color(0x0b1524), paper=new Color(0xfff3db), aqua=new Color(0x64e7d5),
        accent=new Color(0xff835f), dim=new Color(0x98b3c9);
    static Graphics2D graphics(BufferedImage canvas){
        Graphics2D g=canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }
    static void text(Graphics2D g,Color c,int x,int y,String family,int style,int size,String s){
        g.setColor(c);g.setFont(new Font(family,style,size));g.drawString(s,x,y);
    }
    static void panel(Graphics2D g,int x,int y,int n,int i,int t){
        pixels.render(times[i],"30 ARA","ÇARŞAMBA",Place.PICKS[i],temp[i]+"°C",weather[i],i==1||i==10||i==11,false,t);
        g.setColor(new Color(0x050911));g.fillRect(x,y,128*n,60*n);
        for(int row=0;row<60;row++)for(int col=0;col<128;col++){
            g.setColor(new Color(pixels.cells[row*128+col]));
            g.fillRoundRect(x+n*col,y+n*row,n-1,n-1,n/2,n/2);
        }
    }
    static void gallery()throws Exception{
        BufferedImage img=new BufferedImage(1224,808,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=graphics(img);
        g.setColor(ink);g.fillRect(0,0,1224,808);
        for(int i=0;i<12;i++)panel(g,18+i%3*402,18+i/3*197,3,i,141+i*8);
        g.dispose();ImageIO.write(img,"png",new File("docs/sehirler.png"));
    }
    static void book(Graphics2D g){
        g.setColor(paper);g.fillRect(0,0,640,300);
        Color red=new Color(0x8b3724);
        text(g,ink,34,34,"SansSerif",1,14,"30 ARALIK   ·   ÇARŞAMBA");
        text(g,ink,530,36,"Georgia",1,31,"13:20");
        g.setColor(new Color(0xb8a996));g.drawLine(34,52,604,52);
        text(g,ink,34,125,"Georgia",0,44,"… çünkü saat");
        text(g,red,34,180,"Georgia",1,42,"biri yirmi geçiyordu.");
        g.setColor(red);g.fillRect(34,220,50,3);
        text(g,ink,34,253,"Georgia",2,25,"Kar");
        text(g,ink,34,279,"SansSerif",0,18,"Orhan Pamuk");
    }
    static BufferedImage cover(int frame){
        BufferedImage img=new BufferedImage(1160,480,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=graphics(img);
        g.setPaint(new GradientPaint(0,20,new Color(0x111b30),1100,420,new Color(0x112c3b)));
        g.fillRect(0,0,1160,480);
        g.setColor(new Color(0x224355));
        for(int x=420;x<1160;x+=14)for(int y=6;y<480;y+=14)g.fillRect(x,y,2,2);
        g.setColor(aqua);g.fillRect(54,58,12,12);
        text(g,aqua,82,71,"Monospaced",1,17,"ANDROID    /    1.3");
        text(g,paper,48,196,"Georgia",1,105,"Satır");
        text(g,accent,44,296,"Georgia",2,114,"Saati");
        text(g,paper,55,373,"SansSerif",0,23,"Türkçe kitap alıntıları");
        text(g,paper,55,406,"SansSerif",0,23,"ve hareketli şehirler.");
        g.setColor(new Color(0x385467));g.fillRoundRect(412,61,704,352,48,48);
        g.setColor(new Color(0x070e19));g.fillRoundRect(414,63,700,348,44,44);
        g.setColor(new Color(0x1f3746));g.fillOval(425,232,8,8);
        g.translate(444,87);
        int[] selection={1,0,-1,5,4,7};
        int n=frame/24;
        int i=selection[n];
        if(i<0)book(g);else panel(g,0,0,5,i,frame+100);
        g.translate(-444,-87);
        for(int j=0;j<6;j++){g.setColor(n==j?accent:new Color(0x456075));g.fillRect(686+27*j,439,18,4);}
        g.dispose();return img;
    }
    public static void main(String[] args)throws Exception{
        gallery();
        BufferedImage social=new BufferedImage(1280,640,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=graphics(social);
        g.setColor(ink);g.fillRect(0,0,1280,640);
        g.drawImage(cover(3),60,80,null);g.dispose();
        ImageIO.write(social,"png",new File("docs/social.png"));
        ImageIO.write(cover(3),"png",new File("build/cover.png"));
        ImageIO.write(cover(52),"png",new File("build/quote.png"));
        if(args.length==0)return;
        for(int i=0;i<144;i++)ImageIO.write(cover(i),"png",System.out);
    }
}
