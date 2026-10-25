package com.projeto.backend.services;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.projeto.backend.dto.AccessTokenIssueResponse;
import com.projeto.backend.exception.InvalidCredentialsException;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.UserRepository;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String DOCUMENT = "12345678901";
    private static final String EMAIL = "maria@example.com";
    private static final String PASSWORD = "senha123";
    private static final String PASSWORD_HASH =
            "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";
    private static final String DUMMY_HASH =
            "$2a$10$zzzzzzzzzzzzzzzzzzzzzzuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AccessTokenService accessTokenService;

    private AuthService service;

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode(anyString())).thenReturn(DUMMY_HASH);
        service = new AuthService(userRepository, passwordEncoder, accessTokenService);
    }

    @Test
    void shouldReturnTokenWhenDocumentMatches() {
        UUID userId = UUID.randomUUID();
        User user = userWithPassword();
        when(user.getId()).thenReturn(userId);
        AccessTokenIssueResponse expected =
                new AccessTokenIssueResponse("secret-token", Instant.parse("2026-10-25T12:00:00Z"));
        when(userRepository.findByIdentifier(DOCUMENT)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(true);
        when(accessTokenService.issueToken(userId)).thenReturn(expected);

        AccessTokenIssueResponse response = service.login(DOCUMENT, PASSWORD);

        assertEquals(expected, response);
        verify(userRepository).findByIdentifier(DOCUMENT);
        verify(accessTokenService).issueToken(userId);
    }

    @Test
    void shouldReturnTokenWhenEmailMatches() {
        UUID userId = UUID.randomUUID();
        User user = userWithPassword();
        when(user.getId()).thenReturn(userId);
        AccessTokenIssueResponse expected =
                new AccessTokenIssueResponse("secret-token", Instant.parse("2026-10-25T12:00:00Z"));
        when(userRepository.findByIdentifier(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(true);
        when(accessTokenService.issueToken(userId)).thenReturn(expected);

        AccessTokenIssueResponse response = service.login(EMAIL, PASSWORD);

        assertEquals(expected, response);
        verify(accessTokenService).issueToken(userId);
    }

    @Test
    void shouldRejectWrongPassword() {
        User user = userWithPassword();
        when(userRepository.findByIdentifier(DOCUMENT)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(false);

        InvalidCredentialsException exception = assertThrows(InvalidCredentialsException.class,
                () -> service.login(DOCUMENT, PASSWORD));

        assertEquals("Invalid credentials", exception.getMessage());
        verify(accessTokenService, never()).issueToken(any());
    }

    @Test
    void shouldRejectUnknownIdentifierAgainstDummyHash() {
        when(userRepository.findByIdentifier(DOCUMENT)).thenReturn(Optional.empty());

        InvalidCredentialsException exception = assertThrows(InvalidCredentialsException.class,
                () -> service.login(DOCUMENT, PASSWORD));

        assertEquals("Invalid credentials", exception.getMessage());
        verify(passwordEncoder).matches(PASSWORD, DUMMY_HASH);
        verify(accessTokenService, never()).issueToken(any());
    }

    @Test
    void shouldUseIdenticalMessageForBothFailures() {
        User user = userWithPassword();
        when(userRepository.findByIdentifier(DOCUMENT)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(false);

        String wrongPasswordMessage = assertThrows(InvalidCredentialsException.class,
                () -> service.login(DOCUMENT, PASSWORD)).getMessage();

        when(userRepository.findByIdentifier(EMAIL)).thenReturn(Optional.empty());
        String unknownIdentifierMessage = assertThrows(InvalidCredentialsException.class,
                () -> service.login(EMAIL, PASSWORD)).getMessage();

        assertEquals(wrongPasswordMessage, unknownIdentifierMessage);
    }

    @Test
    void shouldMaskIdentifierForLogs() {
        assertEquals("***", AuthService.maskIdentifier(null));
        assertEquals("***", AuthService.maskIdentifier("12345"));
        assertEquals("123***01", AuthService.maskIdentifier(DOCUMENT));
        assertEquals("mar***om", AuthService.maskIdentifier(EMAIL));
    }

    @Test
    void shouldLogMaskedIdentifierOnFailedLogin() {
        User user = userWithPassword();
        when(userRepository.findByIdentifier(DOCUMENT)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(false);

        Logger logger = (Logger) LoggerFactory.getLogger(AuthService.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            assertThrows(InvalidCredentialsException.class, () -> service.login(DOCUMENT, PASSWORD));
        } finally {
            logger.detachAppender(appender);
        }

        assertEquals(1, appender.list.size());
        ILoggingEvent event = appender.list.get(0);
        assertEquals(Level.WARN, event.getLevel());
        assertTrue(event.getFormattedMessage().contains("123***01"));
        assertFalse(event.getFormattedMessage().contains(DOCUMENT));
        assertFalse(event.getFormattedMessage().contains(PASSWORD));
    }

    @Test
    void shouldTrimIdentifierBeforeLookup() {
        UUID userId = UUID.randomUUID();
        User user = userWithPassword();
        when(user.getId()).thenReturn(userId);
        when(userRepository.findByIdentifier(DOCUMENT)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(true);
        when(accessTokenService.issueToken(userId))
                .thenReturn(new AccessTokenIssueResponse("secret-token", Instant.now()));

        service.login("  " + DOCUMENT + "  ", PASSWORD);

        verify(userRepository).findByIdentifier(DOCUMENT);
    }

    private static User userWithPassword() {
        User user = mock(User.class);
        when(user.getPassword()).thenReturn(PASSWORD_HASH);
        return user;
    }
}
