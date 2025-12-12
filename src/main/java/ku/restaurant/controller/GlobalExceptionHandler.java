package ku.restaurant.controller;


import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SecurityException;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.HashMap;
import java.util.Map;


@ControllerAdvice
public class GlobalExceptionHandler {

    Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {


        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));

        logger.error("JSON Input Error: {}", errors);

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> handleEntityNotFoundExceptions(
            EntityNotFoundException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(EntityExistsException.class)
    public ResponseEntity<String> handleEntityExistsExceptions(
            EntityExistsException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    // Handler for common JWT issues (bad signature, malformed, etc.)
    @ExceptionHandler({ SecurityException.class, MalformedJwtException.class, UnsupportedJwtException.class, IllegalArgumentException.class })
    public ResponseEntity<String> handleJwtExceptions(Exception ex) {
        logger.error("Invalid JWT: {}", ex.getMessage());
        return new ResponseEntity<>("Error: Invalid Token", HttpStatus.UNAUTHORIZED);
    }

    // Handler specifically for expired tokens
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<String> handleJwtExpiredException(ExpiredJwtException ex) {
        logger.warn("JWT expired: {}", ex.getMessage());
        return new ResponseEntity<>("Error: Token Expired", HttpStatus.UNAUTHORIZED);
    }


}