---
layout: default
title: ch15_JDBC
description: JDBC 연결, PreparedStatement, 트랜잭션, 커넥션 풀
---

# ch15_JDBC


---



## 학습 목표
- JDBC의 계층 구조와 표준 실행 흐름을 이해할 수 있다.
- `Connection`, `PreparedStatement`, `ResultSet`를 안전하게 사용할 수 있다.
- 트랜잭션, 커넥션 풀, DAO 분리 등 실무 핵심 패턴을 적용할 수 있다.

> **먼저 볼 것**: 이 장의 코드에는 SQL(`CREATE TABLE`, `INSERT`, `SELECT`, `UPDATE`)과 트랜잭션이 나온다. SQL이 처음이라면 [DB기초](../DB기초/index.md) ch1~ch4와 ch12를 먼저 보고 돌아오자.  
> 로드맵 순서(① Java 기초 → ② DB 기초)대로 공부하는 중이라면 이 장은 건너뛰고, DB기초를 마친 뒤에 돌아와서 봐도 된다.

---

## 1. JDBC란

JDBC(Java Database Connectivity)는 Java에서 RDBMS에 접근하는 표준 API다.

구성:
1. 애플리케이션 코드
2. JDBC API
3. DB 벤더 드라이버
4. 실제 데이터베이스

![JDBC 아키텍처와 트랜잭션 흐름]({{ '/java_basic/java_basic_images/ch15/jdbc-architecture-transaction.svg' | relative_url }})

---

## 2. 기본 실행 흐름

1. `DataSource` 또는 `DriverManager`로 `Connection` 획득 (지금은 DriverManager로 시작, DataSource는 9절에서 다룬다)
2. SQL 준비 (`PreparedStatement` 권장)
3. 파라미터 바인딩
4. 실행 (`executeQuery` / `executeUpdate`)
5. 결과 매핑 (`ResultSet`)
6. 자원 해제

가장 단순한 연결 예제는 다음과 같다.

```java
String url = "jdbc:h2:mem:testdb";   // H2 인메모리 DB
String user = "sa";
String password = "";

try (Connection conn = DriverManager.getConnection(url, user, password)) {
    System.out.println("연결 성공: " + conn.getMetaData().getDatabaseProductName());
}
```

이 코드가 동작하려면 DB 드라이버가 필요하다.  
드라이버 jar가 클래스패스에 있어야 DriverManager가 URL에 맞는 드라이버를 찾는다. 없으면 `No suitable driver found` 오류가 난다.

### 2.1 H2 드라이버 추가하기 (IntelliJ, Gradle 없이)

이 강의는 **H2**를 기본 DB로 쓴다. jar 파일 하나가 드라이버이자 DB라서 따로 설치할 것이 없다.

