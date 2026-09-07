---
layout: default
title: 강의노트_2장_CSS
---

# 2장: CSS - 웹의 디자인

## 📋 강의 개요
- **소요 시간**: 약 8-10시간
- **난이도**: ⭐⭐ 초급
- **선수 지식**: HTML 기초
- **학습 목표**: CSS로 웹 페이지를 스타일링하고, 박스 모델·Flexbox·Grid로 레이아웃을 구성할 수 있다.
- **구성**: 2.1~2.4 기초·선택자·우선순위 → 2.5~2.11 레이아웃(박스 모델·display·position·Flexbox·Grid·transition·미디어 쿼리)

---

## 📚 2.1 CSS란?

### 강의 포인트
- CSS는 HTML의 "옷"입니다
- HTML은 구조, CSS는 디자인을 담당
- Cascading(계단식)의 의미 설명 중요

### 핵심 내용
```
CSS (Cascading Style Sheets)
- Cascading: 여러 스타일이 계단식(우선순위)으로 적용
- Style: 색상, 크기, 위치 등을 정의
- Sheets: 스타일 규칙의 모음
```

### CSS의 역할
```
HTML + CSS + JavaScript
= 건물 뼈대 + 인테리어 + 가전제품
= 구조 + 디자인 + 기능
```

---

## 📚 2.2 CSS 적용 방법

### 강의 포인트
- 3가지 방법이 있지만 **외부 CSS 파일 사용을 강력 권장**
- 우선순위: **인라인 > (내부 = 외부)**. 내부 `<style>`와 외부 `<link>`는 **가중치가 동일**하며, 선택자 명시도가 같으면 **나중에 선언된 것**이 이깁니다. (그리고 `!important`가 최우선)
  - ⚠️ "내부가 외부보다 높다"는 흔한 오해입니다. 둘은 같은 author origin이라 우선순위가 같습니다.

### 1. 인라인 스타일 (Inline Style) ❌ 비권장
```html
<p style="color: red; font-size: 20px;">텍스트</p>
```
**단점**:
- HTML과 CSS가 섞여서 유지보수 어려움
- 재사용 불가능
- 우선순위가 너무 높아서 나중에 수정 어려움

**사용 시기**: 
- 긴급한 테스트
- 이메일 템플릿 (제한적인 환경)

### 2. 내부 스타일시트 (Internal CSS) △ 제한적 사용
```html
<head>
    <style>
        p {
            color: blue;
            font-size: 16px;
        }
    </style>
</head>
```
**장점**: 
- 한 파일 안에서 모두 관리 가능
**단점**: 
- 다른 페이지에서 재사용 불가
- HTML 파일이 길어짐

**사용 시기**:
- 단일 페이지 프로젝트
- 해당 페이지에만 적용되는 특수한 스타일

### 3. 외부 스타일시트 (External CSS) ✅ 강력 권장
```html
<!-- HTML 파일 -->
<head>
    <link rel="stylesheet" href="style.css">
</head>
```
```css
/* style.css 파일 */
p {
    color: green;
    font-size: 18px;
}
```
**장점**:
- 여러 페이지에서 재사용 가능
- HTML과 CSS 분리로 유지보수 용이
- 캐싱으로 성능 향상
- 팀 협업에 유리

**실무 팁**: 
- 프로젝트 구조: `css/`, `js/`, `images/` 폴더로 분리
- 파일명: `style.css`, `main.css`, `common.css` 등

---

## 📚 2.3 CSS 선택자 (Selectors)

### 강의 포인트
- 선택자는 "스타일을 적용할 대상을 선택하는 방법"
- 선택자를 잘 사용하면 코드가 간결해짐
- 우선순위 개념이 매우 중요!

### 1. 기본 선택자

#### 태그 선택자 (Type Selector)
```css
/* 모든 p 태그에 적용 */
p {
    color: blue;
}

/* 모든 h1 태그에 적용 */
h1 {
    font-size: 32px;
}
```
**사용 시기**: 전체적인 기본 스타일 설정

