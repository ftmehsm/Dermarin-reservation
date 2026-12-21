package com.example.dermarin.api;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/admin/auth")
public class CsrfController {
 @GetMapping("/csrf") public CsrfToken csrf(CsrfToken token){return token;}
}

