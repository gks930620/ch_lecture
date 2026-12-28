# A-3. 도서관 대출 관리 (참고 구현)

도서 10권·회원 3명 고정 데이터로 대출/반납을 관리하는 콘솔 프로그램입니다.
1인 최대 3권, 대출 기간 14일 규칙을 지키며 반납 시 연체일을 계산해 알려 줍니다(LocalDate).
회원-도서 관계는 대출(Loan) 기록 하나로만 관리하고, 조회는 스트림 필터로 해결합니다.

> 스펙 문서: [구간별 미니 프로젝트 주제 — 구간 A-3](../../docs/프로젝트주제/index.md)

## 실행 방법

### 터미널 (javac/java)

```bash
cd a3_library
javac -encoding UTF-8 -d out src/library/*.java
java -Dfile.encoding=UTF-8 -cp out library.Main
```

- `-encoding UTF-8`: 소스 파일이 UTF-8이라 Windows에서 이 옵션이 없으면 한글 주석 때문에 컴파일 에러가 날 수 있습니다.
- `-Dfile.encoding=UTF-8`: 콘솔 한글이 깨질 때 붙입니다. cmd에서 계속 깨지면 실행 전에 `chcp 65001`을 입력하세요.

### IntelliJ

프로젝트 폴더를 열고 `src/library/Main.java`의 `main`을 실행하면 됩니다. (File Encoding이 UTF-8인지 확인)

## 메뉴 사용 예시

```
1) 도서 검색  2) 대출  3) 반납  4) 회원별 대출 현황  5) 연체 도서 목록  0) 종료
메뉴 선택: 1
검색어 입력 (제목 일부, 빈 입력이면 전체 목록): 자바
[ 1] 자바의 정석 — 대출 가능
[ 3] 이펙티브 자바 — 대출 가능
[ 6] 모던 자바 인 액션 — 대출 가능
```

## 연체 확인하기

데이터가 메모리에만 있어서 평소 실행으로는 연체(15일째부터)를 볼 수 없습니다. 실행할 때 `demo`를 붙이면 20일 전에 빌린 책 1권이 들어간 상태로 시작합니다.

```bash
java -Dfile.encoding=UTF-8 -cp out library.Main demo
```

- 메뉴 5: `HTTP 완벽 가이드 — 박민수, 6일 연체`
- 메뉴 3 → 도서번호 7: 반납하면서 연체일이 출력됩니다.
- IntelliJ에서는 실행 구성(Edit Configurations)의 Program arguments에 `demo`를 입력하세요.

## 클래스 구성

| 클래스 | 역할 |
|---|---|
| `Main` | 메뉴 루프, 입력 받기, 예외를 잡아 안내 출력 |
| `Library` | 도서/회원/대출 기록 관리 (검색·대출·반납·현황·연체 목록) |
| `Book` | 도서 1권 (대출 중 여부) |
| `Member` | 회원 (대출 목록은 Library의 Loan 기록에서 조회) |
| `Loan` | 대출 1건 (대출일/반납 예정일/연체일 계산) |
