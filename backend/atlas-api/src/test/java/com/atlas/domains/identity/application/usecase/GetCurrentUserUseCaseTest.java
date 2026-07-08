package com.atlas.domains.identity.application.usecase;

import com.atlas.domains.identity.api.response.UserResponse;
import com.atlas.domains.identity.application.mapper.UserMapper;
import com.atlas.domains.identity.domain.entity.User;
import com.atlas.domains.identity.domain.exception.UserNotFoundException;
import com.atlas.domains.identity.domain.repository.UserRepository;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetCurrentUserUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private GetCurrentUserUseCase getCurrentUserUseCase;

    @Test
    void returnsCurrentUser() {
        UUID userUuid = UUID.randomUUID();
        User user = new User();
        user.setUuid(userUuid);
        user.setName("Atlas User");
        user.setEmail("atlas.user@example.com");
        user.setEnabled(true);

        UserResponse response = new UserResponse(
                userUuid,
                user.getName(),
                user.getEmail(),
                user.getEnabled(),
                OffsetDateTime.now(),
                OffsetDateTime.now());

        when(userRepository.findByUuid(userUuid)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(response);

        UserResponse result = getCurrentUserUseCase.execute(userUuid.toString());

        assertThat(result).isEqualTo(response);
    }

    @Test
    void throwsWhenCurrentUserIsNotFound() {
        UUID userUuid = UUID.randomUUID();
        when(userRepository.findByUuid(userUuid)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getCurrentUserUseCase.execute(userUuid.toString()))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User was not found.");
    }
}
