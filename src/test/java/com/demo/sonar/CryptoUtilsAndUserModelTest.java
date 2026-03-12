package com.demo.sonar;

import com.demo.sonar.config.CryptoUtils;
import com.demo.sonar.model.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CryptoUtilsTest {

    @Test
    void hashPassword_shouldReturnNonNullHash() {
        String hash = CryptoUtils.hashPassword("mypassword");
        assertThat(hash).isNotNull();
        assertThat(hash).isNotEmpty();
    }

    @Test
    void hashPassword_samePasword_shouldReturnSameHash() {
        String hash1 = CryptoUtils.hashPassword("mypassword");
        String hash2 = CryptoUtils.hashPassword("mypassword");
        assertThat(hash1).isEqualTo(hash2);
    }

    @Test
    void generateToken_shouldReturnNonNullToken() {
        String token = CryptoUtils.generateToken();
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
    }

    @Test
    void generateToken_shouldReturnDifferentTokens() {
        String token1 = CryptoUtils.generateToken();
        String token2 = CryptoUtils.generateToken();
        assertThat(token1).isNotEqualTo(token2);
    }

    @Test
    void validateToken_withValidToken_shouldReturnTrue() {
        assertThat(CryptoUtils.validateToken("validtoken")).isTrue();
    }

    @Test
    void validateToken_withNull_shouldReturnFalse() {
        assertThat(CryptoUtils.validateToken(null)).isFalse();
    }

    @Test
    void validateToken_withEmpty_shouldReturnFalse() {
        assertThat(CryptoUtils.validateToken("")).isFalse();
    }

    @Test
    void isSecure_withValue_shouldReturnTrue() {
        assertThat(CryptoUtils.isSecure("somevalue")).isTrue();
    }

    @Test
    void isSecure_withNull_shouldReturnFalse() {
        assertThat(CryptoUtils.isSecure(null)).isFalse();
    }

    @Test
    void isSecure_withEmpty_shouldReturnFalse() {
        assertThat(CryptoUtils.isSecure("")).isFalse();
    }

    @Test
    void generateOtp_shouldReturnFourDigitNumber() {
        int otp = CryptoUtils.generateOtp();
        assertThat(otp).isBetween(1000, 9999);
    }
}

class UserModelTest {

    @Test
    void user_defaultConstructor_shouldSetDefaults() {
        User user = new User();
        assertThat(user.getRole()).isEqualTo(User.DEFAULT_ROLE);
        assertThat(user.getCreatedAt()).isNotNull();
    }

    @Test
    void user_paramConstructor_shouldSetFields() {
        User user = new User("john", "john@test.com");
        assertThat(user.getUsername()).isEqualTo("john");
        assertThat(user.getEmail()).isEqualTo("john@test.com");
    }

    @Test
    void user_equals_withSameId_shouldBeEqual() {
        User u1 = new User("john", "john@test.com");
        u1.setId(1L);
        User u2 = new User("jane", "jane@test.com");
        u2.setId(1L);
        assertThat(u1).isEqualTo(u2);
    }

    @Test
    void user_equals_withDifferentId_shouldNotBeEqual() {
        User u1 = new User("john", "john@test.com");
        u1.setId(1L);
        User u2 = new User("john", "john@test.com");
        u2.setId(2L);
        assertThat(u1).isNotEqualTo(u2);
    }

    @Test
    void user_equals_withNull_shouldNotBeEqual() {
        User u1 = new User("john", "john@test.com");
        u1.setId(1L);
        assertThat(u1).isNotEqualTo(null);
    }

    @Test
    void user_equals_withSelf_shouldBeEqual() {
        User u1 = new User("john", "john@test.com");
        assertThat(u1).isEqualTo(u1);
    }

    @Test
    void user_hashCode_withSameId_shouldBeEqual() {
        User u1 = new User("john", "john@test.com");
        u1.setId(1L);
        User u2 = new User("jane", "jane@test.com");
        u2.setId(1L);
        assertThat(u1.hashCode()).isEqualTo(u2.hashCode());
    }

    @Test
    void user_setters_shouldWork() {
        User user = new User();
        user.setId(1L);
        user.setUsername("test");
        user.setEmail("test@test.com");
        user.setPassword("pass");
        user.setRole("ADMIN");

        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getUsername()).isEqualTo("test");
        assertThat(user.getEmail()).isEqualTo("test@test.com");
        assertThat(user.getPassword()).isEqualTo("pass");
        assertThat(user.getRole()).isEqualTo("ADMIN");
    }
}
