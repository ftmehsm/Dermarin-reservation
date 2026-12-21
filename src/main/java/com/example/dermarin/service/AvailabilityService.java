package com.example.dermarin.service;

import com.example.dermarin.api.ApiDtos.SlotView;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.*;

@Service
public class AvailabilityService {
 private final JdbcTemplate db; private final ZoneId zone;
 public AvailabilityService(JdbcTemplate db,@Value("${dermarin.timezone:Asia/Tehran}") String timezone){this.db=db;this.zone=ZoneId.of(timezone);}
 public List<SlotView> slots(UUID serviceId,UUID specialistId,LocalDate from,LocalDate to){
  if(db.queryForObject("select configured and online_booking from clinic_settings where id=1",Boolean.class)==false)return List.of();
  if(db.queryForObject("select count(*) from specialists where id=? and active=true",Integer.class,specialistId)==0)return List.of();
  if(to.isBefore(from)||from.plusDays(31).isBefore(to))throw new IllegalArgumentException("بازه جست‌وجو حداکثر ۳۱ روز باشد.");
  var sv=db.query("select duration_minutes from services where id=? and active=true and online_booking=true",(r,n)->r.getInt(1),serviceId);
  if(sv.isEmpty())throw new NoSuchElementException("خدمت فعال پیدا نشد.");
  if(db.queryForObject("select count(*) from specialist_services where specialist_id=? and service_id=?",Integer.class,specialistId,serviceId)==0) return List.of();
  int duration=sv.getFirst(); List<SlotView> out=new ArrayList<>(); LocalDate today=LocalDate.now(zone); LocalTime step=LocalTime.of(0,15);
  for(LocalDate day=from;!day.isAfter(to);day=day.plusDays(1)){
   int weekday=day.getDayOfWeek().getValue();
   var clinics=db.query("select starts,ends from clinic_hours where weekday=? order by starts",(r,n)->new LocalTime[]{r.getTime(1).toLocalTime(),r.getTime(2).toLocalTime()},weekday);
   var works=db.query("select starts,ends from specialist_hours where specialist_id=? and weekday=? order by starts",(r,n)->new LocalTime[]{r.getTime(1).toLocalTime(),r.getTime(2).toLocalTime()},specialistId,weekday);
   for(var c:clinics)for(var w:works){LocalTime start=c[0].isAfter(w[0])?c[0]:w[0],end=c[1].isBefore(w[1])?c[1]:w[1];
    for(LocalTime t=start;!t.plusMinutes(duration).isAfter(end);t=t.plusMinutes(15)){
     OffsetDateTime a=day.atTime(t).atZone(zone).toOffsetDateTime(),b=a.plusMinutes(duration);
     if(day.equals(today)&&a.isBefore(OffsetDateTime.now(zone).plusHours(2)))continue;
     int busy=db.queryForObject("select count(*) from appointments where specialist_id=? and status in('PENDING','CONFIRMED') and starts_at < ? and ends_at > ?",Integer.class,specialistId,b,a);
     int closed=db.queryForObject("select count(*) from calendar_exceptions where (specialist_id is null or specialist_id=?) and starts_at < ? and ends_at > ? and kind in('CLOSURE','LEAVE','BLOCK')",Integer.class,specialistId,b,a);
     if(busy==0&&closed==0)out.add(new SlotView(a,b));
    }
   }
  } return out;
 }
}


