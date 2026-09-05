-- =========================================================
-- 시드 데이터 (실행할 때마다 ddl-auto: create 로 테이블이 새로 만들어진 뒤 실행된다)
-- =========================================================

-- 회원 2명. password는 둘 다 평문 "1234" 의 BCrypt 해시.
--  user1 : 일반 회원 (ROLE_USER)
--  admin : 관리자   (ROLE_USER,ROLE_ADMIN)
INSERT INTO users (id, username, password, roles) VALUES
(1, 'user1', '$2b$10$p2TCqVnD7gNcqbqX2s8a6OM1DIdU/I/jUANN7H/B/h9xqLAliRUze', 'ROLE_USER'),
(2, 'admin', '$2b$10$p2TCqVnD7gNcqbqX2s8a6OM1DIdU/I/jUANN7H/B/h9xqLAliRUze', 'ROLE_USER,ROLE_ADMIN');

-- 판매 물품 6종 고정 (docs/프로젝트주제/index.md D-1 스펙 그대로. 각 초기 재고 10개)
INSERT INTO products (id, name, price, stock, description) VALUES
(1, '개발자 스티커팩', 4000, 10, '노트북에 붙이는 개발자 감성 스티커 10종 세트.'),
(2, '키캡 세트', 18000, 10, '기계식 키보드용 커스텀 키캡 세트 (ESC/Enter 포인트 키캡 포함).'),
(3, '텀블러', 15000, 10, '카페인 수혈용 보온보냉 텀블러 500ml.'),
(4, '후드티', 39000, 10, '"Hello, World!" 프린팅 기모 후드티 (프리 사이즈).'),
(5, '무드등', 22000, 10, '야근 감성 픽셀아트 무드등 (USB 전원).'),
(6, '데스크매트', 25000, 10, '와이드 장패드형 데스크매트 900x400mm.');

-- @GeneratedValue(IDENTITY) 시퀀스가 시드 데이터의 id와 겹치지 않게 다음 값을 올려 둔다 (H2 문법)
ALTER TABLE users ALTER COLUMN id RESTART WITH 100;
ALTER TABLE products ALTER COLUMN id RESTART WITH 100;
