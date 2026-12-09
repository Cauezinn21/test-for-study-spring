package com.caue.testforstudy.globalhandler;

import com.caue.testforstudy.exceptions.FieldErrorsDto;
import com.caue.testforstudy.exceptions.UserAlreadyExistsException;
import com.caue.testforstudy.exceptions.UserNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.jspecify.annotations.Nullable;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.util.List;

@RestControllerAdvice
public class GlobalHandlerException extends ResponseEntityExceptionHandler {
    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<FieldErrorsDto> fieldErrors = ex.getFieldErrors().stream()
                .map(err -> new FieldErrorsDto(err.getField(), err.getDefaultMessage())).toList();

        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        problemDetail.setTitle("Invalid fields");
        problemDetail.setDetail("One or more fields are invalid.");
        problemDetail.setInstance(URI.create("/users"));
        problemDetail.setProperty("errors", fieldErrors);

        return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problemDetail);
    }
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handlerUserAlreadyExists(UserAlreadyExistsException ex){

        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT);

        problemDetail.setType(URI.create("http://localhost:8080/problems/user-already-exists"));
        problemDetail.setTitle("User already exists");
        problemDetail.setDetail("User with this email adress already exists");
        problemDetail.setInstance(URI.create("/users"));
        problemDetail.setProperty("code", "USER_ALREADY_EXISTS");

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetail);
    }
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ProblemDetail> handlerUserNotFoundException(UserNotFoundException ex){

        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);

        problemDetail.setType(URI.create("http://localhost:8080/problems/user-not-found"));
        problemDetail.setTitle("User Not Found");
        problemDetail.setDetail("It was not possible to delete the user because they do not exist");
        problemDetail.setInstance(URI.create("/users/"));
        problemDetail.setProperty("code", "USER_NOT_FOUND");

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetail);

    }

}
