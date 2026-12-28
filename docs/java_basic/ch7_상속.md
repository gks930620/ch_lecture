---
layout: default
title: ch7_상속
description: 상속, Object 클래스, 오버라이딩, 다형성, 업캐스팅과 다운캐스팅
---

# ch7_상속


---



## 학습 목표
- 상속이 필요한 상황과 피해야 할 상황을 구분할 수 있다.
- 오버라이딩 규칙과 동적 바인딩을 이해해 다형성 코드를 설계할 수 있다.
- 모든 클래스의 부모인 `Object`가 무엇을 제공하는지 알고, 재정의의 의미를 설명할 수 있다.
- 추상 클래스/조합(composition)의 선택 기준을 설명할 수 있다.

---

## 1. 상속이란 무엇인가

상속은 기존 클래스의 상태/행위를 재사용해 새로운 클래스를 정의하는 방법이다.

```java
class Animal { ... }
class Dog extends Animal { ... }
```

적절한 관계:
- `Dog is-a Animal` 처럼 의미적으로 포함 관계가 성립할 때

부적절한 관계:
- 단순 코드 재사용만 목적일 때 (`has-a`인데 `is-a`로 억지 설계)

---

## 2. 상속의 장점과 비용

장점:
1. 공통 코드 재사용
2. 상위 타입 추상화
3. 다형성 기반 확장성

비용:
1. 부모-자식 강결합
2. 부모 변경이 자식에 파급
3. 깊은 계층에서 이해/디버깅 어려움

---

## 3. 오버라이딩(Overriding)

자식 클래스가 부모 메소드를 재정의하는 기능이다.

```java
class Animal {
    void sound() { System.out.println("..."); }
}
class Dog extends Animal {
    @Override
    void sound() { System.out.println("멍멍"); }
}
```

규칙:
1. 메소드 시그니처 동일
2. 접근 제어는 더 좁힐 수 없음
3. 반환 타입은 공변 반환 허용 범위 내
4. `@Override`를 붙여 컴파일 타임 검증을 받을 것을 권장 (실수를 컴파일 오류로 잡아준다)
5. `final` 메소드는 오버라이딩할 수 없고, `final` 클래스는 상속 자체가 불가능하다 — 더 이상 확장을 허용하지 않겠다는 의도를 표현할 때 사용

오버로딩 vs 오버라이딩:

| 구분 | 오버로딩(Overloading) | 오버라이딩(Overriding) |
|------|----------------------|----------------------|
| 정의 | 같은 이름, 다른 매개변수로 여러 메소드 정의 (ch5) | 부모 메소드를 자식이 재정의 |
| 관계 | 같은 클래스 안에서 성립 | 상속 관계에서 성립 |

---

## 4. 모든 클래스의 부모 — `Object`

`extends`를 쓰지 않은 클래스도 사실은 부모가 있다. 자바의 **모든 클래스는 자동으로 `java.lang.Object`를 상속**한다.

```java
class User { }   // 실제로는 class User extends Object 와 같다
```

그래서 어떤 객체든 `Object` 타입 변수에 담을 수 있고(업캐스팅), 아래 메소드들을 **처음부터 가지고 있다**.

| 메소드 | Object가 주는 기본 동작 |
|------|----------------------|
| `toString()` | `클래스이름@해시값` 문자열 (예: `User@1b6d3586`) |
| `equals(Object o)` | 참조 비교 — `==`와 똑같이 "같은 객체인가" |
| `hashCode()` | 객체마다 다른 정수값 |
| `getClass()` | 실제 타입 정보 |

ch6 §8에서 `equals`/`hashCode`에 `@Override`를 붙였던 이유가 여기 있다.  
없던 메소드를 새로 만드는 게 아니라 **Object가 이미 준 메소드를 내 클래스에 맞게 다시 정의**하는 것이라서 "재정의(overriding)"라고 부른다.

```java
class User {
    private String name;
    User(String name) { this.name = name; }

    @Override
    public String toString() {   // Object.toString()을 재정의
        return "User(" + name + ")";
    }
}

User u = new User("한창희");
System.out.println(u);   // User(한창희)  ← 재정의하지 않았다면 User@1b6d3586
Object o = u;            // 모든 클래스는 Object로 업캐스팅된다
```

