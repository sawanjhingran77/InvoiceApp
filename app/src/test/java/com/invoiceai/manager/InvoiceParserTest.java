package com.invoiceai.manager;
import org.junit.Test;
import static org.junit.Assert.*;
public class InvoiceParserTest {
 @Test public void extractsInvoiceNumberAndTotal(){
  InvoiceParser.Parsed p=new InvoiceParser().parse("Invoice No: INV-2026/44\nGrand Total: ₹12,450.50");
  assertEquals("INV-2026/44",p.invoiceNumber);
  assertEquals(12450.50,p.total,0.001);
 }
}
