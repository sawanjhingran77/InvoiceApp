package com.invoiceai.manager;

import android.content.Context;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import java.io.*;
import java.util.List;

public class ExcelExporter {
 public File export(Context context,InvoiceDao dao) throws IOException {
  File dir=new File(context.getFilesDir(),"InvoiceAI/Exports"); dir.mkdirs();
  File file=new File(dir,"invoice_inventory_"+System.currentTimeMillis()+".xlsx");
  try(XSSFWorkbook wb=new XSSFWorkbook(); FileOutputStream out=new FileOutputStream(file)) {
   Sheet inv=wb.createSheet("Invoice Summary");
   row(inv,0,"Invoice No","Date","Supplier","GSTIN","Subtotal","Tax","Discount","Total");
   List<Invoice> invoices=dao.allInvoices(); int r=1;
   for(Invoice v:invoices) row(inv,r++,v.invoiceNumber,v.invoiceDate,v.supplierName,v.supplierGstin,
    v.subtotal,v.taxAmount,v.discount,v.totalAmount);
   Sheet items=wb.createSheet("Item Details");
   row(items,0,"Item ID","Item Name","Brand","Colour","Size","SKU","Image Path");
   List<Item> all=new java.util.ArrayList<>();
   for(Invoice v:invoices) all.addAll(dao.itemsForInvoice(v.id));
   r=1; for(Item i:all) row(items,r++,i.id,i.itemName,i.brand,i.colour,i.size,i.sku,i.imagePath);
   for(Sheet s:wb) for(int c=0;c<Math.min(10,s.getRow(0).getLastCellNum());c++) s.autoSizeColumn(c);
   wb.write(out);
  }
  return file;
 }
 private void row(Sheet s,int n,Object... values) {
  Row r=s.createRow(n);
  for(int i=0;i<values.length;i++){Cell c=r.createCell(i);Object v=values[i];
   if(v instanceof Number)c.setCellValue(((Number)v).doubleValue()); else c.setCellValue(v==null?"":v.toString());
  }
 }
}
