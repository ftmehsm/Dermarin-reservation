package com.example.dermarin.service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
@Service
public class HoldExpirationService {
 private final JdbcTemplate db;
 public HoldExpirationService(JdbcTemplate db){this.db=db;}
 @Scheduled(fixedDelayString="${BOOKING_EXPIRY_CHECK_MS:60000}")
 @Transactional public void expire(){
  Boolean ready=db.queryForObject("select to_regclass(?) is not null",Boolean.class,"public.appointments");
  if(!Boolean.TRUE.equals(ready))return;
  var ids=db.query("select id from appointments where status='PENDING' and hold_expires_at < now()",(r,n)->r.getObject(1,UUID.class));
  for(UUID id:ids){db.update("update appointments set status='EXPIRED',version=version+1 where id=? and status='PENDING'",id);db.update("insert into appointment_history(id,appointment_id,from_status,to_status,actor,reason) values(?,?,?,'EXPIRED','SYSTEM','درخواست رزرو در زمان مقرر تأیید نشد.')",UUID.randomUUID(),id,"PENDING");}
 }
}
