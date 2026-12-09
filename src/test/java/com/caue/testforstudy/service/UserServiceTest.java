package com.caue.testforstudy.service;

import com.caue.testforstudy.dto.UserRequestDto;
import com.caue.testforstudy.dto.UserResponseDto;
import com.caue.testforstudy.entity.User;
import com.caue.testforstudy.exceptions.UserAlreadyExistsException;
import com.caue.testforstudy.exceptions.UserNotFoundException;
import com.caue.testforstudy.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import static org.mockito.BDDMockito.*;

import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    UserService userService;

    @Captor
    ArgumentCaptor<User> argumentCaptor;

    User user;

    private static final LocalDateTime FIXED = LocalDateTime.of(2026, 12,9,13,45);

    @BeforeEach
    void setUp() {

        user = User.builder().id(1L).name("Cauê").email("caue@gmail.com").created_at(FIXED).build();
    }

    @Nested
    @DisplayName("save(UserRequestDto)")
    class SaveTests {

        UserRequestDto userRequestDto;

        @BeforeEach
        void setUp() {
            userRequestDto = new UserRequestDto("Cauê", "caue@gmail.com");
        }

        @Test
        @DisplayName("Should save user successfully when email does not exist")
        void shouldSaveUserWithSuccess() {

            given(userRepository.existsByEmail(anyString())).willReturn(false);

            given(userRepository.save(any(User.class))).willReturn(user);

            UserResponseDto response = userService.save(userRequestDto);

            assertThat(response.id()).isEqualTo(user.getId());
            assertThat(response.name()).isEqualTo(user.getName());
            assertThat(response.email()).isEqualTo(user.getEmail());
            assertThat(response.created_at()).isEqualTo(FIXED);

            then(userRepository).should().save(argumentCaptor.capture());

            assertThat(argumentCaptor.getValue().getName()).isEqualTo("Cauê");
            assertThat(argumentCaptor.getValue().getEmail()).isEqualTo("caue@gmail.com");

        }

        @Test
        @DisplayName("Should throw UserAlreadyExistsException when email already exists")
        void shouldThrowExceptionWhenUserAlreadyExist() {

            given(userRepository.existsByEmail(anyString())).willReturn(true);

            assertThatThrownBy(() -> userService.save(userRequestDto))
                    .isInstanceOf(UserAlreadyExistsException.class)
                    .hasMessage("Email already exists");

            then(userRepository).should(never()).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("findById(Long)")
    class FindByIdTests {

        @Test
        @DisplayName("Should return user when id exists")
        void shouldFindUserById() throws InterruptedException {

            given(userRepository.findById(anyLong())).willReturn(Optional.of(user));

            UserResponseDto response = userService.findById(user.getId());

            assertThat(response.id()).isEqualTo(user.getId());
        }

        @Test
        @DisplayName("Should throw UserNotFoundException when user does not exist")
        void shouldThrowExceptionWhenUserDoesNotExist() {

            given(userRepository.findById(anyLong())).willReturn(Optional.empty());

            assertThatThrownBy(() -> userService.findById(1L))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessage("User don't exist");

            then(userRepository).should().findById(anyLong());
        }
    }

    @Nested
    @DisplayName("deleteById(Long)")
    class DeleteByIdTests {

        @Test
        @DisplayName("Should delete user successfully when id exists")
        void shouldDeleteUserWhenIdExists() {

            given(userRepository.findById(anyLong())).willReturn(Optional.of(user));

            userService.deleteById(1L);

            then(userRepository).should().deleteById(1L);

        }

        @Test
        @DisplayName("Should throw UserNotFoundException when deleting non-existent user")
        void shouldntDeleteUserByIdWithSuccess() {

            given(userRepository.findById(anyLong())).willReturn(Optional.empty());

            assertThatThrownBy(() -> userService.deleteById(1L))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessage("User don't exist");

            then(userRepository).should().findById(anyLong());

            then(userRepository).should(never()).deleteById(anyLong());

        }
    }


}