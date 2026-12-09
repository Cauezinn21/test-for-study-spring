package com.caue.testforstudy.controller;

import com.caue.testforstudy.dto.UserRequestDto;
import com.caue.testforstudy.dto.UserResponseDto;
import com.caue.testforstudy.entity.User;
import com.caue.testforstudy.entitymapper.UserMapper;
import com.caue.testforstudy.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;


@WebMvcTest(UserController.class)
class UserControllerTest {

    @MockitoBean
    UserService userService;

    @Autowired
    MockMvcTester mockMvcTester;

    @Autowired
    ObjectMapper objectMapper;

    UserResponseDto userResponseDto;

    LocalDateTime now;

    @BeforeEach
    void setUp(){
        userResponseDto = new UserResponseDto(1L, "Cauê", "caue@gmail.com", LocalDateTime.of(2026, 11,25, 19, 45));
        now = LocalDateTime.now();
    }

    @Test
    void shouldCreateUser(){

        UserRequestDto userRequestDto = new UserRequestDto("Cauê", "caue@gmail.com");

        given(userService.save(any(UserRequestDto.class))).willReturn(userResponseDto);

        var request = mockMvcTester.post()
                .uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userRequestDto));

        assertThat(request).hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .isEqualTo(objectMapper.writeValueAsString(userResponseDto));

        then(userService).should().save(userRequestDto);

    }
    @Test
    void  shouldReturnBadRequestWhenNameIsBlank(){

        UserRequestDto userRequestDto = new UserRequestDto("", "caue@gmail.com");

        var request = mockMvcTester.post()
                .uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userRequestDto));

        assertThat(request).hasStatus(HttpStatus.BAD_REQUEST);

        then(userService).shouldHaveNoInteractions();

    }
    @Test
    void shouldFindUserById() throws InterruptedException {

        given(userService.findById(1L)).willReturn(userResponseDto);

        var request = mockMvcTester.get().uri("/users/{id}", 1L);

        assertThat(request).hasStatus(HttpStatus.OK)
                        .bodyJson()
                                .isEqualTo(objectMapper.writeValueAsString(userResponseDto));

        then(userService).should().findById(1L);
    }
    @Test
    void shouldUpdateUserInRepository(){
        UserResponseDto userResponseDto1 = new UserResponseDto(1L, "Cauê", "kawexk@gmail.com", now );
        UserRequestDto userRequestDto = new UserRequestDto("Cauê", "kawexk@gmail.com");

        String requestJson = objectMapper.writeValueAsString(userRequestDto);
        given(userService.update(1L, userRequestDto)).willReturn(userResponseDto1);

        var request = mockMvcTester.put().uri("/users/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson);
        assertThat(request).hasStatus(HttpStatus.OK)
                .bodyJson()
                .isEqualTo(objectMapper.writeValueAsString(userResponseDto1));
    }
}