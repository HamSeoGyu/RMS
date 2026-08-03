package com.robot4.rms.rental.service;

import com.robot4.rms.center.repository.CenterRepository;
import com.robot4.rms.device.repository.DeviceRepository;
import com.robot4.rms.rental.dto.RentalCenterCountResponse;
import com.robot4.rms.rental.repository.DeviceRentalRepository;
import com.robot4.rms.rental.repository.RentalCenterCountRow;
import com.robot4.rms.user.repository.AppUserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * RentalService 가용률(availableDeviceCount) 계산 로직 단위 테스트.
 *
 * 배경:
 *   기존 계산식은 "(전체 - 임대중) / 전체"였는데, 이 방식은 AS 접수 등으로
 *   임대 자체가 불가능한 상태(UNAVAILABLE)까지 "가용"으로 잘못 카운트하는
 *   논리적 결함이 있었다. 이를 실제 화면에서 발견한 뒤, availableDeviceCount
 *   필드를 새로 추가해 AVAILABLE 상태만 정확히 집계하도록 수정했다.
 *   이 테스트는 그 수정이 의도대로 동작하는지 검증한다.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RentalService 가용률 계산")
class RentalServiceTest {

    @Mock
    private DeviceRentalRepository deviceRentalRepository;

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private CenterRepository centerRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private RentalService rentalService;

    @Test
    @DisplayName("전체 5대 중 임대중 1대, AS접수(UNAVAILABLE) 1대이면 가용은 3대여야 한다")
    void 가용률_계산시_AS접수_상태는_가용에서_제외된다() {
        // Given
        // 센터 1곳 기준: 전체 5대 / 임대중(RENTED) 1대 / 실제 가용(AVAILABLE) 3대
        // (나머지 1대는 UNAVAILABLE 상태라 전체에는 포함되지만 가용에는 포함되지 않음)
        RentalCenterCountRow row = mockRow(1, "서울 본점", 5L, 1L, 3L);
        when(deviceRentalRepository.countByCenter(null))
                .thenReturn(List.of(row));

        // When
        List<RentalCenterCountResponse> result = rentalService.getRentalCountByCenter(null);

        // Then
        // result.get(0)은 서비스가 항상 맨 앞에 추가하는 "전체" 합산 행이다.
        RentalCenterCountResponse total = result.get(0);

        assertThat(total.centerName()).isEqualTo("전체");
        assertThat(total.totalDeviceCount()).isEqualTo(5L);
        assertThat(total.rentedDeviceCount()).isEqualTo(1L);
        assertThat(total.availableDeviceCount()).isEqualTo(3L); // 핵심 검증 지점
    }

    @Test
    @DisplayName("센터가 여러 곳이면 전체 합산 행에 모든 센터의 가용 대수가 합산되어야 한다")
    void 여러_센터의_가용_대수가_정확히_합산된다() {
        // Given
        RentalCenterCountRow seoul = mockRow(1, "서울 본점", 5L, 1L, 3L);
        RentalCenterCountRow busan = mockRow(2, "부산 지점", 3L, 0L, 3L);
        when(deviceRentalRepository.countByCenter(null))
                .thenReturn(List.of(seoul, busan));

        // When
        List<RentalCenterCountResponse> result = rentalService.getRentalCountByCenter(null);

        // Then
        RentalCenterCountResponse total = result.get(0);
        assertThat(total.totalDeviceCount()).isEqualTo(8L);      // 5 + 3
        assertThat(total.availableDeviceCount()).isEqualTo(6L);  // 3 + 3

        // 개별 센터 행도 순서대로 포함되어 있는지 확인 (전체 다음 인덱스부터)
        assertThat(result).hasSize(3); // 전체 1 + 센터 2
        assertThat(result.get(1).centerName()).isEqualTo("서울 본점");
        assertThat(result.get(2).centerName()).isEqualTo("부산 지점");
    }

    @Test
    @DisplayName("조회 결과가 없으면 전체 행의 모든 값이 0이어야 한다")
    void 데이터가_없으면_전체_0으로_반환된다() {
        // Given
        when(deviceRentalRepository.countByCenter(null))
                .thenReturn(List.of());

        // When
        List<RentalCenterCountResponse> result = rentalService.getRentalCountByCenter(null);

        // Then
        RentalCenterCountResponse total = result.get(0);
        assertThat(total.totalDeviceCount()).isZero();
        assertThat(total.rentedDeviceCount()).isZero();
        assertThat(total.availableDeviceCount()).isZero();
    }

    /**
     * RentalCenterCountRow는 인터페이스라 직접 생성할 수 없다.
     * Mockito의 Mock 기능으로 인터페이스의 getter 메서드들이
     * 원하는 값을 반환하도록 스텁을 만든다.
     */
    private RentalCenterCountRow mockRow(
            Integer centerId,
            String centerName,
            Long total,
            Long rented,
            Long available
    ) {
        RentalCenterCountRow row = org.mockito.Mockito.mock(RentalCenterCountRow.class);
        when(row.getCenterId()).thenReturn(centerId);
        when(row.getCenterName()).thenReturn(centerName);
        when(row.getTotalDeviceCount()).thenReturn(total);
        when(row.getRentedDeviceCount()).thenReturn(rented);
        when(row.getAvailableDeviceCount()).thenReturn(available);
        return row;
    }
}