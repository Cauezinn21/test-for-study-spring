package com.caue.testforstudy.service;

import com.caue.testforstudy.dto.UserRequestDto;
import com.caue.testforstudy.dto.UserResponseDto;
import com.caue.testforstudy.entity.User;
import com.caue.testforstudy.entitymapper.UserMapper;
import com.caue.testforstudy.exceptions.UserAlreadyExistsException;
import com.caue.testforstudy.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.assertj.core.api.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    UserService userService;

    @Test
    void shouldSaveUserWithSuccess(){
        LocalDateTime now = LocalDateTime.now();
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

}