1. [h2-2.2.224.jar](https://repo1.maven.org/maven2/com/h2database/h2/2.2.224/h2-2.2.224.jar)를 내려받는다. (Maven Central 공식 배포 파일)
2. `java_class_ch15_JDBC/src/필요한파일/` 폴더에 넣는다. (다른 곳에 두어도 되지만 찾기 쉽게 한 폴더에 모은다)
3. IntelliJ에서 `File > Project Structure > Modules`를 열고 ch15 모듈을 선택한 뒤 `Dependencies` 탭으로 간다.
4. `+ > JARs or Directories...`를 눌러 방금 넣은 jar를 고르고 `OK`.

> jar 파일은 `.gitignore`에 걸려 있어 저장소에 올라가지 않는다. 저장소를 새로 받았다면 위 순서를 다시 해야 한다.

Gradle 프로젝트라면 jar를 직접 받을 필요 없이 의존성에 `runtimeOnly 'com.h2database:h2:2.2.224'` 한 줄을 추가하면 된다.

### 2.2 실습 테이블 만들기

`jdbc:h2:mem:testdb`는 **메모리에만 있는 DB**다. 연결을 닫으면 테이블과 데이터가 함께 사라진다.  
그래서 실습 소스 `src/quest`의 Q2~Q4는 연결하자마자 필요한 테이블을 직접 만들고 시작한다.

```sql
-- Q2, Q3 에서 사용
CREATE TABLE student (
    id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(50) NOT NULL,
    score INT         NOT NULL
);

-- Q3 의 조회용 데이터
INSERT INTO student(name, score) VALUES ('Kim', 95), ('Lee', 88);

-- Q4 에서 사용
CREATE TABLE account (
    id      BIGINT PRIMARY KEY,
    balance INT NOT NULL
);
INSERT INTO account(id, balance) VALUES (1, 10000), (2, 5000);
```

> DB기초에서 배운 오라클과 모양이 조금 다르다. `AUTO_INCREMENT`(번호 자동 생성), `VARCHAR`, 여러 행 INSERT, 문제에 나오는 `LIMIT … OFFSET …` 등은 [부록 — 다른 DB 로 넘어갈 때](../DB기초/부록_다른DB로_넘어가기.md)에 정리해 두었다.

> 프로그램을 껐다 켜도 데이터를 남기고 싶으면 URL을 `jdbc:h2:./testdb`(파일 DB)로 바꾼다. 이때는 테이블이 남아 있으므로, 두 번째 실행부터는 `CREATE TABLE`이 "이미 있는 테이블" 오류가 난다.

---

## 3. Connection과 자동 커밋

기본적으로 JDBC는 auto-commit이 켜져 있다.

```java
conn.setAutoCommit(false);
```

여러 SQL을 하나의 원자 작업으로 묶으려면 직접 `commit/rollback`을 관리해야 한다.

---

## 4. PreparedStatement (필수)

```java
String sql = "INSERT INTO users(name, age) VALUES(?, ?)";
try (PreparedStatement ps = conn.prepareStatement(sql)) {
    ps.setString(1, "Kim");
    ps.setInt(2, 20);
    ps.executeUpdate();
}
```

장점:
1. SQL 인젝션 방지
2. 파라미터 바인딩 명확
3. SQL 파싱/실행 계획 재사용 가능성

---

## 5. ResultSet 매핑

```java
String sql = "SELECT id, name, age FROM users";
try (PreparedStatement ps = conn.prepareStatement(sql);
     ResultSet rs = ps.executeQuery()) {
    while (rs.next()) {
        long id = rs.getLong("id");
        String name = rs.getString("name");
        int age = rs.getInt("age");
    }
}
```

매핑 시 컬럼명 오타/NULL 처리/타입 매핑 주의가 필요하다.

---

## 6. 트랜잭션 제어

```java
conn.setAutoCommit(false);
try {
    // SQL 1
    // SQL 2
    conn.commit();
} catch (Exception e) {
    conn.rollback();
    throw e;
} finally {
    conn.setAutoCommit(true); // 커넥션 풀 사용 시 반환 전 auto-commit 복원 필요
}
```

원칙:
- 비즈니스 단위로 트랜잭션 경계 설정
- 실패 시 반드시 롤백
- 예외 원인 로그 보존

---

## 7. 자원 관리

`Connection`, `Statement`, `ResultSet`는 반드시 닫아야 한다.

아래의 `ds`는 커넥션 풀이 제공하는 `DataSource` 객체다(9절에서 소개). 아직 커넥션 풀을 쓰지 않는다면 `DriverManager.getConnection(url, user, password)`로 바꿔 읽으면 된다.

```java
try (Connection conn = ds.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql);
     ResultSet rs = ps.executeQuery()) {
    ...
}
```

try-with-resources가 표준 패턴이다.

---

## 8. DAO 계층 분리

권장 구조:
- `Repository/DAO`: SQL 및 매핑
- `Service`: 트랜잭션과 비즈니스 규칙
- `Controller`: 요청/응답 처리

SQL 접근을 분리하면 테스트/유지보수성이 크게 향상된다.

---

## 9. 커넥션 풀(DataSource)

매 요청마다 물리 연결을 새로 만들면 비용이 크다.  
실무에서는 HikariCP 같은 커넥션 풀을 사용한다.

효과:
1. 연결 재사용
2. 지연 감소
3. 연결 수 제한/모니터링 가능

![DriverManager 매번 연결 vs 커넥션 풀 재사용]({{ '/java_basic/java_basic_images/ch15/connection-pool.svg' | relative_url }})

---

## 10. SQL 예외 처리 전략

1. 기술 예외(`SQLException`)를 도메인 예외로 변환
2. 쿼리/파라미터/트랜잭션 맥락 로그 기록
3. 민감 정보는 로그에 직접 노출 금지

---

## 11. 보안/성능 체크포인트

1. 문자열 연결 SQL 금지 (항상 바인딩)
2. N+1 쿼리 패턴 점검 (목록을 1번 조회한 뒤 행마다 쿼리를 1번씩 더 보내, 쿼리가 N번 늘어나는 문제. 조인하거나 id를 모아 `IN`으로 한 번에 가져와 막는다)
3. 인덱스 전략 확인
4. 대량 처리 시 배치(`addBatch/executeBatch`) 검토

---

## 12. 정리

- JDBC 핵심은 안전한 SQL 실행, 자원 해제, 트랜잭션 관리다.
- PreparedStatement + try-with-resources + DataSource는 기본 규칙이다.
- 코드 구조를 DAO/Service로 분리하면 실무 품질이 안정된다.

---

## 13. Oracle로 해 보는 예제 (선택)

[DB기초](../DB기초/index.md)에서 쓰던 오라클에 자바로 접속해 보는 예제다. 오라클이 없다면 건너뛰어도 된다.

> 실습 소스: `src/P1JDBC개요`, `src/P2JDBC기본`(연결 → INSERT → SELECT → 바인딩 → DTO 매핑 순서), `src/DAO` + `src/DTO`(회원 DAO), `src/P3Dao확인`(DAO 실행)  
> 테이블 생성 SQL: `src/필요한파일/`의 `member.sql`, `member_insert더미데이터.sql`, `free_board.sql`, `free_board_insert더미데이터.sql`

### 13.1 오라클 드라이버 추가

1. [ojdbc11-23.2.0.0.jar](https://repo1.maven.org/maven2/com/oracle/database/jdbc/ojdbc11/23.2.0.0/ojdbc11-23.2.0.0.jar)를 내려받는다. (오라클이 Maven Central에 올린 공식 드라이버)
2. `java_class_ch15_JDBC/src/필요한파일/` 폴더에 `ojdbc11.jar`라는 이름으로 넣는다.
3. 2.1절의 3~4번과 똑같이 ch15 모듈의 `Dependencies`에 추가한다.

추가하지 않고 실행하면 `ClassNotFoundException: oracle.jdbc.driver.OracleDriver`가 난다.

### 13.2 테이블 준비

`member.sql`이 만드는 테이블 이름은 `MEMBER`다. **DB기초 ch2·ch9에서 만든 `MEMBER`와 이름이 같으므로**, 같은 계정에 남아 있다면 먼저 지운다. 지우지 않으면 `ORA-00955: name is already used by an existing object`가 난다.

```sql
DROP TABLE MEMBER;   -- DB기초에서 만든 MEMBER 가 남아 있을 때만
```

그 다음 SQL Developer에서 순서대로 실행한다.

1. `member.sql` — 시퀀스 `seq_member`와 테이블 `MEMBER` 생성
2. `member_insert더미데이터.sql` — INSERT를 여러 번 실행한다. 아이디가 `a001`, `a002`, … 로 늘어난다. (`Update메인`과 `Delete메인`이 `a009`를 쓰므로 9번 이상 실행해 둔다)
3. `COMMIT;` — 빼먹으면 자바에서 데이터가 보이지 않는다. (DB기초 ch3)

`FreeBoardDAO`는 빈 뼈대만 있다. `free_board.sql`을 실행한 뒤 `MemberDAO`를 참고해 직접 채워 보는 과제다.

### 13.3 접속 정보 바꾸기

소스의 접속 주소는 자리만 잡아 둔 것이다. `DB주소`, `DB유저ID`, `DB비밀번호`를 본인 환경에 맞게 바꾼다.

```java
// jdbc:oracle:thin:@주소:포트/서비스이름
DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521/XEPDB1", "내계정", "내비밀번호");
```

주소의 끝부분은 설치한 오라클에 따라 다르다. (DB기초 ch1 §4.0에서 접속할 때 쓴 것과 같다)

| 설치한 오라클 | 주소 |
|---|---|
| XE 18c·21c | `jdbc:oracle:thin:@localhost:1521/XEPDB1` |
| Oracle Database Free | `jdbc:oracle:thin:@localhost:1521/FREEPDB1` |
| 11g XE | `jdbc:oracle:thin:@localhost:1521:xe` (`/`가 아니라 `:`) |

> 계정과 비밀번호가 맞는데도 `ORA-01017`(사용자명/비밀번호가 부적합)이 나면 이 주소부터 확인한다. 18c·21c XE에 `:xe`로 접속하면, 내 실습 계정이 없는 다른 공간에 연결되기 때문이다.

---


# 문제

`ch15` 범위(Connection/PreparedStatement/ResultSet/Transaction/DAO) 문제입니다.

> 정답 예시: [ch15 문제 답안](문제답안/ch15_문제답안.md)

> 실습 소스 `src/quest`의 Q1~Q4는 일부 문항의 예시 답안입니다 — Q1: A1(연결), Q2: B1(INSERT), Q3: A2·A3(조회 + record 매핑), Q4: C1(트랜잭션). H2 드라이버만 추가하면(2.1절) 바로 실행됩니다.

---

## A. 연결/조회 기초

1. JDBC `Connection`을 획득하고 연결 정보를 출력하시오.
2. 단일 테이블 `SELECT`를 수행해 결과를 콘솔에 출력하시오.
3. 조회 결과를 DTO 또는 record로 매핑하시오. (record는 ch16에서 배움)

---

## B. DML

1. `PreparedStatement`로 INSERT를 구현하시오.
2. UPDATE/DELETE를 각각 구현하시오.
3. 영향받은 row 수를 검사해 성공/실패를 판단하시오.

---

## C. 트랜잭션

1. 계좌 이체 로직(출금+입금)을 하나의 트랜잭션으로 구현하시오.
2. 중간 실패 시 롤백되는지 확인하시오.
3. auto-commit on/off 차이를 실험하시오.

---

## D. DAO 분리

1. `UserDao`를 작성해 CRUD 메소드를 분리하시오.
2. 서비스 계층에서 DAO를 사용해 유스케이스를 구성하시오.
3. SQLException을 도메인 예외로 변환하시오.

---

## E. 성능/안전

1. 문자열 연결 SQL과 바인딩 SQL의 차이를 비교하시오.
2. `executeBatch`로 대량 INSERT를 구현하시오.
3. try-with-resources 누락 시 리소스 누수 문제를 재현하시오.

---

## F. 챌린지

1. 페이징 조회 API(`LIMIT/OFFSET`)를 구현하시오.
2. 키워드 검색 조건을 동적으로 조합하되 SQL 인젝션 없이 구현하시오.
3. 간단한 커넥션 풀 환경에서 동시 요청 테스트를 수행하시오.

---

## 제출 체크리스트

1. 모든 SQL이 PreparedStatement 기반인가?
2. 트랜잭션 경계가 명확한가?
3. 자원 해제가 누락되지 않았는가?
4. 예외 로그에 원인/맥락이 충분히 남는가?


