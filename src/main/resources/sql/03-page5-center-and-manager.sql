-- PDF 화면설계 5페이지 "지점 관리" 백엔드 보강용 스키마/공통코드 추가
-- 실행 위치: team4 스키마
--
-- 변경 내용:
-- 1) center에 center_head_name(지점장명), representative_fax(대표팩스번호) 컬럼 추가
-- 2) center_manager에 manager_type_cd(주/부담당자 구분) 컬럼 추가
-- 3) 공통코드 MANAGER_TYPE 그룹 + PRIMARY/SECONDARY 코드값 추가

USE team4;

-- 1. center 컬럼 추가 (이미 있으면 무시)
ALTER TABLE center
    ADD COLUMN IF NOT EXISTS center_head_name VARCHAR(50) NULL COMMENT '지점장명';

ALTER TABLE center
    ADD COLUMN IF NOT EXISTS representative_fax VARCHAR(30) NULL COMMENT '대표 팩스번호';

-- 2. center_manager 컬럼 추가
ALTER TABLE center_manager
    ADD COLUMN IF NOT EXISTS manager_type_cd VARCHAR(30) NULL COMMENT '주/부 담당자 구분 (MANAGER_TYPE)';

-- 3. 공통코드 그룹 MANAGER_TYPE 등록
INSERT INTO tb_code (code_group_cd, code_group_name, active_yn, remark)
SELECT 'MANAGER_TYPE', '담당자 유형', 'Y', '센터 담당자 주/부 구분'
WHERE NOT EXISTS (
    SELECT 1 FROM tb_code WHERE code_group_cd = 'MANAGER_TYPE'
);

-- 4. 공통코드 상세 PRIMARY/SECONDARY 등록
INSERT INTO tb_code_dtl (code_id, code_value_cd, code_name, sort_order, active_yn, remark)
SELECT c.code_id, 'PRIMARY', '주담당자', 1, 'Y', '센터의 주 담당자(1명)'
FROM tb_code c
WHERE c.code_group_cd = 'MANAGER_TYPE'
  AND NOT EXISTS (
      SELECT 1 FROM tb_code_dtl d
      WHERE d.code_id = c.code_id AND d.code_value_cd = 'PRIMARY'
  );

INSERT INTO tb_code_dtl (code_id, code_value_cd, code_name, sort_order, active_yn, remark)
SELECT c.code_id, 'SECONDARY', '부담당자', 2, 'Y', '센터의 부 담당자'
FROM tb_code c
WHERE c.code_group_cd = 'MANAGER_TYPE'
  AND NOT EXISTS (
      SELECT 1 FROM tb_code_dtl d
      WHERE d.code_id = c.code_id AND d.code_value_cd = 'SECONDARY'
  );