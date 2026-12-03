package com.invoiceai.manager;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName="invoice_items",
 foreignKeys={
  @ForeignKey(entity=Invoice.class,parentColumns="id",childColumns="invoiceId",onDelete=ForeignKey.CASCADE),
  @ForeignKey(entity=Item.class,parentColumns="id",childColumns="itemId",onDelete=ForeignKey.CASCADE)},
 indices={@Index("invoiceId"),@Index("itemId")})
public class InvoiceItem {
 @PrimaryKey @NonNull public String id;
 @NonNull public String invoiceId, itemId;
 public double quantity, unitPrice, discount, gstPercentage, totalPrice;
 public InvoiceItem(@NonNull String id,@NonNull String invoiceId,@NonNull String itemId) {
  this.id=id; this.invoiceId=invoiceId; this.itemId=itemId;
 }
}