#### 클래스 선택자 (Class Selector) ⭐ 가장 많이 사용
```css
/* class="box"인 모든 요소 */
.box {
    width: 200px;
    height: 200px;
}

/* 여러 클래스 동시 사용 가능 */
.box.red {
    background: red;
}
```
**명명 규칙**:
- 소문자 사용
- 하이픈(-) 또는 언더스코어(_) 사용
- 의미있는 이름: `.main-title`, `.user-card`, `.btn-primary`

#### ID 선택자 (ID Selector)
```css
/* id="header"인 요소 */
#header {
    background: #333;
    color: white;
}
```
**주의사항**:
- 페이지당 하나만 사용
- JavaScript용으로 주로 사용
- CSS에서는 클래스 사용 권장

#### 전체 선택자 (Universal Selector)
```css
/* 모든 요소에 적용 */
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}
```
**사용 시기**: CSS 리셋용

---

### 2. 복합 선택자

#### 그룹 선택자
```css
/* 여러 선택자에 동일한 스타일 */
h1, h2, h3 {
    font-family: 'Arial', sans-serif;
    color: #333;
}
```

#### 자손 선택자 (Descendant Selector)
```css
/* div 안의 모든 p (깊이 무관) */
div p {
    color: blue;
}
```

#### 자식 선택자 (Child Selector)
```css
/* div의 직접 자식 p만 */
div > p {
    color: red;
}
```

**차이점 설명**:
```html
<div>
    <p>자손 ⭕ 자식 ⭕</p>
    <section>
        <p>자손 ⭕ 자식 ❌</p>
    </section>
</div>
```

#### 인접 형제 선택자
```css
/* h2 바로 다음의 p */
h2 + p {
    font-weight: bold;
}

/* h2 이후의 모든 형제 p */
h2 ~ p {
    color: gray;
}
```

---

### 3. 속성 선택자

```css
/* type이 text인 input */
input[type="text"] {
    border: 2px solid blue;
}

/* href가 https로 시작 */
a[href^="https"] {
    color: green;
}

/* href가 .pdf로 끝남 */
a[href$=".pdf"] {
    background: url('pdf-icon.png');
}

/* class에 btn 포함 */
[class*="btn"] {
    padding: 10px 20px;
}
```

---

### 4. 가상 클래스 선택자 (Pseudo-class)

```css
/* 마우스 올렸을 때 */
a:hover {
    color: red;
}

/* 포커스 받았을 때 */
input:focus {
    border-color: blue;
}

/* 첫 번째 자식 */
li:first-child {
    font-weight: bold;
}

/* 마지막 자식 */
li:last-child {
    border-bottom: none;
}

/* n번째 자식 */
li:nth-child(2) {
    color: red;
}

/* 짝수 번째 */
tr:nth-child(even) {
    background: #f5f5f5;
}

/* 홀수 번째 */
tr:nth-child(odd) {
    background: white;
}
```

**실무 활용 예시**:
```css
/* 테이블 행 번갈아 색상 */
table tr:nth-child(even) {
    background: #f9f9f9;
}

/* 네비게이션 메뉴 호버 효과 */
.nav a:hover {
    background: #007bff;
    color: white;
}
```

---

### 5. 가상 요소 선택자 (Pseudo-element)

```css
/* 요소 앞에 콘텐츠 추가 */
.quote::before {
    content: '"';
    font-size: 2em;
}

/* 요소 뒤에 콘텐츠 추가 */
.quote::after {
    content: '"';
}

/* 첫 번째 줄 */
p::first-line {
    font-weight: bold;
}

/* 첫 번째 글자 */
p::first-letter {
    font-size: 2em;
    color: red;
}
```

**실무 활용**:
```css
/* 아이콘 추가 */
.external-link::after {
    content: ' 🔗';
}

/* clearfix */
.clearfix::after {
    content: '';
    display: block;
    clear: both;
}
```

---

## 📚 2.4 CSS 우선순위 (Specificity)

![CSS 명시도 우선순위]({{ '/javascript_basic/javascript_basic_images/ch2/specificity.svg' | relative_url }})

