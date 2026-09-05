-- ============================================================
-- 시드 데이터 (매 기동 시 ddl-auto: create 후 다시 실행됨)
-- 계정: user1 / user2  (비밀번호는 둘 다 1234 — BCrypt 해시로 저장)
-- 사진: 두 사람이 지난 6일간 하루 1장씩 올린 상태 = 총 12장 (하루 1장 규칙에 맞는 시드)
--       → 피드가 페이지당 10개라 2페이지가 생겨 무한 스크롤을 바로 확인할 수 있다.
--       모든 시드가 "어제 이전"이라 user1/user2 모두 오늘 첫 업로드가 가능하다.
-- 이미지: 실제 파일 대신 static/images/ 의 SVG 플레이스홀더를 가리킨다.
-- ============================================================

-- 회원 (password 평문: 1234)
INSERT INTO user_entity (id, username, password, roles) VALUES
(1, 'user1', '$2b$10$p2TCqVnD7gNcqbqX2s8a6OM1DIdU/I/jUANN7H/B/h9xqLAliRUze', 'USER'),
(2, 'user2', '$2b$10$p2TCqVnD7gNcqbqX2s8a6OM1DIdU/I/jUANN7H/B/h9xqLAliRUze', 'USER');

-- 사진 (writer_id: 1=user1, 2=user2 / created_date: 1~6일 전 — 같은 사람이 같은 날 2장은 없다)
INSERT INTO photo_entity (id, writer_id, caption, image_path, created_date) VALUES
( 1, 1, '출근길에 만난 고양이',        '/images/seed1.svg', DATEADD('DAY', -6, CURRENT_TIMESTAMP)),
( 2, 2, '오늘 점심은 김치찌개',        '/images/seed2.svg', DATEADD('DAY', -6, CURRENT_TIMESTAMP)),
( 3, 1, '퇴근하고 한강 러닝',          '/images/seed3.svg', DATEADD('DAY', -5, CURRENT_TIMESTAMP)),
( 4, 2, '새로 산 키보드 입갤',         '/images/seed4.svg', DATEADD('DAY', -5, CURRENT_TIMESTAMP)),
( 5, 1, '집 앞 벚꽃이 폈다',           '/images/seed5.svg', DATEADD('DAY', -4, CURRENT_TIMESTAMP)),
( 6, 2, '카페에서 코딩 중',            '/images/seed6.svg', DATEADD('DAY', -4, CURRENT_TIMESTAMP)),
( 7, 1, '오늘의 하늘',                 '/images/seed2.svg', DATEADD('DAY', -3, CURRENT_TIMESTAMP)),
( 8, 2, '홈카페 라떼 성공',            '/images/seed1.svg', DATEADD('DAY', -3, CURRENT_TIMESTAMP)),
( 9, 1, '동네 산책',                   '/images/seed4.svg', DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
(10, 2, '야근 각이다...',              '/images/seed3.svg', DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
(11, 1, '주말엔 등산',                 '/images/seed6.svg', DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
(12, 2, '저녁 노을이 예뻐서',          '/images/seed5.svg', DATEADD('DAY', -1, CURRENT_TIMESTAMP));

-- 좋아요 (한 사람이 같은 사진에 두 번은 없다 — 1인 1회 규칙에 맞는 시드)
INSERT INTO photo_like_entity (id, user_id, photo_id) VALUES
(1, 2,  1),
(2, 2,  5),
(3, 2, 11),
(4, 1,  2),
(5, 1,  8),
(6, 1, 12),
(7, 2,  7);

-- 댓글
INSERT INTO comment_entity (id, photo_id, writer_id, content, created_date) VALUES
(1,  1, 2, '고양이 너무 귀여워요!',        DATEADD('DAY', -6, CURRENT_TIMESTAMP)),
(2,  1, 1, '만지려니까 도망갔어요 ㅠㅠ',   DATEADD('DAY', -6, CURRENT_TIMESTAMP)),
(3,  5, 2, '벌써 벚꽃 시즌이네요',         DATEADD('DAY', -4, CURRENT_TIMESTAMP)),
(4,  8, 1, '라떼아트 실력 무엇',           DATEADD('DAY', -3, CURRENT_TIMESTAMP)),
(5, 12, 1, '노을 색감 미쳤다...',          DATEADD('DAY', -1, CURRENT_TIMESTAMP));

-- 시드가 id를 직접 지정했으므로, 이후 INSERT 가 시드 id와 충돌하지 않게 자동 증가 시작값을 올려 둔다.
ALTER TABLE user_entity       ALTER COLUMN id RESTART WITH 100;
ALTER TABLE photo_entity      ALTER COLUMN id RESTART WITH 100;
ALTER TABLE photo_like_entity ALTER COLUMN id RESTART WITH 100;
ALTER TABLE comment_entity    ALTER COLUMN id RESTART WITH 100;
