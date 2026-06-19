package com.robot4.rms.drvalue;

import com.drvalue.client.SihunClient;
import com.drvalue.client.model.EmergencyMessage;
import com.drvalue.client.model.PoweronMessage;
import com.drvalue.client.model.ReportMessage;
import com.robot4.rms.biometric.dto.BiometricStatusReceiveRequest;
import com.robot4.rms.biometric.service.BiometricService;
import com.robot4.rms.emergency.dto.EmergencyLogReceiveRequest;
import com.robot4.rms.emergency.service.EmergencyService;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.rental.repository.DeviceRentalRepository;
import com.robot4.rms.rental.repository.DrValueCurrentRentalRow;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class DrValueIntegration {

    private static final Logger log = LoggerFactory.getLogger(DrValueIntegration.class);
    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final SihunClient client;
    private final BiometricService biometricService;
    private final EmergencyService emergencyService;
    private final DeviceRentalRepository deviceRentalRepository;

    private final AtomicLong reportCount = new AtomicLong();
    private final AtomicLong poweronCount = new AtomicLong();
    private final AtomicLong emergencyCount = new AtomicLong();

    public DrValueIntegration(
            SihunClient client,
            BiometricService biometricService,
            EmergencyService emergencyService,
            DeviceRentalRepository deviceRentalRepository
    ) {
        this.client = client;
        this.biometricService = biometricService;
        this.emergencyService = emergencyService;
        this.deviceRentalRepository = deviceRentalRepository;
    }

    @PostConstruct
    public void wire() {
        client.onReport(this::handleReport);
        client.onPoweron(this::handlePoweron);
        client.onEmergency(this::handleEmergency);

        log.info("✓ DrValue SihunClient 핸들러 등록 완료");
    }

    private void handleReport(ReportMessage report) {
        long count = reportCount.incrementAndGet();

        try {
            // CRLF_INJECTION_LOGS: 외부 수신값은 s()로 sanitize 후 로그 출력
            log.info("[DrValue REPORT 수신] #{} deviceNo={}, battery={}, step={}, breath={}, lat={}, lng={}",
                    count,
                    s(report.deviceId()),
                    report.battery(),
                    report.stepCount(),
                    report.breathRate(),
                    report.gpsLatitude(),
                    report.gpsLongitude()
            );

            Optional<DrValueCurrentRentalRow> rentalOpt =
                    deviceRentalRepository.findCurrentRentalByDeviceNoForDrValue(report.deviceId());

            if (rentalOpt.isEmpty()) {
                log.warn("[DrValue REPORT 무시] 현재 진행 중인 임대가 없습니다. deviceNo={}", s(report.deviceId()));
                return;
            }

            DrValueCurrentRentalRow rental = rentalOpt.get();

            BiometricStatusReceiveRequest request = BiometricStatusReceiveRequest.builder()
                    .deviceId(rental.getDeviceId())
                    .rentalId(rental.getRentalId())
                    .userId(rental.getUserId())
                    .batteryLevel(toBatteryLevel(report.battery()))
                    .wearingYn("Y")
                    .respRate(BigDecimal.valueOf(report.breathRate()))
                    .heartRate(null)
                    .stepCount(toIntegerSafely(report.stepCount()))
                    .latitude(BigDecimal.valueOf(report.gpsLatitude()))
                    .longitude(BigDecimal.valueOf(report.gpsLongitude()))
                    .locationAddress(null)
                    .lastReceivedAt(toLocalDateTime(report.timestamp()))
                    .build();

            biometricService.receiveCurrentStatus(request);

            log.info("[DrValue REPORT 저장 완료] deviceNo={}, deviceId={}, rentalId={}, userId={}",
                    s(report.deviceId()),
                    rental.getDeviceId(),
                    rental.getRentalId(),
                    rental.getUserId()
            );
        } catch (BusinessException e) {
            log.warn("[DrValue REPORT 처리 실패] message={}, deviceNo={}",
                    e.getMessage(),
                    s(report.deviceId())
            );
        } catch (Exception e) {
            log.error("[DrValue REPORT 처리 중 알 수 없는 오류] deviceNo={}",
                    s(report.deviceId()),
                    e
            );
        }
    }

    private void handlePoweron(PoweronMessage poweron) {
        long count = poweronCount.incrementAndGet();

        try {
            // CRLF_INJECTION_LOGS: 외부 수신값은 s()로 sanitize 후 로그 출력
            log.info("[DrValue POWERON 수신] #{} deviceNo={}, model={}, firmware={}",
                    count,
                    s(poweron.deviceId()),
                    s(poweron.modelName()),
                    s(poweron.firmwareVersion())
            );
        } catch (Exception e) {
            log.error("[DrValue POWERON 처리 중 알 수 없는 오류] deviceNo={}",
                    s(poweron.deviceId()),
                    e
            );
        }
    }

    private void handleEmergency(EmergencyMessage emergency) {
        long count = emergencyCount.incrementAndGet();

        try {
            // CRLF_INJECTION_LOGS: 외부 수신값은 s()로 sanitize 후 로그 출력
            log.warn("[DrValue EMERGENCY 수신] #{} deviceNo={}, type={}, label={}, lat={}, lng={}",
                    count,
                    s(emergency.deviceId()),
                    emergency.emergencyType(),
                    s(emergency.emergencyLabel()),
                    emergency.gpsLatitude(),
                    emergency.gpsLongitude()
            );

            Optional<DrValueCurrentRentalRow> rentalOpt =
                    deviceRentalRepository.findCurrentRentalByDeviceNoForDrValue(emergency.deviceId());

            if (rentalOpt.isEmpty()) {
                log.warn("[DrValue EMERGENCY 무시] 현재 진행 중인 임대가 없습니다. deviceNo={}", s(emergency.deviceId()));
                return;
            }

            DrValueCurrentRentalRow rental = rentalOpt.get();

            EmergencyLogReceiveRequest request = EmergencyLogReceiveRequest.builder()
                    .deviceId(rental.getDeviceId())
                    .rentalId(rental.getRentalId())
                    .userId(rental.getUserId())
                    .occurredAt(toLocalDateTime(emergency.timestamp()))
                    .emergencyTypeCd(resolveEmergencyTypeCd(emergency))
                    .severityCd("HIGH")
                    .actionStatusCd("RECEIVED")
                    .respRateAtEvent(null)
                    .actionContent(emergency.emergencyLabel())
                    .remark("DrValue 응급 메시지 수신")
                    .build();

            emergencyService.receiveEmergencyLog(request);

            log.warn("[DrValue EMERGENCY 저장 완료] deviceNo={}, deviceId={}, rentalId={}, userId={}",
                    s(emergency.deviceId()),
                    rental.getDeviceId(),
                    rental.getRentalId(),
                    rental.getUserId()
            );
        } catch (BusinessException e) {
            log.warn("[DrValue EMERGENCY 처리 실패] message={}, deviceNo={}",
                    e.getMessage(),
                    s(emergency.deviceId())
            );
        } catch (Exception e) {
            log.error("[DrValue EMERGENCY 처리 중 알 수 없는 오류] deviceNo={}",
                    s(emergency.deviceId()),
                    e
            );
        }
    }

    private String resolveEmergencyTypeCd(EmergencyMessage emergency) {
        if (emergency.kind() != null) {
            return emergency.kind().name();
        }

        if (emergency.emergencyLabel() != null && !emergency.emergencyLabel().isBlank()) {
            return emergency.emergencyLabel();
        }

        return "UNKNOWN";
    }

    private LocalDateTime toLocalDateTime(java.time.Instant instant) {
        if (instant == null) {
            return LocalDateTime.now();
        }

        return LocalDateTime.ofInstant(instant, KST);
    }

    private Integer toBatteryLevel(double battery) {
        int value = (int) Math.round(battery);

        if (value < 0) {
            return 0;
        }

        if (value > 100) {
            return 100;
        }

        return value;
    }

    private Integer toIntegerSafely(long value) {
        if (value > Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }

        if (value < Integer.MIN_VALUE) {
            return Integer.MIN_VALUE;
        }

        return (int) value;
    }

    /**
     * CRLF_INJECTION_LOGS 방어 — 외부 수신 문자열을 로그에 출력하기 전에 개행/탭 문자를 '_'로 치환.
     * null이면 빈 문자열 반환.
     */
    private String s(String input) {
        if (input == null) return "";
        return input.replaceAll("[\r\n\t]", "_");
    }

    public long getReportCount() {
        return reportCount.get();
    }

    public long getPoweronCount() {
        return poweronCount.get();
    }

    public long getEmergencyCount() {
        return emergencyCount.get();
    }
}