### 강의 포인트
- CSS에서 가장 헷갈리는 부분!
- 같은 요소에 여러 스타일이 적용될 때 어떤 게 적용될까?
- 점수 계산법을 알면 쉽게 이해 가능

### 우선순위 점수 체계
```
!important       = 무한대 (최우선, 남용 금지!)
인라인 스타일     = 1000점
ID 선택자        = 100점
클래스/속성/가상  = 10점
태그 선택자       = 1점
전체 선택자(*)    = 0점
```
> ⚠️ 이 점수는 이해를 돕기 위한 **비유**다. 실제 명시도는 (ID, 클래스, 태그) 세 칸을 앞자리부터 차례로 비교하며, **자릿수 올림이 없다**.
> 그래서 클래스 11개짜리 선택자 `(0, 11, 0)`도 ID 1개짜리 `(1, 0, 0)`을 이기지 못한다 — 110점 vs 100점이 아니라, 첫 칸 0 vs 1에서 이미 진다.

### 점수 계산 예시
```css
/* 1점 */
p { color: blue; }

/* 10점 */
.text { color: red; }

/* 100점 */
#title { color: green; }

/* 101점 (100 + 1) */
#title p { color: yellow; }

/* 111점 (100 + 10 + 1) */
#title .text p { color: purple; }

/* 1000점 */
<p style="color: orange;">

/* 무한대 */
p { color: pink !important; }
```

### 우선순위 실습
```html
<p id="special" class="text" style="color: red;">
    이 글자는 무슨 색일까요?
</p>
```

```css
p { color: blue; }              /* 1점 */
.text { color: green; }          /* 10점 */
#special { color: yellow; }      /* 100점 */
/* 인라인 스타일 = 1000점 */
/* 답: red (인라인 스타일이 가장 우선) */
```

---

## 🎯 선택자 선택 가이드

### ✅ 권장사항
1. **클래스 선택자를 기본으로 사용**
   ```css
   .button { /* 재사용 가능 */ }
   ```

2. **의미있는 이름 사용**
   ```css
   .user-profile { }  /* ✅ Good */
   .box1 { }          /* ❌ Bad */
   ```

3. **선택자는 간결하게**
   ```css
   .header .nav .item a { }  /* ❌ 너무 길음 */
   .nav-link { }              /* ✅ Good */
   ```

4. **ID는 JavaScript용으로**
   ```html
   <div id="app">  <!-- JS용 -->
       <div class="container">  <!-- CSS용 -->
   ```

### ❌ 피해야 할 것
1. **!important 남용**
   ```css
   .text { color: red !important; }  /* 최후의 수단! */
   ```

2. **지나치게 구체적인 선택자**
   ```css
   html body div.container div.row div.col p.text { }  /* ❌ */
   ```

3. **태그 선택자 남용**
   ```css
   div { }  /* 모든 div에 영향, 위험! */
   ```

---

## 💡 실무 팁

### 1. BEM 네이밍 규칙
```css
/* Block__Element--Modifier */
.card { }
.card__title { }
.card__body { }
.card--featured { }
```

### 2. CSS 구조화
```css
/* 1. 리셋 */
* { margin: 0; padding: 0; }

/* 2. 변수 */
:root {
    --primary-color: #007bff;
}

/* 3. 공통 스타일 */
.container { }
.btn { }

/* 4. 레이아웃 */
.header { }
.main { }
.footer { }

/* 5. 컴포넌트 */
.card { }
.modal { }

/* 6. 유틸리티 */
.text-center { }
.mt-10 { }
```

### 3. 주석 활용
```css
/* =================================
   헤더 스타일
   ================================= */

.header {
    /* 레이아웃 */
    display: flex;
    justify-content: space-between;
    
    /* 스타일링 */
    background: white;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}
```

---

## 📝 자주하는 실수

### 실수 1: 세미콜론 빠뜨림
```css
❌ p {
    color: blue
    font-size: 16px
}

✅ p {
    color: blue;
    font-size: 16px;
}
```

### 실수 2: 중괄호 누락
```css
❌ p
    color: blue;

✅ p {
    color: blue;
}
```

