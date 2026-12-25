package com.example.dermarin.api;

import com.example.dermarin.api.ApiDtos.*;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.*;
import org.springframework.security.web.context.*;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/admin/auth")
public class AuthController {

 private final AuthenticationManager manager;

 public AuthController(AuthenticationManager manager) {
  this.manager = manager;
 }

 @PostMapping("/login")
 public UserView login(
         @Valid @RequestBody LoginInput body,
         HttpServletRequest request,
         HttpServletResponse response
 ) {
  var auth = manager.authenticate(
          UsernamePasswordAuthenticationToken.unauthenticated(
                  body.username(),
                  body.password()
          )
  );

  var context = SecurityContextHolder.createEmptyContext();
  context.setAuthentication(auth);
  SecurityContextHolder.setContext(context);

  return new UserView(
          auth.getName(),
          auth.getAuthorities().iterator().next()
                  .getAuthority().replace("ROLE_", "")
  );
 }

 @PostMapping("/logout")
 public void logout(HttpServletRequest request) {

  var session = request.getSession(false);

  if (session != null) {
   session.invalidate();
  }

  SecurityContextHolder.clearContext();
 }
}

