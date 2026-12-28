---
layout: default
title: 부록_다른DB로_넘어가기
description: 오라클에서 배운 SQL 이 H2·MySQL·MariaDB 에서 어떻게 달라지는지 비교
---

# 부록 — 다른 DB 로 넘어갈 때

---

이 강의는 오라클로 배웠지만, 뒤에 나오는 강의는 대부분 다른 DB 를 쓴다.

| 강의 | 쓰는 DB |
|------|---------|
| Java 기초 ch15 JDBC | H2 (13절만 오라클) |
| 동적 웹 — MyBatis, 페이징 | 예제 SQL 이 MySQL 문법 |
| Spring 기본, Security, OAuth2, SSR 채팅, CSR 최종 | MariaDB |
| JWT, JWT + OAuth2, CSR 채팅 | H2 |

> MariaDB 는 MySQL 에서 갈라져 나온 DB 라 문법이 거의 같다. H2 는 자바로 만든 작은 DB 로, 설치 없이 바로 쓸 수 있어 연습과 테스트에 많이 쓴다.

다시 배울 필요는 없다. **SELECT, JOIN, GROUP BY, 서브쿼리, 윈도우 함수, 제약조건, 트랜잭션은 거의 그대로 통한다.** 이름과 모양이 다른 몇 가지만 알면 된다.  
외우지 말고, 낯선 SQL 을 만나거나 잘 되던 SQL 이 안 될 때 찾아보자.

---

## 1. 모양이 달라지는 것

오라클에서 배운 대로 쓰면 대개 오류가 나서 바로 알 수 있는 것들이다.

| 하고 싶은 일 | 오라클 | MySQL | MariaDB | H2 |
|---|---|---|---|---|
| 번호 자동 생성 (ch10) | `시퀀스.NEXTVAL` | `AUTO_INCREMENT` | `AUTO_INCREMENT` | `AUTO_INCREMENT` |
| 문자 자료형 (ch2) | `VARCHAR2(n)` | `VARCHAR(n)` | `VARCHAR(n)` | `VARCHAR(n)` |
| 숫자 자료형 (ch2) | `NUMBER(p, s)` | `INT`, `BIGINT`, `DECIMAL(p, s)` | MySQL 과 같음 | MySQL 과 같음 |
| 긴 글 (ch2) | `CLOB` | `TEXT` | `TEXT` | `TEXT`, `CLOB` 둘 다 |
| 날짜 + 시각 (ch2) | `DATE` | `DATETIME` | `DATETIME` | `TIMESTAMP`, `DATETIME` 둘 다 |
| 앞에서 3건 (ch11) | `FETCH FIRST 3 ROWS ONLY` | `LIMIT 3` | 둘 다 | 둘 다 |
| 4번째부터 3건 (ch11) | `OFFSET 3 ROWS FETCH NEXT 3 ROWS ONLY` | `LIMIT 3 OFFSET 3` | 둘 다 | 둘 다 |
| 현재 시각 (ch5) | `SYSDATE` | `NOW()` | `NOW()` | `NOW()` |
| 7일 뒤 (ch5) | `SYSDATE + 7` | `DATE_ADD(NOW(), INTERVAL 7 DAY)` | MySQL 과 같음 | `DATEADD('DAY', 7, NOW())` |
| NULL 이면 0 (ch5) | `NVL(a, 0)` | `IFNULL(a, 0)` | 둘 다 | 둘 다 |
| 날짜 → 문자 (ch5) | `TO_CHAR(d, 'YYYY-MM-DD')` | `DATE_FORMAT(d, '%Y-%m-%d')` | 둘 다 | `TO_CHAR` |
| 차집합 (ch8) | `MINUS` | `EXCEPT` (8.0.31 이상) | `EXCEPT` | 둘 다 |
| 있으면 수정, 없으면 추가 (ch8) | `MERGE` | `INSERT … ON DUPLICATE KEY UPDATE` | MySQL 과 같음 | `MERGE` |
| 양쪽 다 남기는 조인 (ch7) | `FULL JOIN` | 없음 | 없음 | 없음 |
| 컬럼 뒤에 제약조건 쓰기 (ch9) | `CONSTRAINT PK_MEMBER PRIMARY KEY` | 이름을 빼고 `PRIMARY KEY`. 이름은 끝에 모아 쓸 때만 붙인다 (ch9 §1.1) | MySQL 과 같음 | 오라클과 같음 |
| FROM 절 서브쿼리의 별칭 (ch8, ch11) | 없어도 된다 | 꼭 붙인다. `FROM (SELECT …) T` | MySQL 과 같음 | 없어도 된다 |

