package com.invoiceai.manager;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import java.io.*;
import java.util.UUID;

public final class Storage {
 private Storage(){}
 public static File invoiceDir(Context c,String invoiceNo) {
  File f=new File(c.getFilesDir(),"InvoiceAI/Invoices/"+safe(invoiceNo)); f.mkdirs(); return f;
 }
 public static File itemDir(Context c,String itemId) {
  File f=new File(c.getFilesDir(),"InvoiceAI/Items/"+safe(itemId)); f.mkdirs(); return f;
 }
 public static String saveCompressedItem(Context c,InputStream input,String itemId) throws IOException {
  Bitmap source=BitmapFactory.decodeStream(input);
  if(source==null) throw new IOException("Unsupported image");
  int max=1280, w=source.getWidth(), h=source.getHeight();
  float scale=Math.min(1f,(float)max/Math.max(w,h));
  Bitmap resized=Bitmap.createScaledBitmap(source,Math.round(w*scale),Math.round(h*scale),true);
  File out=new File(itemDir(c,itemId),UUID.randomUUID()+".jpg");
  try(FileOutputStream fos=new FileOutputStream(out)) {
   if(!resized.compress(Bitmap.CompressFormat.JPEG,78,fos)) throw new IOException("JPEG compression failed");
  }
  if(resized!=source) resized.recycle(); source.recycle();
  return out.getAbsolutePath();
 }
 public static String safe(String s){return s==null?"unknown":s.replaceAll("[^A-Za-z0-9._-]","_");}
}
