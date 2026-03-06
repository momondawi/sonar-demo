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
    void getAllUsers_shouldReturnAllUsers() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser));

        List<User> users = userService.getAllUsers();

        assertThat(users).hasSize(1);
        assertThat(users.get(0).getUsername()).isEqualTo("testuser");
    }

    @Test
    void getUserById_whenExists_shouldReturnUser() {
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
    void createUser_shouldSaveAndReturnUser() {
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User created = userService.createUser(testUser);

        assertThat(created).isNotNull();
        assertThat(created.getUsername()).isEqualTo("testuser");
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void validateAndProcessUser_withValidUser_shouldReturnValid() {
        String result = userService.validateAndProcessUser(testUser);
        assertThat(result).isEqualTo("valid");
    }

    @Test
    void validateAndProcessUser_withNullUser_shouldReturnNull() {
        String result = userService.validateAndProcessUser(null);
        assertThat(result).isEqualTo("null");
    }

    @Test
    void validateAndProcessUser_withShortUsername_shouldReturnError() {
        testUser.setUsername("ab");
        String result = userService.validateAndProcessUser(testUser);
        assertThat(result).isEqualTo("username_too_short");
    }

    @Test
    void isValidUsername_withValidUsername_shouldReturnTrue() {
        assertThat(userService.isValidUsername("validuser")).isTrue();
    }

    @Test
    void isValidUsername_withNullUsername_shouldReturnFalse() {
        assertThat(userService.isValidUsername(null)).isFalse();
    }

    @Test
    void deleteUser_shouldCallRepository() {
        doNothing().when(userRepository).deleteById(1L);

        userService.deleteUser(1L);

        verify(userRepository, times(1)).deleteById(1L);
    }
}
