package com.caue.testforstudy.repository;

import com.caue.testforstudy.entity.User;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.Assertions.*;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {
    @Autowired
    UserRepository userRepository;

    @Test
    void shouldSaveUserInRepository(){
        User user = new User(null, "Cauê", "caue@gmail.com", null);

        User savedUser = userRepository.save(user);

        Assertions.assertThat(savedUser.getId()).isEqualTo(1L);
        Assertions.assertThat(savedUser.getName()).isEqualTo("Cauê");
        Assertions.assertThat(savedUser.getEmail()).isEqualTo("caue@gmail.com");
        Assertions.assertThat(savedUser.getCreated_at()).isNotNull();
    }

    @Test
    void shouldntSaveUserInRepository(){

    }
}