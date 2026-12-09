package com.tinomukaro.wiremit.exception;

import java.util.stream.Collectors;

import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail handleStatus(ResponseStatusException exception) {
        String reason = exception.getReason();

        return ProblemDetail.forStatusAndDetail(
                exception.getStatusCode(),
                reason != null ? reason : "Request failed");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(
            MethodArgumentNotValidException exception) {

        String detail = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error ->
                        error.getField() + ": " + error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining("; "));

        return ProblemDetail.forStatusAndDetail(
                BAD_REQUEST,
                detail.isBlank() ? "Invalid request" : detail);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleInvalidBody(
            HttpMessageNotReadableException exception) {

        return ProblemDetail.forStatusAndDetail(
                BAD_REQUEST,
                "Request body must be valid JSON with numeric "
                        + "customerId, recipientId and amount");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleInvalidParameter(
            MethodArgumentTypeMismatchException exception) {

        String detail =
                "Invalid value for parameter '" + exception.getName() + "'";

        if ("status".equals(exception.getName())) {
            detail = "status must be PENDING, PAID, FAILED or CANCELLED";
        }

        return ProblemDetail.forStatusAndDetail(BAD_REQUEST, detail);
    }
}
