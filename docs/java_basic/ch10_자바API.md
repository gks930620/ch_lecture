---
layout: default
title: ch10_자바API
description: java.time 날짜/시간, 문자열 처리, 정밀 계산(BigDecimal), Math와 래퍼 클래스, 입출력(I/O)
---

# ch10_자바API


---


# 날짜와 시간 API (java.time)

## 학습 목표
- `java.time` 핵심 타입(`LocalDateTime`, `Instant`, `ZoneId`)의 역할을 구분할 수 있다.
- 날짜/시간 계산, 포맷팅/파싱, 타임존 변환을 안전하게 처리할 수 있다.
- 서비스 설계에서 시간값 저장/표시 전략을 정할 수 있다.

---

## 1. 왜 `java.time`이 필요한가

기존 `Date`, `Calendar`는 다음 문제가 있었다.

1. 가변 객체로 인한 버그 위험
2. API 사용성/가독성 부족
3. 타임존 처리 복잡

`java.time`은 불변 객체 기반으로 설계되어 안전성과 일관성이 높다.

---

## 2. 핵심 타입 지도

주요 타입:
- `LocalDate`: 날짜(년-월-일)
- `LocalTime`: 시각(시-분-초-나노)
- `LocalDateTime`: 날짜+시각(타임존 없음)
- `Instant`: UTC 기준 절대 시점
- `ZonedDateTime`: 타임존 포함 날짜/시각
- `Period`: 날짜 단위 기간
- `Duration`: 시간 단위 간격

![java.time 타입 지도]({{ '/java_basic/java_basic_images/ch10/java-time-type-map.svg' | relative_url }})

---

## 3. 객체 생성과 현재 시각

```java
LocalDate date = LocalDate.now();
LocalTime time = LocalTime.now();
LocalDateTime dt = LocalDateTime.now();
Instant instant = Instant.now();
```

특정 값 생성:

```java
LocalDate birth = LocalDate.of(2000, 5, 10);
LocalDateTime meeting = LocalDateTime.of(2026, 4, 20, 14, 30);
```

---

## 4. 날짜/시간 계산

불변 객체이므로 계산 결과는 새 객체로 반환된다.

```java
LocalDate today = LocalDate.now();
LocalDate nextWeek = today.plusWeeks(1);
LocalDate prevMonth = today.minusMonths(1);
```

기간 계산:

```java
long days = ChronoUnit.DAYS.between(startDate, endDate);
Period p = Period.between(startDate, endDate);
Duration d = Duration.between(startTime, endTime);
```

`ChronoUnit`은 `java.time.temporal.ChronoUnit`으로, 일/시간/분 등 시간 단위를 나타내는 열거형이다.

---

## 5. 포맷팅과 파싱

```java
DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
String text = LocalDateTime.now().format(f);
LocalDateTime parsed = LocalDateTime.parse("2026-04-09 10:30:00", f);
```

주의:
- 패턴 문자 의미를 정확히 구분 (`MM` 월, `mm` 분)
- 입력 형식이 다르면 `DateTimeParseException`

---

## 6. 타임존 처리

`LocalDateTime`은 타임존 정보가 없다.  
서버/클라이언트가 다른 지역이면 `Instant` + `ZoneId` 기준 설계가 안전하다.

![같은 Instant, 타임존별 다른 표시]({{ '/java_basic/java_basic_images/ch10/timezone-conversion.svg' | relative_url }})

```java
Instant nowUtc = Instant.now();
ZoneId seoul = ZoneId.of("Asia/Seoul");
ZonedDateTime seoulTime = nowUtc.atZone(seoul);
```

전략 권장:
1. 저장: `Instant`(UTC)
2. 표시: 사용자 `ZoneId`로 변환

---

## 7. 실무 패턴 (실무 미리보기)

> 💡 아래는 나중에 실무에서 만나게 될 패턴을 미리 눈에 익히는 정도로만 보면 됩니다. 지금 당장 외우거나 완전히 이해하지 않아도 됩니다.

1. DB에는 UTC(세계 표준시) 시점으로 저장 — 여러 나라 사용자를 하나의 기준으로 맞추기 위함
2. API 응답 날짜는 ISO-8601 형식(예: `2026-04-09T00:00:00Z`) 권장 — 전 세계 공통 표기법
3. 테스트에서는 `Clock`을 주입해 "현재 시각"을 고정 — 실행할 때마다 결과가 바뀌지 않게 하려는 기법

