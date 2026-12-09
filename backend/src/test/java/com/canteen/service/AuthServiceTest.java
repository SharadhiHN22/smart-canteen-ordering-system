package com.canteen.service;

import com.canteen.config.JwtTokenProvider;
import com.canteen.dto.AuthResponse;
import com.canteen.dto.LoginRequest;
import com.canteen.dto.RegisterRequest;
import com.canteen.entity.Role;
import com.canteen.entity.User;
import com.canteen.exception.BadRequestException;
import com.canteen.exception.UnauthorizedException;
import com.canteen.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    @InjectMocks
    private AuthService authService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User("John Doe", "john@college.edu", "encodedPassword", Role.STUDENT);
        sampleUser.setId(1L);
    }

    @Test
    @DisplayName("Should successfully register a new student")
    void testRegisterSuccess() {
        RegisterRequest request = new RegisterRequest("John Doe", "john@college.edu", "password123", Role.STUDENT);

        when(userRepository.existsByEmail("john@college.edu")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(tokenProvider.generateToken(sampleUser)).thenReturn("mock.jwt.token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("mock.jwt.token", response.getToken());
        assertEquals("john@college.edu", response.getUser().getEmail());
        assertEquals(Role.STUDENT, response.getUser().getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should reject registration if email is duplicate")
    void testRegisterDuplicateEmail() {
        RegisterRequest request = new RegisterRequest("Jane", "existing@college.edu", "pass123", Role.STUDENT);

        when(userRepository.existsByEmail("existing@college.edu")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should force STUDENT role even if ADMIN is requested on public registration")
    void testRegisterForcesStudentRole() {
        RegisterRequest request = new RegisterRequest("Sneaky User", "sneaky@college.edu", "password123", Role.ADMIN);

        when(userRepository.existsByEmail("sneaky@college.edu")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(2L);
            return u;
        });
        when(tokenProvider.generateToken(any(User.class))).thenReturn("mock.jwt.token");

        AuthResponse response = authService.register(request);

        assertEquals(Role.STUDENT, response.getUser().getRole());
    }

    @Test
    @DisplayName("Should successfully login with valid credentials")
    void testLoginSuccess() {
        LoginRequest request = new LoginRequest("john@college.edu", "password123");

        when(userRepository.findByEmail("john@college.edu")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(tokenProvider.generateToken(sampleUser)).thenReturn("mock.jwt.token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mock.jwt.token", response.getToken());
        assertEquals("john@college.edu", response.getUser().getEmail());
    }

    @Test
    @DisplayName("Should reject login with incorrect password")
    void testLoginInvalidPassword() {
        LoginRequest request = new LoginRequest("john@college.edu", "wrongpassword");

        when(userRepository.findByEmail("john@college.edu")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrongpassword", "encodedPassword")).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> authService.login(request));
    }

    @Test
    @DisplayName("Should reject login if email does not exist")
    void testLoginUserNotFound() {
        LoginRequest request = new LoginRequest("unknown@college.edu", "password123");

        when(userRepository.findByEmail("unknown@college.edu")).thenReturn(Optional.empty());

        assertThrows(UnauthorizedException.class, () -> authService.login(request));
    }
}
