package com.PixBrew.vocabMitra.exception;

import com.PixBrew.vocabMitra.dto.GlobalExceptionResponseDto;
import com.PixBrew.vocabMitra.dto.ValidationExceptionResponseDto;
import com.razorpay.RazorpayException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<GlobalExceptionResponseDto> handleRuntimeException(
            RuntimeException ex, HttpServletRequest request) {

        GlobalExceptionResponseDto exceptionDto = new GlobalExceptionResponseDto();
        exceptionDto.setTimestamp(Instant.now());
        exceptionDto.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        exceptionDto.setError(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
        exceptionDto.setMessage(exceptionDto.getMessage());
        exceptionDto.setPath(request.getRequestURI());

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(exceptionDto);
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<GlobalExceptionResponseDto> handleIllegalArgumentException(
            UserDoesNotExistException e, HttpServletRequest request) {
        GlobalExceptionResponseDto exceptionResponseDto = new GlobalExceptionResponseDto();
        exceptionResponseDto.setTimestamp(Instant.now());
        exceptionResponseDto.setStatusCode(HttpStatus.BAD_REQUEST.value());
        exceptionResponseDto.setError(HttpStatus.BAD_REQUEST.getReasonPhrase());
        exceptionResponseDto.setMessage(e.getMessage());
        exceptionResponseDto.setPath(request.getRequestURI());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(exceptionResponseDto);
    }
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<GlobalExceptionResponseDto> handleAuthenticationException(
            AuthenticationException e, HttpServletRequest request) {
        GlobalExceptionResponseDto exceptionResponseDto = new GlobalExceptionResponseDto();
        exceptionResponseDto.setTimestamp(Instant.now());
        exceptionResponseDto.setStatusCode(HttpStatus.UNAUTHORIZED.value());
        exceptionResponseDto.setError(HttpStatus.UNAUTHORIZED.getReasonPhrase());
        exceptionResponseDto.setMessage(e.getMessage());
        exceptionResponseDto.setPath(request.getRequestURI());

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(exceptionResponseDto);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<GlobalExceptionResponseDto> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException e, HttpServletRequest request) {
        GlobalExceptionResponseDto exceptionResponseDto = new GlobalExceptionResponseDto();
        exceptionResponseDto.setTimestamp(Instant.now());
        exceptionResponseDto.setStatusCode(HttpStatus.BAD_REQUEST.value());
        exceptionResponseDto.setError(HttpStatus.BAD_REQUEST.getReasonPhrase());
        exceptionResponseDto.setMessage(e.getMessage());
        exceptionResponseDto.setPath(request.getRequestURI());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(exceptionResponseDto);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationExceptionResponseDto> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fieldError ->
                        fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage()));

        ValidationExceptionResponseDto exceptionResponseDto = new ValidationExceptionResponseDto();
        exceptionResponseDto.setTimestamp(Instant.now());
        exceptionResponseDto.setStatusCode(HttpStatus.BAD_REQUEST.value());
        exceptionResponseDto.setError(HttpStatus.BAD_REQUEST.getReasonPhrase());
        exceptionResponseDto.setMessage(ex.getMessage());
        exceptionResponseDto.setPath(request.getRequestURI());
        exceptionResponseDto.setFieldErrors(fieldErrors);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(exceptionResponseDto);
    }
    @ExceptionHandler(RecordNotFoundException.class)
    public ResponseEntity<GlobalExceptionResponseDto> handleRecordNotFoundException(
            RecordNotFoundException ex, HttpServletRequest request) {

        GlobalExceptionResponseDto exceptionDto = new GlobalExceptionResponseDto();
        exceptionDto.setTimestamp(Instant.now());
        exceptionDto.setStatusCode(HttpStatus.NOT_FOUND.value());
        exceptionDto.setError(HttpStatus.NOT_FOUND.getReasonPhrase());
        exceptionDto.setMessage(ex.getMessage());
        exceptionDto.setPath(request.getRequestURI());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(exceptionDto);
    }
    @ExceptionHandler(DuplicateRecordException.class)
    public ResponseEntity<GlobalExceptionResponseDto> handleDuplicateRecordException(
            DuplicateRecordException ex, HttpServletRequest request) {

        GlobalExceptionResponseDto exceptionDto = new GlobalExceptionResponseDto();
        exceptionDto.setTimestamp(Instant.now());
        exceptionDto.setStatusCode(HttpStatus.CONFLICT.value());
        exceptionDto.setError(HttpStatus.CONFLICT.getReasonPhrase());
        exceptionDto.setMessage(ex.getMessage());
        exceptionDto.setPath(request.getRequestURI());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(exceptionDto);
    }
    @ExceptionHandler(RazorpayException.class)
    public ResponseEntity<GlobalExceptionResponseDto> handleRazorpayException(
            RazorpayException e, HttpServletRequest request) {
        GlobalExceptionResponseDto exceptionResponseDto = new GlobalExceptionResponseDto();
        exceptionResponseDto.setTimestamp(Instant.now());
        exceptionResponseDto.setStatusCode(HttpStatus.NOT_IMPLEMENTED.value());
        exceptionResponseDto.setError(HttpStatus.NOT_IMPLEMENTED.getReasonPhrase());
        exceptionResponseDto.setMessage(e.getMessage());
        exceptionResponseDto.setPath(request.getRequestURI());

        return ResponseEntity
                .status(HttpStatus.NOT_IMPLEMENTED)
                .body(exceptionResponseDto);
    }
    @ExceptionHandler(UserDoesNotExistException.class)
    public ResponseEntity<GlobalExceptionResponseDto> handleUserDoesNotExistException(
            UserDoesNotExistException e, HttpServletRequest request) {
        GlobalExceptionResponseDto exceptionResponseDto = new GlobalExceptionResponseDto();
        exceptionResponseDto.setTimestamp(Instant.now());
        exceptionResponseDto.setStatusCode(HttpStatus.BAD_REQUEST.value());
        exceptionResponseDto.setError(HttpStatus.BAD_REQUEST.getReasonPhrase());
        exceptionResponseDto.setMessage(e.getMessage());
        exceptionResponseDto.setPath(request.getRequestURI());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(exceptionResponseDto);
    }
    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<GlobalExceptionResponseDto> handleInvalidTokenException(
            InvalidTokenException e, HttpServletRequest request) {
        GlobalExceptionResponseDto exceptionResponseDto = new GlobalExceptionResponseDto();
        exceptionResponseDto.setTimestamp(Instant.now());
        exceptionResponseDto.setStatusCode(HttpStatus.BAD_REQUEST.value());
        exceptionResponseDto.setError(HttpStatus.BAD_REQUEST.getReasonPhrase());
        exceptionResponseDto.setMessage(e.getMessage());
        exceptionResponseDto.setPath(request.getRequestURI());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(exceptionResponseDto);
    }

    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<GlobalExceptionResponseDto> handleBadCredentials(
        BadCredentialsException e, HttpServletRequest request) {
            GlobalExceptionResponseDto exceptionResponseDto = new GlobalExceptionResponseDto();
            exceptionResponseDto.setTimestamp(Instant.now());
            exceptionResponseDto.setStatusCode(HttpStatus.UNAUTHORIZED.value());
            exceptionResponseDto.setError(HttpStatus.UNAUTHORIZED.getReasonPhrase());
            exceptionResponseDto.setMessage("Incorrect username or password.");
            exceptionResponseDto.setPath(request.getRequestURI());

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(exceptionResponseDto);
        }
}
