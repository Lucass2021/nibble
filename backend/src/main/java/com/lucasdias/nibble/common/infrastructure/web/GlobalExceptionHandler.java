package com.lucasdias.nibble.common.infrastructure.web;

import com.lucasdias.nibble.auth.domain.InvalidLoginException;
import com.lucasdias.nibble.auth.domain.TooManyLoginRequestsException;
import com.lucasdias.nibble.topic.domain.InvalidLlmKeyException;
import com.lucasdias.nibble.topic.domain.LlmResponseException;
import com.lucasdias.nibble.topic.domain.LlmUnavailableException;
import com.lucasdias.nibble.user.domain.UserNotFoundException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    record InvalidField(String field, String message) {}

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException error, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<InvalidField> errors = error.getFieldErrors().stream()
                .map(field -> new InvalidField(field.getField(), field.getDefaultMessage()))
                .toList();

        ProblemDetail problem = error.getBody();
        problem.setProperty("code", "VALIDATION_ERROR");
        problem.setProperty("errors", errors);
        return handleExceptionInternal(error, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleServletRequestBindingException(
            ServletRequestBindingException error, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        ProblemDetail problem = error.getBody();
        problem.setProperty("code", "MISSING_HEADER");
        return handleExceptionInternal(error, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException error, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, "Failed to read request");
        problem.setProperty("code", "INVALID_JSON");
        return handleExceptionInternal(error, problem, headers, status, request);
    }

    @ExceptionHandler(InvalidLoginException.class)
    public ProblemDetail handleInvalidLogin(InvalidLoginException error) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, error.getMessage());
        problem.setProperty("code", "INVALID_LOGIN");
        return problem;
    }

    @ExceptionHandler(TooManyLoginRequestsException.class)
    public ProblemDetail handleTooManyLoginRequests(TooManyLoginRequestsException error) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS, error.getMessage());
        problem.setProperty("code", "TOO_MANY_LOGIN_REQUESTS");
        return problem;
    }

    @ExceptionHandler(LlmResponseException.class)
    public ProblemDetail handleLlmResponse(LlmResponseException error) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, error.getMessage());
        problem.setProperty("code", "LLM_INVALID_RESPONSE");
        log.error("LLM call failed", error);
        return problem;
    }

    @ExceptionHandler(InvalidLlmKeyException.class)
    public ProblemDetail handleInvalidLlmKey(InvalidLlmKeyException error) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, error.getMessage());
        problem.setProperty("code", "LLM_INVALID_KEY");
        return problem;
    }

    @ExceptionHandler(LlmUnavailableException.class)
    public ProblemDetail handleLlmUnavailable(LlmUnavailableException error) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.GATEWAY_TIMEOUT, error.getMessage());
        problem.setProperty("code", "LLM_UNAVAILABLE");
        log.error("LLM call failed", error);
        return problem;
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ProblemDetail handleUserNotFound(UserNotFoundException error) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, error.getMessage());
        problem.setProperty("code", "USER_NOT_FOUND");
        return problem;
    }
}
