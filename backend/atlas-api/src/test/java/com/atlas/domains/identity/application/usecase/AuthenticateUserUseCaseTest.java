package com.atlas.domains.identity.application.usecase;

import com.atlas.domains.identity.api.request.LoginRequest;
import com.atlas.domains.identity.api.response.LoginResponse;
import com.atlas.domains.identity.domain.entity.User;
import com.atlas.domains.identity.domain.port.PasswordHasher;
import com.atlas.domains.identity.domain.repository.UserRepository;
import com.atlas.domains.identity.infrastructure.security.JwtService;
import com.atlas.domains.identity.application.service.RefreshTokenService;
import com.atlas.domains.identity.domain.entity.RefreshToken;
import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticateUserUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthenticateUserUseCase authenticateUserUseCase;

    @Test
    void authenticatesUserAndReturnsAccessToken() {
        LoginRequest request = new LoginRequest("atlas.user@example.com", "plain-password");
        User user = user();

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));
        when(passwordHasher.matches(request.password(), user.getPassword())).thenReturn(true);
        when(jwtService.generateAccessToken(user)).thenReturn("jwt-token");
        when(jwtService.accessTokenExpirationSeconds()).thenReturn(900L);
        when(refreshTokenService.issue(user.getUuid())).thenReturn(
                new RefreshTokenService.IssuedRefreshToken("refresh-token", new RefreshToken()));

        LoginResponse response = authenticateUserUseCase.execute(request);

        assertThat(response.accessToken()).isEqualTo("jwt-token");
        assertThat(response.refreshToken()).isEqualTo("refresh-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresIn()).isEqualTo(900L);
    }

    @Test
    void throwsNotFoundWhenUserDoesNotExist() {
        LoginRequest request = new LoginRequest("missing@example.com", "plain-password");
        when(userRepository.findByEmail(request.email())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authenticateUserUseCase.execute(request))
                .isInstanceOfSatisfying(BusinessException.class, exception -> {
                    assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.IDENTITY_002);
                    assertThat(exception.getHttpStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                });

        verify(passwordHasher, never()).matches(request.password(), "hashed-password");
        verify(jwtService, never()).generateAccessToken(user());
    }

    @Test
    void throwsUnauthorizedWhenPasswordDoesNotMatch() {
        LoginRequest request = new LoginRequest("atlas.user@example.com", "wrong-password");
        User user = user();

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));
        when(passwordHasher.matches(request.password(), user.getPassword())).thenReturn(false);

        assertThatThrownBy(() -> authenticateUserUseCase.execute(request))
                .isInstanceOfSatisfying(BusinessException.class, exception -> {
                    assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.IDENTITY_003);
                    assertThat(exception.getHttpStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
                });

        verify(jwtService, never()).generateAccessToken(user);
    }

    private User user() {
        User user = new User();
        user.setUuid(UUID.randomUUID());
        user.setName("Atlas User");
        user.setEmail("atlas.user@example.com");
        user.setPassword("hashed-password");
        user.setEnabled(true);
        return user;
    }
}
