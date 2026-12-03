package com.invoiceai.manager;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

/** Sync work is queued offline; OAuth token provider must refresh credentials before upload. */
public class SyncWorker extends Worker {
 public SyncWorker(@NonNull Context c,@NonNull WorkerParameters p){super(c,p);}
 @NonNull @Override public Result doWork() {
  // Production integration: resolve token securely, upload pendingSync() files,
  // persist returned Drive file IDs, retry transient/network failures.
  return Result.success();
 }
}
