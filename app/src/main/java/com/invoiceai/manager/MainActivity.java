package com.invoiceai.manager;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.work.*;
import java.util.UUID;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
 private AppDatabase db; private OcrService ocr; private TextView status;
 private final java.util.concurrent.ExecutorService io=Executors.newSingleThreadExecutor();
 private ActivityResultLauncher<String> imagePicker;
 @Override protected void onCreate(Bundle b) {
  super.onCreate(b); db=AppDatabase.get(this); ocr=new OcrService();
  LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(28,28,28,28);
  TextView title=new TextView(this); title.setText("Invoice AI Manager"); title.setTextSize(25); root.addView(title);
  addButton(root,"Scan / import invoice",this::pickInvoice);
  addButton(root,"Search invoices and items",this::search);
  addButton(root,"Add item photograph",this::pickItemPhoto);
  addButton(root,"Export Excel",this::confirmExport);
  addButton(root,"Sync with Google Drive",this::startSync);
  status=new TextView(this); status.setPadding(0,24,0,0); status.setText("Offline-ready. Records are stored on this device."); root.addView(status);
  setContentView(root);
  imagePicker=registerForActivityResult(new ActivityResultContracts.GetContent(),uri->{if(uri!=null)runOcr(uri);});
 }
 private void addButton(LinearLayout root,String text,Runnable click){Button b=new Button(this);b.setText(text);b.setOnClickListener(v->click.run());root.addView(b);}
 private void pickInvoice(){imagePicker.launch("image/*");}
 private void runOcr(Uri uri){
  status.setText("Reading invoice...");
  ocr.recognize(this,uri,new OcrService.Callback(){
   public void onSuccess(String text){
    InvoiceParser.Parsed p=new InvoiceParser().parse(text);
    EditText number=new EditText(MainActivity.this); number.setHint("Invoice number"); number.setText(p.invoiceNumber);
    EditText supplier=new EditText(MainActivity.this); supplier.setHint("Supplier name");
    EditText total=new EditText(MainActivity.this); total.setHint("Total amount"); total.setText(String.valueOf(p.total));
    new AlertDialog.Builder(MainActivity.this).setTitle("Verify extracted invoice")
     .setMessage("OCR has extracted text. Please verify these fields.")
     .setView(makeFields(number,supplier,total))
     .setPositiveButton("Save",(d,w)->{
      Invoice inv=new Invoice(UUID.randomUUID().toString(),number.getText().toString().trim().isEmpty()?"UNNUMBERED":number.getText().toString().trim());
      inv.supplierName=supplier.getText().toString(); inv.invoiceDate=p.date; inv.supplierGstin=p.gstin; inv.rawOcrText=text;
      try{inv.totalAmount=Double.parseDouble(total.getText().toString());}catch(Exception ignored){}
      inv.invoiceImagePath=uri.toString();
      io.execute(()->{db.dao().insertInvoice(inv);runOnUiThread(()->status.setText("Saved invoice "+inv.invoiceNumber));});
     }).setNegativeButton("Cancel",null).show();
   }
   public void onError(Exception e){status.setText("OCR error: "+e.getMessage());}
  });
 }
 private View makeFields(EditText... fields){LinearLayout l=new LinearLayout(this);l.setPadding(24,8,24,8);l.setOrientation(LinearLayout.VERTICAL);for(EditText e:fields)l.addView(e);return l;}
 private void search(){
  EditText input=new EditText(this);input.setHint("Invoice number, supplier, item, colour...");
  new AlertDialog.Builder(this).setTitle("Search local records").setView(input).setPositiveButton("Search",(d,w)->{
   new AiSearchAgent(db.dao()).ask(input.getText().toString(),answer->runOnUiThread(()->new AlertDialog.Builder(this).setTitle("AI-assisted record search").setMessage(answer).setPositiveButton("OK",null).show()));
  }).setNegativeButton("Cancel",null).show();
 }
 private void pickItemPhoto(){
  ActivityResultLauncher<String> picker=registerForActivityResult(new ActivityResultContracts.GetContent(),uri->{
   if(uri==null)return;
   EditText name=new EditText(this);name.setHint("Item name");
   EditText colour=new EditText(this);colour.setHint("Colour");
   EditText sku=new EditText(this);sku.setHint("SKU");
   new AlertDialog.Builder(this).setTitle("Item details").setView(makeFields(name,colour,sku))
    .setPositiveButton("Save",(d,w)->io.execute(()->{
     String id=UUID.randomUUID().toString(); Item item=new Item(id,name.getText().toString());
     item.colour=colour.getText().toString();item.sku=sku.getText().toString();
     try{item.imagePath=Storage.saveCompressedItem(this,getContentResolver().openInputStream(uri),id);}catch(Exception e){runOnUiThread(()->status.setText("Image save failed: "+e.getMessage()));}
     db.dao().insertItem(item);runOnUiThread(()->status.setText("Item saved: "+item.itemName));
    })).setNegativeButton("Cancel",null).show();
  });
  picker.launch("image/*");
 }
 private void confirmExport(){
  new AlertDialog.Builder(this).setTitle("Export records")
   .setMessage("Create an Excel workbook from locally stored invoices and items?")
   .setPositiveButton("Export",(d,w)->io.execute(()->{
    try{java.io.File f=new ExcelExporter().export(this,db.dao());runOnUiThread(()->new AlertDialog.Builder(this)
     .setTitle("Excel created").setMessage(f.getAbsolutePath()+"\n\nUpload this file to Google Drive?")
     .setPositiveButton("Upload", (x,y)->status.setText("Connect Google Drive OAuth to upload this export."))
     .setNegativeButton("Later",null).show());}
    catch(Exception e){runOnUiThread(()->status.setText("Export failed: "+e.getMessage()));}
   })).setNegativeButton("Cancel",null).show();
 }
 private void startSync(){
  OneTimeWorkRequest req=new OneTimeWorkRequest.Builder(SyncWorker.class)
   .setConstraints(new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).build();
  WorkManager.getInstance(this).enqueueUniqueWork("invoice-ai-drive-sync",ExistingWorkPolicy.KEEP,req);
  status.setText("Sync queued. Configure Google OAuth credentials to enable Drive uploads.");
 }
}
