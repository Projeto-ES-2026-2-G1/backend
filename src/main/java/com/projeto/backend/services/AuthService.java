package com.projeto.backend.services;

import com.projeto.backend.dto.AccessTokenIssueResponse;
import com.projeto.backend.exception.InvalidCredentialsException;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessTokenService accessTokenService;
    private final String dummyHash;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AccessTokenService accessTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.accessTokenService = accessTokenService;
        this.dummyHash = passwordEncoder.encode("invalid-credentials");
    }

    public AccessTokenIssueResponse login(String identifier, String password) {
        User user = userRepository.findByIdentifier(identifier.trim()).orElse(null);

        // BCrypt roda fora de uma transação para não segurar uma conexão do pool
        // durante o hash; issueToken abre a curta transação de escrita.
        // Usuário inexistente também paga uma rodada de BCrypt, para não vazar
        // a existência da conta pelo tempo de resposta.
        String hash = (user != null) ? user.getPassword() : dummyHash;
        boolean passwordMatches = passwordEncoder.matches(password, hash);

        if (user == null || !passwordMatches) {
            logger.warn("Falha de autenticação para identificador {}", maskIdentifier(identifier));
            throw new InvalidCredentialsException();
        }

        return accessTokenService.issueToken(user.getId());
    }

    static String maskIdentifier(String identifier) {
        if (identifier == null || identifier.length() <= 5) {
            return "***";
        }
        return identifier.substring(0, 3) + "***" + identifier.substring(identifier.length() - 2);
    }
}
