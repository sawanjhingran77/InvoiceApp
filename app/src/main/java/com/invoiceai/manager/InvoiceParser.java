package com.invoiceai.manager;

import java.util.regex.*;

public class InvoiceParser {
 public static class Parsed {
  public String invoiceNumber="", date="", gstin="", supplier="", rawText="";
  public double total;
 }
 public Parsed parse(String text) {
  Parsed p=new Parsed(); p.rawText=text==null?"":text;
  p.invoiceNumber=first(text,"(?i)(?:invoice\\s*(?:no|number|#)\\s*[:.-]?\\s*)([A-Z0-9/-]+)");
  p.date=first(text,"(?i)(?:invoice\\s*date|date)\\s*[:.-]?\\s*(\\d{1,2}[-/]\\d{1,2}[-/]\\d{2,4})");
  p.gstin=first(text,"\\b([0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][A-Z0-9]Z[A-Z0-9])\\b");
  String amount=first(text,"(?i)(?:grand\\s*total|invoice\\s*total|total\\s*amount|net\\s*amount)\\s*[:₹ ]*([0-9,]+\\.?[0-9]{0,2})");
  try { if(!amount.isEmpty()) p.total=Double.parseDouble(amount.replace(",","")); } catch(Exception ignored){}
  return p;
 }
 private String first(String text,String regex) {
  if(text==null)return ""; Matcher m=Pattern.compile(regex).matcher(text);
  return m.find()?m.group(1).trim():"";
 }
}