```java
// (참고용) 시간을 특정 시점으로 고정해서 테스트를 재현 가능하게 만드는 예시
Clock fixed = Clock.fixed(Instant.parse("2026-04-09T00:00:00Z"), ZoneOffset.UTC);
LocalDate today = LocalDate.now(fixed);
```

---

## 8. 자주 하는 실수

1. `LocalDateTime.now()`를 여기저기 직접 호출해 테스트 불가
2. 타임존 없는 시간으로 글로벌 서비스 설계
3. 문자열 포맷을 비즈니스 로직 중간에서 반복 변환
4. `Period`/`Duration`을 혼동

---

## 9. 정리

- `java.time`은 불변 기반의 표준 시간 API다.
- 시간값은 "절대 시점(Instant)"과 "표시 시각(ZonedDateTime)"을 구분해 설계해야 한다.
- 포맷팅/파싱/타임존 전략을 초기에 정하면 운영 이슈를 크게 줄일 수 있다.

---


# 문자열 처리

## 학습 목표
- `String` 불변성과 문자열 풀 동작을 이해하고 성능 이슈를 설명할 수 있다.
- 문자열 검색/치환/분할/정규식 처리 패턴을 실무에 적용할 수 있다.
- 대량 문자열 조합 시 `StringBuilder`를 적절히 사용할 수 있다.

---

## 1. String의 핵심 특성

`String`은 불변 객체다.

```java
String s = "A";
s = s + "B";
```

내용을 수정하는 것이 아니라 새 문자열이 생성된다.

의미:
1. 스레드 안전성 향상
2. 해시 안정성 보장
3. 반복 조합 시 객체 생성 비용 증가 가능

---

## 2. 문자열 처리 파이프라인

실무에서 입력 문자열은 보통 다음 순서로 처리한다.

1. 정규화(trim/lowercase)
2. 검증(regex/rule)
3. 파싱(split/substring)
4. 저장/출력 포맷팅

![문자열 처리 파이프라인]({{ '/java_basic/java_basic_images/ch10/string-processing-pipeline.svg' | relative_url }})

---

## 3. 비교 규칙

### 3.1 `==` vs `equals`

```java
String a = new String("java");
String b = new String("java");
System.out.println(a == b);      // false
System.out.println(a.equals(b)); // true
```

문자열 내용 비교는 `equals`가 기본.

참고로 `String a = "java"; String b = "java";`처럼 리터럴로 만든 문자열은 **문자열 풀(String Pool)**을 공유하므로 `a == b`가 true가 되지만, 이에 의존하지 말고 항상 `equals`를 쓰자. 자세한 내용은 ch2 참고.

### 3.2 null-safe 비교

```java
"ADMIN".equals(role)
```

---

## 4. 자주 쓰는 메소드

- 길이/검색: `length`, `contains`, `indexOf`, `startsWith`, `endsWith`
- 추출/변환: `substring`, `replace`, `replaceAll`, `toUpperCase`, `toLowerCase`
- 분리/결합: `split`, `String.join`
- 정리: `trim`, `strip`, `isBlank`

주의:
- `replaceAll`은 정규식 기반
- 단순 문자 치환이면 `replace`가 더 직관적

---

## 5. StringBuilder와 성능

루프에서 `+`를 반복하면 중간 문자열이 많이 생성된다.

```java
String result = "";
for (int i = 0; i < 10000; i++) {
    result += i;
}
```

권장:

```java
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 10000; i++) {
    sb.append(i);
}
String result = sb.toString();
```

멀티스레드용으로 `StringBuffer`도 있지만 실무에서 직접 쓸 일은 드물고, 주로 레거시 코드에서 만나게 된다.

---

## 6. 텍스트 블록(Text Block)

Java 15부터는 `"""`로 여러 줄 문자열을 그대로 작성할 수 있다.

```java
String json = """
        {
            "name": "Kim",
            "age": 20
        }
        """;
```

이스케이프(`\"`, `\n`)와 `+` 연결 없이 여러 줄 문자열을 작성할 수 있어  
JSON/SQL처럼 줄바꿈이 많은 문자열에 특히 유용하다.

---

## 7. 정규표현식(Regex) 기초

검증/파싱에 자주 사용된다.

```java
boolean ok = email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
```

복잡한 패턴은 `Pattern`을 미리 컴파일해 재사용하면 성능에 유리하다.

