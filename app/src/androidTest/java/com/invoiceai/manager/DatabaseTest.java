package com.invoiceai.manager;
import android.content.Context;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.*;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class DatabaseTest {
 private AppDatabase db;
 @Before public void create(){Context c=ApplicationProvider.getApplicationContext();db=Room.inMemoryDatabaseBuilder(c,AppDatabase.class).allowMainThreadQueries().build();}
 @After public void close(){db.close();}
 @Test public void storesInvoice(){Invoice i=new Invoice("1","INV-1");db.dao().insertInvoice(i);assertEquals("INV-1",db.dao().invoiceById("1").invoiceNumber);}
}
