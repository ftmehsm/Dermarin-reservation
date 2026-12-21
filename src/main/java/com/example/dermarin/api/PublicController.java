package com.example.dermarin.api;

import com.example.dermarin.api.ApiDtos.*;
import com.example.dermarin.repository.ClinicRepository;
import com.example.dermarin.service.*;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/public")
public class PublicController {
 private final ClinicRepository catalog; private final AvailabilityService availability;private final BookingService bookings;private final JdbcTemplate db;
 public PublicController(ClinicRepository catalog,AvailabilityService availability,BookingService bookings,JdbcTemplate db){this.catalog=catalog;this.availability=availability;this.bookings=bookings;this.db=db;}
 @GetMapping("/services") public List<ServiceView> services(@RequestParam(required=false)String category){return catalog.services(category,false);}
 @GetMapping("/specialists") public List<SpecialistView> specialists(@RequestParam(required=false)UUID serviceId){return catalog.specialists(serviceId,false);}
 @GetMapping("/clinic") public Map<String,Object> clinic(){return db.queryForMap("select clinic_name,phone,address,timezone,online_booking,cancellation_policy,configured from clinic_settings where id=1");}
 @GetMapping("/availability") public List<SlotView> availability(@RequestParam UUID serviceId,@RequestParam UUID specialistId,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to){return availability.slots(serviceId,specialistId,from,to);}
 @PostMapping("/bookings") public BookingView create(@Valid @RequestBody BookingInput body,@RequestHeader(value="Idempotency-Key",required=false)String key){return bookings.create(body,key);}
 @GetMapping("/bookings/{trackingCode}") public TrackingView lookup(@PathVariable String trackingCode){return bookings.lookup(trackingCode);}
 @PostMapping("/bookings/{trackingCode}/cancel") public Map<String,String> cancel(@PathVariable String trackingCode){bookings.cancel(trackingCode);return Map.of("status","CANCELLED");}
 @PostMapping("/contact-messages") public Map<String,String> contact(@Valid @RequestBody ContactInput body){bookings.contact(body);return Map.of("status","RECEIVED");}
}


