package com.caue.testforstudy.controller;

import com.caue.testforstudy.dto.UserRequestDto;
import com.caue.testforstudy.dto.UserResponseDto;
import com.caue.testforstudy.exceptions.UserAlreadyExistsException;
import com.caue.testforstudy.exceptions.UserNotFoundException;
import com.caue.testforstudy.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.BDDMockito.willThrow;

@WebMvcTest(UserController.class)
@DisplayName("UserController WebMvc Slice Tests")
class UserControllerTest {

    private static final LocalDateTime FIXED_DATE_TIME = LocalDateTime.of(2026, 11, 25, 19, 45);

    @MockitoBean
    private UserService userService;

    @Autowired
    private MockMvcTester mockMvcTester;

    @Autowired
    private ObjectMapper objectMapper;

    private UserResponseDto userResponseDto;

    @BeforeEach
    void setUp() {
        userResponseDto = new UserResponseDto(1L, "Cauê", "caue@gmail.com", FIXED_DATE_TIME);
    }

    @Nested
    @DisplayName("POST /users")
    class CreateUserTests {

        @Test
        @DisplayName("Should return 201 Created and user payload when request is valid")
        void shouldReturnCreatedWhenRequestIsValid() {
            // given
            UserRequestDto userRequestDto = new UserRequestDto("Cauê", "caue@gmail.com");
            given(userService.save(userRequestDto)).willReturn(userResponseDto);

            // when
            var result = mockMvcTester.post()
                    .uri("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(userRequestDto));

            // then
            assertThat(result)
                    .hasStatus(HttpStatus.CREATED)
                    .bodyJson()
                    .convertTo(UserResponseDto.class)
                    .isEqualTo(userResponseDto);

            then(userService).should().save(userRequestDto);
        }

        @Test
        @DisplayName("Should return 400 Bad Request when name is blank")
        void shouldReturnBadRequestWhenNameIsBlank() {
            // given
            UserRequestDto userRequestDto = new UserRequestDto("", "caue@gmail.com");

            // when
            var result = mockMvcTester.post()
                    .uri("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(userRequestDto));

            // then
            assertThat(result)
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .bodyJson()
                    .convertTo(ProblemDetail.class)
                    .satisfies(UserControllerTest.this::assertInvalidFieldsProblem);

            then(userService).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Should return 400 Bad Request when email is invalid")
        void shouldReturnBadRequestWhenEmailIsInvalid() {
            // given
            UserRequestDto userRequestDto = new UserRequestDto("Cauê", "invalid-email");

            // when
            var result = mockMvcTester.post()
                    .uri("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(userRequestDto));

            // then
            assertThat(result)
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .bodyJson()
                    .convertTo(ProblemDetail.class)
                    .satisfies(UserControllerTest.this::assertInvalidFieldsProblem);

            then(userService).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Should return 409 Conflict when email already exists")
        void shouldReturnConflictWhenEmailAlreadyExists() {
            // given
            UserRequestDto userRequestDto = new UserRequestDto("Cauê", "caue@gmail.com");
            given(userService.save(userRequestDto)).willThrow(new UserAlreadyExistsException("Email already exists"));

            // when
            var result = mockMvcTester.post()
                    .uri("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(userRequestDto));

            // then
            assertThat(result)
                    .hasStatus(HttpStatus.CONFLICT)
                    .bodyJson()
                    .convertTo(ProblemDetail.class)
                    .satisfies(problem -> {
                        assertThat(problem.getStatus()).isEqualTo(409);
                        assertThat(problem.getTitle()).isEqualTo("User already exists");
                        assertThat(problem.getProperties()).containsEntry("code", "USER_ALREADY_EXISTS");
                    });

            then(userService).should().save(userRequestDto);
        }
    }

    @Nested
    @DisplayName("GET /users/{id}")
    class FindUserByIdTests {

        @Test
        @DisplayName("Should return 200 OK and user payload when id exists")
        void shouldReturnOkWhenIdExists() throws InterruptedException {
            // given
            given(userService.findById(1L)).willReturn(userResponseDto);

            // when
            var result = mockMvcTester.get().uri("/users/{id}", 1L);

            // then
            assertThat(result)
                    .hasStatusOk()
                    .bodyJson()
                    .convertTo(UserResponseDto.class)
                    .isEqualTo(userResponseDto);

            then(userService).should().findById(1L);
        }

        @Test
        @DisplayName("Should return 404 Not Found when user does not exist")
        void shouldReturnNotFoundWhenUserDoesNotExist() throws InterruptedException {
            // given
            given(userService.findById(1L)).willThrow(new UserNotFoundException("User don't exist"));

            // when
            var result = mockMvcTester.get().uri("/users/{id}", 1L);

            // then
            assertThat(result)
                    .hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson()
                    .convertTo(ProblemDetail.class)
                    .satisfies(UserControllerTest.this::assertUserNotFoundProblem);

            then(userService).should().findById(1L);
        }
    }

    @Nested
    @DisplayName("PUT /users/{id}")
    class UpdateUserTests {

        @Test
        @DisplayName("Should return 200 OK and updated user when request is valid and user exists")
        void shouldReturnOkWhenUserExists() {
            // given
            UserRequestDto userRequestDto = new UserRequestDto("Cauê", "kawexk@gmail.com");
            UserResponseDto updatedResponse = new UserResponseDto(1L, "Cauê", "kawexk@gmail.com", FIXED_DATE_TIME);
            given(userService.update(1L, userRequestDto)).willReturn(updatedResponse);

            // when
            var result = mockMvcTester.put()
                    .uri("/users/{id}", 1L)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(userRequestDto));

            // then
            assertThat(result)
                    .hasStatusOk()
                    .bodyJson()
                    .convertTo(UserResponseDto.class)
                    .isEqualTo(updatedResponse);

            then(userService).should().update(1L, userRequestDto);
        }

        @Test
        @DisplayName("Should return 400 Bad Request when name is blank")
        void shouldReturnBadRequestWhenNameIsBlank() {
            // given
            UserRequestDto userRequestDto = new UserRequestDto("", "kawexk@gmail.com");

            // when
            var result = mockMvcTester.put()
                    .uri("/users/{id}", 1L)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(userRequestDto));

            // then
            assertThat(result)
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .bodyJson()
                    .convertTo(ProblemDetail.class)
                    .satisfies(UserControllerTest.this::assertInvalidFieldsProblem);

            then(userService).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Should return 400 Bad Request when email is invalid")
        void shouldReturnBadRequestWhenEmailIsInvalid() {
            // given
            UserRequestDto userRequestDto = new UserRequestDto("Cauê", "invalid-email");

            // when
            var result = mockMvcTester.put()
                    .uri("/users/{id}", 1L)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(userRequestDto));

            // then
            assertThat(result)
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .bodyJson()
                    .convertTo(ProblemDetail.class)
                    .satisfies(UserControllerTest.this::assertInvalidFieldsProblem);

            then(userService).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Should return 404 Not Found when user does not exist")
        void shouldReturnNotFoundWhenUserDoesNotExist() {
            // given
            UserRequestDto userRequestDto = new UserRequestDto("Cauê", "kawexk@gmail.com");
            given(userService.update(1L, userRequestDto)).willThrow(new UserNotFoundException("User don't exist"));

            // when
            var result = mockMvcTester.put()
                    .uri("/users/{id}", 1L)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(userRequestDto));

            // then
            assertThat(result)
                    .hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson()
                    .convertTo(ProblemDetail.class)
                    .satisfies(UserControllerTest.this::assertUserNotFoundProblem);

            then(userService).should().update(1L, userRequestDto);
        }
    }

    @Nested
    @DisplayName("DELETE /users/{id}")
    class DeleteUserTests {

        @Test
        @DisplayName("Should return 200 OK when user exists")
        void shouldReturnOkWhenUserExists() {
            // given
            willDoNothing().given(userService).deleteById(1L);

            // when
            var result = mockMvcTester.delete().uri("/users/{id}", 1L);

            // then
            assertThat(result).hasStatusOk().body().isEmpty();
            then(userService).should().deleteById(1L);
        }

        @Test
        @DisplayName("Should return 404 Not Found when user does not exist")
        void shouldReturnNotFoundWhenUserDoesNotExist() {
            // given
            willThrow(new UserNotFoundException("User don't exist")).given(userService).deleteById(1L);

            // when
            var result = mockMvcTester.delete().uri("/users/{id}", 1L);

            // then
            assertThat(result)
                    .hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson()
                    .convertTo(ProblemDetail.class)
                    .satisfies(UserControllerTest.this::assertUserNotFoundProblem);

            then(userService).should().deleteById(1L);
        }
    }

    private void assertInvalidFieldsProblem(ProblemDetail problem) {
        assertThat(problem.getStatus()).isEqualTo(400);
        assertThat(problem.getTitle()).isEqualTo("Invalid fields");
        assertThat(problem.getDetail()).isEqualTo("One or more fields are invalid.");
        assertThat(problem.getInstance()).isEqualTo(URI.create("/users"));
        assertThat(problem.getProperties()).containsKey("errors");
    }

    private void assertUserNotFoundProblem(ProblemDetail problem) {
        assertThat(problem.getStatus()).isEqualTo(404);
        assertThat(problem.getTitle()).isEqualTo("User Not Found");
        assertThat(problem.getProperties()).containsEntry("code", "USER_NOT_FOUND");
    }
}