```java
Pattern p = Pattern.compile("\\d+");
Matcher m = p.matcher("ab12cd");
while (m.find()) {
    System.out.println(m.group()); // 12
}
```

---

## 8. 인코딩과 문자 깨짐

문자열은 논리적으로 UTF-16(char) 단위로 다루지만  
파일/네트워크 입출력 시 인코딩을 명시하지 않으면 깨질 수 있다.

```java
byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
String restored = new String(bytes, StandardCharsets.UTF_8);
```

항상 UTF-8 등 명시적 인코딩 사용을 권장한다.

---

## 9. 문자열 전처리 실무 패턴

1. 사용자 입력 trim
2. 필요 시 대소문자 통일
3. 허용 문자 검증
4. 비즈니스 규칙 검증
5. 저장 전 표준화

예:

```java
String normalized = input == null ? "" : input.trim();
if (normalized.isBlank()) throw new IllegalArgumentException("empty input");
```

---

## 10. 자주 하는 실수

1. 문자열 비교에 `==` 사용
2. `split(".")`처럼 정규식 메타문자 미인식
3. 인코딩 미지정
4. 대량 문자열 조합에 `+` 남용
5. 입력 정규화 없이 곧바로 비교/저장

---

## 11. 정리

- 문자열 처리는 기능 호출보다 "불변성/성능/인코딩/검증" 이해가 핵심이다.
- `equals`, `StringBuilder`, 정규식, 인코딩 명시 습관이 실무 품질을 크게 높인다.

---


# 정밀 계산 (BigDecimal)

## 학습 목표
- `double`로 돈 계산을 하면 안 되는 이유를 오차 예제로 설명할 수 있다.
- `BigDecimal`을 문자열로 안전하게 생성하고 사칙연산을 수행할 수 있다.
- 나눗셈의 `RoundingMode` 지정과 `compareTo` vs `equals` 함정을 피할 수 있다.

---

## 1. 왜 double로 돈 계산을 하면 안 되는가

ch2에서 본 것처럼 `double`은 2진 부동소수점이라 0.1 같은 값을 정확히 표현할 수 없고, 아주 작은 오차를 품은 근사값으로 저장된다.

```java
System.out.println(0.1 + 0.2);          // 0.30000000000000004
System.out.println(1000.03 - 1000.00);  // 0.029999999999972715 (3전이 아니다!)
```

통계나 물리량처럼 근사값이어도 되는 계산은 `double`로 충분하다.
하지만 **돈 계산처럼 1원의 오차도 허용되지 않는 곳**에는 10진수를 그대로 표현하는 `BigDecimal`(`java.math` 패키지)을 쓴다.

---

## 2. 생성은 반드시 문자열로

```java
import java.math.BigDecimal;

BigDecimal good = new BigDecimal("0.1");      // 정확히 0.1
BigDecimal bad  = new BigDecimal(0.1);        // 0.1000000000000000055511151231257827... (오차까지 복사!)
BigDecimal n    = BigDecimal.valueOf(100);    // 정수/long은 valueOf도 안전
```

`new BigDecimal(0.1)`은 double 0.1이 이미 품고 있는 오차를 그대로 들고 들어온다.
**문자열 생성자(`new BigDecimal("0.1")`)가 기본**이고, double 값을 어쩔 수 없이 변환해야 한다면 `BigDecimal.valueOf(x)`를 쓴다(내부적으로 문자열 표현을 거쳐 변환한다).

---

## 3. 사칙연산 — add / subtract / multiply / divide

`BigDecimal`은 `String`처럼 **불변 객체**라서 `+`, `-` 연산자를 쓸 수 없고, 연산 메소드가 새 객체를 반환한다.

```java
BigDecimal price = new BigDecimal("1000.03");
BigDecimal cost  = new BigDecimal("1000.00");

System.out.println(price.subtract(cost));                 // 0.03 (double과 달리 정확!)
System.out.println(price.add(cost));                      // 2000.03
System.out.println(price.multiply(new BigDecimal("3")));  // 3000.09
```

결과를 변수로 받지 않으면 아무 일도 일어나지 않는다는 점도 `String`과 같다(`price.add(cost);`만 쓰면 price는 그대로).

나눗셈은 특히 주의한다. 나누어떨어지지 않으면 예외가 발생한다.

