package com.invoiceai.manager;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Offline retrieval is deterministic SQL/LIKE search. Cloud LLM is an optional
 * explanation layer; it must only receive retrieved rows, never fabricate records.
 */
public class AiSearchAgent {
 public interface Callback { void onResult(String answer); }
 private final InvoiceDao dao;
 private final ExecutorService executor=Executors.newSingleThreadExecutor();
 public AiSearchAgent(InvoiceDao dao){this.dao=dao;}
 public void ask(String question,Callback callback) {
  executor.execute(()->{
   String q=question==null?"":question.trim();
   List<Item> items=dao.searchItems(q);
   List<Invoice> invoices=dao.searchInvoices(q);
   StringBuilder out=new StringBuilder();
   out.append("Search: ").append(q).append("\n");
   if(!items.isEmpty()) {
    out.append("Matching items:\n");
    for(Item i:items) out.append("- ").append(i.itemName).append(" | colour: ").append(i.colour)
      .append(" | SKU: ").append(i.sku).append(" | item ID: ").append(i.id).append("\n");
   }
   if(!invoices.isEmpty()) {
    out.append("Matching invoices:\n");
    for(Invoice v:invoices) out.append("- ").append(v.invoiceNumber).append(" | supplier: ")
      .append(v.supplierName).append(" | date: ").append(v.invoiceDate).append(" | total: ")
      .append(v.totalAmount).append(" | invoice ID: ").append(v.id).append("\n");
   }
   if(items.isEmpty()&&invoices.isEmpty()) out.append("No matching local records found.");
   callback.onResult(out.toString());
  });
 }
}
