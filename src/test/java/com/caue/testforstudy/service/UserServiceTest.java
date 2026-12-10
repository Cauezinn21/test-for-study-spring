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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    private static final LocalDateTime FIXED_DATE_TIME = LocalDateTime.of(2026, 12, 9, 13, 45);

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .name("Cauê")
                .email("caue@gmail.com")
                .created_at(FIXED_DATE_TIME)
                .build();
    }

    @Nested
    @DisplayName("save(UserRequestDto)")
    class SaveTests {

        private UserRequestDto userRequestDto;

        @BeforeEach
        void setUp() {
            userRequestDto = new UserRequestDto("Cauê", "caue@gmail.com");
        }

        @Test
        @DisplayName("Should save user when email does not exist")
        void shouldSaveUserWhenEmailDoesNotExist() {
            // given
            given(userRepository.existsByEmail(userRequestDto.email())).willReturn(false);
            given(userRepository.save(any(User.class))).willReturn(user);

            // when
            UserResponseDto response = userService.save(userRequestDto);

            // then
            assertThat(response.id()).isEqualTo(user.getId());
            assertThat(response.name()).isEqualTo(user.getName());
            assertThat(response.email()).isEqualTo(user.getEmail());
            assertThat(response.created_at()).isEqualTo(FIXED_DATE_TIME);

            then(userRepository).should().existsByEmail(userRequestDto.email());
            then(userRepository).should().save(userCaptor.capture());
            assertThat(userCaptor.getValue().getId()).isNull();
            assertThat(userCaptor.getValue().getName()).isEqualTo("Cauê");
            assertThat(userCaptor.getValue().getEmail()).isEqualTo("caue@gmail.com");
        }

        @Test
        @DisplayName("Should throw UserAlreadyExistsException when email already exists")
        void shouldThrowUserAlreadyExistsExceptionWhenEmailAlreadyExists() {
            // given
            given(userRepository.existsByEmail(userRequestDto.email())).willReturn(true);

            // when / then
            assertThatThrownBy(() -> userService.save(userRequestDto))
                    .isInstanceOf(UserAlreadyExistsException.class)
                    .hasMessage("Email already exists");

            then(userRepository).should().existsByEmail(userRequestDto.email());
            then(userRepository).should(never()).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("findById(Long)")
    class FindByIdTests {

        @Test
        @DisplayName("Should return user when id exists")
        void shouldReturnUserWhenIdExists() throws InterruptedException {
            // given
            given(userRepository.findById(1L)).willReturn(Optional.of(user));

            // when
            UserResponseDto response = userService.findById(1L);

            // then
            assertThat(response.id()).isEqualTo(user.getId());
            assertThat(response.name()).isEqualTo(user.getName());
            assertThat(response.email()).isEqualTo(user.getEmail());
            assertThat(response.created_at()).isEqualTo(FIXED_DATE_TIME);

            then(userRepository).should().findById(1L);
        }

        @Test
        @DisplayName("Should throw UserNotFoundException when user does not exist")
        void shouldThrowUserNotFoundExceptionWhenUserDoesNotExist() {
            // given
            given(userRepository.findById(1L)).willReturn(Optional.empty());

            // when / then
            assertThatThrownBy(() -> userService.findById(1L))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessage("User don't exist");

            then(userRepository).should().findById(1L);
        }
    }

    @Nested
    @DisplayName("update(Long, UserRequestDto)")
    class UpdateTests {

        @Test
        @DisplayName("Should update user when user exists")
        void shouldUpdateUserWhenUserExists() {
            // given
            UserRequestDto userRequestDto = new UserRequestDto("Lion", "lion@gmail.com");
            given(userRepository.findById(1L)).willReturn(Optional.of(user));

            // when
            UserResponseDto response = userService.update(1L, userRequestDto);

            // then
            assertThat(response.id()).isEqualTo(1L);
            assertThat(response.name()).isEqualTo("Lion");
            assertThat(response.email()).isEqualTo("lion@gmail.com");
            assertThat(response.created_at()).isEqualTo(FIXED_DATE_TIME);

            then(userRepository).should().findById(1L);
            then(userRepository).shouldHaveNoMoreInteractions();
        }

        @Test
        @DisplayName("Should throw UserNotFoundException when user does not exist")
        void shouldThrowUserNotFoundExceptionWhenUserDoesNotExist() {
            // given
            UserRequestDto userRequestDto = new UserRequestDto("Lion", "lion@gmail.com");
            given(userRepository.findById(1L)).willReturn(Optional.empty());

            // when / then
            assertThatThrownBy(() -> userService.update(1L, userRequestDto))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessage("User don't exist");

            then(userRepository).should().findById(1L);
            then(userRepository).shouldHaveNoMoreInteractions();
        }
    }

    @Nested
    @DisplayName("deleteById(Long)")
    class DeleteByIdTests {

        @Test
        @DisplayName("Should delete user when id exists")
        void shouldDeleteUserWhenIdExists() {
            // given
            given(userRepository.findById(1L)).willReturn(Optional.of(user));

            // when
            userService.deleteById(1L);

            // then
            then(userRepository).should().findById(1L);
            then(userRepository).should().deleteById(1L);
        }

        @Test
        @DisplayName("Should throw UserNotFoundException when user does not exist")
        void shouldThrowUserNotFoundExceptionWhenUserDoesNotExist() {
            // given
            given(userRepository.findById(1L)).willReturn(Optional.empty());

            // when / then
            assertThatThrownBy(() -> userService.deleteById(1L))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessage("User don't exist");

            then(userRepository).should().findById(1L);
            then(userRepository).should(never()).deleteById(any(Long.class));
        }

        @ParameterizedTest
        @ValueSource(longs = {0L, -1L})
        @DisplayName("Should throw IllegalArgumentException when id is zero or negative")
        void shouldThrowIllegalArgumentExceptionWhenIdIsZeroOrNegative(Long invalidId) {
            // when / then
            assertThatThrownBy(() -> userService.deleteById(invalidId))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Id cannot be 0 or less than");

            then(userRepository).shouldHaveNoInteractions();
        }
    }
}
