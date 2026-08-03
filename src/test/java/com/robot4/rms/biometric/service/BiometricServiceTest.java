package com.robot4.rms.biometric.service;

import com.robot4.rms.biometric.dto.BiometricStatusReceiveRequest;
import com.robot4.rms.biometric.entity.BiometricCurrentStatus;
import com.robot4.rms.biometric.entity.BiometricLog;
import com.robot4.rms.biometric.repository.BiometricCurrentStatusRepository;
import com.robot4.rms.biometric.repository.BiometricRepository;
import com.robot4.rms.global.validator.ReferenceValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * BiometricService.receiveCurrentStatus() Upsert 로직 단위 테스트.
 *
 * 배경:
 *   웨어러블 디바이스가 생체 데이터를 주기적으로 전송할 때,
 *   해당 디바이스의 "현재 상태(biometric_current_status)"는
 *   최초 수신이면 새로 생성(Insert)하고, 이미 존재하면 값만
 *   갱신(Update)해야 한다. device_id가 PK라서 디바이스당 항상
 *   최신 상태 1행만 유지되는 구조다.
 *
 *   이 테스트는 "존재 여부에 따라 Insert/Update 분기가 정확히
 *   타는지"를 검증한다. Insert/Update 자체는 JPA가 save() 하나로
 *   처리하므로(엔티티가 이미 영속 상태인지 아닌지로 판단), 여기서는
 *   "어떤 경로의 객체가 save()에 전달되는지"를 ArgumentCaptor로 확인한다.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BiometricService Upsert 로직")
class BiometricServiceTest {

    @Mock
    private BiometricRepository biometricRepository;

    @Mock
    private BiometricCurrentStatusRepository biometricCurrentStatusRepository;

    @Mock
    private ReferenceValidator referenceValidator;

    @InjectMocks
    private BiometricService biometricService;

