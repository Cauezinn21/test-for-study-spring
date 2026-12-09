package com.caue.testforstudy.repository;

import com.caue.testforstudy.entity.User;

import jakarta.validation.ConstraintViolationException;
import org.assertj.core.api.*;

import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;


@DataJpaTest
class UserRepositoryTest {

    @Autowired
    UserRepository userRepository;

    @Autowired
    TestEntityManager testEntityManager;

    User user;

    @BeforeEach
    void setUp(){
        user = User.builder().name("Cauê").email("caue@gmail.com").build();
    }
    @Nested
    class TestMethodSave{


        @Test
        void shouldSaveUserInRepository(){

            User savedUser = userRepository.save(user);

            assertThat(savedUser.getId()).isNotNull();
            assertThat(savedUser.getName()).isEqualTo("Cauê");
            assertThat(savedUser.getEmail()).isEqualTo("caue@gmail.com");
            assertThat(savedUser.getCreated_at()).isNotNull();

        }

        @Test
        void shouldntSaveUserInRepositoryWhenEmailItsSame(){

            userRepository.save(user);

            User dontSave = User.builder().name("Caio").email("caue@gmail.com").build();

            assertThatThrownBy(()-> userRepository.saveAndFlush(dontSave))
                    .isInstanceOf(DataIntegrityViolationException.class);

        }
        @Test
        void shouldntSaveUserInRepositoryWhenNameIsNull(){

            User dontSave = User.builder().name(null).email("caue@gmail.com").build();

            assertThatThrownBy(()-> userRepository.save(dontSave))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        void shouldntSaveUserInRepositoryWhenEmailIsNull(){

            User dontSave = User.builder().name("Cauê").email(null).build();

            assertThatThrownBy(()-> userRepository.save(dontSave))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

    }

    @Nested
    class TestMethodDelete{

        @Test
        void shouldDeleteUserInRepository(){

            User userSaved = userRepository.save(user);

            testEntityManager.flush(); // persist the entity in the database
            testEntityManager.clear(); // clear the persistence context of hibernate (memory)

            userRepository.deleteById(userSaved.getId());

            testEntityManager.flush();
            testEntityManager.clear();

            assertThat(userRepository.findById(userSaved.getId())). isEmpty();
        }
    }



}