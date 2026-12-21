package com.example.dermarin.api;

import com.example.dermarin.service.PhoneNumbers;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/v1/admin")
public class AdminCrudController {
 public record CustomerWrite(@NotBlank @Size(max=100) String firstName,@NotBlank @Size(max=100) String lastName,@NotBlank String mobile,@Email String email,@Size(max=4000) String notes){}
 public record SpecialistWrite(@NotBlank @Size(max=160) String displayName,@Size(max=160) String title,@Size(max=3000) String bio,@Size(max=1000) String photoUrl,boolean active){}
 private final JdbcTemplate db;
 public AdminCrudController(JdbcTemplate db){this.db=db;}
 @PostMapping("/customers") @Transactional public UUID createCustomer(@Valid @RequestBody CustomerWrite x,Authentication actor){UUID id=UUID.randomUUID();db.update("insert into customers(id,first_name,last_name,mobile,email,internal_note) values(?,?,?,?,?,?)",id,x.firstName(),x.lastName(),PhoneNumbers.canonical(x.mobile()),x.email(),x.notes());audit(actor,"CUSTOMER_CREATE","CUSTOMER",id);return id;}
 @PutMapping("/customers/{id}") @Transactional public void updateCustomer(@PathVariable UUID id,@Valid @RequestBody CustomerWrite x,Authentication actor){if(db.update("update customers set first_name=?,last_name=?,mobile=?,email=?,internal_note=?,updated_at=now() where id=? and archived=false",x.firstName(),x.lastName(),PhoneNumbers.canonical(x.mobile()),x.email(),x.notes(),id)==0)throw new NoSuchElementException("مشتری پیدا نشد.");audit(actor,"CUSTOMER_UPDATE","CUSTOMER",id);}
 @DeleteMapping("/customers/{id}") public void archiveCustomer(@PathVariable UUID id,Authentication actor){if(db.update("update customers set archived=true where id=?",id)==0)throw new NoSuchElementException("مشتری پیدا نشد.");audit(actor,"CUSTOMER_ARCHIVE","CUSTOMER",id);}
 @PutMapping("/specialists/{id}") @Transactional public void updateSpecialist(@PathVariable UUID id,@Valid @RequestBody SpecialistWrite x,Authentication actor){if(db.update("update specialists set display_name=?,title=?,bio=?,photo_url=?,active=?,updated_at=now() where id=?",x.displayName(),x.title(),x.bio(),x.photoUrl(),x.active(),id)==0)throw new NoSuchElementException("متخصص پیدا نشد.");audit(actor,"SPECIALIST_UPDATE","SPECIALIST",id);}
 @GetMapping("/appointments/{id}") public Map<String,Object> appointment(@PathVariable UUID id){return db.queryForMap("select a.*,c.first_name,c.last_name,c.mobile,c.email,s.name service_name,sp.display_name specialist_name from appointments a join customers c on c.id=a.customer_id join services s on s.id=a.service_id join specialists sp on sp.id=a.specialist_id where a.id=?",id);}
 @GetMapping("/appointments/{id}/history") public List<Map<String,Object>> history(@PathVariable UUID id){return db.queryForList("select from_status,to_status,actor,reason,created_at from appointment_history where appointment_id=? order by created_at",id);}
 private void audit(Authentication actor,String action,String type,UUID id){db.update("insert into audit_events(id,actor,action,entity_type,entity_id) values(?,?,?,?,?)",UUID.randomUUID(),actor.getName(),action,type,id);}
}



