package com.caue.testforstudy.repository;

import com.caue.testforstudy.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@DisplayName("UserRepository JPA Slice Tests")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .name("Cauê")
                .email("caue@gmail.com")
                .build();
    }

    @Nested
    @DisplayName("save(User)")
    class SaveTests {

        @Test
        @DisplayName("Should persist user and populate generated id and created_at when valid")
        void shouldSaveUserWhenAllFieldsAreValid() {
            // when
            User savedUser = userRepository.saveAndFlush(user);
            testEntityManager.clear();

            // then
            User foundUser = testEntityManager.find(User.class, savedUser.getId());
            assertThat(foundUser).isNotNull();
            assertThat(foundUser.getId()).isEqualTo(savedUser.getId());
            assertThat(foundUser.getName()).isEqualTo("Cauê");
            assertThat(foundUser.getEmail()).isEqualTo("caue@gmail.com");
            assertThat(foundUser.getCreated_at()).isNotNull();
        }

        @Test
        @DisplayName("Should throw DataIntegrityViolationException when email already exists")
        void shouldThrowDataIntegrityViolationExceptionWhenEmailAlreadyExists() {
            // given
            userRepository.saveAndFlush(user);
            User duplicateEmailUser = User.builder()
                    .name("Caio")
                    .email("caue@gmail.com")
                    .build();

            // when / then
            assertThatThrownBy(() -> userRepository.saveAndFlush(duplicateEmailUser))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        @DisplayName("Should throw DataIntegrityViolationException when name is null")
        void shouldThrowDataIntegrityViolationExceptionWhenNameIsNull() {
            // given
            User invalidUser = User.builder()
                    .name(null)
                    .email("caue@gmail.com")
                    .build();

            // when / then
            assertThatThrownBy(() -> userRepository.saveAndFlush(invalidUser))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        @DisplayName("Should throw DataIntegrityViolationException when email is null")
        void shouldThrowDataIntegrityViolationExceptionWhenEmailIsNull() {
            // given
            User invalidUser = User.builder()
                    .name("Cauê")
                    .email(null)
                    .build();

            // when / then
            assertThatThrownBy(() -> userRepository.saveAndFlush(invalidUser))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }

    @Nested
    @DisplayName("existsByEmail(String)")
    class ExistsByEmailTests {

        @Test
        @DisplayName("Should return true when email exists")
        void shouldReturnTrueWhenEmailExists() {
            // given
            userRepository.saveAndFlush(user);
            testEntityManager.clear();

            // when
            boolean exists = userRepository.existsByEmail("caue@gmail.com");

            // then
            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("Should return false when email does not exist")
        void shouldReturnFalseWhenEmailDoesNotExist() {
            // when
            boolean exists = userRepository.existsByEmail("naoexiste@gmail.com");

            // then
            assertThat(exists).isFalse();
        }
    }

    @Nested
    @DisplayName("findById(Long)")
    class FindByIdTests {

        @Test
        @DisplayName("Should return user when id exists")
        void shouldReturnUserWhenIdExists() {
            // given
            User savedUser = userRepository.saveAndFlush(user);
            testEntityManager.clear();

            // when
            Optional<User> result = userRepository.findById(savedUser.getId());

            // then
            assertThat(result)
                    .isPresent()
                    .get()
                    .satisfies(found -> {
                        assertThat(found.getName()).isEqualTo("Cauê");
                        assertThat(found.getEmail()).isEqualTo("caue@gmail.com");
                    });
        }

        @Test
        @DisplayName("Should return empty when id does not exist")
        void shouldReturnEmptyWhenIdDoesNotExist() {
            // when
            Optional<User> result = userRepository.findById(999L);

            // then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("deleteById(Long)")
    class DeleteByIdTests {

        @Test
        @DisplayName("Should delete user when id exists")
        void shouldDeleteUserWhenIdExists() {
            // given
            User savedUser = userRepository.saveAndFlush(user);
            testEntityManager.clear();

            // when
            userRepository.deleteById(savedUser.getId());
            testEntityManager.flush();
            testEntityManager.clear();

            // then
            assertThat(userRepository.findById(savedUser.getId())).isEmpty();
        }
    }
}
