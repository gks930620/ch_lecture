# A-2. 은행 계좌 관리 (참고 구현)

계좌 개설·입금·출금·이체·거래내역을 제공하는 콘솔 프로그램입니다.
계좌 타입 2종(보통예금/적금)을 상속으로 구현했고, 적금은 출금 시 수수료 500원이 붙습니다.
금액은 원 단위 정수(long)만 사용합니다 — double은 오차 때문에 돈 계산에 쓰면 안 됩니다.
long도 범위를 넘으면 음수로 뒤집히므로 1회 거래 한도(1조 원)를 두었습니다.

> 스펙 문서: [구간별 미니 프로젝트 주제 — 구간 A-2](../../docs/프로젝트주제/index.md)

## 실행 방법

### 터미널 (javac/java)

```bash
cd a2_bank_account
javac -encoding UTF-8 -d out src/bank/*.java
java -Dfile.encoding=UTF-8 -cp out bank.Main
```

- `-encoding UTF-8`: 소스 파일이 UTF-8이라 Windows에서 이 옵션이 없으면 한글 주석 때문에 컴파일 에러가 날 수 있습니다.
- `-Dfile.encoding=UTF-8`: 콘솔 한글이 깨질 때 붙입니다. cmd에서 계속 깨지면 실행 전에 `chcp 65001`을 입력하세요.

### IntelliJ

프로젝트 폴더를 열고 `src/bank/Main.java`의 `main`을 실행하면 됩니다. (File Encoding이 UTF-8인지 확인)

## 메뉴 사용 예시

```
1) 계좌 개설  2) 입금  3) 출금  4) 이체  5) 거래내역 조회  0) 종료
메뉴 선택: 1
계좌 타입 선택 (1: 보통예금, 2: 적금): 2
예금주 이름 입력: 이영희
계좌 개설 완료: [110-0001] 이영희 (적금)
```

## 클래스 구성

| 클래스 | 역할 |
|---|---|
| `Main` | 메뉴 루프, 입력 받기, 예외를 잡아 안내 출력 |
| `Bank` | 계좌 보관, 개설/조회/이체 |
| `Account` | 계좌 공통 기능 (추상 클래스, 잔액 캡슐화, 거래내역 기록) |
| `CheckingAccount` | 보통예금 — 수수료 0원 |
| `SavingsAccount` | 적금 — 출금 수수료 500원 (오버라이딩) |
| `Transaction` | 거래 1건 (일시/종류/금액/잔액, LocalDateTime) |
| `InsufficientBalanceException` | 잔액 부족 (직접 정의한 예외) |
| `AccountNotFoundException` | 없는 계좌번호 (직접 정의한 예외) |