### 실수 3: 선택자 오타
```css
❌ .buton { }  /* button 오타 */
✅ .button { }
```

---

# 🧱 레이아웃 파트 — 원하는 자리에 원하는 크기로

여기까지가 "무엇을 꾸밀지 고르는 법(선택자)"이었다면, 지금부터는 **요소를 원하는 자리에 배치하는 법**입니다.
박스 모델 → display → position → Flexbox → Grid 순서로, 실제 페이지 레이아웃을 짤 수 있게 됩니다.

---

## 📚 2.5 박스 모델 (Box Model)

![CSS 박스 모델과 box-sizing]({{ '/javascript_basic/javascript_basic_images/ch2/box-model.svg' | relative_url }})

### 강의 포인트
- **모든 HTML 요소는 사각형 박스**다 — 레이아웃의 출발점
- 박스는 안쪽부터 content → padding → border → margin 4겹
- `box-sizing: border-box`를 쓰면 크기 계산이 직관적이 됨 (실무 표준)

### 박스의 4겹 구조
```css
.box {
    width: 200px;           /* content 너비 */
    padding: 20px;          /* 안쪽 여백 (content와 border 사이) */
    border: 5px solid #333; /* 테두리 */
    margin: 10px;           /* 바깥 여백 (다른 요소와의 거리) */
}
```

```
margin(바깥 여백) > border(테두리) > padding(안쪽 여백) > content(내용)
```

**기억하는 법**: 택배 상자 — 내용물(content), 뽁뽁이(padding), 상자 벽(border), 상자 사이 간격(margin)

### padding / margin 단축 표기
```css
padding: 10px;                  /* 상하좌우 모두 10px */
padding: 10px 20px;             /* 상하 10px, 좌우 20px */
padding: 10px 20px 30px;        /* 상 10px, 좌우 20px, 하 30px */
padding: 10px 20px 30px 40px;   /* 상 → 우 → 하 → 좌 (시계 방향!) */

margin: 0 auto;                 /* 상하 0, 좌우 자동 → 블록 요소 가운데 정렬! */
```

### box-sizing — 크기 계산 방식
```css
/* 기본값: content-box */
.box-a {
    box-sizing: content-box;
    width: 200px;
    padding: 20px;
    border: 5px solid;
    /* 실제 차지 너비 = 200 + 20×2 + 5×2 = 250px (!) */
}

/* 실무 표준: border-box */
.box-b {
    box-sizing: border-box;
    width: 200px;
    padding: 20px;
    border: 5px solid;
    /* 실제 차지 너비 = 딱 200px (padding·border 포함) */
}
```

**실무 팁**: 거의 모든 프로젝트가 리셋에 이 코드를 넣습니다.
```css
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;  /* "width = 눈에 보이는 너비"로 통일 */
}
```

> ⚠️ 자주 하는 실수: `width: 100%` + `padding`을 함께 쓰면 content-box에서는 부모를 넘쳐버립니다.
> `border-box`면 이 문제가 사라집니다.

---

## 📚 2.6 display — 블록과 인라인

### 강의 포인트
- 1장에서 배운 블록/인라인 개념을 CSS로 제어하는 속성
- `width/height`가 먹는지 안 먹는지가 핵심 차이
- 버튼·메뉴처럼 "한 줄에 나란히 + 크기 지정"은 `inline-block`

### 3가지 기본값 비교

| | block | inline | inline-block |
|---|---|---|---|
| 줄바꿈 | 한 줄 전체 차지 | 내용만큼만 | 내용만큼만 |
| width/height | ✅ 적용 | ❌ 무시 | ✅ 적용 |
| 상하 margin/padding | ✅ 적용 | ⚠️ 배치에 영향 없음 | ✅ 적용 |
| 대표 태그 | div, p, h1, ul | span, a, strong | (직접 지정해서 사용) |

```css
/* 인라인 요소 a에 크기를 주고 싶다 → inline-block */
.nav-link {
    display: inline-block;
    width: 100px;
    padding: 10px 0;
    text-align: center;
}

/* 요소 숨기기 */
.hidden {
    display: none;        /* 자리까지 사라짐 (레이아웃에서 제거) */
}
.invisible {
    visibility: hidden;   /* 안 보이지만 자리는 차지 */
}
```

