package com.invoiceai.manager;

import android.content.Context;
import android.net.Uri;
import okhttp3.*;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Drive REST transport. Supply a short-lived OAuth access token obtained via
 * Google Identity Services AuthorizationClient with drive.file scope.
 * Never embed client secrets or long-lived tokens in the APK.
 */
public class DriveApiClient {
 private final OkHttpClient http=new OkHttpClient.Builder().callTimeout(90,TimeUnit.SECONDS).build();
 private final String accessToken;
 public DriveApiClient(String accessToken){this.accessToken=accessToken;}
 public String createFolder(String name,String parentId) throws IOException {
  String metadata="{\"name\":\""+escape(name)+"\",\"mimeType\":\"application/vnd.google-apps.folder\""+
   (parentId==null?"":",\"parents\":[\""+escape(parentId)+"\"]")+"}";
  Request req=new Request.Builder().url("https://www.googleapis.com/drive/v3/files?fields=id,name")
   .header("Authorization","Bearer "+accessToken).post(RequestBody.create(metadata,MediaType.parse("application/json"))).build();
  try(Response r=http.newCall(req).execute()){if(!r.isSuccessful())throw new IOException("Drive folder create failed: "+r.code()+" "+r.body().string());return r.body().string();}
 }
 public String upload(File file,String parentId,String mimeType) throws IOException {
  String boundary="invoiceai_"+System.currentTimeMillis();
  String meta="{\"name\":\""+escape(file.getName())+"\",\"parents\":[\""+escape(parentId)+"\"]}";
  RequestBody body=new MultipartBody.Builder(boundary).setType(MultipartBody.FORM)
   .addPart(Headers.of("Content-Type","application/json; charset=UTF-8"),RequestBody.create(meta,MediaType.parse("application/json")))
   .addPart(Headers.of("Content-Type",mimeType),RequestBody.create(file,MediaType.parse(mimeType))).build();
  Request req=new Request.Builder().url("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart&fields=id,name")
   .header("Authorization","Bearer "+accessToken).post(body).build();
  try(Response r=http.newCall(req).execute()){if(!r.isSuccessful())throw new IOException("Drive upload failed: "+r.code()+" "+r.body().string());return r.body().string();}
 }
 private String escape(String s){return s.replace("\\","\\\\").replace("\"","\\\"");}
}
