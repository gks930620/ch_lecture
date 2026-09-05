-- 초기 시드 데이터 (ddl-auto: create 로 매 실행마다 새로 삽입됨)
-- 비밀번호는 평문(1234)으로 넣고, 서버 시작 시 DataInitializer가 BCrypt로 인코딩한다.

-- 테스트 회원 2명 (user1 / user2, 비밀번호 1234)
INSERT INTO users (username, password, email, nickname, provider, roles) VALUES
('user1', '1234', 'user1@example.com', '당근이', NULL, 'USER'),
('user2', '1234', 'user2@example.com', '이웃사촌', NULL, 'USER');

-- 물품 시드 (seller_id: 1=user1, 2=user2)
-- category: DIGITAL(디지털기기) / BOOK(도서) / LIVING(생활용품)
-- status: SELLING(판매중) / RESERVED(예약중) / SOLD(판매완료)
INSERT INTO items (title, price, description, category, status, image_path, seller_id, created_at) VALUES
('아이패드 9세대 팝니다', 250000, '작년에 구입했고 생활기스 조금 있습니다. 충전기 포함이에요.', 'DIGITAL', 'SELLING', NULL, 1, CURRENT_TIMESTAMP),
('자바의 정석 3판', 15000, '밑줄 거의 없는 깨끗한 책입니다. 직거래 선호해요.', 'BOOK', 'SELLING', NULL, 1, CURRENT_TIMESTAMP),
('전기포트 새상품', 12000, '선물 받았는데 이미 있어서 미개봉 새상품 판매합니다.', 'LIVING', 'RESERVED', NULL, 2, CURRENT_TIMESTAMP),
('블루투스 키보드', 30000, '무선 키보드입니다. 배터리 잘 갑니다.', 'DIGITAL', 'SOLD', NULL, 2, CURRENT_TIMESTAMP),
('클린 코드 (거의 새책)', 18000, '한 번 훑어만 봤습니다. 상태 아주 좋아요.', 'BOOK', 'SELLING', NULL, 2, CURRENT_TIMESTAMP);
