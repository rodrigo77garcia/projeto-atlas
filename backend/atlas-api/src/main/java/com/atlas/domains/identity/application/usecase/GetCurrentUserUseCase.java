package com.atlas.domains.identity.application.usecase;

import com.atlas.domains.identity.api.response.UserResponse;
import com.atlas.domains.identity.application.mapper.UserMapper;
import com.atlas.domains.identity.domain.entity.User;
import com.atlas.domains.identity.domain.exception.UserNotFoundException;
import com.atlas.domains.identity.domain.repository.UserRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetCurrentUserUseCase {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public GetCurrentUserUseCase(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public UserResponse execute(String authenticatedSubject) {
        UUID userUuid = UUID.fromString(authenticatedSubject);
        User user = userRepository.findByUuid(userUuid)
                .orElseThrow(() -> new UserNotFoundException("User was not found."));

        return userMapper.toResponse(user);
    }
}
