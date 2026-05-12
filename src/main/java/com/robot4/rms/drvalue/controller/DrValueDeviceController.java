package com.robot4.rms.drvalue.controller;

import com.drvalue.client.DrValueException;
import com.drvalue.client.SihunClient;
import com.drvalue.client.model.DeviceInfo;
import com.robot4.rms.drvalue.DrValueIntegration;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/drvalue/devices")
public class DrValueDeviceController {

    private final SihunClient client;
    private final DrValueIntegration drValueIntegration;

    public DrValueDeviceController(
            SihunClient client,
            DrValueIntegration drValueIntegration
    ) {
        this.client = client;
        this.drValueIntegration = drValueIntegration;
    }

    /**
     * DrValue 디바이스 신호 시작
     *
     * application.yml의 drvalue.tenant-id 기준으로 등록됩니다.
     * team4면 tenant-id: tenant-4로 설정해야 합니다.
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerDevice(@RequestBody RegisterRequest request) {
        try {
            DeviceInfo deviceInfo = client.registerDevice(
                    request.deviceNo(),
                    request.modelName() == null ? "WF100" : request.modelName(),
                    request.intervalMs() == null ? 5000 : request.intervalMs()
            );

            return ResponseEntity.status(201).body(deviceInfo);

        } catch (DrValueException e) {
            int status = e.statusCode() > 0 ? e.statusCode() : 500;
            return ResponseEntity.status(status).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * DrValue 디바이스 신호 종료
     */
    @DeleteMapping("/unregister/{deviceNo}")
    public ResponseEntity<?> unregisterDevice(@PathVariable String deviceNo) {
        try {
            client.unregisterDevice(deviceNo);

            return ResponseEntity.ok(Map.of(
                    "deviceNo", deviceNo,
                    "status", "unregistered"
            ));

        } catch (DrValueException e) {
            int status = e.statusCode() > 0 ? e.statusCode() : 500;
            return ResponseEntity.status(status).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 현재 DrValue에 등록된 디바이스 목록
     */
    @GetMapping
    public ResponseEntity<List<DeviceInfo>> getDevices() {
        return ResponseEntity.ok(client.listDevices());
    }

    /**
     * 수신 카운터 확인
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        return ResponseEntity.ok(Map.of(
                "report", drValueIntegration.getReportCount(),
                "poweron", drValueIntegration.getPoweronCount(),
                "emergency", drValueIntegration.getEmergencyCount()
        ));
    }

    public record RegisterRequest(
            String deviceNo,
            String modelName,
            Integer intervalMs
    ) {
    }
}