`System.out.println(객체)`는 내부에서 `toString()`을 부르기 때문에, toString 재정의는 디버깅에 특히 유용하다.

주의: `equals`를 재정의하면 `hashCode`도 반드시 함께 재정의한다(ch6 §8).  
두 메소드는 "값이 같으면 해시값도 같다"는 약속으로 묶여 있어서, 하나만 고치면 `HashSet`/`HashMap`에서 같은 값의 객체가 중복 저장되는 버그가 난다.

---

## 5. 다형성과 동적 바인딩

```java
Animal a = new Dog();
a.sound(); // Dog.sound()
```

컴파일 시 타입은 `Animal`, 실행 시 실제 객체는 `Dog`이므로  
호출 메소드는 런타임에 결정된다(동적 디스패치).

![상속과 다형성 디스패치]({{ '/java_basic/java_basic_images/ch7/inheritance-polymorphism.svg' | relative_url }})

다형성 장점:
- 호출 코드를 바꾸지 않고 구현체를 교체 가능
- OCP(개방-폐쇄 원칙)에 유리 — 기존 코드를 수정하지 않고(폐쇄) 새 기능을 추가(개방)할 수 있다는 원칙

주의할 원칙 — 리스코프 치환 원칙(LSP):  
자식 객체는 부모 타입이 쓰이는 곳에 대신 넣어도 프로그램이 올바르게 동작해야 한다.  
오버라이딩할 때 부모가 약속한 동작(계약)을 깨면 다형성 코드 전체가 위험해진다.

---

## 6. 업캐스팅/다운캐스팅

### 6.1 업캐스팅

```java
Animal a = new Dog(); // 자동
```

자식을 부모로 다루는 것은 안전해 자동 변환된다.

### 6.2 다운캐스팅

```java
Animal a = new Dog();
Dog d = (Dog) a; // 명시적
```

실제 객체 타입이 다르면 `ClassCastException` 발생:

```java
Animal a = new Cat();
Dog d = (Dog) a; // 컴파일은 되지만 실행 시 ClassCastException
```

필요 시 `instanceof`로 안전성 점검.

Java 16+에서는 instanceof 패턴 매칭으로 검사와 캐스팅을 한 번에 처리할 수 있다.  
Java 17 기준인 이 강의에서는 이 스타일을 권장한다:

```java
// Dog에만 있는 고유 메소드 bark()가 있다고 하자
class Dog extends Animal {
    @Override
    void sound() { System.out.println("멍멍"); }
    void bark() { System.out.println("왈왈!"); } // Dog 고유 메소드
}

Animal a = new Dog();
if (a instanceof Dog d) {
    d.bark(); // 검사와 캐스팅을 한 번에 — Dog 고유 메소드 호출 가능
}
```

![참조 타입에 따라 보이는 멤버 범위]({{ '/java_basic/java_basic_images/ch7/reference-type-casting.svg' | relative_url }})

---

## 7. `super`의 역할

`super`는 부모 멤버/생성자 접근에 사용한다.

```java
class Dog extends Animal {
    Dog(String name) {
        super(name); // 부모 생성자 호출
    }
}
```

부모 생성자 호출은 자식 생성자 첫 줄에서 수행되어야 한다.

`super(name)`가 실행되는 동안 객체 안에서 무슨 일이 벌어지는지 그림으로 보면 순서가 분명해진다.

![자식 객체 생성 시 생성자 실행 순서]({{ '/java_basic/java_basic_images/ch7/constructor-super-order.svg' | relative_url }})

만들어지는 객체는 하나뿐이고, 그 안의 필드가 부모 부분 → 자식 부분 순서로 채워진다.  
그래서 자식 생성자에서 `super(...)`를 생략하면 컴파일러가 부모의 기본 생성자 `super()`를 첫 줄에 넣어 준다(부모에 기본 생성자가 없으면 컴파일 오류).

---

## 8. 추상 클래스(Abstract Class)

추상 클래스는 공통 구현 + 강제 규약을 함께 제공할 수 있다.

```java
abstract class Shape {
    abstract double area();
    void print() { System.out.println("shape"); }
}
```

특징:
- 직접 인스턴스 생성 불가
- 일부 메소드는 구현, 일부는 추상으로 강제 가능

---

## 9. 상속 vs 조합(Composition)

