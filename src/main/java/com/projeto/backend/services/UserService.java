package com.projeto.backend.services;

import com.projeto.backend.dto.UserRegistrationRequest;
import com.projeto.backend.dto.UserRegistrationResponse;
import com.projeto.backend.dto.UserResponse;
import com.projeto.backend.security.DeviceBinding;
import java.util.UUID;

public interface UserService {

    UserRegistrationResponse register(UserRegistrationRequest request, DeviceBinding device);

    UserResponse getUserById(UUID userId);

    UserResponse getUserByToken(String token);
}