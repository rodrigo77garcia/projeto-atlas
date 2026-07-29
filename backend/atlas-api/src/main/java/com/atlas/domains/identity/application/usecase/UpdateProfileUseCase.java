package com.atlas.domains.identity.application.usecase;

import com.atlas.domains.identity.api.request.UpdateProfileRequest;
import com.atlas.domains.identity.api.response.UserResponse;
import com.atlas.domains.identity.application.mapper.UserMapper;
import com.atlas.domains.identity.domain.entity.User;
import com.atlas.domains.identity.domain.repository.UserRepository;
import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateProfileUseCase {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    public UpdateProfileUseCase(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }
    @Transactional
    public UserResponse execute(UUID userUuid, UpdateProfileRequest request) {
        User user = userRepository.findByUuid(userUuid).orElseThrow(() ->
            new BusinessException(ErrorCode.IDENTITY_002, HttpStatus.NOT_FOUND, "User was not found."));
        userRepository.findByEmail(request.email().trim().toLowerCase())
            .filter(existing -> !existing.getUuid().equals(userUuid))
            .ifPresent(existing -> { throw new BusinessException(ErrorCode.IDENTITY_001,
                HttpStatus.CONFLICT, "A user with this email already exists."); });
        user.setName(request.name().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setUpdatedAt(OffsetDateTime.now());
        return userMapper.toResponse(userRepository.save(user));
    }
}
