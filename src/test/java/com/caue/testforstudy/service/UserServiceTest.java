package com.caue.testforstudy.service;

import com.caue.testforstudy.dto.UserRequestDto;
import com.caue.testforstudy.dto.UserResponseDto;
import com.caue.testforstudy.entity.User;
import com.caue.testforstudy.exceptions.UserAlreadyExistsException;
import com.caue.testforstudy.exceptions.UserNotFoundException;
import com.caue.testforstudy.repository.UserRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    UserService userService;

    LocalDateTime now;
    @BeforeEach
    void setUp(){
        now = LocalDateTime.now();
    }

    @Test
    void shouldSaveUserWithSuccess(){


        UserRequestDto userRequestDto = new UserRequestDto("Cauê", "caue@gmail.com");

        User user = User.builder().id(1L).name("Cauê").email("caue@gmail.com").created_at(now).build();

        BDDMockito.given(userRepository.save(BDDMockito.any(User.class))).willReturn(user);

        UserResponseDto response = userService.save(userRequestDto);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Cauê");
        assertThat(response.email()).isEqualTo("caue@gmail.com");
        assertThat(response.created_at()).isEqualTo(now);

        ArgumentCaptor<User> argumentCaptor = ArgumentCaptor.forClass(User.class);
        BDDMockito.then(userRepository).should().save(argumentCaptor.capture());

        assertThat(argumentCaptor.getValue().getName()).isEqualTo("Cauê");
        assertThat(argumentCaptor.getValue().getEmail()).isEqualTo("caue@gmail.com");
    }

    @Test
    void shouldntSaveUserWithSuccess(){

        UserRequestDto userRequestDto = new UserRequestDto("Cauê", "caue@gmail.com");

        BDDMockito.when(userRepository.existsByEmail(BDDMockito.anyString())).thenReturn(true);

        Assertions.assertThatThrownBy(()-> userService.save(userRequestDto))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessage("Email already exists");
    }

    @Test
    void shouldFindUserById(){

        LocalDateTime now = LocalDateTime.now();

        User user = User.builder().id(1L).name("Cauê").email("caue@gmail.com").created_at(now).build();

        BDDMockito.given(userRepository.findById(BDDMockito.anyLong())).willReturn(Optional.of(user));

        UserResponseDto response = userService.findById(1L);

        assertThat(response.id()).isEqualTo(1L);
    }

    @Test
    void shouldntFindUserById(){

        BDDMockito.given(userRepository.findById(1L)).willReturn(Optional.empty());

        Assertions.assertThatThrownBy(()-> userService.findById(1L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User don't exist");
    }

}