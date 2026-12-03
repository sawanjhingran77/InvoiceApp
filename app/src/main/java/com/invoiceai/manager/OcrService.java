package com.invoiceai.manager;

import android.content.Context;
import android.net.Uri;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import java.io.IOException;

public class OcrService {
 public interface Callback { void onSuccess(String text); void onError(Exception error); }
 public void recognize(Context context, Uri imageUri, Callback callback) {
  try {
   InputImage image=InputImage.fromFilePath(context,imageUri);
   TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(image)
    .addOnSuccessListener(result->callback.onSuccess(result.getText()))
    .addOnFailureListener(callback::onError);
  } catch(IOException e){callback.onError(e);}
 }
}
