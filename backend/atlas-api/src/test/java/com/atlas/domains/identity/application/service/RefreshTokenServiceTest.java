package com.atlas.domains.identity.application.service;

import com.atlas.domains.identity.domain.entity.RefreshToken;
import com.atlas.domains.identity.domain.repository.RefreshTokenRepository;
import com.atlas.platform.exception.BusinessException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {
    @Mock private RefreshTokenRepository repository;

    @Test
    void issuesOpaqueTokenAndPersistsOnlyItsHash() {
        RefreshTokenService service = new RefreshTokenService(repository);
        UUID userUuid = UUID.randomUUID();
        var issued = service.issue(userUuid);
        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(repository).save(captor.capture());
        assertThat(issued.rawToken()).isNotBlank();
        assertThat(captor.getValue().getTokenHash()).hasSize(64).isNotEqualTo(issued.rawToken());
        assertThat(captor.getValue().getUserUuid()).isEqualTo(userUuid);
    }

    @Test
    void rejectsExpiredOrRevokedToken() {
        RefreshTokenService service = new RefreshTokenService(repository);
        RefreshToken token = new RefreshToken();
        token.setExpiresAt(Instant.now().minusSeconds(1));
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(token));
        assertThatThrownBy(() -> service.requireUsable("expired"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void rotationRevokesCurrentTokenAndLinksReplacement() {
        RefreshTokenService service = new RefreshTokenService(repository);
        RefreshToken current = new RefreshToken();
        current.setUuid(UUID.randomUUID());
        current.setUserUuid(UUID.randomUUID());
        current.setExpiresAt(Instant.now().plusSeconds(60));
        var replacement = service.rotate(current);
        assertThat(current.getRevokedAt()).isNotNull();
        assertThat(current.getReplacedByUuid()).isEqualTo(replacement.entity().getUuid());
        verify(repository, org.mockito.Mockito.times(2)).save(any(RefreshToken.class));
    }
}
