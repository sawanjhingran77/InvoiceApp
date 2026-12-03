package com.invoiceai.manager;

import androidx.room.*;
import java.util.List;

@Dao
public interface InvoiceDao {
 @Insert(onConflict=OnConflictStrategy.REPLACE) void insertInvoice(Invoice invoice);
 @Insert(onConflict=OnConflictStrategy.REPLACE) void insertItem(Item item);
 @Insert(onConflict=OnConflictStrategy.REPLACE) void insertInvoiceItem(InvoiceItem item);
 @Insert(onConflict=OnConflictStrategy.REPLACE) void insertSyncRecord(SyncRecord record);
 @Query("SELECT * FROM invoices ORDER BY invoiceDate DESC") List<Invoice> allInvoices();
 @Query("SELECT * FROM invoices WHERE invoiceNumber LIKE '%' || :key || '%' OR supplierName LIKE '%' || :key || '%' OR rawOcrText LIKE '%' || :key || '%' ORDER BY invoiceDate DESC")
 List<Invoice> searchInvoices(String key);
 @Query("SELECT * FROM items WHERE itemName LIKE '%' || :key || '%' OR colour LIKE '%' || :key || '%' OR brand LIKE '%' || :key || '%' OR sku LIKE '%' || :key || '%' ORDER BY itemName")
 List<Item> searchItems(String key);
 @Query("SELECT i.* FROM items i INNER JOIN invoice_items x ON x.itemId=i.id WHERE x.invoiceId=:invoiceId")
 List<Item> itemsForInvoice(String invoiceId);
 @Query("SELECT v.* FROM invoices v INNER JOIN invoice_items x ON x.invoiceId=v.id WHERE x.itemId=:itemId ORDER BY v.invoiceDate DESC")
 List<Invoice> invoicesForItem(String itemId);
 @Query("SELECT * FROM invoice_items WHERE invoiceId=:invoiceId") List<InvoiceItem> linesForInvoice(String invoiceId);
 @Query("SELECT * FROM sync_records WHERE syncStatus!='SYNCED'") List<SyncRecord> pendingSync();
 @Query("SELECT * FROM invoices WHERE id=:id LIMIT 1") Invoice invoiceById(String id);
 @Query("SELECT * FROM items WHERE id=:id LIMIT 1") Item itemById(String id);
}
