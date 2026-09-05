-- ==========================================
-- 초기 데이터 (H2 문법 기준)
-- ==========================================
-- ddl-auto: create 로 테이블이 새로 만들어진 뒤 실행된다 (defer-datasource-initialization: true).
--
-- ※ id 컬럼은 일부러 넣지 않는다.
--    H2의 IDENTITY 컬럼에 id를 직접 넣으면 이후 자동 채번과 충돌(PK 중복)이 날 수 있다.
--    INSERT 순서대로 1, 2, 3... 이 채번되므로 아래 FK 값(owner_id 등)은 그 순서를 전제로 한다.
--
-- ※ DATEADD('DAY', n, CURRENT_DATE) 는 H2 문법이다.
--    언제 실행해도 "오늘 기준" 마감 임박/마감 지난 글이 만들어지도록 상대 날짜를 쓴다.
--    MariaDB로 전환하면 DATE_ADD(CURDATE(), INTERVAL n DAY) 로 바꿔야 한다 (README 참고).

-- 회원 3명 (비밀번호는 평문 '1234' → DataInitializer가 서버 시작 시 BCrypt로 인코딩)
INSERT INTO users (username, password, email, nickname, roles, is_deleted) VALUES
('user1', '1234', 'user1@example.com', '김스터디', 'USER', false),
('user2', '1234', 'user2@example.com', '이코딩',   'USER', false),
('user3', '1234', 'user3@example.com', '박자바',   'USER', false);

-- 모집글 3개 (owner_id: user1=1, user2=2, user3=3)
--   1) 넉넉히 남은 모집글
--   2) 마감 임박(D-2) 모집글 → 목록에서 "마감임박" 표시 확인용
--   3) 마감일이 지난 모집글  → 목록에서 "모집마감" 표시 확인용
INSERT INTO studies (owner_id, title, description, capacity, deadline, created_at) VALUES
(1, '자바 기초 완주 스터디', '자바의 정석 1권을 8주 동안 같이 읽습니다. 주 1회 온라인 모임, 매주 문제 풀이 공유해요.', 4, DATEADD('DAY', 10, CURRENT_DATE), CURRENT_TIMESTAMP),
(2, '스프링 부트 사이드 프로젝트', '간단한 게시판 서비스를 함께 만들어 볼 팀원을 구합니다. 스프링 입문 강의 수강 완료자 환영!', 3, DATEADD('DAY', 2, CURRENT_DATE), CURRENT_TIMESTAMP),
(3, 'CS 면접 준비 모임', '운영체제/네트워크/DB 면접 단골 질문을 돌아가며 발표합니다. (이 글은 마감일이 지난 예시)', 5, DATEADD('DAY', -1, CURRENT_DATE), CURRENT_TIMESTAMP);

-- 신청 데이터 (applicant_id: user1=1, user2=2, user3=3 / study_id: 위 INSERT 순서)
--   스터디1(모임장 user1): user2 승인됨(→ 채팅방 입장 가능), user3 대기중(→ 신청자 관리 화면 확인용)
--   스터디2(모임장 user2): user1 대기중
INSERT INTO study_applications (study_id, applicant_id, status, applied_at) VALUES
(1, 2, 'APPROVED', CURRENT_TIMESTAMP),
(1, 3, 'WAITING',  CURRENT_TIMESTAMP),
(2, 1, 'WAITING',  CURRENT_TIMESTAMP);