```java
import java.math.RoundingMode;

BigDecimal one = new BigDecimal("1");
BigDecimal three = new BigDecimal("3");

// one.divide(three); // ArithmeticException: 0.333...은 무한소수라 정확히 표현 불가

System.out.println(one.divide(three, 2, RoundingMode.HALF_UP)); // 0.33 (소수 2자리, 반올림)
```

- `RoundingMode.HALF_UP`: 반올림 (일상적인 반올림)
- `RoundingMode.DOWN`: 버림
- `RoundingMode.CEILING` / `FLOOR`: 올림 / 내림

**나눗셈에는 소수 자릿수와 RoundingMode를 항상 명시**하는 습관을 들이자.

---

## 4. 비교는 compareTo — equals 함정

```java
BigDecimal a = new BigDecimal("1.0");
BigDecimal b = new BigDecimal("1.00");

System.out.println(a.equals(b));          // false! (값은 같지만 자릿수(scale)가 다름)
System.out.println(a.compareTo(b) == 0);  // true  (수학적인 값만 비교)
```

`equals`는 값뿐 아니라 **소수점 자릿수(scale)까지 같아야** true다.
"금액이 같은가"를 물을 때는 크기 비교든 동등 비교든 **`compareTo`**를 쓴다(작으면 음수, 같으면 0, 크면 양수).

---

## 5. 자주 하는 실수

1. `new BigDecimal(0.1)`처럼 double 생성자 사용 → 문자열 또는 `valueOf`
2. `divide`에 자릿수/`RoundingMode` 누락 → 무한소수에서 `ArithmeticException`
3. `equals`로 금액 비교 → scale이 다르면 false, `compareTo` 사용
4. 연산 결과를 변수로 받지 않음 → 불변 객체라 원본은 그대로
5. 근사값이어도 되는 계산(통계 등)까지 `BigDecimal` 남용 → 느리고 코드만 복잡해진다

---

## 6. 정리

- 돈 계산 = `BigDecimal`, 생성은 문자열로.
- 연산은 `add`/`subtract`/`multiply`/`divide` 메소드, 나눗셈에는 자릿수 + `RoundingMode` 필수.
- 값 비교는 `compareTo` (`equals`는 scale까지 본다).

---


# 수학 계산과 래퍼 클래스 (Math, Wrapper)

## 학습 목표
- `Math`의 주요 메소드로 올림/내림/반올림, 최대/최소, 난수를 처리할 수 있다.
- 기본형과 래퍼 클래스의 관계(박싱/언박싱)를 이해하고 흔한 함정을 피할 수 있다.
- 문자열과 숫자를 안전하게 상호 변환할 수 있다.

---

## 1. `Math` — 수학 계산 유틸리티

> 실습 소스: `src/수학/수학main.java`, `src/수학/수학복권만들기Main.java`

`Math`의 메소드는 **전부 `static`**이라 객체를 만들지 않고 `Math.xxx()`로 바로 쓴다.

```java
System.out.println(Math.ceil(5.3));       // 6.0   올림
System.out.println(Math.floor(5.3));      // 5.0   내림
System.out.println(Math.round(5.34567));  // 5     소수 첫째 자리에서 반올림
System.out.println(Math.max(3, 5));       // 5
System.out.println(Math.min(3, 5));       // 3
System.out.println(Math.abs(-7));         // 7
System.out.println(Math.pow(2, 10));      // 1024.0
System.out.println(Math.sqrt(9));         // 3.0
```

반환 타입에 주의한다 — `ceil`/`floor`/`pow`/`sqrt`는 `double`, `round(double)`은 `long`이다.

원하는 자릿수까지 반올림하는 관용구:

```java
double v = Math.round(5.34567 * 100) / (double) 100;  // 5.35 (소수 둘째 자리까지)
```

> 단, **돈 계산에는 쓰지 않는다.** 이 방법도 결국 `double`이라 오차가 남는다. 앞의 BigDecimal 파트를 따른다.

### 1.1 난수 — `Math.random()`과 `Random`

`Math.random()`은 **0.0 이상 1.0 미만**의 `double`을 준다.

```java
double d = Math.random();                  // 0.0 <= d < 1.0
int dice = (int) (Math.random() * 6) + 1;  // 1~6
```

정수 난수는 `Random`이 더 읽기 쉽다.

```java
Random random = new Random();
int n = random.nextInt(30);          // 0~29 (끝값 30은 포함되지 않는다)
int lottoNum = random.nextInt(45) + 1;  // 1~45
```

