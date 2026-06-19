-- AS 요청 상태 공통코드에 REPLACED(교체) 추가
-- PDF 화면설계 4페이지 "디바이스 AS 관리"의 상태값 중 "교체" 표시용
-- 실행 위치: rms_db 또는 team4 스키마
-- 실행 후 tb_code_dtl 에 (AS_REQUEST_STATUS, REPLACED, 교체) 행이 생성됩니다.

USE team4;

INSERT INTO tb_code_dtl (code_id, code_value_cd, code_name, sort_order, active_yn, remark)
SELECT
    c.code_id,
    'REPLACED',
    '교체',
    100,
    'Y',
    'AS 처리 결과 디바이스가 교체된 상태'
FROM tb_code c
WHERE c.code_group_cd = 'AS_REQUEST_STATUS'
  AND NOT EXISTS (
      SELECT 1
      FROM tb_code_dtl d
      WHERE d.code_id = c.code_id
        AND d.code_value_cd = 'REPLACED'
  );
