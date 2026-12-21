package com.example.dermarin.api;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(MethodArgumentNotValidException.class)
 ProblemDetail validation(MethodArgumentNotValidException e){var p=ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);p.setTitle("ورودی نامعتبر است");p.setProperty("fieldErrors",e.getBindingResult().getFieldErrors().stream().map(x->Map.of("field",x.getField(),"message",Objects.toString(x.getDefaultMessage(),"نامعتبر"))).toList());return p;}
 @ExceptionHandler(NoSuchElementException.class)
 ProblemDetail missing(NoSuchElementException e){var p=ProblemDetail.forStatus(HttpStatus.NOT_FOUND);p.setTitle("مورد پیدا نشد");p.setDetail(e.getMessage());return p;}
 @ExceptionHandler(IllegalArgumentException.class)
 ProblemDetail bad(IllegalArgumentException e){var p=ProblemDetail.forStatus(HttpStatus.CONFLICT);p.setTitle("درخواست قابل انجام نیست");p.setDetail(e.getMessage());return p;}
 @ExceptionHandler(DataIntegrityViolationException.class)
 ProblemDetail conflict(DataIntegrityViolationException e){var p=ProblemDetail.forStatus(HttpStatus.CONFLICT);p.setTitle("این زمان دیگر آزاد نیست");p.setProperty("code","SLOT_UNAVAILABLE");return p;}
}

