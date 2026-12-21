package com.example.dermarin.service;

import com.example.dermarin.api.ApiDtos.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;

@Service
public class BookingService {
 private final JdbcTemplate db; private final AvailabilityService availability; private final int holdMinutes;
 public BookingService(JdbcTemplate db,AvailabilityService availability,@Value("${BOOKING_HOLD_MINUTES:15}") int holdMinutes){this.db=db;this.availability=availability;this.holdMinutes=holdMinutes;}
 @Transactional public BookingView create(BookingInput in,String idem){
  var s=db.query("select duration_minutes,price_toman,name from services where id=? and active=true and online_booking=true",(r,n)->new Object[]{r.getInt(1),r.getObject(2),r.getString(3)},in.serviceId());
  if(s.isEmpty())throw new NoSuchElementException("خدمت برای رزرو اینترنتی فعال نیست.");
  if(idem!=null){var prior=db.query("select id from appointments where idempotency_key=?",(r,n)->r.getObject(1,UUID.class),idem);if(!prior.isEmpty())throw new IllegalArgumentException("این درخواست قبلاً ثبت شده است؛ برای پیگیری از کد رزرو استفاده کنید.");}
  var sv=s.getFirst();int mins=(int)sv[0];OffsetDateTime start=in.startsAt(),end=start.plusMinutes(mins);
  var slots=availability.slots(in.serviceId(),in.specialistId(),start.toLocalDate(),start.toLocalDate());
  if(slots.stream().noneMatch(x->x.startsAt().toInstant().equals(start.toInstant())))throw new IllegalArgumentException("زمان انتخاب‌شده دیگر آزاد نیست.");
  String mobile=PhoneNumbers.canonical(in.customer().mobile());UUID customer=db.queryForObject("insert into customers(id,first_name,last_name,mobile,email) values(?,?,?,?,?) on conflict(mobile) do update set mobile=excluded.mobile returning id",UUID.class,UUID.randomUUID(),in.customer().firstName(),in.customer().lastName(),mobile,in.customer().email());
  UUID id=UUID.randomUUID();String tracking=UUID.randomUUID().toString().replace("-","")+UUID.randomUUID().toString().replace("-","");String hash=sha(tracking);
  db.update("insert into appointments(id,customer_id,service_id,specialist_id,starts_at,ends_at,status,duration_snapshot,price_snapshot,tracking_hash,source,idempotency_key,hold_expires_at,customer_note) values(?,?,?,?,?,?,'PENDING',?,?,?,'ONLINE',?,?,?)",
    id,customer,in.serviceId(),in.specialistId(),start,end,mins,sv[1],hash,idem,OffsetDateTime.now().plusMinutes(holdMinutes),in.customerNote());
  db.update("insert into appointment_history(id,appointment_id,to_status,actor,created_at) values(?,?,?,'PUBLIC',now())",UUID.randomUUID(),id,"PENDING");
  db.update("insert into notifications(id,title,message,entity_id) values(?,?,?,?)",UUID.randomUUID(),"درخواست نوبت جدید","درخواست رزرو اینترنتی ثبت شد.",id);
  return new BookingView(id,tracking,"PENDING",start,end,mins,(Long)sv[1]);
 }
 public TrackingView lookup(String code){
  String hash=sha(code);var rows=db.query("select a.status,a.starts_at,a.ends_at,s.name,sp.display_name from appointments a join services s on s.id=a.service_id join specialists sp on sp.id=a.specialist_id where tracking_hash=?",(r,n)->new TrackingView(r.getString(1),r.getObject(2,OffsetDateTime.class),r.getObject(3,OffsetDateTime.class),r.getString(4),r.getString(5)),hash);
  if(rows.isEmpty())throw new NoSuchElementException("کد پیگیری معتبر نیست.");return rows.getFirst();
 }
 @Transactional public void cancel(String code){String hash=sha(code);var ids=db.query("select id,status from appointments where tracking_hash=? for update",(r,n)->new Object[]{r.getObject(1,UUID.class),r.getString(2)},hash);if(ids.isEmpty())throw new NoSuchElementException("کد پیگیری معتبر نیست.");var row=ids.getFirst();UUID id=(UUID)row[0];String old=(String)row[1];if(!Set.of("PENDING","CONFIRMED").contains(old))throw new IllegalArgumentException("این نوبت دیگر قابل لغو نیست.");db.update("update appointments set status='CANCELLED',cancellation_reason='درخواست مراجعه‌کننده',version=version+1 where id=?",id);db.update("insert into appointment_history(id,appointment_id,from_status,to_status,actor,reason) values(?,?,?,'CANCELLED','PUBLIC','درخواست مراجعه‌کننده')",UUID.randomUUID(),id,old);db.update("insert into notifications(id,title,message,entity_id) values(?,?,?,?)",UUID.randomUUID(),"نوبت لغو شد","مراجعه‌کننده نوبت را لغو کرد.",id);}
 public void contact(ContactInput in){db.update("insert into contact_messages(id,name,mobile,message) values(?,?,?,?)",UUID.randomUUID(),in.name(),PhoneNumbers.canonical(in.mobile()),in.message());}
 private String sha(String value){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
}


