package com.aadarsh.library.web;
import java.util.NoSuchElementException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class ApiErrors {
  @ExceptionHandler({IllegalStateException.class, DataIntegrityViolationException.class})
  ProblemDetail conflict(){ return ProblemDetail.forStatus(HttpStatus.CONFLICT); }
  @ExceptionHandler(NoSuchElementException.class) ProblemDetail missing(){ return ProblemDetail.forStatus(HttpStatus.NOT_FOUND); }
  @ExceptionHandler(AuthenticationException.class) ProblemDetail denied(){ return ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED); }
}