- `LIMIT` 는 두 가지로 쓴다. `LIMIT 3 OFFSET 6` 은 "6건을 건너뛰고 3건", `LIMIT 6, 3` 도 같은 뜻이다. **숫자 순서가 반대**이니 주의하자.
- `FROM DUAL` 은 없어도 된다. `SELECT 1 + 1;`
- INSERT 한 문장에 여러 행을 넣을 수 있다. `INSERT INTO DEPT VALUES (10, '인사팀', '서울'), (20, '개발팀', '판교');` (오라클은 23ai 부터 된다)
- 오라클 전용으로 배운 `(+)`, `DECODE`, `ROWNUM` 대신 `LEFT JOIN`, `CASE`, `LIMIT` 를 쓴다.
- 오라클은 계정마다 테이블이 따로 모이지만, MySQL·MariaDB 는 `CREATE DATABASE 이름;` 으로 공간을 만들고 `USE 이름;` 으로 들어가서 쓴다.

> **어디서나 되는 문법을 고르면 옮길 때 고칠 것이 줄어든다.** `NVL` 대신 `COALESCE(a, 0)`, `DECODE` 대신 `CASE`, `SYSDATE` 대신 `CURRENT_TIMESTAMP`, `TO_DATE('2026-01-01', 'YYYY-MM-DD')` 대신 `DATE '2026-01-01'` 은 네 DB 에서 모두 된다.

---

## 2. 오류 없이 결과만 달라지는 것

이쪽이 더 위험하다. 오류가 안 나니 잘못된 줄 모르고 지나가기 쉽다.

가장 많이 당하는 것은 문자열 연결이다. MySQL·MariaDB 에서 `||` 는 문자열 연결이 아니라 **OR** 다.

```sql
SELECT EMP_NAME FROM EMP WHERE EMP_NAME LIKE '%' || '김' || '%';
-- 오라클, H2       : 김철수 1명
-- MySQL, MariaDB   : 12명 전원! → LIKE CONCAT('%', '김', '%') 로 써야 1명
```

