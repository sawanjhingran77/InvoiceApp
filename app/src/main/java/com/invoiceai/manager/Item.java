package com.invoiceai.manager;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "items")
public class Item {
    @PrimaryKey @NonNull public String id;
    @NonNull public String itemName;
    public String description, brand, colour, size, sku, imagePath, createdAt;
    public Item(@NonNull String id, @NonNull String itemName) { this.id=id; this.itemName=itemName; }
}
