-- 초기 데이터 (Hibernate가 테이블을 만든 뒤 실행됨 — defer-datasource-initialization: true)
-- 비밀번호는 평문(1234)으로 넣고, 서버 시작 시 DataInitializer가 BCrypt로 자동 인코딩한다.

-- 사용자: 학생 2명 + 관리자 1명 (비밀번호 모두 1234)
-- id는 명시하지 않는다 → IDENTITY가 자동 채번 (이후 회원가입과 PK 충돌 방지)
INSERT INTO users (username, password, nickname, role) VALUES
('user1', '1234', '김학생', 'ROLE_STUDENT'),
('user2', '1234', '이코딩', 'ROLE_STUDENT'),
('admin', '1234', '관리자', 'ROLE_ADMIN');

-- 오늘 날짜 예약 시드 — CURRENT_DATE를 쓰므로 언제 실행해도 "오늘" 예약이 보인다
INSERT INTO reservations (room_name, reservation_date, start_hour, user_id) VALUES
('A', CURRENT_DATE, 10, (SELECT id FROM users WHERE username = 'user1')),
('A', CURRENT_DATE, 11, (SELECT id FROM users WHERE username = 'user1')),
('B', CURRENT_DATE, 14, (SELECT id FROM users WHERE username = 'user2')),
('C', CURRENT_DATE, 20, (SELECT id FROM users WHERE username = 'admin'));
