package com.example.dermarin.api;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.*;
@RestController @RequestMapping("/api/v1/admin/appointments")
public class AdminAppointmentController {
 public record Write(@NotNull UUID customerId,@NotNull UUID serviceId,@NotNull UUID specialistId,@NotNull OffsetDateTime startAt,@Size(max=1000) String customerNote){}
 private final JdbcTemplate db; public AdminAppointmentController(JdbcTemplate db){this.db=db;}
 @PostMapping @Transactional public UUID create(@Valid @RequestBody Write x,Authentication actor){
  var services=db.query("select duration_minutes,price_toman from services where id=? and active=true",(r,n)->new Object[]{r.getInt(1),r.getObject(2)},x.serviceId());if(services.isEmpty())throw new NoSuchElementException("خدمت فعال پیدا نشد.");
  if(db.queryForObject("select count(*) from specialist_services ss join specialists sp on sp.id=ss.specialist_id where ss.specialist_id=? and ss.service_id=? and sp.active=true",Integer.class,x.specialistId(),x.serviceId())==0)throw new IllegalArgumentException("متخصص این خدمت را ارائه نمی‌دهد.");
  if(db.queryForObject("select count(*) from customers where id=? and archived=false",Integer.class,x.customerId())==0)throw new NoSuchElementException("مشتری پیدا نشد.");
  int duration=(int)services.getFirst()[0];Long price=(Long)services.getFirst()[1];var end=x.startAt().plusMinutes(duration);UUID id=UUID.randomUUID();String tracking=hash(UUID.randomUUID().toString());
  db.update("insert into appointments(id,customer_id,service_id,specialist_id,starts_at,ends_at,status,duration_snapshot,price_snapshot,customer_note,tracking_hash,source) values(?,?,?,?,?,?,'CONFIRMED',?,?,?,?, 'ADMIN')",id,x.customerId(),x.serviceId(),x.specialistId(),x.startAt(),end,duration,price,x.customerNote(),tracking);
  history(id,"CONFIRMED",actor.getName(),"ثبت دستی نوبت");return id;
 }
 @PutMapping("/{id}") @Transactional public void update(@PathVariable UUID id,@Valid @RequestBody Write x,Authentication actor){
  var services=db.query("select duration_minutes,price_toman from services where id=? and active=true",(r,n)->new Object[]{r.getInt(1),r.getObject(2)},x.serviceId());if(services.isEmpty())throw new NoSuchElementException("خدمت فعال پیدا نشد.");
  String status=db.query("select status from appointments where id=? for update",(r,n)->r.getString(1),id).stream().findFirst().orElseThrow(()->new NoSuchElementException("نوبت پیدا نشد."));
  if(!Set.of("PENDING","CONFIRMED").contains(status))throw new IllegalArgumentException("نوبت انجام‌شده یا لغوشده قابل ویرایش نیست.");
  int duration=(int)services.getFirst()[0];Long price=(Long)services.getFirst()[1];var end=x.startAt().plusMinutes(duration);
  db.update("update appointments set customer_id=?,service_id=?,specialist_id=?,starts_at=?,ends_at=?,duration_snapshot=?,price_snapshot=?,customer_note=?,updated_at=now(),version=version+1 where id=?",x.customerId(),x.serviceId(),x.specialistId(),x.startAt(),end,duration,price,x.customerNote(),id);
  db.update("insert into appointment_history(id,appointment_id,from_status,to_status,actor,reason) values(?,?,?,?,?,?)",UUID.randomUUID(),id,status,status,actor.getName(),"زمان یا جزئیات نوبت ویرایش شد.");
 }
 private void history(UUID id,String status,String actor,String reason){db.update("insert into appointment_history(id,appointment_id,to_status,actor,reason) values(?,?,?,?,?)",UUID.randomUUID(),id,status,actor,reason);db.update("insert into notifications(id,title,message,entity_id) values(?,?,?,?)",UUID.randomUUID(),"نوبت جدید ثبت شد","نوبت توسط پنل ثبت شد.",id);}
 private String hash(String x){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(x.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
}

