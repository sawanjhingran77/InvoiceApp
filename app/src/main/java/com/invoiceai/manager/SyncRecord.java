package com.invoiceai.manager;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName="sync_records")
public class SyncRecord {
 @PrimaryKey @NonNull public String id;
 public String entityType, entityId, driveFileId, syncStatus, localPath, lastSyncedAt;
 public SyncRecord(@NonNull String id) { this.id=id; }
}