`(int) (Math.random() * N) + 시작값` 공식은 ch4 문제 F-3(로또 번호 생성)에서 그대로 쓰인다.

중복 없이 여러 개를 뽑아야 한다면 "이미 뽑은 번호" 표시용 배열을 함께 쓴다(`수학복권만들기Main.java`).

```java
boolean[] used = new boolean[46];   // 1~45 사용 여부
int num = random.nextInt(45) + 1;
if (!used[num]) { used[num] = true; /* 채택 */ }
```

---

## 2. 래퍼(Wrapper) 클래스

> 실습 소스: `src/포장/Wrapper메인.java`

기본형 8가지에는 각각 대응하는 **클래스 버전**이 있다. 이를 래퍼(포장) 클래스라고 한다.

| 기본형 | `byte` | `short` | `int` | `long` | `float` | `double` | `char` | `boolean` |
|---|---|---|---|---|---|---|---|---|
| 래퍼 | `Byte` | `Short` | `Integer` | `Long` | `Float` | `Double` | `Character` | `Boolean` |

왜 필요한가:
1. 컬렉션·제네릭은 객체만 담을 수 있다 — `List<int>`는 불가, `List<Integer>`만 가능(ch11, ch12).
2. `null`로 "값이 아직 없음"을 표현할 수 있다.
3. `Integer.parseInt` 같은 유용한 `static` 메소드를 제공한다.

### 2.1 박싱/언박싱

자바가 `int ↔ Integer` 변환을 자동으로 해준다(오토박싱/오토언박싱).

```java
Integer boxed = 1000;   // 오토박싱   (int -> Integer)
int unboxed = boxed;    // 오토언박싱 (Integer -> int)

int a = 1000;
System.out.println(a + boxed);  // 2000 — 계산 전에 언박싱된다
```

### 2.2 함정 1 — `null` 언박싱 NPE

```java
Map<String, Integer> counts = new HashMap<>();
Integer count = counts.get("없는키");  // null
// int c = count;                      // NullPointerException: null을 int로 풀 수 없다
int safe = (count != null) ? count : 0;
```

ch2 §6.5에서 맛본 그 함정이다. 래퍼는 `null`이 될 수 있다는 점을 항상 의식한다.

### 2.3 함정 2 — 래퍼끼리 `==` 비교

```java
Integer i1 = 1000;
Integer i2 = 1000;
System.out.println(i1 == i2);       // false — 서로 다른 객체(주소 비교)
System.out.println(i1.equals(i2));  // true  — 값 비교

int a = 1000;
System.out.println(a == i1);        // true — 한쪽이 기본형이면 언박싱 후 값 비교
```

더 헷갈리는 것은 **캐시**다. `-128 ~ 127` 범위의 `Integer`는 미리 만들어 둔 객체를 재사용하기 때문에 `==`가 `true`가 된다.

```java
Integer i3 = 100, i4 = 100;
System.out.println(i3 == i4);  // true  — 캐시 범위라 같은 객체
Integer i5 = 128, i6 = 128;
System.out.println(i5 == i6);  // false — 캐시 범위를 벗어남
```

작은 수로 테스트할 때는 통과하다가 실제 데이터에서 터지는 전형적인 버그다.  
**래퍼 값 비교는 언제나 `equals`** (또는 기본형으로 풀어서 비교)로 한다.

### 2.4 문자열 ↔ 숫자 변환

```java
int num = Integer.parseInt("333");         // 문자열 -> int
double d = Double.parseDouble("3.14");
String s1 = String.valueOf(333);           // 숫자 -> 문자열
String s2 = Integer.toString(333);
```

- `parseInt`는 숫자로 바꿀 수 없으면 `NumberFormatException`을 던진다. 사용자 입력에는 try-catch가 필요하다(ch9).
- `Integer.parseInt("333")`은 `int`를, `Integer.valueOf("333")`은 `Integer`를 반환한다.

---

## 3. 그 밖의 소스 안내 (참고)

- `src/Object/` — `equals`/`hashCode`/`toString` 재정의 예제. 개념은 ch7 §4(Object 클래스)와 ch6 §8을 참고한다.
- `src/System/` — `System.currentTimeMillis()`로 실행 시간을 재는 예제.

  ```java
  long start = System.currentTimeMillis();
  // ... 측정할 작업 ...
  System.out.println("걸린시간 : " + (System.currentTimeMillis() - start) + "ms");
  ```

