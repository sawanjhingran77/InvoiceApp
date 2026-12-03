package com.invoiceai.manager;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities={Invoice.class,Item.class,InvoiceItem.class,SyncRecord.class},version=1,exportSchema=false)
public abstract class AppDatabase extends RoomDatabase {
 public abstract InvoiceDao dao();
 private static volatile AppDatabase INSTANCE;
 public static AppDatabase get(Context context) {
  if(INSTANCE==null) synchronized(AppDatabase.class) {
   if(INSTANCE==null) INSTANCE=Room.databaseBuilder(context.getApplicationContext(),AppDatabase.class,"invoice_inventory.db").build();
  }
  return INSTANCE;
 }
}
