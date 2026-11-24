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
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessTokenService accessTokenService;
    private final TransactionTemplate transactionTemplate;

    public UserServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AccessTokenService accessTokenService,
            TransactionTemplate transactionTemplate) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.accessTokenService = accessTokenService;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public UserRegistrationResponse register(UserRegistrationRequest request, DeviceBinding device) {
        String document = request.document().trim();
        String name = request.name().trim();
        String email = request.email().trim();
        String phone = (request.phone() != null && !request.phone().isBlank())
                ? request.phone().trim()
                : null;

        if (userRepository.findByDocument(document).isPresent()) {
            throw new DuplicateUserException("Document already registered");
        }
        if (userRepository.findByEmail(email).isPresent()) {
            throw new DuplicateUserException("Email already registered");
        }

        // BCrypt roda fora da transação para não segurar conexão do pool durante o hash.
        String passwordHash = passwordEncoder.encode(request.password());

        try {
            return transactionTemplate.execute(status -> {
                User savedUser = userRepository.saveAndFlush(
                        new User(document, name, passwordHash, email, phone));
                AccessTokenIssueResponse issuedToken = accessTokenService.issueToken(savedUser.getId(), device);
                return new UserRegistrationResponse(
                        savedUser.getId(),
                        issuedToken.token(),
                        issuedToken.createdAt());
            });
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateUserException("User already registered with provided document or email");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
        return toUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponse getUserByToken(String token) {
        UUID userId = accessTokenService.retrieveUserId(token);
        return getUserById(userId);
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getDocument(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }
}