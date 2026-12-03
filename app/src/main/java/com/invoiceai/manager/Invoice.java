package com.invoiceai.manager;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "invoices")
public class Invoice {
    @PrimaryKey @NonNull public String id;
    @NonNull public String invoiceNumber;
    public String invoiceDate, supplierName, supplierGstin, currency;
    public double subtotal, taxAmount, discount, totalAmount;
    public String invoiceImagePath, rawOcrText, createdAt;
    public Invoice(@NonNull String id, @NonNull String invoiceNumber) {
        this.id=id; this.invoiceNumber=invoiceNumber; this.currency="INR";
    }
}
