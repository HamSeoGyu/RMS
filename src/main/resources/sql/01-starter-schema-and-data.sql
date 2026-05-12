-- RMS 개발 시작용 최소 SQL입니다.
-- 실제 최종 운영 SQL이 아니라, /api/devices/count/by-center 와 /api/devices 테스트용입니다.
-- MySQL에서 rms_db 데이터베이스를 만든 뒤 실행하세요.

CREATE DATABASE IF NOT EXISTS rms_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE rms_db;

CREATE TABLE IF NOT EXISTS rental_company (
    rental_company_id INT AUTO_INCREMENT PRIMARY KEY,
    management_company_id INT NOT NULL DEFAULT 1,
    company_name VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_yn CHAR(1) NOT NULL DEFAULT 'N',
    deleted_at DATETIME NULL,
    active_yn CHAR(1) NOT NULL DEFAULT 'Y'
);

CREATE TABLE IF NOT EXISTS center (
    center_id INT AUTO_INCREMENT PRIMARY KEY,
    rental_company_id INT NOT NULL,
    center_name VARCHAR(100) NOT NULL,
    center_type_cd VARCHAR(30) NULL,
    headquarters_yn CHAR(1) NOT NULL DEFAULT 'N',
    representative_phone VARCHAR(30) NULL,
    address VARCHAR(200) NULL,
    address_detail VARCHAR(150) NULL,
    zip_code VARCHAR(10) NULL,
    remark TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_yn CHAR(1) NOT NULL DEFAULT 'N',
    deleted_at DATETIME NULL,
    active_yn CHAR(1) NOT NULL DEFAULT 'Y'
);

CREATE TABLE IF NOT EXISTS device_model (
    model_id INT AUTO_INCREMENT PRIMARY KEY,
    model_name VARCHAR(100) NOT NULL,
    manufacturer_name VARCHAR(100) NULL,
    device_type_cd VARCHAR(30) NULL,
    remark TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_yn CHAR(1) NOT NULL DEFAULT 'N',
    deleted_at DATETIME NULL,
    active_yn CHAR(1) NOT NULL DEFAULT 'Y'
);

CREATE TABLE IF NOT EXISTS device_model_version (
    model_version_id INT AUTO_INCREMENT PRIMARY KEY,
    model_id INT NOT NULL,
    manual_file_id BIGINT NULL,
    model_version VARCHAR(30) NOT NULL,
    model_code VARCHAR(50) NULL,
    specification TEXT NULL,
    released_at DATETIME NULL,
    remark TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_yn CHAR(1) NOT NULL DEFAULT 'N',
    deleted_at DATETIME NULL,
    active_yn CHAR(1) NOT NULL DEFAULT 'Y',
    CONSTRAINT fk_device_model_version_model FOREIGN KEY (model_id) REFERENCES device_model(model_id)
);

CREATE TABLE IF NOT EXISTS device (
    device_id INT AUTO_INCREMENT PRIMARY KEY,
    model_version_id INT NOT NULL,
    center_id INT NOT NULL,
    device_no VARCHAR(100) NOT NULL UNIQUE,
    device_status_cd VARCHAR(30) NOT NULL,
    rental_availability_cd VARCHAR(30) NOT NULL,
    battery_level INT NULL,
    warehoused_at DATETIME NULL,
    last_rented_at DATETIME NULL,
    last_as_at DATETIME NULL,
    disposed_at DATETIME NULL,
    disposal_reason_cd VARCHAR(30) NULL,
    disposal_reason_detail TEXT NULL,
    remark TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_yn CHAR(1) NOT NULL DEFAULT 'N',
    deleted_at DATETIME NULL,
    active_yn CHAR(1) NOT NULL DEFAULT 'Y',
    CONSTRAINT fk_device_model_version FOREIGN KEY (model_version_id) REFERENCES device_model_version(model_version_id),
    CONSTRAINT fk_device_center FOREIGN KEY (center_id) REFERENCES center(center_id)
);

INSERT INTO rental_company (rental_company_id, company_name)
VALUES (1, '테스트 임대업체')
ON DUPLICATE KEY UPDATE company_name = VALUES(company_name);

INSERT INTO center (center_id, rental_company_id, center_name, center_type_cd)
VALUES
    (1, 1, '강남지점', 'CENTER'),
    (2, 1, '부산지점', 'CENTER'),
    (3, 1, '대구지점', 'CENTER')
ON DUPLICATE KEY UPDATE center_name = VALUES(center_name);

INSERT INTO device_model (model_id, model_name, manufacturer_name, device_type_cd)
VALUES
    (1, 'DR-100', 'DRVALUE', 'BAND'),
    (2, 'DR-200', 'DRVALUE', 'WATCH')
ON DUPLICATE KEY UPDATE model_name = VALUES(model_name);

INSERT INTO device_model_version (model_version_id, model_id, model_version, model_code)
VALUES
    (1, 1, 'v1.0', 'DR100-V1'),
    (2, 2, 'v1.0', 'DR200-V1')
ON DUPLICATE KEY UPDATE model_version = VALUES(model_version);

INSERT INTO device (
    device_id,
    model_version_id,
    center_id,
    device_no,
    device_status_cd,
    rental_availability_cd,
    battery_level,
    warehoused_at,
    last_rented_at,
    last_as_at,
    remark
)
VALUES
    (1, 1, 1, 'DEV-001', 'NORMAL', 'AVAILABLE', 95, NOW(), NULL, NULL, '테스트 장비'),
    (2, 1, 1, 'DEV-002', 'NORMAL', 'RENTED', 72, NOW(), NOW(), NULL, NULL),
    (3, 2, 2, 'DEV-003', 'CHECK', 'UNAVAILABLE', 40, NOW(), NULL, NOW(), '점검 필요'),
    (4, 2, 3, 'DEV-004', 'NORMAL', 'AVAILABLE', 88, NOW(), NULL, NULL, NULL)
ON DUPLICATE KEY UPDATE
    center_id = VALUES(center_id),
    device_status_cd = VALUES(device_status_cd),
    rental_availability_cd = VALUES(rental_availability_cd),
    battery_level = VALUES(battery_level);