> 💡 `display: none` ↔ `display: block` 토글은 5장에서 배울 JavaScript로 모달·탭을 만들 때 핵심 기법입니다.

---

## 📚 2.7 position — 요소를 원하는 위치에

position은 값마다 `top` / `left`를 **어디서부터 재느냐**가 달라집니다. 아래 그림의 **보라색 점선이 바로 그 기준 상자**입니다.

![position 값별 좌표 기준점 — static / relative / absolute / fixed]({{ '/javascript_basic/javascript_basic_images/ch2/position-reference.svg' | relative_url }})

기준 상자만 찾으면 나머지는 단순한 좌표 계산입니다. 이제 네 값을 코드로 보겠습니다.

### 강의 포인트
- 기본 흐름(위→아래)에서 벗어나 좌표로 배치하는 방법
- `relative`는 "내 원래 자리 기준", `absolute`는 "조상 기준", `fixed`는 "화면 기준"
- **absolute의 기준점 찾기**가 가장 헷갈리는 부분 — 부모에 `relative`를 주는 패턴을 기억!

### 4가지 값
```css
/* 1. static (기본값) — 문서 흐름대로. top/left 무시됨 */
.box { position: static; }

/* 2. relative — 원래 자리를 기준으로 이동 (원래 자리는 비워둔 채) */
.box {
    position: relative;
    top: 10px;    /* 원래 위치에서 아래로 10px */
    left: 20px;   /* 원래 위치에서 오른쪽으로 20px */
}

/* 3. absolute — 가장 가까운 "position이 지정된 조상"을 기준으로 배치 */
/*    (그런 조상이 없으면 문서 전체 기준) — 문서 흐름에서 빠져나옴 */
.badge {
    position: absolute;
    top: -8px;
    right: -8px;
}

/* 4. fixed — 브라우저 화면(뷰포트) 기준. 스크롤해도 그 자리에! */
.top-button {
    position: fixed;
    bottom: 20px;
    right: 20px;
}
```

### 실전 패턴 1: 카드 위의 알림 배지
```css
.card {
    position: relative;   /* ← 자식 absolute의 "기준점" 역할 */
}
.card .badge {
    position: absolute;   /* card를 기준으로 배치됨 */
    top: -8px;
    right: -8px;
}
```
> **부모 relative + 자식 absolute** — 이 조합은 공식처럼 외워도 좋습니다.

### 실전 패턴 2: 모달(팝업) 오버레이
```css
.modal-overlay {
    position: fixed;      /* 화면 전체 덮기 */
    top: 0; left: 0;
    width: 100%; height: 100%;
    background: rgba(0, 0, 0, 0.5);  /* 반투명 검정 */
    z-index: 100;         /* 다른 요소들 위로 */
}
.modal {
    position: fixed;
    top: 50%; left: 50%;
    transform: translate(-50%, -50%);  /* 정확히 화면 중앙 */
    background: white;
    z-index: 101;
}
```

### z-index — 쌓이는 순서
```css
/* 숫자가 클수록 위에 보임. position이 지정된 요소에만 적용 */
.overlay { z-index: 100; }
.modal   { z-index: 101; }  /* overlay보다 위 */
```

---

## 📚 2.8 Flexbox — 1차원 레이아웃 ⭐ 가장 많이 사용

### 강의 포인트
- **한 줄(행 또는 열)로 나란히 배치**하는 도구 — 현대 CSS 레이아웃의 기본
- 부모에 `display: flex`를 주면 자식들이 가로로 나란히 서는 것부터 시작
- **주축(main axis)과 교차축(cross axis)** 개념만 잡으면 절반은 끝

### 시작: 부모에 display: flex
```html
<div class="container">
    <div>1</div>
    <div>2</div>
    <div>3</div>
</div>
```
```css
.container {
    display: flex;   /* 자식들이 가로로 나란히! */
}
```

