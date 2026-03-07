package com.demo.sonar;

import com.demo.sonar.model.User;
import com.demo.sonar.repository.UserRepository;
import com.demo.sonar.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "test@example.com");
        testUser.setId(1L);
        testUser.setPassword("password123");
    }

    @Test
    void getAllUsers_shouldReturnAll() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser));
        List<User> result = userService.getAllUsers();
        assertThat(result).hasSize(1);
    }

    @Test
    void getUserById_whenExists_shouldReturn() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        Optional<User> result = userService.getUserById(1L);
        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("testuser");
    }

    @Test
    void getUserById_whenNotExists_shouldReturnEmpty() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        Optional<User> result = userService.getUserById(99L);
        assertThat(result).isEmpty();
    }

    @Test
    void createUser_shouldSave() {
        when(userRepository.save(any())).thenReturn(testUser);
        User result = userService.createUser(testUser);
        assertThat(result).isNotNull();
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void updateUser_whenExists_shouldUpdate() {
        User updated = new User("newname", "new@test.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any())).thenReturn(testUser);
        User result = userService.updateUser(1L, updated);
        assertThat(result).isNotNull();
        verify(userRepository).save(any());
    }

    @Test
    void updateUser_whenNotFound_shouldThrow() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        User updated = new User("x", "x@x.com");
        assertThatThrownBy(() -> userService.updateUser(99L, updated))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");
    }

    @Test
    void deleteUser_shouldCallRepository() {
        doNothing().when(userRepository).deleteById(1L);
        userService.deleteUser(1L);
        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    void validateAndProcessUser_withNull_shouldReturnNull() {
        assertThat(userService.validateAndProcessUser(null)).isEqualTo("null");
    }

    @Test
    void validateAndProcessUser_withNullUsername_shouldReturnError() {
        testUser.setUsername(null);
        assertThat(userService.validateAndProcessUser(testUser)).isEqualTo("username_null");
    }

    @Test
    void validateAndProcessUser_withEmptyUsername_shouldReturnError() {
        testUser.setUsername("");
        assertThat(userService.validateAndProcessUser(testUser)).isEqualTo("username_empty");
    }

    @Test
    void validateAndProcessUser_withShortUsername_shouldReturnError() {
        testUser.setUsername("ab");
        assertThat(userService.validateAndProcessUser(testUser)).isEqualTo("username_too_short");
    }

    @Test
    void validateAndProcessUser_withLongUsername_shouldReturnError() {
        testUser.setUsername("a".repeat(51));
        assertThat(userService.validateAndProcessUser(testUser)).isEqualTo("username_too_long");
    }

    @Test
    void validateAndProcessUser_withNullEmail_shouldReturnError() {
        testUser.setEmail(null);
        assertThat(userService.validateAndProcessUser(testUser)).isEqualTo("email_null");
    }

    @Test
    void validateAndProcessUser_withInvalidEmail_shouldReturnError() {
        testUser.setEmail("notanemail");
        assertThat(userService.validateAndProcessUser(testUser)).isEqualTo("invalid_email");
    }

    @Test
    void validateAndProcessUser_withNullPassword_shouldReturnError() {
        testUser.setPassword(null);
        assertThat(userService.validateAndProcessUser(testUser)).isEqualTo("password_null");
    }

    @Test
    void validateAndProcessUser_withShortPassword_shouldReturnError() {
        testUser.setPassword("abc");
        assertThat(userService.validateAndProcessUser(testUser)).isEqualTo("password_too_short");
    }

    @Test
    void validateAndProcessUser_withValidUser_shouldReturnValid() {
        assertThat(userService.validateAndProcessUser(testUser)).isEqualTo("valid");
    }

    @Test
    void isValidUsername_withValid_shouldReturnTrue() {
        assertThat(userService.isValidUsername("validuser")).isTrue();
    }

    @Test
    void isValidUsername_withNull_shouldReturnFalse() {
        assertThat(userService.isValidUsername(null)).isFalse();
    }

    @Test
    void isValidUsername_withTooShort_shouldReturnFalse() {
        assertThat(userService.isValidUsername("ab")).isFalse();
    }

    @Test
    void isValidUsername_withTooLong_shouldReturnFalse() {
        assertThat(userService.isValidUsername("a".repeat(51))).isFalse();
    }

    @Test
    void hasAdminRole_withAdmin_shouldReturnTrue() {
        testUser.setRole("ADMIN");
        assertThat(userService.hasAdminRole(testUser)).isTrue();
    }

    @Test
    void hasAdminRole_withUser_shouldReturnFalse() {
        testUser.setRole("USER");
        assertThat(userService.hasAdminRole(testUser)).isFalse();
    }

    @Test
    void findUserSafely_whenExists_shouldReturn() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        Optional<User> result = userService.findUserSafely(1L);
        assertThat(result).isPresent();
    }

    @Test
    void findUserSafely_whenNotExists_shouldReturnEmpty() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        Optional<User> result = userService.findUserSafely(99L);
        assertThat(result).isEmpty();
    }

    @Test
    void findByUsername_whenExists_shouldReturn() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        User result = userService.findByUsername("testuser");
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
    }

    @Test
    void findByUsername_whenNotExists_shouldReturnNull() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());
        User result = userService.findByUsername("unknown");
        assertThat(result).isNull();
    }
}