    @Test
    @DisplayName("해당 디바이스의 현재 상태가 없으면(최초 수신) 새로 생성해서 저장한다")
    void 최초_수신시_새_현재상태를_생성한다() {
        // Given
        BiometricStatusReceiveRequest request = BiometricStatusReceiveRequest.builder()
                .deviceId(4)
                .rentalId(1L)
                .userId(2)
                .batteryLevel(80)
                .wearingYn("Y")
                .respRate(new BigDecimal("16.5"))
                .heartRate(72)
                .stepCount(1000)
                .lastReceivedAt(LocalDateTime.now())
                .build();

        referenceValidatorPassesAllChecks();

        // 현재 상태 테이블에 device_id=4로 조회했을 때 아무것도 없음 → 최초 수신 경로
        when(biometricCurrentStatusRepository.findByDeviceIdForReceive(4))
                .thenReturn(Optional.empty());

        when(biometricCurrentStatusRepository.save(any(BiometricCurrentStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // 일별 로그도 오늘 것이 없다고 가정 (BiometricLog.ofAuto 경로)
        when(biometricRepository.findTodayLogForReceive(any(), any(), any()))
                .thenReturn(Optional.empty());
        when(biometricRepository.save(any(BiometricLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        var response = biometricService.receiveCurrentStatus(request);

        // Then
        ArgumentCaptor<BiometricCurrentStatus> captor = ArgumentCaptor.forClass(BiometricCurrentStatus.class);
        verify(biometricCurrentStatusRepository, times(1)).save(captor.capture());

        BiometricCurrentStatus saved = captor.getValue();
        assertThat(saved.getDeviceId()).isEqualTo(4);
        assertThat(saved.getBatteryLevel()).isEqualTo(80);
        assertThat(response.deviceId()).isEqualTo(4);
    }

    @Test
    @DisplayName("해당 디바이스의 현재 상태가 이미 있으면(재수신) 기존 행을 갱신한다")
    void 재수신시_기존_현재상태를_갱신한다() {
        // Given
        BiometricStatusReceiveRequest request = BiometricStatusReceiveRequest.builder()
                .deviceId(4)
                .rentalId(1L)
                .userId(2)
                .batteryLevel(55) // 배터리가 80 → 55로 변경되었다고 가정
                .wearingYn("Y")
                .respRate(new BigDecimal("17.0"))
                .heartRate(75)
                .stepCount(2500)
                .lastReceivedAt(LocalDateTime.now())
                .build();

        referenceValidatorPassesAllChecks();

        // 이미 존재하는 현재 상태 (기존 배터리 80으로 시작)
        BiometricCurrentStatus existing = existingStatusWithBattery(80);
        when(biometricCurrentStatusRepository.findByDeviceIdForReceive(4))
                .thenReturn(Optional.of(existing));

        when(biometricCurrentStatusRepository.save(any(BiometricCurrentStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(biometricRepository.findTodayLogForReceive(any(), any(), any()))
                .thenReturn(Optional.empty());
        when(biometricRepository.save(any(BiometricLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        biometricService.receiveCurrentStatus(request);

        // Then
        // 새로 만든(BiometricCurrentStatus.of) 객체가 아니라
        // 조회해온 기존 객체(existing)가 그대로 save에 전달되고,
        // 그 필드 값만 갱신되었는지 확인한다.
        ArgumentCaptor<BiometricCurrentStatus> captor = ArgumentCaptor.forClass(BiometricCurrentStatus.class);
        verify(biometricCurrentStatusRepository, times(1)).save(captor.capture());

        BiometricCurrentStatus saved = captor.getValue();
        assertThat(saved).isSameAs(existing); // 새로 생성된 게 아니라 기존 인스턴스여야 함
        assertThat(saved.getBatteryLevel()).isEqualTo(55); // receive()로 갱신된 값
    }

    @Test
    @DisplayName("착용 여부가 전달되지 않으면(null) 기본값 N으로 처리한다")
    void 착용여부_미전달시_기본값_N으로_처리된다() {
        // Given
        BiometricStatusReceiveRequest request = BiometricStatusReceiveRequest.builder()
                .deviceId(5)
                .rentalId(1L)
                .userId(2)
                .wearingYn(null) // 착용 여부 미전달
                .lastReceivedAt(LocalDateTime.now())
                .build();

        referenceValidatorPassesAllChecks();

        when(biometricCurrentStatusRepository.findByDeviceIdForReceive(5))
                .thenReturn(Optional.empty());
        when(biometricCurrentStatusRepository.save(any(BiometricCurrentStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(biometricRepository.findTodayLogForReceive(any(), any(), any()))
                .thenReturn(Optional.empty());
        when(biometricRepository.save(any(BiometricLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        biometricService.receiveCurrentStatus(request);

        // Then
        ArgumentCaptor<BiometricCurrentStatus> captor = ArgumentCaptor.forClass(BiometricCurrentStatus.class);
        verify(biometricCurrentStatusRepository).save(captor.capture());
        assertThat(captor.getValue().getWearingYn()).isEqualTo("N");
    }

    // ── 헬퍼 ──────────────────────────────────────────────

    private void referenceValidatorPassesAllChecks() {
        doNothing().when(referenceValidator).validateDeviceExists(anyInt());
        doNothing().when(referenceValidator).validateRentalExists(anyLong());
        doNothing().when(referenceValidator).validateUserExists(anyInt());
        doNothing().when(referenceValidator).validateRentalMapping(anyLong(), anyInt(), anyInt());
    }

    /**
     * BiometricCurrentStatus.of()로 만든 "이미 저장돼 있던 것처럼" 취급할
     * 인스턴스를 만든다. 정적 팩토리를 그대로 활용해 배터리 값만 다르게 시작한다.
     */
    private BiometricCurrentStatus existingStatusWithBattery(int batteryLevel) {
        BiometricStatusReceiveRequest seedRequest = BiometricStatusReceiveRequest.builder()
                .deviceId(4)
                .rentalId(1L)
                .userId(2)
                .batteryLevel(batteryLevel)
                .wearingYn("Y")
                .lastReceivedAt(LocalDateTime.now().minusHours(1))
                .build();
        return BiometricCurrentStatus.of(seedRequest, "Y", null);
    }
}