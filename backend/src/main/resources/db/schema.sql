-- 이음 스키마 (H2, MySQL 모드). 단독 기동, 검증용.
-- 운영 DB(예: PostgreSQL, MariaDB)에서는 타입만 맞춰 이식한다.

DROP TABLE IF EXISTS application_history;
DROP TABLE IF EXISTS attach_file;
DROP TABLE IF EXISTS application;
DROP TABLE IF EXISTS support_program;
DROP TABLE IF EXISTS common_code;
DROP TABLE IF EXISTS eum_user;

-- 사용자 (신청자, 심사자, 관리자)
CREATE TABLE eum_user (
    user_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(50)  NOT NULL UNIQUE,
    password     VARCHAR(100) NOT NULL,
    name         VARCHAR(50)  NOT NULL,
    role         VARCHAR(20)  NOT NULL,            -- APPLICANT / REVIEWER / MANAGER
    biz_no       VARCHAR(12),                      -- 신청자 사업자번호
    dept_name    VARCHAR(100),                     -- 심사자 소속 부서
    created_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- 지원사업
CREATE TABLE support_program (
    program_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    program_name  VARCHAR(200) NOT NULL,
    program_type  VARCHAR(30)  NOT NULL,           -- 공통코드 PROGRAM_TYPE
    region_code   VARCHAR(10),                     -- 공통코드 REGION (시도)
    support_limit BIGINT       NOT NULL,           -- 지원 한도(원)
    apply_start   DATE         NOT NULL,
    apply_end     DATE         NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'OPEN',  -- OPEN / CLOSED
    description   VARCHAR(1000)
);

-- 신청
CREATE TABLE application (
    application_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    program_id     BIGINT       NOT NULL,
    applicant_id   BIGINT       NOT NULL,
    biz_no         VARCHAR(12)  NOT NULL,
    biz_name       VARCHAR(200) NOT NULL,
    owner_name     VARCHAR(50)  NOT NULL,
    industry_code  VARCHAR(20),                    -- 공통코드 INDUSTRY
    region_code    VARCHAR(10),                    -- 사업장 소재지(시군구)
    request_amount BIGINT       NOT NULL,
    account_no     VARCHAR(30),
    status         VARCHAR(30)  NOT NULL DEFAULT 'RECEIVED',
    assignee_id    BIGINT,                         -- 배정 심사자
    reject_reason  VARCHAR(500),
    created_at     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- 심사 이력 (상태 전이 로그)
CREATE TABLE application_history (
    history_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT      NOT NULL,
    from_status    VARCHAR(30),
    to_status      VARCHAR(30) NOT NULL,
    actor_id       BIGINT      NOT NULL,
    comment        VARCHAR(500),
    created_at     TIMESTAMP   DEFAULT CURRENT_TIMESTAMP
);

-- 첨부파일 (증빙서류)
CREATE TABLE attach_file (
    file_id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT       NOT NULL,
    doc_type       VARCHAR(30)  NOT NULL,          -- BIZ_LICENSE / LEASE / SALES 등
    orig_name      VARCHAR(255) NOT NULL,
    stored_name    VARCHAR(255) NOT NULL,
    file_size      BIGINT       NOT NULL,
    content_type   VARCHAR(100),
    created_at     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- 공통코드 (사업유형, 신청상태, 행정구역, 반려사유, 업종). 행정구역은 parent_code로 시도→시군구 계층.
CREATE TABLE common_code (
    code_group  VARCHAR(30) NOT NULL,
    code        VARCHAR(20) NOT NULL,
    code_name   VARCHAR(100) NOT NULL,
    parent_code VARCHAR(20),
    sort_order  INT          DEFAULT 0,
    use_yn      CHAR(1)      DEFAULT 'Y',
    PRIMARY KEY (code_group, code)
);