조합은 "다른 객체를 필드로 포함"해 기능을 조립하는 방식이다.

```java
class Car {
    private Engine engine;
}
```

선택 기준:
- is-a 관계가 명확: 상속
- 기능 조립/유연 교체가 중요: 조합

실무에서는 조합이 더 유연한 경우가 많다.

---

## 10. 다형성 설계 패턴 예시

1. 결제 수단별 처리
2. 알림 채널(Email/SMS/Push)
3. 파일 저장 전략(Local/S3)

공통 상위 타입(추상클래스/인터페이스)으로 의존하면  
구현체 추가 시 기존 코드 수정이 최소화된다.

---

## 11. 실무에서 자주 하는 실수

1. 상속 계층이 너무 깊어짐
2. 부모 클래스에 과도한 책임 집중
3. 다운캐스팅 남용
4. 오버라이딩 없이 복붙으로 메소드 중복
5. 단순 재사용 목적으로 잘못된 상속 관계 도입

---

## 12. 정리

- 상속은 강력하지만 결합이 큰 도구다.
- 다형성은 확장성을 높이는 핵심 메커니즘이다.
- 모든 클래스는 `Object`를 상속하므로 `toString/equals/hashCode`는 "만드는" 것이 아니라 "재정의"하는 것이다.
- "상속이 기본, 조합이 예외"가 아니라 상황에 따라 신중히 선택해야 한다.

---


# 문제

`ch7` 범위(상속/Object/오버라이딩/다형성/추상클래스) 문제입니다.

> 정답 예시: [ch7 문제 답안](문제답안/ch7_문제답안.md)

---

## A. 상속 기초

1. `Animal` 부모 클래스와 `Dog`, `Cat` 자식 클래스를 작성하시오.
2. `name`, `age` 공통 필드는 부모에 두고 자식에서 재사용하시오.
3. 각 자식 클래스에 고유 메소드를 추가하시오.
4. `super(...)`를 사용해 부모 생성자를 호출하시오.

---

## B. 오버라이딩

1. `sound()` 메소드를 자식별로 오버라이딩하시오.
2. `@Override`를 제거했을 때 발생할 수 있는 문제를 설명하시오.
3. 접근제어를 잘못 좁힐 때 컴파일 오류를 재현하시오.
4. 부모 메소드와 자식 메소드를 모두 호출하는 코드를 작성하시오(`super.sound()`).

---

## C. 다형성

1. `Animal[]` 배열에 `Dog`, `Cat`, `Bird`를 담고 반복 호출하시오.
2. 업캐스팅된 참조에서 공통 메소드만 호출 가능한 이유를 설명하시오.
3. `instanceof`를 사용해 안전한 다운캐스팅을 구현하시오.
4. 잘못된 다운캐스팅으로 `ClassCastException`을 재현하고 수정하시오.

---

## D. 추상 클래스

1. `Shape` 추상 클래스를 만들고 `area()` 추상 메소드를 선언하시오.
2. `Circle`, `Rectangle` 자식 클래스를 구현하시오.
3. `Shape` 타입 배열(`Shape[]`)로 전체 넓이 합계를 계산하시오.
4. 추상 클래스에 공통 구현 메소드(`printInfo`)를 추가하시오.

---

## E. 설계 문제

1. 결제 시스템을 상속 구조로 설계해보시오.
2. 같은 요구사항을 조합(Composition) 구조로 다시 설계하시오.
3. 두 설계의 장단점을 비교하시오.

---

## F. 챌린지

1. 게임 캐릭터 계층(`GameCharacter`, `Warrior`, `Mage`)을 설계하고 스킬 오버라이딩을 구현하시오. (`Character`는 `java.lang.Character`와 이름이 겹치므로 피한다.)
2. `final` 메소드/클래스를 적용해 확장을 제한해야 하는 케이스를 구현하시오.
3. 리스코프 치환 원칙(LSP)을 깨는 예시를 만들고 개선하시오.

---

## 제출 체크리스트

1. 상속 관계가 진짜 is-a인지 검토했는가?
2. 다운캐스팅은 최소화하고 안전검사를 했는가?
3. 공통 코드는 부모로, 개별 동작은 자식으로 분리했는가?
4. 상속 대신 조합이 더 나은 지점을 판단했는가?


