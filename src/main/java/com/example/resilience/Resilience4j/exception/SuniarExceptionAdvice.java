package com.example.resilience.Resilience4j.exception;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.concurrent.TimeoutException;

@ControllerAdvice
@RestController
public class SuniarExceptionAdvice extends ResponseEntityExceptionHandler {

    @ExceptionHandler(CallNotPermittedException.class)
    public ResponseEntity handleCallNotPermittedException() {
        return new ResponseEntity("درخواست بیش از حد مجاز. لطفا چند دقیقه دیگر تلاش کنید",HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(TimeoutException.class)
    public ResponseEntity handleTimeoutException() {
        return new ResponseEntity("درخواست شما از ۴ ثانیه بیشتر زمان برد ",HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        if (ex.getMessage().contains("Rate limit exceeded")) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(ex.getMessage());
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }
}
