package dev.valky.preview;

import android.graphics.*;
import android.os.Build;
import androidx.annotation.RequiresApi;

/** API 31+ GPU blur of the actual wallpaper. Cached display list, clipped at each glass surface. */
@RequiresApi(31)
final class WallpaperBlur {
    private final RenderNode node=new RenderNode("Valky wallpaper blur");
    WallpaperBlur(Bitmap wallpaper){node.setPosition(0,0,360,780);Canvas c=node.beginRecording(360,780);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);c.drawBitmap(wallpaper,null,new RectF(0,0,360,780),p);node.endRecording();node.setRenderEffect(RenderEffect.createBlurEffect(22,22,Shader.TileMode.CLAMP));}
    void draw(Canvas canvas){canvas.drawRenderNode(node);}
}
