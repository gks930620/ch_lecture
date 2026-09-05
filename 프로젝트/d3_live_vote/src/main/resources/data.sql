-- 시드 데이터 (매 기동마다 실행되므로, 있으면 갱신하고 없으면 넣는 MERGE 사용 — H2 문법)
-- 파일 DB(ddl-auto: update)라서 INSERT만 쓰면 두 번째 기동부터 유니크 제약 오류가 난다.

-- 1) 회원 user1 / 1234  (비밀번호는 BCrypt 해시 — BCryptPasswordEncoder.encode("1234") 결과)
MERGE INTO users (username, password, roles) KEY (username)
VALUES ('user1', '$2a$10$Qwk8jIkL57unTGywf0TpqO71qo6NDV0ZMddnjmAHSqkd9g6U.4x66', 'USER');

-- 2) 샘플 투표 1개 (만든 사람: user1, 공유 코드: demo01 → http://localhost:8080/vote.html?code=demo01)
MERGE INTO vote (question, share_code, closed, owner_id, created_at) KEY (share_code)
SELECT '점심 뭐 먹을까요?', 'demo01', FALSE, id, CURRENT_TIMESTAMP
FROM users WHERE username = 'user1';

-- 3) 샘플 투표의 보기 3개 (유니크 제약 (vote_id, display_order)를 MERGE KEY로 사용)
MERGE INTO vote_option (vote_id, text, display_order) KEY (vote_id, display_order)
SELECT v.id, '김치찌개', 1 FROM vote v WHERE v.share_code = 'demo01';

MERGE INTO vote_option (vote_id, text, display_order) KEY (vote_id, display_order)
SELECT v.id, '돈까스', 2 FROM vote v WHERE v.share_code = 'demo01';

MERGE INTO vote_option (vote_id, text, display_order) KEY (vote_id, display_order)
SELECT v.id, '샐러드', 3 FROM vote v WHERE v.share_code = 'demo01';

-- 4) 샘플 표 3장 — 처음 열어봐도 막대그래프가 보이도록 (유니크 제약 (vote_id, voter_uuid)를 KEY로)
MERGE INTO ballot (vote_id, option_id, voter_uuid, created_at) KEY (vote_id, voter_uuid)
SELECT v.id, o.id, 'seed-voter-1', CURRENT_TIMESTAMP
FROM vote v JOIN vote_option o ON o.vote_id = v.id AND o.display_order = 1
WHERE v.share_code = 'demo01';

MERGE INTO ballot (vote_id, option_id, voter_uuid, created_at) KEY (vote_id, voter_uuid)
SELECT v.id, o.id, 'seed-voter-2', CURRENT_TIMESTAMP
FROM vote v JOIN vote_option o ON o.vote_id = v.id AND o.display_order = 1
WHERE v.share_code = 'demo01';

MERGE INTO ballot (vote_id, option_id, voter_uuid, created_at) KEY (vote_id, voter_uuid)
SELECT v.id, o.id, 'seed-voter-3', CURRENT_TIMESTAMP
FROM vote v JOIN vote_option o ON o.vote_id = v.id AND o.display_order = 2
WHERE v.share_code = 'demo01';
