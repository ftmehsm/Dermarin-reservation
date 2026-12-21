package com.example.dermarin.api;

import com.example.dermarin.api.ApiDtos.*;
import jakarta.validation.Valid;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {
 private final JdbcTemplate db;
 public AdminController(JdbcTemplate db){this.db=db;}
 @GetMapping("/auth/me") public UserView me(Authentication a){return new UserView(a.getName(),a.getAuthorities().iterator().next().getAuthority().replace("ROLE_",""));}
 @GetMapping("/services") public List<Map<String,Object>> services(){return db.queryForList("select * from services order by name");}
 @PostMapping("/services") public UUID createService(@Valid @RequestBody ServiceWrite x){UUID id=UUID.randomUUID();db.update("insert into services(id,name,category,description,duration_minutes,price_toman,active,online_booking) values(?,?,?,?,?,?,?,?)",id,x.name(),x.category(),x.description(),x.durationMinutes(),x.priceToman(),x.active(),x.onlineBooking());return id;}
 @PutMapping("/services/{id}") public void updateService(@PathVariable UUID id,@Valid @RequestBody ServiceWrite x){if(db.update("update services set name=?,category=?,description=?,duration_minutes=?,price_toman=?,active=?,online_booking=?,updated_at=now() where id=?",x.name(),x.category(),x.description(),x.durationMinutes(),x.priceToman(),x.active(),x.onlineBooking(),id)==0)throw new NoSuchElementException("خدمت پیدا نشد.");}
 @DeleteMapping("/services/{id}") public void archiveService(@PathVariable UUID id){if(db.update("update services set active=false,online_booking=false where id=?",id)==0)throw new NoSuchElementException("خدمت پیدا نشد.");}
 @GetMapping("/specialists") public List<Map<String,Object>> specialists(){var rows=db.queryForList("select * from specialists order by display_name");for(var row:rows){UUID id=(UUID)row.get("id");row.put("serviceIds",db.query("select service_id from specialist_services where specialist_id=?",(r,n)->r.getObject(1,UUID.class),id));}return rows;}
 @PostMapping("/specialists") public UUID createSpecialist(@RequestBody Map<String,Object> x){UUID id=UUID.randomUUID();db.update("insert into specialists(id,display_name,title,bio,active) values(?,?,?,?,?)",id,x.get("displayName"),x.get("title"),x.get("bio"),x.getOrDefault("active",true));return id;}
 @GetMapping("/appointments") public List<Map<String,Object>> appointments(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="25")int size){int n=Math.max(1,Math.min(size,100));return db.queryForList("select a.id,a.customer_id,a.service_id,a.specialist_id,a.starts_at,a.ends_at,a.status,a.duration_snapshot,a.price_snapshot,a.customer_note,a.cancellation_reason,a.created_at,a.updated_at,c.first_name,c.last_name,c.mobile,s.name service_name,sp.display_name specialist_name from appointments a join customers c on c.id=a.customer_id join services s on s.id=a.service_id join specialists sp on sp.id=a.specialist_id order by a.starts_at desc limit ? offset ?",n,Math.max(0,page)*n);}
 @PostMapping("/appointments/{id}/status") @org.springframework.transaction.annotation.Transactional public void status(@PathVariable UUID id,@Valid @RequestBody StatusWrite x,Authentication actor){
  Map<String,Set<String>> transitions=Map.of("PENDING",Set.of("CONFIRMED","CANCELLED"),"CONFIRMED",Set.of("COMPLETED","CANCELLED","NO_SHOW"));
  String old=db.query("select status from appointments where id=? for update",(r,n)->r.getString(1),id).stream().findFirst().orElseThrow(()->new NoSuchElementException("نوبت پیدا نشد."));
  if(!transitions.getOrDefault(old,Set.of()).contains(x.status()))throw new IllegalArgumentException("تغییر وضعیت نوبت مجاز نیست.");
  if(x.status().equals("CANCELLED")&&(x.reason()==null||x.reason().isBlank()))throw new IllegalArgumentException("علت لغو را وارد کنید.");
  db.update("update appointments set status=?,cancellation_reason=?,version=version+1 where id=?",x.status(),x.status().equals("CANCELLED")?x.reason():null,id);db.update("insert into appointment_history(id,appointment_id,from_status,to_status,actor,reason) values(?,?,?,?,?,?)",UUID.randomUUID(),id,old,x.status(),actor.getName(),x.reason());db.update("insert into notifications(id,title,message,entity_id) values(?,?,?,?)",UUID.randomUUID(),"وضعیت نوبت تغییر کرد","وضعیت نوبت به "+x.status()+" تغییر کرد.",id);
 }
 @PostMapping("/appointments/{id}/payments") public UUID payment(@PathVariable UUID id,@Valid @RequestBody PaymentWrite x,Authentication actor){UUID pid=UUID.randomUUID();db.update("insert into payments(id,appointment_id,amount_toman,method,recorded_by) values(?,?,?,?,?)",pid,id,x.amountToman(),x.method(),actor.getName());return pid;}
 @GetMapping("/payments") public List<Map<String,Object>> payments(){return db.queryForList("select * from payments order by created_at desc");}
 @GetMapping("/notifications") public List<Map<String,Object>> notifications(){return db.queryForList("select * from notifications order by created_at desc limit 100");}
 @PatchMapping("/notifications/{id}/read") public void read(@PathVariable UUID id){db.update("update notifications set read_at=now() where id=?",id);}
 @GetMapping("/settings") public Map<String,Object> settings(){var row=db.queryForMap("select * from clinic_settings where id=1");row.put("workingHours",db.queryForList("select weekday,starts,ends from clinic_hours order by weekday,starts"));return row;}
 @PatchMapping("/settings") public void settings(@RequestBody Map<String,Object> x){db.update("update clinic_settings set clinic_name=?,phone=?,address=?,timezone=?,online_booking=?,cancellation_policy=?,configured=true where id=1",x.get("clinicName"),x.get("phone"),x.get("address"),x.getOrDefault("timezone","Asia/Tehran"),x.getOrDefault("onlineBooking",false),x.get("cancellationPolicy"));}
}





