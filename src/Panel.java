package tr.akbayir.satirsaati;

import android.graphics.*;
import android.os.SystemClock;

final class Panel {
    private final Pixel pixel=new Pixel();
    private final Bitmap board=Bitmap.createBitmap(Pixel.W,Pixel.H,Bitmap.Config.ARGB_8888);
    private final Paint paint=new Paint();
    private final RectF area=new RectF();
    private final Paint grid=new Paint();
    private int spacing;
    private static final int BLACK=0xff060b13;
    private void setup(int size){
        if(size==spacing)return;
        spacing=size;
        Bitmap tile=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
        Canvas g=new Canvas(tile);
        g.drawColor(BLACK);
        Paint hole=new Paint(Paint.ANTI_ALIAS_FLAG);
        hole.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        float inset=size*.075f;
        g.drawRoundRect(inset,inset,size-inset,size-inset,size*.20f,size*.20f,hole);
        grid.setShader(new BitmapShader(tile,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT));
    }
    void draw(Canvas c,int w,int h,int margin,String clock,String date,String weekday,Place city,
            String temp,int code,boolean night,boolean stale){
        int frame=(int)((SystemClock.elapsedRealtime()/125)%1000000);
        pixel.render(clock,date,weekday,city,temp,code,night,stale,frame);
        board.setPixels(pixel.cells,0,Pixel.W,0,0,Pixel.W,Pixel.H);
        c.drawColor(BLACK);
        float s=Math.min((w-2f*margin)/Pixel.W,(float)h/Pixel.H);
        if(s<=0)return;
        setup(Math.max(6,(int)Math.ceil(s)));
        int width=Pixel.W*spacing,height=Pixel.H*spacing;
        area.set(0,0,width,height);
        c.save();
        c.translate((w-Pixel.W*s)*.5f,(h-Pixel.H*s)*.5f);
        c.scale(s/spacing,s/spacing);
        paint.setFilterBitmap(false);c.drawBitmap(board,null,area,paint);
        c.drawRect(area,grid);c.restore();
    }
}
