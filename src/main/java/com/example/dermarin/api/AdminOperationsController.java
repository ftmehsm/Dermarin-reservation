package com.example.dermarin.api;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;

@RestController @RequestMapping("/api/v1/admin")
public class AdminOperationsController {
 private final JdbcTemplate db;
 public AdminOperationsController(JdbcTemplate db){this.db=db;}
 @GetMapping("/dashboard")
 public Map<String,Object> dashboard(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to){
  if(to.isBefore(from)||from.plusDays(366).isBefore(to))throw new IllegalArgumentException("بازه گزارش حداکثر یک سال باشد.");
  Map<String,Object> result=new LinkedHashMap<>();
  result.put("appointments",db.queryForObject("select count(*) from appointments where starts_at>=? and starts_at<?",Long.class,from.atStartOfDay(ZoneId.of("Asia/Tehran")).toOffsetDateTime(),to.plusDays(1).atStartOfDay(ZoneId.of("Asia/Tehran")).toOffsetDateTime()));
  result.put("pending",db.queryForObject("select count(*) from appointments where status='PENDING' and starts_at>=? and starts_at<?",Long.class,from.atStartOfDay(ZoneId.of("Asia/Tehran")).toOffsetDateTime(),to.plusDays(1).atStartOfDay(ZoneId.of("Asia/Tehran")).toOffsetDateTime()));
  result.put("recordedPaymentsToman",db.queryForObject("select coalesce(sum(amount_toman),0) from payments where status='RECORDED' and created_at>=? and created_at<?",Long.class,from.atStartOfDay(ZoneId.of("Asia/Tehran")).toOffsetDateTime(),to.plusDays(1).atStartOfDay(ZoneId.of("Asia/Tehran")).toOffsetDateTime()));
  result.put("unreadNotifications",db.queryForObject("select count(*) from notifications where read_at is null",Long.class));return result;
 }
 @GetMapping("/customers") public List<Map<String,Object>> customers(@RequestParam(required=false)String q,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="25")int size){
  int n=Math.max(1,Math.min(size,100));String term=q==null?"%":"%"+q.trim()+"%";
  return db.queryForList("select id,first_name,last_name,mobile,email,internal_note,created_at,updated_at from customers where first_name ilike ? or last_name ilike ? or mobile like ? order by created_at desc limit ? offset ?",term,term,term,n,Math.max(page,0)*n);
 }
 @GetMapping("/customers/{id}") public Map<String,Object> customer(@PathVariable UUID id){return db.queryForMap("select id,first_name,last_name,mobile,email,internal_note,created_at,updated_at from customers where id=?",id);}
 @GetMapping("/customers/{id}/appointments") public List<Map<String,Object>> customerAppointments(@PathVariable UUID id){return db.queryForList("select id,starts_at,ends_at,status,duration_snapshot,price_snapshot from appointments where customer_id=? order by starts_at desc",id);}
 @GetMapping("/calendar") public List<Map<String,Object>> calendar(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,@RequestParam(required=false)UUID specialistId){
  if(to.isBefore(from)||from.plusDays(31).isBefore(to))throw new IllegalArgumentException("بازه تقویم حداکثر ۳۱ روز باشد.");
  String base="select a.id,a.starts_at,a.ends_at,a.status,a.specialist_id,sp.display_name specialist_name,c.first_name,c.last_name,s.name service_name from appointments a join specialists sp on sp.id=a.specialist_id join customers c on c.id=a.customer_id join services s on s.id=a.service_id where a.starts_at>=? and a.starts_at<?";
  var start=from.atStartOfDay(ZoneId.of("Asia/Tehran")).toOffsetDateTime();var end=to.plusDays(1).atStartOfDay(ZoneId.of("Asia/Tehran")).toOffsetDateTime();
  return specialistId==null?db.queryForList(base+" order by a.starts_at",start,end):db.queryForList(base+" and a.specialist_id=? order by a.starts_at",start,end,specialistId);
 }
 @GetMapping("/reports/services") public List<Map<String,Object>> serviceReport(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to){
  if(to.isBefore(from)||from.plusDays(366).isBefore(to))throw new IllegalArgumentException("بازه گزارش حداکثر یک سال باشد.");
  var start=from.atStartOfDay(ZoneId.of("Asia/Tehran")).toOffsetDateTime();
  var end=to.plusDays(1).atStartOfDay(ZoneId.of("Asia/Tehran")).toOffsetDateTime();
  return db.queryForList("""
   select s.id,s.name,count(a.id) appointment_count,
          count(a.id) filter (where a.status='COMPLETED') completed_count,
          coalesce(sum(p.paid),0) paid_toman
   from services s
   left join appointments a on a.service_id=s.id and a.starts_at>=? and a.starts_at<?
   left join (select appointment_id,sum(amount_toman) paid from payments where status='RECORDED' group by appointment_id) p on p.appointment_id=a.id
   group by s.id,s.name order by appointment_count desc,s.name
   """,start,end);
 }
 @GetMapping("/appointment-activity") public List<Map<String,Object>> appointmentActivity(){
  return db.queryForList("select appointment_id,to_status,created_at,reason from appointment_history order by created_at desc limit 10");
 }
 @PostMapping("/notifications/read-all") public Map<String,Integer> readAll(){return Map.of("updated",db.update("update notifications set read_at=now() where read_at is null"));}
 @GetMapping("/audit-events") public List<Map<String,Object>> audit(){return db.queryForList("select * from audit_events order by created_at desc limit 200");}
}



