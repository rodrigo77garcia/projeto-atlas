package com.atlas.domains.identity.application.usecase;

import com.atlas.domains.identity.api.request.UserRequest;
import com.atlas.domains.identity.api.response.UserResponse;
import com.atlas.domains.identity.application.mapper.UserMapper;
import com.atlas.domains.identity.application.validator.UserValidator;
import com.atlas.domains.identity.domain.entity.User;
import com.atlas.domains.identity.domain.exception.IdentityException;
import com.atlas.domains.identity.domain.port.PasswordHasher;
import com.atlas.domains.identity.domain.repository.UserRepository;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterUserUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final UserMapper userMapper;
    private final UserValidator userValidator;

    public RegisterUserUseCase(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            UserMapper userMapper,
            UserValidator userValidator) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.userMapper = userMapper;
        this.userValidator = userValidator;
    }

    @Transactional
    public UserResponse execute(UserRequest request) {
        userValidator.validate(request);

        if (userRepository.existsByEmail(request.email())) {
            throw new IdentityException("A user with this email already exists.");
        }

        OffsetDateTime now = OffsetDateTime.now();
        User user = userMapper.toEntity(request);
        user.setUuid(UUID.randomUUID());
        user.setPassword(passwordHasher.hash(request.password()));
        user.setEnabled(true);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }
}
