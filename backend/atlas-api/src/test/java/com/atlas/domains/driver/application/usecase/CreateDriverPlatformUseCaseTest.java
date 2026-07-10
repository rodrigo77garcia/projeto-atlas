package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.DriverPlatformRequest;
import com.atlas.domains.driver.api.response.DriverPlatformResponse;
import com.atlas.domains.driver.application.mapper.DriverPlatformMapper;
import com.atlas.domains.driver.application.validator.DriverPlatformValidator;
import com.atlas.domains.driver.domain.entity.DriverPlatform;
import com.atlas.domains.driver.domain.repository.DriverPlatformRepository;
import java.time.Instant;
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
class CreateDriverPlatformUseCaseTest {

    @Mock
    private DriverPlatformRepository driverPlatformRepository;

    @Mock
    private DriverPlatformMapper driverPlatformMapper;

    @Mock
    private DriverPlatformValidator driverPlatformValidator;

    @InjectMocks
    private CreateDriverPlatformUseCase createDriverPlatformUseCase;

    @Test
    void createsDriverPlatformForAuthenticatedUser() {
        UUID userUuid = UUID.randomUUID();
        DriverPlatformRequest request = new DriverPlatformRequest("  Uber  ");
        DriverPlatformRequest normalizedRequest = new DriverPlatformRequest("Uber");

        DriverPlatform driverPlatform = new DriverPlatform();
        driverPlatform.setName(normalizedRequest.name());

        DriverPlatform savedDriverPlatform = new DriverPlatform();
        savedDriverPlatform.setUuid(UUID.randomUUID());
        savedDriverPlatform.setUserUuid(userUuid);
        savedDriverPlatform.setName(normalizedRequest.name());
        savedDriverPlatform.setActive(true);
        savedDriverPlatform.setCreatedAt(Instant.now());
        savedDriverPlatform.setUpdatedAt(Instant.now());

        DriverPlatformResponse response = new DriverPlatformResponse(
                savedDriverPlatform.getUuid(),
                savedDriverPlatform.getName(),
                savedDriverPlatform.getActive(),
                savedDriverPlatform.getCreatedAt(),
                savedDriverPlatform.getUpdatedAt());

        when(driverPlatformMapper.toEntity(normalizedRequest)).thenReturn(driverPlatform);
        when(driverPlatformRepository.save(driverPlatform)).thenReturn(savedDriverPlatform);
        when(driverPlatformMapper.toResponse(savedDriverPlatform)).thenReturn(response);

        DriverPlatformResponse result = createDriverPlatformUseCase.execute(userUuid, request);

        ArgumentCaptor<DriverPlatform> driverPlatformCaptor = ArgumentCaptor.forClass(DriverPlatform.class);
        verify(driverPlatformValidator).validateCreate(userUuid, normalizedRequest);
        verify(driverPlatformRepository).save(driverPlatformCaptor.capture());

        DriverPlatform persistedDriverPlatform = driverPlatformCaptor.getValue();
        assertThat(persistedDriverPlatform.getUuid()).isNotNull();
        assertThat(persistedDriverPlatform.getUserUuid()).isEqualTo(userUuid);
        assertThat(persistedDriverPlatform.getName()).isEqualTo("Uber");
        assertThat(persistedDriverPlatform.getActive()).isTrue();
        assertThat(persistedDriverPlatform.getCreatedAt()).isNotNull();
        assertThat(persistedDriverPlatform.getUpdatedAt()).isNotNull();
        assertThat(result).isEqualTo(response);
    }
}
