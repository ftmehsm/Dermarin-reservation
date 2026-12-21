package com.example.dermarin.repository;

import com.example.dermarin.api.ApiDtos.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public class ClinicRepository {
 private final JdbcTemplate db;
 public ClinicRepository(JdbcTemplate db){this.db=db;}
 public List<ServiceView> services(String category,boolean admin){
  String sql="select id,name,category,description,duration_minutes,price_toman from services "+(admin?"":"where active=true and online_booking=true ")+(category==null?"":"and category=? ")+"order by name";
  return category==null?db.query(sql,(r,n)->new ServiceView(r.getObject(1,UUID.class),r.getString(2),r.getString(3),r.getString(4),r.getInt(5),(Long)r.getObject(6))):db.query(sql,(r,n)->new ServiceView(r.getObject(1,UUID.class),r.getString(2),r.getString(3),r.getString(4),r.getInt(5),(Long)r.getObject(6)),category);
 }
 public List<SpecialistView> specialists(UUID serviceId,boolean admin){
  String sql="select distinct s.id,s.display_name,s.title,s.bio,s.photo_url from specialists s left join specialist_services ss on ss.specialist_id=s.id "+(serviceId==null?"":"and ss.service_id=? ")+(admin?"":"where s.active=true ")+"order by s.display_name";
  var rows=serviceId==null?db.query(sql,(r,n)->new SpecialistView(r.getObject(1,UUID.class),r.getString(2),r.getString(3),r.getString(4),r.getString(5),List.of())):db.query(sql,(r,n)->new SpecialistView(r.getObject(1,UUID.class),r.getString(2),r.getString(3),r.getString(4),r.getString(5),List.of()),serviceId);
  return rows.stream().map(s->new SpecialistView(s.id(),s.displayName(),s.title(),s.bio(),s.photoUrl(),db.query("select service_id from specialist_services where specialist_id=?",(r,n)->r.getObject(1,UUID.class),s.id()))).toList();
 }
 public Map<String,Object> service(UUID id){return db.queryForMap("select * from services where id=?",id);}
 public Map<String,Object> specialist(UUID id){return db.queryForMap("select * from specialists where id=?",id);}
}