| 무엇 | 오라클 | 다른 DB |
|------|--------|---------|
| 자동 커밋 (ch3, ch12) | COMMIT 해야 확정된다 | 문장마다 저절로 COMMIT 되는 것이 기본이다. `DELETE` 뒤에 `ROLLBACK` 해도 돌아오지 않는다. 여러 문장을 묶으려면 MySQL·MariaDB 는 `START TRANSACTION;` 으로 시작한다 |
| 빈 문자열 `''` (ch4) | NULL 과 같다 | NULL 과 다른 값이다. `IS NULL` 로 찾으면 `''` 는 안 나온다 |
| `'kim' = 'KIM'` (ch1) | 거짓 | MySQL·MariaDB 는 기본 설정에서 **참**이다. 아이디를 비교할 때 주의하자. (H2 는 거짓) |
| `DATE` 자료형 (ch2) | 시각까지 저장한다 | 날짜만 저장한다. 시각이 필요하면 `DATETIME` 이나 `TIMESTAMP` 를 쓴다 |
| `VARCHAR(10)` 의 10 (ch2) | 바이트 수. 한글은 3글자 | 글자 수. 한글도 10글자 |
| 오름차순에서 NULL 의 자리 (ch4) | 맨 뒤 | 맨 앞 |
| 현재 시각 + 7 (ch5) | 7일 뒤 | MySQL·MariaDB 의 `NOW() + 7` 은 날짜가 아니라 `20261229103007` 같은 숫자다. 꼭 `DATE_ADD` 를 쓴다 |
| `7 / 2` | 3.5 | H2 는 **3**. 정수끼리 나누면 소수점 아래를 버린다. (MySQL·MariaDB 는 3.5) |
| GROUP BY 에 없는 컬럼 (ch6) | `ORA-00979` 오류 | MariaDB 는 기본 설정에서 오류 없이 **그룹 안 아무 행의 값**을 보여 준다. (MySQL·H2 는 오류) |
| 컬럼 뒤에 바로 쓴 `REFERENCES DEPT(DEPT_ID)` (ch9) | 외래키가 걸린다 | MySQL 8 은 오류 없이 **무시한다.** 끝에 모아 `FOREIGN KEY (DEPT_ID) REFERENCES DEPT(DEPT_ID)` 로 써야 걸린다. (MariaDB·H2 는 걸린다) |
| 데드락 (ch12) | 오류 난 문장 하나만 취소 | MySQL·MariaDB 는 그 트랜잭션 **전체**가 취소된다 |

---

## 3. 나란히 놓고 보기

게시글 테이블을 만들고, 제목에 "글"이 들어간 글의 2페이지(10건씩)를 조회하는 SQL 이다. (글을 1건만 넣었으므로 그대로 실행하면 0건이 나오는 것이 맞다)

```sql
-- 오라클
CREATE SEQUENCE SEQ_POST;

CREATE TABLE POST (
    ID        NUMBER(10)     PRIMARY KEY,
    TITLE     VARCHAR2(200)  NOT NULL,
    REG_DATE  DATE           DEFAULT SYSDATE
);

INSERT INTO POST (ID, TITLE) VALUES (SEQ_POST.NEXTVAL, '첫 글');

SELECT ID, TITLE
FROM   POST
WHERE  TITLE LIKE '%' || '글' || '%'
ORDER BY ID DESC
OFFSET 10 ROWS FETCH NEXT 10 ROWS ONLY;
```

```sql
-- MySQL, MariaDB (H2 에서도 그대로 실행된다)
CREATE TABLE POST (
    ID        BIGINT         AUTO_INCREMENT PRIMARY KEY,   -- 번호는 DB 가 넣어 준다
    TITLE     VARCHAR(200)   NOT NULL,
    REG_DATE  DATETIME       DEFAULT NOW()
);

INSERT INTO POST (TITLE) VALUES ('첫 글');

SELECT ID, TITLE
FROM   POST
WHERE  TITLE LIKE CONCAT('%', '글', '%')
ORDER BY ID DESC
LIMIT 10 OFFSET 10;
```

문장의 뼈대(SELECT → FROM → WHERE → ORDER BY)는 똑같고, 번호 생성·자료형·현재 시각·문자열 연결·페이징만 다르다.

> Spring 강의에서 쓰는 JPA 는 이런 차이를 DB 에 맞춰 알아서 바꿔 준다. 하지만 `data.sql` 같은 초기 데이터 파일이나 직접 쓴 SQL 은 **그 DB 의 문법**으로 써야 한다.

---

## 정리

- 배운 것의 대부분은 그대로 통한다. 번호 생성, 자료형 이름, 페이징, 날짜 함수가 주로 다르다.
- 오류 없이 결과만 달라지는 것이 더 위험하다. 특히 `||`, 자동 커밋, 대소문자, 빈 문자열.
- `COALESCE`, `CASE`, `JOIN … ON` 처럼 어디서나 되는 문법을 쓰면 옮기기 쉽다.

→ [DB기초 목차로](index.md)
