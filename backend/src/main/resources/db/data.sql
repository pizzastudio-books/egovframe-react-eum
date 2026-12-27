-- 이음 시드 데이터. 사용자(비밀번호 암호화)와 대량 신청 더미는 DataInitializer가 추가한다.
-- 여기서는 공통코드, 지원사업, 대표 신청 몇 건(상태별)을 고정 ID로 적재한다.

-- ===== 공통코드 =====
-- 사업유형
INSERT INTO common_code (code_group, code, code_name, sort_order) VALUES
('PROGRAM_TYPE', 'STABLE', '경영안정자금', 1),
('PROGRAM_TYPE', 'DISASTER', '재난·위기 지원금', 2);
-- 신청상태
INSERT INTO common_code (code_group, code, code_name, sort_order) VALUES
('APP_STATUS', 'RECEIVED', '접수', 1),
('APP_STATUS', 'UNDER_REVIEW', '서류검토', 2),
('APP_STATUS', 'SUPPLEMENT_REQUESTED', '보완요청', 3),
('APP_STATUS', 'SUPPLEMENTED', '보완제출', 4),
('APP_STATUS', 'APPROVED', '승인', 5),
('APP_STATUS', 'REJECTED', '반려', 6),
('APP_STATUS', 'GRANTED', '교부완료', 7);
-- 반려 사유
INSERT INTO common_code (code_group, code, code_name, sort_order) VALUES
('REJECT_REASON', 'INELIGIBLE', '지원 자격 미달', 1),
('REJECT_REASON', 'DUPLICATE', '중복 수급', 2),
('REJECT_REASON', 'DOC_INVALID', '증빙서류 미비', 3),
('REJECT_REASON', 'BUDGET_OUT', '예산 소진', 4);
-- 업종
INSERT INTO common_code (code_group, code, code_name, sort_order) VALUES
('INDUSTRY', 'FOOD', '음식점업', 1),
('INDUSTRY', 'RETAIL', '소매업', 2),
('INDUSTRY', 'SERVICE', '서비스업', 3),
('INDUSTRY', 'MANUFACTURE', '제조업', 4);
-- 행정구역: 시도
INSERT INTO common_code (code_group, code, code_name, parent_code, sort_order) VALUES
('REGION', '11', '서울특별시', NULL, 1),
('REGION', '41', '경기도', NULL, 2);
-- 행정구역: 시군구(시도 하위)
INSERT INTO common_code (code_group, code, code_name, parent_code, sort_order) VALUES
('REGION', '11680', '강남구', '11', 1),
('REGION', '11110', '종로구', '11', 2),
('REGION', '41135', '성남시 분당구', '41', 1),
('REGION', '41115', '수원시 영통구', '41', 2);

-- ===== 지원사업 =====
INSERT INTO support_program (program_id, program_name, program_type, region_code, support_limit, apply_start, apply_end, status, description) VALUES
(1, '2026 소상공인 경영안정자금', 'STABLE', '11', 20000000, '2026-05-01', '2026-07-31', 'OPEN', '매출 감소 소상공인 대상 경영안정 융자 지원'),
(2, '2026 재난·위기 소상공인 지원금', 'DISASTER', NULL, 3000000, '2026-05-15', '2026-06-30', 'OPEN', '재난·위기 피해 소상공인 직접 지원금');

-- ===== 대표 신청 (상태별 1건씩, 고정 ID). applicant_id=1, 2, assignee_id=3 은 DataInitializer가 만드는 사용자다. =====
INSERT INTO application (application_id, program_id, applicant_id, biz_no, biz_name, owner_name, industry_code, region_code, request_amount, account_no, status, assignee_id, reject_reason, created_at) VALUES
(1, 1, 1, '123-45-67890', '김밥천국 강남점', '김소상', 'FOOD',  '11680', 15000000, '110-222-333333', 'RECEIVED',             NULL, NULL, '2026-05-20 09:10:00'),
(2, 1, 1, '123-45-67890', '김밥천국 강남점', '김소상', 'FOOD',  '11680', 18000000, '110-222-333333', 'UNDER_REVIEW',         3,    NULL, '2026-05-19 14:00:00'),
(3, 1, 2, '222-33-44455', '분당문구',       '이상점', 'RETAIL','41135', 12000000, '333-444-555555', 'SUPPLEMENT_REQUESTED', 3,    NULL, '2026-05-18 11:30:00'),
(4, 2, 2, '222-33-44455', '분당문구',       '이상점', 'RETAIL','41135', 2500000,  '333-444-555555', 'APPROVED',             3,    NULL, '2026-05-17 10:00:00'),
(5, 2, 1, '123-45-67890', '김밥천국 강남점', '김소상', 'FOOD',  '11680', 3000000,  '110-222-333333', 'REJECTED',             3,    'DUPLICATE', '2026-05-16 16:20:00'),
(6, 1, 2, '222-33-44455', '분당문구',       '이상점', 'RETAIL','41135', 9000000,  '333-444-555555', 'GRANTED',              3,    NULL, '2026-05-10 09:00:00');

-- ===== 심사 이력 =====
INSERT INTO application_history (application_id, from_status, to_status, actor_id, comment, created_at) VALUES
(2, 'RECEIVED', 'UNDER_REVIEW', 3, '서류 검토 시작', '2026-05-19 15:00:00'),
(3, 'RECEIVED', 'UNDER_REVIEW', 3, '서류 검토 시작', '2026-05-18 13:00:00'),
(3, 'UNDER_REVIEW', 'SUPPLEMENT_REQUESTED', 3, '임대차계약서 사본이 누락되었습니다. 보완 바랍니다.', '2026-05-18 17:00:00'),
(4, 'RECEIVED', 'UNDER_REVIEW', 3, '서류 검토 시작', '2026-05-17 11:00:00'),
(4, 'UNDER_REVIEW', 'APPROVED', 3, '요건 충족 확인', '2026-05-17 14:00:00'),
(5, 'RECEIVED', 'UNDER_REVIEW', 3, '서류 검토 시작', '2026-05-16 16:40:00'),
(5, 'UNDER_REVIEW', 'REJECTED', 3, '동일 사업 중복 수급 확인', '2026-05-16 17:00:00'),
(6, 'RECEIVED', 'UNDER_REVIEW', 3, '서류 검토 시작', '2026-05-11 09:00:00'),
(6, 'UNDER_REVIEW', 'APPROVED', 3, '요건 충족 확인', '2026-05-11 17:00:00'),
(6, 'APPROVED', 'GRANTED', 4, '교부 완료', '2026-05-12 10:00:00');

-- ===== 첨부파일(메타만; 실제 바이트는 업로드 시 생성) =====
INSERT INTO attach_file (application_id, doc_type, orig_name, stored_name, file_size, content_type) VALUES
(2, 'BIZ_LICENSE', '사업자등록증.pdf', 'seed-bizlicense-2.pdf', 102400, 'application/pdf'),
(3, 'BIZ_LICENSE', '사업자등록증.pdf', 'seed-bizlicense-3.pdf', 98304,  'application/pdf');
