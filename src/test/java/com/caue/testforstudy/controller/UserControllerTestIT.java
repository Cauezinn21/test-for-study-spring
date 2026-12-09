package com.caue.testforstudy.controller;

import com.caue.testforstudy.dto.UserRequestDto;
import com.caue.testforstudy.dto.UserResponseDto;
import com.caue.testforstudy.entity.User;
import com.caue.testforstudy.exceptions.FieldErrorsDto;
import com.caue.testforstudy.repository.UserRepository;
import static org.assertj.core.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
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
class UserControllerTestIT {

    @Autowired
    RestTestClient restClientTest;

    @Autowired
    UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    User user;

    UserRequestDto userRequestDto;



    @BeforeEach
    void setUp(){
        userRepository.deleteAllInBatch();

        user = User.builder().name("Cauê").email("caue@gmail.com").build();

        userRequestDto = new UserRequestDto("Cauê", "caue@gmail.com");

    }

    @Nested
    class TestOfPersistence{

        @Test
        void shouldCreateAndPersistUser(){

            restClientTest.post().uri("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(userRequestDto)
                    .exchange()
                    .expectStatus()
                    .isCreated();

            assertThat(userRepository.count()).isEqualTo(1);
            assertThat(user.getId()).isEqualTo(1L);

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
                    .isEqualTo(HttpStatus.CONFLICT);


        }
    }


    @Test
    void shouldReturnBadRequestWithFieldErrorsWhenFieldEmailIsInvalid() {
        UserRequestDto userRequestDto = new UserRequestDto("caueahh", "caue123");


        restClientTest.post().uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(userRequestDto)
                .exchange()
                .expectStatus().is4xxClientError()
                .expectBody(ProblemDetail.class)
                .value(problemDetail -> {
                    assertThat(problemDetail.getStatus()).isEqualTo(400);
                    assertThat(problemDetail.getTitle()).isEqualTo("Invalid fields");
                    assertThat(problemDetail.getDetail()).isEqualTo("One or more fields are invalid.");
                    assertThat(problemDetail.getInstance()).isEqualTo(URI.create("/users"));
                    assertThat(problemDetail.getProperties()).isEqualTo(linkedHashMap);
                });

    }

    @Test
    void shouldReturnBadRequestWithFieldErrorsWhenFieldNameIsInvalid(){
        UserRequestDto userRequestDto = new UserRequestDto("", "caue@gmail.com");

        restClientTest.post()
                .uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(userRequestDto)
                .exchange()
                .expectBody(ProblemDetail.class)
                .value(problemDetail -> {
                    assertThat(problemDetail.getStatus()).isEqualTo(400);
                    assertThat(problemDetail.getTitle()).isEqualTo("Invalid fields");
                    assertThat(problemDetail.getDetail()).isEqualTo("One or more fields are invalid.");
                    assertThat(problemDetail.getInstance()).isEqualTo(URI.create("/users"));
                    assertThat(problemDetail.getProperties()).isEqualTo();
                });
    }

    @Test
    void shouldFindById(){
        userRepository.save(new User(null, "Cauê", "caue@gmail.com", LocalDateTime.now()));

        var request = restClientTest.get().uri("/users/{id}", 1L)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(UserResponseDto.class)
                .value(user -> {
                    assertThat(user.id()).isEqualTo(1L);
                });



    }

    @Test
    void shouldReturnUserNotFoundWhenUserNotExistInDelete(){
        User cauê = User.builder().name("Cauê").email("caue@gmail.com").build();

        userRepository.save(cauê);

        var request = restClientTest.delete().uri("/users/{id}", 2L)
                .exchange()
                .expectStatus()
                .isNotFound()
                .expectBody(ProblemDetail.class)
                .value(problemDetail ->{
                    assertThat(problemDetail.getStatus()).isEqualTo(404);
                });



    }

}