### 주축과 교차축
```
flex-direction: row (기본값)
    주축(main)  : 가로 →   justify-content로 정렬
    교차축(cross): 세로 ↓   align-items로 정렬

flex-direction: column
    주축(main)  : 세로 ↓   justify-content로 정렬
    교차축(cross): 가로 →   align-items로 정렬
```

글로만 보면 헷갈리니, `row`와 `column`을 나란히 놓고 축이 어디를 가리키는지 보겠습니다.

![Flexbox 주축과 교차축 — flex-direction에 따라 두 속성이 다루는 축이 바뀐다]({{ '/javascript_basic/javascript_basic_images/ch2/flexbox-axes.svg' | relative_url }})

속성 이름은 그대로인데 결과가 달라 보이는 것 — 바뀐 건 속성이 아니라 **축**입니다.

> **암기 팁**: justify-content = 주축 정렬, align-items = 교차축 정렬.
> 방향(row/column)이 바뀌면 두 속성이 다루는 방향도 함께 바뀝니다.

### 주요 속성
```css
.container {
    display: flex;
    flex-direction: row;        /* row(기본) | column | row-reverse ... */

    justify-content: center;    /* 주축 정렬 */
    /* flex-start | center | flex-end | space-between | space-around | space-evenly */

    align-items: center;        /* 교차축 정렬 */
    /* stretch(기본) | flex-start | center | flex-end */

    gap: 16px;                  /* 자식들 사이 간격 (margin 노가다 대체!) */

    flex-wrap: wrap;            /* 공간이 부족하면 다음 줄로 */
}
```

### 필수 암기: 완전 중앙 정렬
```css
.center {
    display: flex;
    justify-content: center;  /* 가로 중앙 */
    align-items: center;      /* 세로 중앙 */
    height: 300px;
}
```

### 실전 예 1: 헤더 네비게이션 (로고 왼쪽, 메뉴 오른쪽)
```css
.header {
    display: flex;
    justify-content: space-between;  /* 양 끝으로 밀기 */
    align-items: center;             /* 세로 중앙 맞춤 */
    padding: 0 24px;
    height: 60px;
}
.header .menu {
    display: flex;   /* 메뉴 항목들끼리도 가로 나열 */
    gap: 20px;
}
```
```html
<header class="header">
    <div class="logo">MyLogo</div>
    <nav class="menu">
        <a href="#">홈</a>
        <a href="#">소개</a>
        <a href="#">문의</a>
    </nav>
</header>
```

### 실전 예 2: 카드 나열 (줄바꿈 포함)
```css
.card-list {
    display: flex;
    flex-wrap: wrap;   /* 화면이 좁으면 다음 줄로 */
    gap: 16px;
}
.card {
    flex: 1 1 200px;   /* 기본 200px, 남는 공간은 균등하게 늘어남 */
}
```

### flex — 자식이 공간을 나눠 갖는 법
```css
.sidebar { flex: 0 0 240px; }  /* 고정 240px (늘지도 줄지도 않음) */
.content { flex: 1; }          /* 남은 공간 전부 차지 */
```
> 메모 앱의 "사이드바 + 편집 영역" 같은 레이아웃이 이 두 줄로 끝납니다.

---

## 📚 2.9 CSS Grid 기초 — 2차원 레이아웃

### 강의 포인트
- Flexbox가 1차원(한 줄)이라면 Grid는 **행×열 격자**
- 입문 단계에서는 `grid-template-columns` + `gap` 두 가지면 충분
- "카드 그리드" 패턴 하나는 꼭 외워 가기

### 시작: 열 정의
```css
.grid {
    display: grid;
    grid-template-columns: 200px 200px 200px;  /* 200px짜리 3열 */
    gap: 16px;                                  /* 행/열 간격 */
}
```

### fr 단위와 repeat()
```css
/* fr = fraction(비율). 남은 공간을 비율로 나눔 */
grid-template-columns: 1fr 1fr 1fr;        /* 균등 3열 */
grid-template-columns: repeat(3, 1fr);     /* 위와 동일 (반복 표기) */
grid-template-columns: 2fr 1fr;            /* 왼쪽이 2배 넓은 2열 */
grid-template-columns: 240px 1fr;          /* 고정 사이드바 + 가변 본문 */
```

