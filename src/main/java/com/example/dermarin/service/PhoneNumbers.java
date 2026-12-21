package com.example.dermarin.service;
public final class PhoneNumbers {
 private PhoneNumbers(){}
 public static String canonical(String input){
  StringBuilder b=new StringBuilder(); for(char c:input.trim().toCharArray()){
   if(c>='۰'&&c<='۹') c=(char)('0'+c-'۰'); else if(c>='٠'&&c<='٩') c=(char)('0'+c-'٠');
   if(Character.isDigit(c)) b.append(c); else if(c=='+'&&b.length()==0) b.append(c);
  }
  String n=b.toString(); if(n.startsWith("+98")) n="0"+n.substring(3); else if(n.startsWith("98")&&n.length()==12)n="0"+n.substring(2);
  if(!n.matches("09[0-9]{9}")) throw new IllegalArgumentException("شماره موبایل معتبر وارد کنید.");
  return n;
 }
}

