package com.caue.testforstudy.controller;

import com.caue.testforstudy.TestcontainersConfiguration;
import com.caue.testforstudy.dto.UserRequestDto;
import com.caue.testforstudy.dto.UserResponseDto;
import com.caue.testforstudy.entity.User;
import com.caue.testforstudy.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("UserController Integration Tests")
class UserControllerTestIT {

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAllInBatch();
    }

    @Nested
    @DisplayName("POST /users")
    class CreateUserIntegrationTests {

        @Test
        @DisplayName("Should create and persist user when request is valid")
        void shouldCreateAndPersistUserWhenRequestIsValid() {
            // given
            var request = new UserRequestDto("Cauê", "caue@gmail.com");

            // when / then
            restTestClient.post()
                    .uri("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .exchange()
                    .expectStatus().isCreated()
                    .expectBody(UserResponseDto.class)
                    .value(response -> {
                        assertThat(response.id()).isNotNull();
                        assertThat(response.name()).isEqualTo("Cauê");
                        assertThat(response.email()).isEqualTo("caue@gmail.com");
                        assertThat(response.created_at()).isNotNull();

                        User persisted = userRepository.findById(response.id()).orElseThrow();
                        assertThat(persisted.getEmail()).isEqualTo("caue@gmail.com");
                    });

            assertThat(userRepository.count()).isEqualTo(1);
        }

        @Test
        @DisplayName("Should return 409 Conflict when email already exists")
        void shouldReturnConflictWhenEmailAlreadyExists() {
            // given
            userRepository.save(User.builder().name("Cauê").email("caue@gmail.com").build());
            var request = new UserRequestDto("Cauê", "caue@gmail.com");

            // when / then
            restTestClient.post()
                    .uri("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .exchange()
                    .expectStatus().isEqualTo(HttpStatus.CONFLICT)
                    .expectBody(ProblemDetail.class)
                    .value(problemDetail -> {
                        assertThat(problemDetail.getStatus()).isEqualTo(409);
                        assertThat(problemDetail.getTitle()).isEqualTo("User already exists");
                        assertThat(problemDetail.getProperties()).containsEntry("code", "USER_ALREADY_EXISTS");
                    });

            assertThat(userRepository.count()).isEqualTo(1);
        }

        @Test
        @DisplayName("Should return 400 Bad Request with field errors when email is invalid")
        void shouldReturnBadRequestWhenEmailIsInvalid() {
            // given
            var request = new UserRequestDto("caueahh", "caue123");

            // when / then
            restTestClient.post()
                    .uri("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody(ProblemDetail.class)
                    .value(UserControllerTestIT.this::assertInvalidFieldsProblem);
        }

        @Test
        @DisplayName("Should return 400 Bad Request with field errors when name is blank")
        void shouldReturnBadRequestWhenNameIsBlank() {
            // given
            var request = new UserRequestDto("", "caue@gmail.com");

            // when / then
            restTestClient.post()
                    .uri("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody(ProblemDetail.class)
                    .value(UserControllerTestIT.this::assertInvalidFieldsProblem);
        }
    }

    @Nested
    @DisplayName("GET /users/{id}")
    class FindUserByIdIntegrationTests {

        @Test
        @DisplayName("Should return 200 OK and user DTO when id exists")
        void shouldReturnUserWhenIdExists() {
            // given
            User savedUser = userRepository.save(User.builder().name("Cauê").email("caue@gmail.com").build());

            // when / then
            restTestClient.get()
                    .uri("/users/{id}", savedUser.getId())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(UserResponseDto.class)
                    .value(response -> {
                        assertThat(response.id()).isEqualTo(savedUser.getId());
                        assertThat(response.name()).isEqualTo("Cauê");
                        assertThat(response.email()).isEqualTo("caue@gmail.com");
                        assertThat(response.created_at()).isNotNull();
                    });
        }

        @Test
        @DisplayName("Should return 404 Not Found when user does not exist")
        void shouldReturnNotFoundWhenUserDoesNotExist() {
            // when / then
            restTestClient.get()
                    .uri("/users/{id}", 999L)
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectBody(ProblemDetail.class)
                    .value(UserControllerTestIT.this::assertUserNotFoundProblem);
        }
    }

    @Nested
    @DisplayName("PUT /users/{id}")
    class UpdateUserIntegrationTests {

        @Test
        @DisplayName("Should update and persist changes when request is valid and user exists")
        void shouldUpdateUserWhenIdExists() {
            // given
            User savedUser = userRepository.save(User.builder().name("Cauê").email("caue@gmail.com").build());
            var request = new UserRequestDto("Lion", "lion@gmail.com");

            // when / then
            restTestClient.put()
                    .uri("/users/{id}", savedUser.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(UserResponseDto.class)
                    .value(response -> {
                        assertThat(response.id()).isEqualTo(savedUser.getId());
                        assertThat(response.name()).isEqualTo("Lion");
                        assertThat(response.email()).isEqualTo("lion@gmail.com");
                    });

            User updatedInDb = userRepository.findById(savedUser.getId()).orElseThrow();
            assertThat(updatedInDb.getName()).isEqualTo("Lion");
            assertThat(updatedInDb.getEmail()).isEqualTo("lion@gmail.com");
        }

        @Test
        @DisplayName("Should return 400 Bad Request with field errors when name is blank")
        void shouldReturnBadRequestWhenNameIsBlank() {
            // given
            User savedUser = userRepository.save(User.builder().name("Cauê").email("caue@gmail.com").build());
            var request = new UserRequestDto("", "lion@gmail.com");

            // when / then
            restTestClient.put()
                    .uri("/users/{id}", savedUser.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody(ProblemDetail.class)
                    .value(UserControllerTestIT.this::assertInvalidFieldsProblem);
        }

        @Test
        @DisplayName("Should return 400 Bad Request with field errors when email is invalid")
        void shouldReturnBadRequestWhenEmailIsInvalid() {
            // given
            User savedUser = userRepository.save(User.builder().name("Cauê").email("caue@gmail.com").build());
            var request = new UserRequestDto("Lion", "invalid-email");

            // when / then
            restTestClient.put()
                    .uri("/users/{id}", savedUser.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody(ProblemDetail.class)
                    .value(UserControllerTestIT.this::assertInvalidFieldsProblem);
        }

        @Test
        @DisplayName("Should return 404 Not Found when updating non-existent user")
        void shouldReturnNotFoundWhenUserDoesNotExist() {
            // given
            var request = new UserRequestDto("Lion", "lion@gmail.com");

            // when / then
            restTestClient.put()
                    .uri("/users/{id}", 999L)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectBody(ProblemDetail.class)
                    .value(UserControllerTestIT.this::assertUserNotFoundProblem);
        }
    }

    @Nested
    @DisplayName("DELETE /users/{id}")
    class DeleteUserIntegrationTests {

        @Test
        @DisplayName("Should delete user from database when id exists")
        void shouldDeleteUserWhenIdExists() {
            // given
            User savedUser = userRepository.save(User.builder().name("Cauê").email("caue@gmail.com").build());

            // when / then
            restTestClient.delete()
                    .uri("/users/{id}", savedUser.getId())
                    .exchange()
                    .expectStatus().isOk();

            assertThat(userRepository.findById(savedUser.getId())).isEmpty();
        }

        @Test
        @DisplayName("Should return 404 Not Found when user does not exist")
        void shouldReturnNotFoundWhenUserDoesNotExist() {
            // given
            User savedUser = userRepository.save(User.builder().name("Cauê").email("caue@gmail.com").build());
            Long nonExistentId = savedUser.getId() + 999L;

            // when / then
            restTestClient.delete()
                    .uri("/users/{id}", nonExistentId)
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectBody(ProblemDetail.class)
                    .value(UserControllerTestIT.this::assertUserNotFoundProblem);
        }
    }

    private void assertInvalidFieldsProblem(ProblemDetail problemDetail) {
        assertThat(problemDetail.getStatus()).isEqualTo(400);
        assertThat(problemDetail.getTitle()).isEqualTo("Invalid fields");
        assertThat(problemDetail.getDetail()).isEqualTo("One or more fields are invalid.");
        assertThat(problemDetail.getInstance()).isEqualTo(URI.create("/users"));
        assertThat(problemDetail.getProperties()).containsKey("errors");
    }

    private void assertUserNotFoundProblem(ProblemDetail problemDetail) {
        assertThat(problemDetail.getStatus()).isEqualTo(404);
        assertThat(problemDetail.getTitle()).isEqualTo("User Not Found");
        assertThat(problemDetail.getProperties()).containsEntry("code", "USER_NOT_FOUND");
    }
}
