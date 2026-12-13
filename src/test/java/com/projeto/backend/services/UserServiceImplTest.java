package com.projeto.backend.services;

import com.projeto.backend.dto.AccessTokenIssueResponse;
import com.projeto.backend.dto.UserRegistrationRequest;
import com.projeto.backend.dto.UserRegistrationResponse;
import com.projeto.backend.dto.UserResponse;
import com.projeto.backend.exception.DuplicateUserException;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.UserRepository;
import com.projeto.backend.security.DeviceBinding;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private static final DeviceBinding DEVICE = new DeviceBinding("a".repeat(43), "JUnit");

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AccessTokenService accessTokenService;

    @Mock
    private PlatformTransactionManager transactionManager;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
        userService = new UserServiceImpl(
                userRepository,
                passwordEncoder,
                accessTokenService,
                transactionTemplate);
    }

    @Test
    void shouldRegisterUserAndReturnUserIdAndSessionToken() {
        UUID generatedUserId = UUID.randomUUID();
        Instant tokenCreatedAt = Instant.now();
        UserRegistrationRequest request = new UserRegistrationRequest(
                "12345678901",
                "  Maria Silva  ",
                "senhaSegura123",
                "  maria@example.com  ",
                "   ");

        when(userRepository.findByDocument("12345678901")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("maria@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("senhaSegura123")).thenReturn("$2a$10$hashedPassword");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            ReflectionTestUtils.setField(u, "id", generatedUserId);
            return u;
        });
        when(accessTokenService.issueToken(generatedUserId, DEVICE))
                .thenReturn(new AccessTokenIssueResponse("session-token-xyz", tokenCreatedAt));

        UserRegistrationResponse response = userService.register(request, DEVICE);

        assertEquals(generatedUserId, response.userId());
        assertEquals("session-token-xyz", response.token());
        assertEquals(tokenCreatedAt, response.createdAt());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals("12345678901", savedUser.getDocument());
        assertEquals("Maria Silva", savedUser.getName());
        assertEquals("$2a$10$hashedPassword", savedUser.getPassword());
        assertEquals("maria@example.com", savedUser.getEmail());
        assertNull(savedUser.getPhone());
    }

    @Test
    void shouldRegisterUserWithoutDocument() {
        UUID firstUserId = UUID.randomUUID();
        UUID secondUserId = UUID.randomUUID();
        Instant tokenCreatedAt = Instant.now();

        UserRegistrationRequest nullDocRequest = new UserRegistrationRequest(
                null,
                "Ana Costa",
                "senhaSegura123",
                "ana@example.com",
                null);
        UserRegistrationRequest blankDocRequest = new UserRegistrationRequest(
                "   ",
                "Bruno Lima",
                "senhaSegura123",
                "bruno@example.com",
                null);

        when(userRepository.findByEmail("ana@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("bruno@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("senhaSegura123")).thenReturn("$2a$10$hashedPassword");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> {
                    User u = invocation.getArgument(0);
                    ReflectionTestUtils.setField(u, "id", firstUserId);
                    return u;
                })
                .thenAnswer(invocation -> {
                    User u = invocation.getArgument(0);
                    ReflectionTestUtils.setField(u, "id", secondUserId);
                    return u;
                });
        when(accessTokenService.issueToken(firstUserId, DEVICE))
                .thenReturn(new AccessTokenIssueResponse("token-ana", tokenCreatedAt));
        when(accessTokenService.issueToken(secondUserId, DEVICE))
                .thenReturn(new AccessTokenIssueResponse("token-bruno", tokenCreatedAt));

        UserRegistrationResponse firstResponse = userService.register(nullDocRequest, DEVICE);
        UserRegistrationResponse secondResponse = userService.register(blankDocRequest, DEVICE);

        assertEquals(firstUserId, firstResponse.userId());
        assertEquals("token-ana", firstResponse.token());
        assertEquals(secondUserId, secondResponse.userId());
        assertEquals("token-bruno", secondResponse.token());

        verify(userRepository, never()).findByDocument(anyString());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(2)).saveAndFlush(userCaptor.capture());
        for (User savedUser : userCaptor.getAllValues()) {
            assertNull(savedUser.getDocument());
        }
    }

    @Test
    void shouldRejectRegistrationWhenDocumentAlreadyExists() {
        UserRegistrationRequest request = new UserRegistrationRequest(
                "12345678901",
                "Maria Silva",
                "senhaSegura123",
                "maria@example.com",
                "83999999999");

        when(userRepository.findByDocument("12345678901"))
                .thenReturn(Optional.of(new User("12345678901", "Outro", "hash", "outro@example.com", null)));

        assertThrows(DuplicateUserException.class, () -> userService.register(request, DEVICE));
        verify(userRepository, never()).saveAndFlush(any());
        verify(accessTokenService, never()).issueToken(any(), any());
    }

    @Test
    void shouldRejectRegistrationWhenEmailAlreadyExists() {
        UserRegistrationRequest request = new UserRegistrationRequest(
                "12345678901",
                "Maria Silva",
                "senhaSegura123",
                "maria@example.com",
                "83999999999");

        when(userRepository.findByDocument("12345678901")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("maria@example.com"))
                .thenReturn(Optional.of(new User("98765432100", "Outro", "hash", "maria@example.com", null)));

        assertThrows(DuplicateUserException.class, () -> userService.register(request, DEVICE));
        verify(userRepository, never()).saveAndFlush(any());
        verify(accessTokenService, never()).issueToken(any(), any());
    }

    @Test
    void shouldTranslateDataIntegrityViolationIntoDuplicateUserException() {
        UserRegistrationRequest request = new UserRegistrationRequest(
                "12345678901",
                "Maria Silva",
                "senhaSegura123",
                "maria@example.com",
                "83999999999");

        when(userRepository.findByDocument("12345678901")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("maria@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("senhaSegura123")).thenReturn("$2a$10$hashedPassword");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("unique constraint"));

        assertThrows(DuplicateUserException.class, () -> userService.register(request, DEVICE));
    }

    @Test
    void shouldGetUserById() {
        UUID userId = UUID.randomUUID();
        User user = new User("12345678901", "Maria Silva", "hash", "maria@example.com", "83999999999");
        ReflectionTestUtils.setField(user, "id", userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        UserResponse response = userService.getUserById(userId);

        assertEquals(userId, response.id());
        assertEquals("12345678901", response.document());
        assertEquals("Maria Silva", response.name());
        assertEquals("maria@example.com", response.email());
        assertEquals("83999999999", response.phone());
    }

    @Test
    void shouldThrowEntityNotFoundWhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.getUserById(userId));
    }
}
