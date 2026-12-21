package com.example.dermarin.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;

@RestController @RequestMapping("/api/v1/admin")
public class AdminScheduleController {
 public record Hours(@Min(1) @Max(7) int weekday,@NotBlank String starts,@NotBlank String ends){}
 public record HoursUpdate(@NotNull List<@Valid Hours> hours){}
 public record ExceptionInput(UUID specialistId,@NotNull OffsetDateTime startsAt,@NotNull OffsetDateTime endsAt,@NotBlank String kind,@Size(max=300) String note){}
 private final JdbcTemplate db;
 public AdminScheduleController(JdbcTemplate db){this.db=db;}
 @PutMapping("/settings/clinic-hours") @Transactional public void clinicHours(@Valid @RequestBody HoursUpdate x){
  db.update("delete from clinic_hours");for(Hours h:x.hours())add("insert into clinic_hours(id,weekday,starts,ends) values(?,?,?,?)",h);
 }
 @PutMapping("/specialists/{id}/hours") @Transactional public void specialistHours(@PathVariable UUID id,@Valid @RequestBody HoursUpdate x){
  if(db.queryForObject("select count(*) from specialists where id=?",Integer.class,id)==0)throw new NoSuchElementException("متخصص پیدا نشد.");
  db.update("delete from specialist_hours where specialist_id=?",id);for(Hours h:x.hours())db.update("insert into specialist_hours(id,specialist_id,weekday,starts,ends) values(?,?,?,?,?)",UUID.randomUUID(),id,h.weekday(),LocalTime.parse(h.starts()),LocalTime.parse(h.ends()));
 }
 @GetMapping("/specialists/{id}/hours") public List<Map<String,Object>> specialistHours(@PathVariable UUID id){
  if(db.queryForObject("select count(*) from specialists where id=?",Integer.class,id)==0)throw new NoSuchElementException("متخصص پیدا نشد.");
  return db.queryForList("select weekday,starts,ends from specialist_hours where specialist_id=? order by weekday,starts",id);
 }
 @PostMapping("/specialists/{id}/services") @Transactional public void services(@PathVariable UUID id,@RequestBody List<UUID> serviceIds){
  if(db.queryForObject("select count(*) from specialists where id=?",Integer.class,id)==0)throw new NoSuchElementException("متخصص پیدا نشد.");
  db.update("delete from specialist_services where specialist_id=?",id);
  for(UUID serviceId:new LinkedHashSet<>(serviceIds)){if(db.queryForObject("select count(*) from services where id=? and active=true",Integer.class,serviceId)==0)throw new NoSuchElementException("خدمت فعال پیدا نشد.");db.update("insert into specialist_services(specialist_id,service_id) values(?,?)",id,serviceId);}
 }
 @GetMapping("/calendar/exceptions") public List<Map<String,Object>> exceptions(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to){return db.queryForList("select * from calendar_exceptions where starts_at>=? and starts_at<? order by starts_at",from.atStartOfDay(ZoneId.of("Asia/Tehran")).toOffsetDateTime(),to.plusDays(1).atStartOfDay(ZoneId.of("Asia/Tehran")).toOffsetDateTime());}
 @PostMapping("/calendar/exceptions") public UUID exception(@Valid @RequestBody ExceptionInput x){if(!x.endsAt().isAfter(x.startsAt()))throw new IllegalArgumentException("پایان باید بعد از شروع باشد.");if(!Set.of("CLOSURE","LEAVE","BLOCK","SPECIAL_HOURS").contains(x.kind()))throw new IllegalArgumentException("نوع استثنای تقویم نامعتبر است.");UUID id=UUID.randomUUID();db.update("insert into calendar_exceptions(id,specialist_id,starts_at,ends_at,kind,note) values(?,?,?,?,?,?)",id,x.specialistId(),x.startsAt(),x.endsAt(),x.kind(),x.note());return id;}
 @DeleteMapping("/calendar/exceptions/{id}") public void deleteException(@PathVariable UUID id){if(db.update("delete from calendar_exceptions where id=?",id)==0)throw new NoSuchElementException("استثنا پیدا نشد.");}
 private void add(String sql,Hours h){LocalTime start=LocalTime.parse(h.starts()),end=LocalTime.parse(h.ends());if(!end.isAfter(start))throw new IllegalArgumentException("پایان ساعت باید بعد از شروع باشد.");db.update(sql,UUID.randomUUID(),h.weekday(),start,end);}
}



