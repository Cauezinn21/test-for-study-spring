package com.caue.testforstudy.controller;

import com.caue.testforstudy.dto.UserRequestDto;
import com.caue.testforstudy.entity.User;
import com.caue.testforstudy.exceptions.FieldErrorsDto;
import com.caue.testforstudy.repository.UserRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class UserControllerTestIntegration {


    @Autowired
    RestTestClient restClientTest;

    @Autowired
    UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

//    @Autowired
//    BindingResult bindingResult;

    @BeforeEach
    void setUp(){
        userRepository.deleteAllInBatch();
//        bindingResult.addError(new FieldError("userRequestDto", "email", "Email cannot be null"));
    }


    @Test
    void shouldCreateAndPersistUser(){
        var request = new UserRequestDto("Cauê", "caue@gmail.com");

        restClientTest.post().uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus()
                .isCreated();

        Assertions.assertThat(userRepository.count()).isEqualTo(1);


    }
    @Test
    void shouldntCreateAndPersistUser(){

        userRepository.save(new User(null, "Cauê", "cauê@gmail.com", LocalDateTime.now()));

        var request = new UserRequestDto("Cauê", "cauê@gmail.com");

        restClientTest.post()
                .uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus()
                .is4xxClientError();


    }

    @Test
    void shouldReturnBadRequestWithFieldErrorsWhenFieldEmailIsInvalid() {
        UserRequestDto userRequestDto = new UserRequestDto("caueahh", "caue123");

        BindingResult bindingResult = new BeanPropertyBindingResult(userRequestDto, "userRequestDto");

        bindingResult.addError(new FieldError("userRequestDto", "email","Email cannot be null"));

        MethodArgumentNotValidException methodArgumentNotValidException = new MethodArgumentNotValidException(null, bindingResult);


        FieldError email = methodArgumentNotValidException.getFieldError("email");

        List<FieldErrorsDto> list = methodArgumentNotValidException.getFieldErrors()
                .stream()
                .map(err -> new FieldErrorsDto(err.getField(), err.getDefaultMessage())).toList();

        Map<String, List<FieldErrorsDto>> errors = Collections.singletonMap("errors", list);
        LinkedHashMap linkedHashMap = objectMapper.convertValue(errors, LinkedHashMap.class);


        restClientTest.post().uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(userRequestDto)
                .exchange()
                .expectStatus().is4xxClientError()
                .expectBody(ProblemDetail.class)
                .value(problemDetail -> {
                    Assertions.assertThat(problemDetail.getStatus()).isEqualTo(400);
                    Assertions.assertThat(problemDetail.getTitle()).isEqualTo("Invalid fields");
                    Assertions.assertThat(problemDetail.getDetail()).isEqualTo("One or more fields are invalid.");
                    Assertions.assertThat(problemDetail.getInstance()).isEqualTo(URI.create("/users"));
                    Assertions.assertThat(problemDetail.getProperties()).isEqualTo(linkedHashMap);
                });

    }

    @Test
    void shouldReturnBadRequestWithFieldErrorsWhenFieldNameIsInvalid(){
        UserRequestDto userRequestDto = new UserRequestDto("", "caue@gmail.com");

        BindingResult bindingResult = new BeanPropertyBindingResult(userRequestDto, "userRequestDto");

        MethodArgumentNotValidException methodArgumentNotValidException = new MethodArgumentNotValidException(null, bindingResult);

        bindingResult.addError(new FieldError("userRequestDto", "name", "Name cannot be null or empty"));

        List<FieldErrorsDto> list = methodArgumentNotValidException.getFieldErrors()
                .stream()
                .map(err -> new FieldErrorsDto(err.getField(), err.getDefaultMessage()))
                .toList();

        Map<String, List<FieldErrorsDto>> errors = Collections.singletonMap("errors", list);

        LinkedHashMap linkedHashMap = objectMapper.convertValue(errors, LinkedHashMap.class);

        restClientTest.post()
                .uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(userRequestDto)
                .exchange()
                .expectBody(ProblemDetail.class)
                .value(problemDetail -> {
                    Assertions.assertThat(problemDetail.getStatus()).isEqualTo(400);
                    Assertions.assertThat(problemDetail.getTitle()).isEqualTo("Invalid fields");
                    Assertions.assertThat(problemDetail.getDetail()).isEqualTo("One or more fields are invalid.");
                    Assertions.assertThat(problemDetail.getInstance()).isEqualTo(URI.create("/users"));
                    Assertions.assertThat(problemDetail.getProperties()).isEqualTo(linkedHashMap);
                });
    }

    @Test
    void shouldFindById(){
        userRepository.save(new User(null, "Cauê", "caue@gmail.com", LocalDateTime.now()));

        restClientTest.get().uri("/users/{id}", 1L)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(User.class);

    }

    @Test
    void contextLoads() {
    }
}