### 실전 패턴: 반응형 카드 그리드 (외워두면 평생 씀)
```css
.card-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 16px;
}
/* "최소 200px, 공간이 되면 알아서 열 개수 조절" — 미디어쿼리 없이도 반응형! */
```
> 10장의 영화 검색 앱, 계산기 버튼(4열 격자) 등에서 그대로 사용하는 패턴입니다.

### Flexbox vs Grid — 언제 뭘 쓰나
| 상황 | 도구 |
|---|---|
| 한 줄 정렬 (헤더, 버튼 묶음, 가운데 정렬) | Flexbox |
| 행×열 격자 (카드 목록, 계산기 버튼, 갤러리) | Grid |
| 둘 다 되는 경우 | 편한 것 — 실무에선 혼용 |

---

## 📚 2.10 transition — 부드러운 변화

### 강의 포인트
- 속성 값이 바뀔 때 "순간이동" 대신 **부드럽게 변화**시키는 속성
- `:hover`(2.3 가상 클래스)와 조합하면 바로 효과 체감
- JavaScript로 클래스만 토글해도 애니메이션이 되는 원리 (5장에서 활용)

### 기본 문법
```css
.button {
    background: #007bff;
    transition: background 0.3s;   /* 대상 속성 + 걸리는 시간 */
}
.button:hover {
    background: #0056b3;   /* 0.3초에 걸쳐 부드럽게 변함 */
}
```

```css
/* 형식: transition: 속성 시간 [타이밍함수] [지연시간] */
transition: all 0.3s;                  /* 모든 속성 (간편하지만 남용 주의) */
transition: transform 0.2s ease-out;   /* transform만, 감속 곡선 */
transition: opacity 0.3s, transform 0.3s;  /* 여러 개 지정 */
```

### 실전 예: 카드 호버 효과
```css
.card {
    transition: transform 0.2s, box-shadow 0.2s;
}
.card:hover {
    transform: translateY(-4px);              /* 살짝 떠오름 */
    box-shadow: 0 8px 16px rgba(0,0,0,0.15);  /* 그림자 깊어짐 */
}
```

### 실전 예: 클래스 토글로 탭/모달 전환
```css
.tab-panel {
    opacity: 0;
    transition: opacity 0.3s;
}
.tab-panel.active {
    opacity: 1;   /* JS로 .active만 붙였다 뗐다 하면 부드럽게 전환! */
}
```
> 💡 5장에서 배울 `classList.toggle('active')`와 만나면 스톱워치 탭 전환 같은 UI가 완성됩니다.

**실무 팁**: 부드러운 애니메이션에는 `transform`과 `opacity`를 우선 사용하세요. (브라우저가 가장 효율적으로 처리)

---

## 📚 2.11 미디어 쿼리 맛보기 — 반응형의 시작

### 강의 포인트
- 화면 너비에 따라 **다른 CSS를 적용**하는 문법
- 이번 장에서는 "이런 게 있다" 수준으로만 — 깊은 반응형은 이후 과정에서
- Grid의 `auto-fill` 패턴(2.9)과 함께 쓰면 대부분의 반응형이 해결됨

### 기본 문법
```css
/* 기본(데스크톱) 스타일 */
.card-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
}

/* 화면 너비 768px 이하(태블릿/모바일)일 때만 적용 */
@media (max-width: 768px) {
    .card-grid {
        grid-template-columns: 1fr;   /* 1열로 세로 나열 */
    }
    .header .menu {
        display: none;                /* 메뉴 숨기고 (햄버거 버튼으로 대체) */
    }
}
```

> 💡 개발자 도구(F12)의 기기 모드(Ctrl+Shift+M)로 창 너비를 바꿔가며 확인해 보세요.

---

## 🧪 실습 파일

