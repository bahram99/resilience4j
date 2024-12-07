package com.example.resilience.Resilience4j;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import javax.servlet.http.HttpServletRequest;

@ControllerAdvice
@RestController
public class SuniarExceptionAdvice extends ResponseEntityExceptionHandler {

    @ExceptionHandler(CallNotPermittedException.class)
    public ResponseEntity handleCallNotPermittedException() {
        return new ResponseEntity("درخواست بیش از حد مجاز. لطفا چند دقیقه دیگر تلاش کنید",HttpStatus.BAD_REQUEST);
    }
}
