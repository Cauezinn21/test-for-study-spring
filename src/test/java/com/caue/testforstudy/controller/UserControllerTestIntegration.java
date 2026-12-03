package com.caue.testforstudy.controller;

import com.caue.testforstudy.dto.UserRequestDto;
import com.caue.testforstudy.entity.User;
import com.caue.testforstudy.repository.UserRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.LocalDateTime;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class UserControllerTestIntegration {


    @Autowired
    RestTestClient restClientTest;

    @Autowired
    UserRepository userRepository;

    @BeforeEach
    void setUp(){
        userRepository.deleteAllInBatch();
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

        var response = restClientTest.post()
                .uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus()
                .is5xxServerError();


    }

    @Test
    void shouldReturnBadRequestWithFieldErrorsWhenFieldsAreNull() {
        var response = restClientTest.post()
                .uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":null,\"email\":null}")
                .exchange();

        response.expectStatus().isEqualTo(HttpStatus.BAD_REQUEST);
        response.expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.title").isEqualTo("Validation failed")
                .jsonPath("$.instance").isEqualTo("/users")
                .jsonPath("$.errors.length()").isEqualTo(2)
                .jsonPath("$.errors[?(@.field == 'name')].field")
                .isNotEmpty()
                .jsonPath("$.errors[?(@.field == 'email')].field")
                .isNotEmpty();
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