소스 폴더 `javascript_basic/ch2_CSS/`에서 직접 열어보며 실습하세요.
- `part01_CSS기초와적용방법.html` — 2.1~2.2, 2.4 (CSS란?, 인라인·내부·외부 적용 3가지, 우선순위)
- `part01_external.css` — 위 파일이 불러오는 실제 외부 스타일시트 (같이 열어서 비교)
- `part02_CSS선택자.html` — 2.3~2.4 (태그·클래스·id·그룹·자손·자식·형제·속성 선택자, 우선순위 계산)
- `part03_박스모델과display_position.html` — 2.5~2.7 (박스 모델, display, position)
- `part04_Flexbox레이아웃.html` — 2.8 (헤더 네비, 중앙 정렬, 카드 나열)
- `part05_Grid와transition.html` — 2.9~2.11 (카드 그리드, 호버 효과, 미디어 쿼리)

---

## 🎯 강의 진행 팁

### 1교시: CSS 기초 (1시간)
- CSS란?
- 적용 방법 3가지
- 기본 문법
- **실습**: `part01_CSS기초와적용방법.html` — 텍스트 색상·크기 변경, 외부 CSS 연결

### 2교시: 선택자 (1.5시간)
- 기본 선택자
- 복합 선택자
- 우선순위
- **실습**: `part02_CSS선택자.html` — 선택자 점수 계산 게임

### 3교시: 가상 클래스/요소 (1시간)
- :hover, :focus 등
- ::before, ::after
- **실습**: 호버 효과, 아이콘 추가

### 4교시: 박스 모델과 display/position (1.5시간)
- 박스 4겹 구조, box-sizing
- block / inline / inline-block
- position 4가지 + z-index
- **실습**: `part03_박스모델과display_position.html` — 배지 붙이기, 모달 오버레이

### 5교시: Flexbox (1.5시간)
- 주축/교차축, justify-content, align-items, gap
- **실습**: `part04_Flexbox레이아웃.html` — 헤더 네비게이션, 완전 중앙 정렬, 카드 나열

### 6교시: Grid와 마무리 (1시간)
- grid-template-columns, fr, auto-fill 카드 그리드
- transition, 미디어 쿼리 맛보기
- **실습**: `part05_Grid와transition.html`

---

## 📚 다음 단계 예고

CSS 레이아웃까지 익혔다면 다음은:
1. **CSS 애니메이션** (`@keyframes`, animation) — transition보다 정교한 움직임
2. **본격 반응형 웹** (브레이크포인트 설계, 모바일 퍼스트)
3. **CSS 변수와 설계 방법론** (`:root` 커스텀 속성, BEM)
4. **CSS 프레임워크** (Bootstrap, Tailwind) — 원리를 알고 쓰면 훨씬 빠름

**2장 CSS를 완료했습니다! 선택자로 고르고, 박스 모델로 크기를 잡고, Flex/Grid로 배치하면 웬만한 화면은 만들 수 있습니다! 🎨**

---

## ✅ 2장 체크리스트

레이아웃 파트까지 마쳤다면 아래를 스스로 확인해 보세요.

- [ ] 외부 CSS 파일을 만들어 `<link>`로 연결할 수 있다 (2.2)
- [ ] 클래스·자식·가상 클래스 선택자를 구분해서 쓸 수 있다 (2.3)
- [ ] 두 규칙이 충돌할 때 어느 쪽이 이기는지 설명할 수 있다 (2.4)
- [ ] `box-sizing: border-box`가 왜 필요한지 말할 수 있다 (2.5)
- [ ] block / inline / inline-block의 차이를 안다 (2.6)
- [ ] "부모 relative + 자식 absolute" 패턴으로 배지를 붙일 수 있다 (2.7)
- [ ] Flexbox로 헤더 네비게이션(로고 왼쪽·메뉴 오른쪽)을 만들 수 있다 (2.8)
- [ ] Grid로 반응형 카드 목록을 만들 수 있다 (2.9)
- [ ] `:hover` + `transition`으로 부드러운 효과를 넣을 수 있다 (2.10)
- [ ] 미디어 쿼리로 모바일에서 1열로 바꿀 수 있다 (2.11)

> 10장 프로젝트(계산기 버튼 격자, 영화 카드 목록, 모달 창)는 모두 이 절들의 조합입니다.

