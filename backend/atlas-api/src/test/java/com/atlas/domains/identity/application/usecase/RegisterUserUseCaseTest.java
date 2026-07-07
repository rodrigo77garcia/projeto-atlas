package com.atlas.domains.identity.application.usecase;

import com.atlas.domains.identity.api.request.UserRequest;
import com.atlas.domains.identity.api.response.UserResponse;
import com.atlas.domains.identity.application.mapper.UserMapper;
import com.atlas.domains.identity.application.validator.UserValidator;
import com.atlas.domains.identity.domain.entity.User;
import com.atlas.domains.identity.domain.port.PasswordHasher;
import com.atlas.domains.identity.domain.repository.UserRepository;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterUserUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserValidator userValidator;

    @InjectMocks
    private RegisterUserUseCase registerUserUseCase;

    @Test
    void registersUserWithHashedPassword() {
        UserRequest request = new UserRequest("Atlas User", "atlas.user@example.com", "plain-password");
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(request.password());

        User savedUser = new User();
        savedUser.setUuid(UUID.randomUUID());
        savedUser.setName(request.name());
        savedUser.setEmail(request.email());
        savedUser.setPassword("hashed-password");
        savedUser.setEnabled(true);
        savedUser.setCreatedAt(OffsetDateTime.now());
        savedUser.setUpdatedAt(OffsetDateTime.now());

        UserResponse response = new UserResponse(
                savedUser.getUuid(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getEnabled(),
                savedUser.getCreatedAt(),
                savedUser.getUpdatedAt());

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userMapper.toEntity(request)).thenReturn(user);
        when(passwordHasher.hash(request.password())).thenReturn("hashed-password");
        when(userRepository.save(user)).thenReturn(savedUser);
        when(userMapper.toResponse(savedUser)).thenReturn(response);

        UserResponse result = registerUserUseCase.execute(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userValidator).validate(request);
        verify(userRepository).save(userCaptor.capture());

        User persistedUser = userCaptor.getValue();
        assertThat(persistedUser.getUuid()).isNotNull();
        assertThat(persistedUser.getPassword()).isEqualTo("hashed-password");
        assertThat(persistedUser.getEnabled()).isTrue();
        assertThat(persistedUser.getCreatedAt()).isNotNull();
        assertThat(persistedUser.getUpdatedAt()).isNotNull();
        assertThat(result).isEqualTo(response);
    }
}