- `src/리플렉션과어노테이션/` — 실행 중에 클래스 정보를 읽어 필드/메소드에 접근하는 **리플렉션** 예제. 스프링 같은 프레임워크가 내부에서 쓰는 기술이라 입문 단계에서 직접 쓸 일은 거의 없다. "이런 게 있다" 정도만 알아두고, 궁금하면 소스를 실행해 보면 된다.

---

## 4. 정리

- `Math`는 전부 static — 올림/내림/반올림, max/min, 난수. 단 돈 계산은 `BigDecimal`.
- `Math.random()`은 `0.0 <= x < 1.0`, 정수 난수는 `Random.nextInt(n)`이 편하다.
- 래퍼는 기본형의 객체 버전 — 컬렉션에 담고 `null`을 표현하기 위해 존재한다.
- 래퍼의 두 함정: `null` 언박싱 NPE, `==` 비교(캐시 `-128~127`). 값 비교는 `equals`.

---


# 입출력 (I/O)

## 학습 목표
- 바이트 스트림/문자 스트림의 차이를 정확히 구분할 수 있다.
- 버퍼링, 인코딩, 자원 해제를 포함한 안전한 파일 I/O 코드를 작성할 수 있다.
- `java.io`와 `java.nio.file`의 기본 사용법과 선택 기준을 이해할 수 있다.

---

## 1. I/O 기본 개념

I/O는 프로그램과 외부 자원 간 데이터 이동이다.

- 입력(Input): 외부 -> 프로그램
- 출력(Output): 프로그램 -> 외부

대상:
- 파일
- 네트워크
- 메모리 버퍼
- 콘솔

---

## 2. 스트림 계층

Java I/O는 스트림 기반이며, 여러 스트림을 감싸(layering) 기능을 조합한다.

![I/O 스트림 계층 구조]({{ '/java_basic/java_basic_images/ch10/io-stream-layer.svg' | relative_url }})

핵심 분류:
- 바이트 스트림: `InputStream`, `OutputStream`
- 문자 스트림: `Reader`, `Writer`

선택 기준:
- 바이너리 데이터(이미지/압축파일): 바이트 스트림
- 텍스트 처리: 문자 스트림 + 인코딩 명시

---

## 3. 파일 읽기/쓰기 기초

### 3.1 텍스트 읽기

```java
Path path = Path.of("data.txt");
try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
    String line;
    while ((line = br.readLine()) != null) {
        System.out.println(line);
    }
}
```

### 3.2 텍스트 쓰기

```java
Path path = Path.of("out.txt");
try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
    bw.write("hello");
    bw.newLine();
}
```

---

## 4. 버퍼링(Buffering)

버퍼링은 작은 I/O를 묶어서 시스템 호출 횟수를 줄여 성능을 높인다.

```java
new BufferedInputStream(new FileInputStream("a.bin"));
new BufferedReader(new FileReader("a.txt", StandardCharsets.UTF_8)); // Java 11+ 생성자, 인코딩 명시
```

대량 파일 처리/반복 읽기에서는 버퍼 유무에 따라 성능 차이가 크다.

---

## 5. 인코딩(Encoding)

문자 I/O에서는 인코딩을 명시해야 한다.

```java
new InputStreamReader(in, StandardCharsets.UTF_8);
```

미명시 시 플랫폼 기본 인코딩에 의존해 문자 깨짐 가능.

실무 권장:
1. UTF-8 고정
2. 시스템 경계(파일/API)에서 명시적 변환

---

## 6. try-with-resources

파일/소켓은 반드시 닫아야 한다.  
`try-with-resources`가 표준 방식이다.

```java
try (InputStream in = Files.newInputStream(path)) {
    // use stream
}
```

자동 close 보장 + 코드 간결성 + 예외 정보 보존.

---

## 7. `java.io` vs `java.nio.file`

### 7.1 `java.io`
- 스트림 중심 저수준 API
- 오래된 코드와 호환성 높음

### 7.2 `java.nio.file`
- `Path`, `Files` 중심
- 파일 조작 API가 간결하고 현대적
- 실무에서 기본 선택으로 많이 사용

예:

```java
Files.exists(path);
Files.createDirectories(path.getParent());
Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
```

---

## 8. 대용량 파일 처리 전략 (실무 미리보기)

