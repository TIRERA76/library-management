package com.tirera.library.service;

import com.tirera.library.entity.User;
import com.tirera.library.repository.UserRepository;
import com.tirera.library.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@library.com");
        testUser.setPassword("password123");
        testUser.setFirstName("Тест");
        testUser.setLastName("Пользователь");
        testUser.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void save_NewUser_ShouldEncodePassword() {
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.save(testUser);

        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(testUser);
        assertEquals("test@library.com", result.getEmail());
    }

    @Test
    void findByEmail_WhenUserExists_ShouldReturnUser() {
        when(userRepository.findByEmail("test@library.com")).thenReturn(Optional.of(testUser));

        Optional<User> result = userService.findByEmail("test@library.com");

        assertTrue(result.isPresent());
        assertEquals("test@library.com", result.get().getEmail());
        verify(userRepository).findByEmail("test@library.com");
    }

    @Test
    void findByEmail_WhenUserNotExists_ShouldReturnEmpty() {
        when(userRepository.findByEmail("nonexistent@library.com")).thenReturn(Optional.empty());

        Optional<User> result = userService.findByEmail("nonexistent@library.com");

        assertFalse(result.isPresent());
        verify(userRepository).findByEmail("nonexistent@library.com");
    }
}