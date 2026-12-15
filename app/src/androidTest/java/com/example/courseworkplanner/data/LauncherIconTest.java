package com.example.courseworkplanner.data;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class LauncherIconTest {
 @Test public void launcherResourcesResolveAndDraw() {
  Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
  assertEquals(c.getResources().getIdentifier("ic_launcher","mipmap",c.getPackageName()),c.getApplicationInfo().icon);
  for(String name:new String[]{"ic_launcher","ic_launcher_round"}) {
   int id=c.getResources().getIdentifier(name,"mipmap",c.getPackageName());assertTrue(id!=0);
   Drawable d=c.getDrawable(id);assertTrue(d instanceof AdaptiveIconDrawable);
   AdaptiveIconDrawable icon=(AdaptiveIconDrawable)d;assertNotNull(icon.getBackground());assertNotNull(icon.getForeground());
   if(Build.VERSION.SDK_INT>=33)assertNotNull(icon.getMonochrome());
   Bitmap bitmap=Bitmap.createBitmap(108,108,Bitmap.Config.ARGB_8888);
   d.setBounds(0,0,108,108);d.draw(new Canvas(bitmap));assertTrue((bitmap.getPixel(54,54)>>>24)>0);bitmap.recycle();
  }
 }
}