> 💡 이 절은 아주 큰 파일(수 GB 등)을 다룰 때의 실무 고려사항입니다. 초보 단계에서는 "큰 파일은 통째로 읽으면 메모리가 터질 수 있어서 조금씩 나눠 읽는다" 정도만 알아 두면 충분합니다.

1. 전체 파일을 한 번에 메모리에 올리지 말 것 — 메모리 부족(OOM)으로 프로그램이 죽을 수 있음
2. 스트리밍 방식으로 라인/청크(덩어리) 단위로 나눠 처리
3. 버퍼 크기/Flush(비우는) 시점 전략화
4. 장애 시 부분 기록/재시도 전략 고려

---

## 9. 예외 처리와 로그

I/O는 실패 가능성이 높으므로 예외 전략이 중요하다.

```java
try {
    ...
} catch (IOException e) {
    throw new FileProcessingException("파일 처리 실패: " + path, e);
}
```

원인(cause) 보존과 파일 경로/상황 로그 기록이 핵심.

---

## 10. 실무에서 자주 하는 실수

1. 스트림 close 누락
2. 인코딩 미지정
3. 전체 파일 메모리 로딩으로 OOM 유발
4. 예외를 무시하고 계속 진행
5. 상대경로 기준 혼동

---

## 11. 정리

- I/O 핵심은 스트림 선택, 버퍼링, 인코딩, 자원 해제다.
- 텍스트는 문자 스트림 + UTF-8 명시, 바이너리는 바이트 스트림이 기본이다.
- 실패를 전제로 설계(예외 처리/재시도/로그)해야 실서비스에서 안정적이다.

---


# 문제

`ch10` 범위(`java.time`, 문자열 처리, I/O) 종합 문제입니다.

> 정답 예시: [ch10 문제 답안](문제답안/ch10_문제답안.md)

---

## A. 날짜/시간 API

1. 오늘 날짜 기준으로 100일 뒤 날짜를 구하시오.
2. 생년월일을 입력받아 현재 나이를 계산하시오.
3. 두 `LocalDateTime` 차이를 `Duration`으로 계산하시오.
4. UTC `Instant`를 `Asia/Seoul` 시간으로 변환하시오.

---

## B. 포맷팅/파싱

1. `yyyy-MM-dd HH:mm:ss` 패턴으로 현재 시각을 문자열로 출력하시오.
2. 문자열 `"2026-04-09 15:30:00"`을 `LocalDateTime`으로 파싱하시오.
3. 파싱 실패 시 예외를 처리하고 사용자 안내 메시지를 출력하시오.

---

## C. 문자열 처리

1. 사용자 입력 문자열에서 앞뒤 공백 제거 + 소문자 정규화를 수행하시오.
2. 이메일 형식 검증을 정규표현식으로 구현하시오.
3. CSV 한 줄을 `split`으로 분해해 각 필드를 출력하시오.
4. 문자열 뒤집기와 회문 판별을 구현하시오.

---

## D. StringBuilder 성능

1. 숫자 1~100000을 문자열로 이어 붙일 때 `+` 방식과 `StringBuilder` 방식을 각각 구현하시오.
2. 두 방식의 실행 시간을 측정하고 결과를 비교하시오.

---

## E. 파일 I/O

1. 텍스트 파일을 UTF-8로 저장하시오.
2. 저장한 파일을 라인 단위로 읽어 출력하시오.
3. `try-with-resources`를 사용해 자원 해제를 보장하시오.
4. 파일이 없을 때 예외를 처리하고 사용자 메시지를 출력하시오.

---

## F. 응용 문제

1. 로그 파일에서 `"ERROR"`가 포함된 라인만 추출해 별도 파일로 저장하시오.
2. 사용자 입력 일정(`yyyy-MM-dd`)을 받아 D-day를 계산하는 콘솔 앱을 작성하시오.
3. 회원 데이터 CSV를 읽어 객체 리스트로 변환하시오.

---

## G. 챌린지

1. 타임존이 다른 두 지역(서울, 뉴욕)의 현재 시각을 동시에 출력하시오.
2. 대용량 텍스트 파일에서 단어 빈도수를 계산하시오.
3. 파일 처리 중 발생한 `IOException`을 도메인 예외로 변환해 전파하시오.

---

## 제출 체크리스트

1. 시간값 저장/표시에서 타임존을 명확히 구분했는가?
2. 문자열 비교에 `equals`를 사용했는가?
3. 파일 I/O에서 인코딩을 명시했는가?
4. 자원 해제를 자동화했는가(try-with-resources)?


