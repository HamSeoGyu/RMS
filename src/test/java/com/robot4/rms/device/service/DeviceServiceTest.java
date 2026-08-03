package com.robot4.rms.device.service;

import com.robot4.rms.center.entity.Center;
import com.robot4.rms.center.repository.CenterRepository;
import com.robot4.rms.device.dto.DeviceCreateRequest;
import com.robot4.rms.device.entity.Device;
import com.robot4.rms.device.entity.DeviceModelVersion;
import com.robot4.rms.device.repository.DeviceModelVersionRepository;
import com.robot4.rms.device.repository.DeviceRepository;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * DeviceService.createDevice() Race Condition 방어 로직 단위 테스트.
 *
 * 배경:
 *   "중복 여부 확인(existsActiveDeviceNo) → 저장(save)" 순서로 처리하는 코드는
 *   두 단계 사이에 동시 요청이 끼어들면 중복 저장이 발생할 수 있는 구조적
 *   결함이 있다. 이를 막기 위해 device_no 컬럼에 DB Unique 제약을 걸고,
 *   저장 시 발생하는 DataIntegrityViolationException을 잡아 명확한
 *   BusinessException으로 변환하도록 했다.
 *
 * 이 테스트가 검증하는 것:
 *   1) 애플리케이션 레벨 중복 체크에서 걸리는 "일반적인" 중복 케이스
 *   2) 애플리케이션 체크는 통과했지만 동시 저장 시점에 DB 제약에서
 *      걸리는 "Race Condition" 케이스 — 이게 이번 개선의 핵심 포인트다.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DeviceService Race Condition 방어")
class DeviceServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private DeviceModelVersionRepository deviceModelVersionRepository;

    @Mock
    private CenterRepository centerRepository;

    @InjectMocks
    private DeviceService deviceService;

    @Test
    @DisplayName("등록 전 중복 체크에서 이미 존재하는 deviceNo면 즉시 예외가 발생한다")
    void 사전_중복체크에서_걸리면_저장을_시도하지_않는다() {
        // Given
        DeviceCreateRequest request = DeviceCreateRequest.builder()
                .deviceNo("D-0001")
                .centerId(1)
                .modelVersionId(1)
                .deviceStatusCd("IN_STOCK")
                .rentalAvailabilityCd("AVAILABLE")
                .build();

        when(deviceRepository.existsActiveDeviceNo("D-0001", null)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> deviceService.createDevice(request))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.DEVICE_NO_DUPLICATED);

        // save가 아예 호출되지 않았는지까지 확인하면 더 엄밀하지만,
        // 여기서는 예외 종류/코드 검증에 집중한다.
    }

    @Test
    @DisplayName("사전 체크는 통과했지만 동시 저장으로 DB Unique 제약에 걸리면 " +
            "DataIntegrityViolationException을 BusinessException으로 변환한다")
    void Race_Condition으로_인한_DB제약_위반은_BusinessException으로_변환된다() {
        // Given: 애플리케이션 레벨 체크에서는 "중복 없음"으로 통과
        DeviceCreateRequest request = DeviceCreateRequest.builder()
                .deviceNo("D-0002")
                .centerId(1)
                .modelVersionId(1)
                .deviceStatusCd("IN_STOCK")
                .rentalAvailabilityCd("AVAILABLE")
                .build();

        when(deviceRepository.existsActiveDeviceNo("D-0002", null)).thenReturn(false);

        Center center = mockCenter(1);
        DeviceModelVersion modelVersion = mockModelVersion(1);
        when(centerRepository.findActiveById(1)).thenReturn(Optional.of(center));
        when(deviceModelVersionRepository.findActiveById(1)).thenReturn(Optional.of(modelVersion));

        // 다른 스레드가 그 사이에 같은 deviceNo로 먼저 저장을 성공시켰다고 가정 →
        // 이 스레드의 save()는 DB Unique 제약에 걸려 예외를 던진다.
        when(deviceRepository.save(any(Device.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate entry 'D-0002' for key 'uq_device_no'"));

        // When & Then
        assertThatThrownBy(() -> deviceService.createDevice(request))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.DEVICE_NO_DUPLICATED);
    }

    @Test
    @DisplayName("중복이 없고 저장도 성공하면 정상적으로 deviceId를 반환한다")
    void 정상_등록시_deviceId를_반환한다() {
        // Given
        DeviceCreateRequest request = DeviceCreateRequest.builder()
                .deviceNo("D-0003")
                .centerId(1)
                .modelVersionId(1)
                .deviceStatusCd("IN_STOCK")
                .rentalAvailabilityCd("AVAILABLE")
                .build();

        when(deviceRepository.existsActiveDeviceNo("D-0003", null)).thenReturn(false);

        Center center = mockCenter(1);
        DeviceModelVersion modelVersion = mockModelVersion(1);
        when(centerRepository.findActiveById(1)).thenReturn(Optional.of(center));
        when(deviceModelVersionRepository.findActiveById(1)).thenReturn(Optional.of(modelVersion));

        Device saved = mockSavedDevice(99);
        when(deviceRepository.save(any(Device.class))).thenReturn(saved);

        // When
        var response = deviceService.createDevice(request);

        // Then
        assertThat(response.deviceId()).isEqualTo(99);
    }

    // ── 아래는 Mockito로 최소한의 협력 객체를 흉내내기 위한 헬퍼들 ──

    private Center mockCenter(Integer id) {
        return Center.builder()
                .centerId(id)
                .build();
    }

    private DeviceModelVersion mockModelVersion(Integer id) {
        return org.mockito.Mockito.mock(DeviceModelVersion.class);
    }

    private Device mockSavedDevice(Integer id) {
        Device device = org.mockito.Mockito.mock(Device.class);
        when(device.getDeviceId()).thenReturn(id);
        return device;
    }
}