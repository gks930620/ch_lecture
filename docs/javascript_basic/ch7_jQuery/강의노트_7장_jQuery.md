---
layout: default
title: 강의노트_7장_jQuery
---

# 7장: jQuery - JavaScript를 쉽게 사용하기

## 📋 강의 개요
- **소요 시간**: 약 6-8시간
- **난이도**: ⭐⭐ 초급~중급
- **선수 지식**: HTML, CSS, JavaScript 기초
- **학습 목표**: jQuery로 DOM 조작·이벤트 처리·간단한 AJAX 통신을 구현할 수 있다.

---

## 📚 7.1 jQuery란?

### 강의 포인트
- jQuery는 "라이브러리"입니다 (프레임워크 ❌)
- "Write Less, Do More" - 적게 쓰고 많이 하자!
- 2006년 출시, 한때 90% 이상의 웹사이트에서 사용
- 최근에는 Vanilla JS가 발전했지만 여전히 많은 레거시 프로젝트에서 사용 중

### jQuery의 역할
```
Vanilla JavaScript  →  복잡하고 길어질 수 있음
jQuery             →  간결하고 쉬움
```

### jQuery를 배워야 하는 이유
1. **레거시 프로젝트**: 많은 기존 프로젝트가 jQuery 사용 중
2. **빠른 프로토타이핑**: 간단한 인터랙션을 빠르게 구현
3. **플러그인 생태계**: 수많은 jQuery 플러그인 존재
4. **학습 곡선**: JavaScript를 배우기 전 입문용으로 좋음

### ⚠️ 중요한 점
```
최신 프로젝트에서는?
- React, Vue, Angular 등 모던 프레임워크 사용 추세
- Vanilla JS도 많이 발전하여 jQuery 없이 충분

그럼 왜 배우나?
- 기존 코드 유지보수
- 레거시 시스템 작업
- jQuery 코드 이해 능력
```

---

## 📚 7.2 jQuery 설치 및 사용법

### 강의 포인트
- CDN 방식이 가장 간편함
- jQuery를 로드한 후에 사용해야 함 (순서 중요!)
- jQuery 버전 선택 (1.x, 2.x, 3.x)

### 1. CDN 방식 (권장) ⭐

```html
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>jQuery 예제</title>
</head>
<body>
    <h1 id="title">안녕하세요</h1>
    
    <!-- jQuery CDN - body 끝부분에 추가 -->
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    
    <!-- 내 스크립트 - jQuery 다음에 로드 -->
    <script>
        // jQuery가 로드된 후 실행
        $(document).ready(function() {
            $('#title').css('color', 'red');
        });
    </script>
</body>
</html>
```

**💡 강의 팁**: 
- `jquery-3.7.1.min.js` - 압축된 버전 (실서버용)
- `jquery-3.7.1.js` - 압축 안된 버전 (개발용, 디버깅 쉬움)

### 2. 다운로드 방식

```html
<!-- 다운로드한 파일 사용 -->
<script src="js/jquery-3.7.1.min.js"></script>
```

**장점**: 
- 오프라인에서도 작동
- CDN 장애 시에도 안전

**단점**: 
- 파일 관리 필요
- 버전 업데이트 수동

### 3. npm 방식 (Node.js 프로젝트)

```bash
npm install jquery
```

```javascript
// ES6 모듈
import $ from 'jquery';
```

---

## 📚 7.3 $ 기호 - jQuery의 핵심

### 강의 포인트
- `$`는 jQuery의 별칭(alias)
- `jQuery`와 `$`는 완전히 동일
- `$`는 함수입니다!

### $ 기호의 의미

```javascript
// 이 둘은 완전히 같습니다
jQuery('div');
$('div');

// $는 함수입니다
typeof $;  // "function"

// jQuery 버전 확인
console.log($.fn.jquery);  // "3.7.1"
```

### $ 함수의 다양한 용도

#### 1. 요소 선택
```javascript
$('div')           // 모든 div 선택
$('.box')          // class="box" 선택
$('#header')       // id="header" 선택
```

#### 2. HTML 생성
```javascript
$('<div>')                      // 빈 div 생성
$('<p>안녕</p>')                // p 태그 생성
$('<button>클릭</button>')      // button 생성
```

#### 3. 문서 준비 이벤트
```javascript
$(document).ready(function() {
    // DOM이 준비된 후 실행
});
```

#### 4. jQuery 객체 생성
```javascript
$(domElement)  // DOM 요소를 jQuery 객체로 변환
```

---

## 📚 7.4 $(document).ready() - 문서 준비 이벤트

### 강의 포인트
- DOM이 로드된 후에 실행되도록 보장
- jQuery 코드는 **반드시** 이 안에 작성!
- `window.onload`보다 빠름

### 3가지 작성 방법

#### 1. 전체 버전 (권장 - 명확함)
```javascript
$(document).ready(function() {
    // DOM이 준비된 후 실행될 코드
    console.log('문서 준비 완료!');
    $('#title').css('color', 'red');
});
```

#### 2. 단축 버전 (많이 사용됨)
```javascript
$(function() {
    // 동일한 기능
    console.log('문서 준비 완료!');
});
```

#### 3. ES6 화살표 함수 버전
```javascript
$(() => {
    // 최신 문법
    console.log('문서 준비 완료!');
});
```

### ready() vs load() 차이

```javascript
// $(document).ready() - DOM 구조만 로드되면 실행 (빠름!) ⚡
$(document).ready(function() {
    console.log('DOM 준비 완료');
});

// window.onload - 이미지, CSS 등 모든 리소스 로드 후 실행 (느림) 🐢
$(window).on('load', function() {
    console.log('모든 리소스 로드 완료');
});
```

**실행 순서**:
```
1. HTML 파싱 시작
2. DOM 트리 구축 완료 → $(document).ready() 실행 ⚡
3. CSS, 이미지 등 로드 중...
4. 모든 리소스 로드 완료 → window.onload 실행 🐢
```

---

## 📚 7.5 jQuery 선택자

### 강의 포인트
- CSS 선택자와 거의 동일!
- CSS를 알면 jQuery 선택자도 안다
- jQuery만의 추가 선택자도 있음 (필터 선택자)

### 1. 기본 선택자

```javascript
// 태그 선택자
$('p')              // 모든 p 태그
$('div')            // 모든 div 태그

// 클래스 선택자
$('.box')           // class="box"
$('.btn-primary')   // class="btn-primary"

// ID 선택자
$('#header')        // id="header"
$('#main-content')  // id="main-content"

// 전체 선택자
$('*')              // 모든 요소

// 다중 선택자
$('h1, h2, h3')     // h1, h2, h3 모두
$('.box, .card')    // .box와 .card 모두
```

### 2. 계층 선택자

```javascript
// 자손 선택자 (모든 하위)
$('div p')          // div 안의 모든 p

// 자식 선택자 (직접 자식만)
$('div > p')        // div의 직접 자식 p만

// 인접 형제
$('h2 + p')         // h2 바로 다음의 p

// 일반 형제
$('h2 ~ p')         // h2 이후의 모든 형제 p
```

**예제로 이해하기**:
```html
<div>
    <p>자손 ⭕ 자식 ⭕</p>  <!-- $('div p'), $('div > p') -->
    <section>
        <p>자손 ⭕ 자식 ❌</p>  <!-- $('div p')만 선택 -->
    </section>
</div>
```

### 3. 속성 선택자

```javascript
// 속성 존재
$('[href]')              // href 속성이 있는 요소

// 속성 값 일치
$('[type="text"]')       // type이 "text"
$('[class="box"]')       // class가 정확히 "box"

// 속성 값 시작
$('[href^="https"]')     // https로 시작

// 속성 값 끝
$('[href$=".pdf"]')      // .pdf로 끝남

// 속성 값 포함
$('[class*="btn"]')      // class에 btn 포함
```

**실무 예제**:
```javascript
// 외부 링크에 아이콘 추가
$('a[href^="http"]').addClass('external-link');

// 이메일 링크 스타일
$('a[href^="mailto"]').css('color', 'blue');

// PDF 링크 표시
$('a[href$=".pdf"]').prepend('📄 ');
```

---

## 📚 7.6 필터 선택자 (jQuery 특화)

### 강의 포인트
- jQuery만의 강력한 기능!
- Vanilla JS보다 훨씬 간편함
- 위치, 상태 기반 선택 가능

> ⚠️ 위치 기반 필터(`:first`, `:last`, `:eq()`, `:even`, `:odd`, `:gt()`, `:lt()`)는 **jQuery 3.4부터 deprecated**입니다.
> 옛 코드를 읽기 위해 알아 두고, 새로 쓸 때는 메소드로 쓰세요: `$('li').first()`, `.last()`, `.eq(2)`, `.even()`, `.odd()` (even/odd는 3.5부터), `.slice(0, 2)`

### 위치 기반 필터

```javascript
// 첫 번째
$('li:first')           // 첫 번째 li
$('p:first')            // 첫 번째 p

// 마지막
$('li:last')            // 마지막 li

// n번째 (0부터 시작!)
$('li:eq(0)')           // 첫 번째 (인덱스 0)
$('li:eq(2)')           // 세 번째 (인덱스 2)

// n번째보다 큰 인덱스
$('li:gt(2)')           // 인덱스 2보다 큰 (3, 4, 5...)

// n번째보다 작은 인덱스
$('li:lt(2)')           // 인덱스 2보다 작은 (0, 1)

// 짝수 (0, 2, 4...)
$('tr:even')            // 짝수 번째 행

// 홀수 (1, 3, 5...)
$('tr:odd')             // 홀수 번째 행
```

**⚠️ 주의**: 
```javascript
// :even은 인덱스 0부터 시작이므로
$('tr:even')  // 0, 2, 4번째 = 1, 3, 5번째 행
$('tr:odd')   // 1, 3, 5번째 = 2, 4, 6번째 행

// CSS :nth-child()와 다름!
```

**실무 예제 - 테이블 줄무늬**:
```javascript
// 홀수 행에 배경색
$('table tr:odd').css('background', '#f5f5f5');

// 첫 번째와 마지막에 강조
$('ul li:first').css('font-weight', 'bold');
$('ul li:last').css('color', 'red');
```

### 제외 필터

```javascript
// 특정 요소 제외
$('li:not(.active)')           // active 클래스가 없는 li
$('input:not([type="hidden"])') // hidden이 아닌 input
```

### 콘텐츠 기반 필터

```javascript
// 텍스트 포함
$('div:contains("안녕")')      // "안녕"을 포함하는 div

// 자식이 있는 요소
$('div:has(p)')               // p를 포함하는 div

// 비어있는 요소
$('div:empty')                // 내용이 없는 div

// 부모 요소
$('div:parent')               // 자식이 있는 div
```

### 가시성 필터

```javascript
// 보이는 요소
$('div:visible')              // display:none이 아닌 div

// 숨겨진 요소
$('div:hidden')               // display:none인 div
```

---

## 📚 7.7-7.8 DOM 조작 메소드

### 강의 포인트
- CRUD: Create, Read, Update, Delete
- jQuery는 메소드 체이닝 지원!
- getter와 setter 역할을 동시에 함

### 1. 텍스트/HTML 조작

#### text() - 텍스트 가져오기/설정하기
```javascript
// Getter - 텍스트 가져오기
let txt = $('#title').text();
console.log(txt);  // "안녕하세요"

// Setter - 텍스트 설정하기
$('#title').text('새로운 텍스트');

// HTML 태그는 문자열로 처리됨
$('#title').text('<strong>굵게</strong>');  // <strong>굵게</strong> 그대로 출력
```

#### html() - HTML 가져오기/설정하기
```javascript
// Getter
let html = $('#content').html();

// Setter
$('#content').html('<strong>굵은 텍스트</strong>');

// HTML 태그가 적용됨
$('#content').html('<p>문단</p>');  // 실제 p 태그로 렌더링
```

#### val() - 입력 값 가져오기/설정하기
```javascript
// input 값 가져오기
let userName = $('#name').val();

// input 값 설정하기
$('#name').val('홍길동');

// select 값
$('#country').val('kr');

// checkbox의 value 속성 (주의: 체크 여부와 무관하게 항상 value만 반환, 기본값 "on")
$('#agree').val();
// 체크됐는지 확인하려면 val()이 아니라 prop/is 사용
$('#agree').prop('checked');   // true / false
$('#agree').is(':checked');    // true / false

// 여러 input 값 한번에 설정
$('#name').val('홍길동');
$('#email').val('hong@example.com');
```

**text() vs html() vs val() 비교**:
```javascript
// HTML 구조
<div id="box">안녕하세요</div>
<input id="name" value="홍길동">

// text() - 텍스트만
$('#box').text()        // "안녕하세요"
$('#box').text('Hi')    // 텍스트 변경

// html() - HTML 포함
$('#box').html()                    // "안녕하세요"
$('#box').html('<b>안녕하세요</b>') // HTML 변경

// val() - 입력 값
$('#name').val()        // "홍길동"
$('#name').val('김철수') // 값 변경
```

---

### 2. 요소 추가/삭제

#### append() - 마지막 자식으로 추가
```javascript
// 텍스트 추가
$('#list').append('<li>새 항목</li>');

// 여러 개 추가
$('#list').append('<li>항목1</li>')
         .append('<li>항목2</li>');

// 한번에 여러 개
$('#list').append('<li>항목1</li><li>항목2</li>');
```

#### prepend() - 첫 번째 자식으로 추가
```javascript
$('#list').prepend('<li>맨 앞 항목</li>');
```

#### after() - 요소 뒤에 추가 (형제로)
```javascript
$('#title').after('<p>제목 뒤에 추가</p>');
```

#### before() - 요소 앞에 추가 (형제로)
```javascript
$('#title').before('<p>제목 앞에 추가</p>');
```

**append vs after 차이**:
```html
<!-- 원본 -->
<div id="box">
    <p>내용</p>
</div>

<!-- append() 사용 -->
<div id="box">
    <p>내용</p>
    <span>추가됨</span>  <!-- 자식으로 추가 -->
</div>

<!-- after() 사용 -->
<div id="box">
    <p>내용</p>
</div>
<span>추가됨</span>  <!-- 형제로 추가 -->
```

#### remove() - 요소 제거
```javascript
// 특정 요소 제거
$('#title').remove();

// 선택자로 제거
$('.box').remove();

// 조건부 제거
$('li:odd').remove();  // 홀수 번째 제거
```

#### empty() - 자식 요소만 제거
```javascript
// 내용물만 비움
$('#box').empty();

// remove vs empty
$('#box').remove();  // #box 자체를 제거
$('#box').empty();   // #box는 남기고 내용만 제거
```

---

### 3. 속성 조작

#### attr() - 속성 가져오기/설정하기
```javascript
// Getter
let src = $('img').attr('src');
let href = $('a').attr('href');

// Setter
$('img').attr('src', 'new-image.jpg');
$('a').attr('href', 'https://www.google.com');

// 여러 속성 동시 설정
$('img').attr({
    'src': 'image.jpg',
    'alt': '이미지 설명',
    'width': '300'
});
```

#### removeAttr() - 속성 제거
```javascript
$('img').removeAttr('width');
$('a').removeAttr('target');
```

#### addClass() - 클래스 추가
```javascript
$('.box').addClass('active');
$('.box').addClass('active highlight');  // 여러 개 추가
```

#### removeClass() - 클래스 제거
```javascript
$('.box').removeClass('active');
$('.box').removeClass();  // 모든 클래스 제거
```

#### toggleClass() - 클래스 토글
```javascript
// 있으면 제거, 없으면 추가
$('.box').toggleClass('active');

// 클릭할 때마다 토글 (이벤트는 7.9에서 자세히)
$('.btn').on('click', function() {
    $(this).toggleClass('active');
});
```

#### hasClass() - 클래스 확인
```javascript
if ($('.box').hasClass('active')) {
    console.log('active 클래스가 있습니다');
}
```

---

## 📚 7.9 이벤트 핸들링

### 강의 포인트
- 이벤트 등록은 **`.on()` 하나로 통일**한다 (요즘 방식)
- `.click()`, `.change()` 같은 shorthand는 **jQuery 3.3부터 deprecated** — 새로 쓰진 않지만 옛 코드에서 읽을 줄은 알아야 함
- `$(this)`는 "이벤트가 발생한 그 요소"
- **이벤트 위임**은 나중에 추가된 요소까지 처리하는 방법 (5장 5.10의 jQuery 버전)

### 1. on() - 기본 사용법

```javascript
// 형태: $(선택자).on('이벤트이름', 실행할 함수)
$('#saveBtn').on('click', function () {
    console.log('저장 버튼 클릭!');
});

// 이벤트 객체(e)를 받을 수 있다
$('#demo-form').on('submit', function (e) {
    e.preventDefault();              // 폼 기본 제출(새로고침) 막기
    console.log($('#username').val());
});

// $(this) - 이벤트가 발생한 요소
$('.demo-item').on('click', function () {
    $(this).toggleClass('active');
});

// 여러 이벤트를 한 번에
$('input').on('focus blur', function (e) {
    console.log(e.type);             // "focus" 또는 "blur"
});
```

### 2. off() - 이벤트 제거

```javascript
function testClick() {
    console.log('테스트 버튼 클릭됨!');
}

$('#test-btn').on('click', testClick);     // 연결
$('#test-btn').off('click', testClick);    // 이 핸들러만 제거
$('#test-btn').off('click');               // click 이벤트 전부 제거
$('#test-btn').off();                      // 모든 이벤트 제거
```

> 💡 특정 핸들러만 떼어내려면 **익명 함수가 아니라 이름 있는 함수**로 등록해야 합니다.

### 3. 옛날 방식 - shorthand 메소드 (읽을 줄만 알면 됨)

jQuery는 이벤트마다 전용 메소드를 따로 제공했습니다. 하지만 **jQuery 3.3부터 deprecated**(사용 자제)로 표시되었습니다.
실습 파일과 인터넷의 옛 코드에는 아직 이 형태가 많으니 **읽을 수는 있어야 합니다.**

| 옛날 방식 (deprecated) | 요즘 방식 |
|---|---|
| `$('.btn').click(fn)` | `$('.btn').on('click', fn)` |
| `$('.item').dblclick(fn)` | `$('.item').on('dblclick', fn)` |
| `$('input').focus(fn)` | `$('input').on('focus', fn)` |
| `$('input').blur(fn)` | `$('input').on('blur', fn)` |
| `$('input').keyup(fn)` | `$('input').on('keyup', fn)` |
| `$('select').change(fn)` | `$('select').on('change', fn)` |
| `$('form').submit(fn)` | `$('form').on('submit', fn)` |

```javascript
// 옛날 코드에서는 이렇게 보인다
$('#country').change(function () {
    console.log($(this).val());
});

// 지금 새로 쓴다면 이렇게
$('#country').on('change', function () {
    console.log($(this).val());
});
```

`.hover()`는 마우스 진입/이탈 두 개를 한 번에 다는 단축 메소드로, 옛 코드에 특히 자주 보입니다.

```javascript
// 옛날 코드
$('#hover-demo').hover(
    function () { $(this).addClass('highlight'); },    // 마우스 올릴 때
    function () { $(this).removeClass('highlight'); }  // 마우스 벗어날 때
);

// on()으로 쓰면
$('#hover-demo').on('mouseenter', function () {
    $(this).addClass('highlight');
});
$('#hover-demo').on('mouseleave', function () {
    $(this).removeClass('highlight');
});
```

> 더 옛날 코드에서는 `.bind()` / `.delegate()`도 보입니다. jQuery 3.0에서 deprecated 되었고,
> 지금은 전부 `.on()` 하나로 대체됩니다.

### 4. 이벤트 위임 (Event Delegation) ⭐

**문제 상황**: 이벤트를 등록하는 시점에 화면에 없던 요소에는 이벤트가 걸리지 않습니다.

```javascript
// ❌ 지금 존재하는 li에만 이벤트가 걸린다
$('#todoList li').on('click', function () {
    $(this).toggleClass('done');
});

// 나중에 추가한 항목은 클릭해도 아무 반응이 없다
$('#todoList').append('<li>새 할 일</li>');
```

**해결**: 계속 존재하는 **부모**에 이벤트를 걸고, 실제 대상은 **자식 선택자**로 지정합니다.

```javascript
// ✅ $(부모).on('이벤트', '자식선택자', 함수)
$('#todoList').on('click', 'li', function () {
    $(this).toggleClass('done');     // $(this)는 클릭된 li
});

// 이제 나중에 추가해도 잘 동작한다
$('#todoList').append('<li>새 할 일</li>');
```

**왜 되나?** 클릭은 `li` → `ul` → `body` 순서로 **버블링**(5장 5.9)되므로, 부모인 `#todoList`에서
"방금 클릭된 게 `li`였나?"를 확인할 수 있기 때문입니다. 5장에서 배운 순수 JS 이벤트 위임(5.10)과 원리가 같습니다.

```javascript
// Vanilla JS (5.10) - e.target을 직접 확인해야 한다
document.getElementById('todoList').addEventListener('click', function (e) {
    if (e.target.tagName === 'LI') {
        e.target.classList.toggle('done');
    }
});

// jQuery - 자식 선택자를 인자로 넘기면 그 확인을 대신 해 준다
$('#todoList').on('click', 'li', function () {
    $(this).toggleClass('done');
});
```

삭제 버튼처럼 클릭한 요소와 처리할 요소가 다를 때는 `closest()`로 올라가면 됩니다.

```javascript
$('#todoList').on('click', '.delete-btn', function () {
    $(this).closest('li').remove();   // 버튼이 속한 li를 통째로 삭제
});
```

**이벤트 위임의 장점**
1. 동적으로 추가된 요소에도 자동으로 적용된다
2. 항목이 100개여도 이벤트 핸들러는 **1개** (메모리 절약)

---

## 📚 7.10 효과와 애니메이션

### 강의 포인트
- jQuery는 애니메이션을 메소드 한 줄로 제공한다
- 속도 인자: `'slow'`(600ms) / `'fast'`(200ms) / 숫자(밀리초)
- 콜백은 "애니메이션이 끝난 뒤" 실행된다
- 단순한 효과라면 CSS transition이 더 낫다

### 1. show / hide / toggle

```javascript
$('#demo-box').hide();          // 즉시 숨김 (display: none)
$('#demo-box').show('slow');    // 600ms 동안 서서히 나타남
$('#demo-box').toggle(400);     // 숨겨져 있으면 보이고, 보이면 숨김
```

### 2. fadeIn / fadeOut - 투명도

```javascript
$('#msg').fadeIn(300);          // 서서히 나타남
$('#msg').fadeOut('fast');      // 서서히 사라짐
$('#msg').fadeToggle();         // 토글
$('#msg').fadeTo(300, 0.5);     // 투명도 0.5까지만 (자리는 유지)
```

### 3. slideUp / slideDown - 높이

```javascript
$('#menu').slideDown(300);      // 위에서 아래로 펼쳐짐
$('#menu').slideUp();           // 접힘
$('#menu').slideToggle('slow'); // 아코디언 메뉴에 자주 사용
```

### 4. animate() - CSS 값을 직접 애니메이션

```javascript
$('#demo-box').animate({
    width: '300px',
    opacity: 0.5,
    marginLeft: '50px'          // CSS 속성명은 camelCase로 (margin-left ❌)
}, 500);
```

> ⚠️ `animate()`는 **숫자로 표현되는 값**만 다룰 수 있습니다. `background-color` 같은 색상은
> 기본 jQuery로는 애니메이션되지 않습니다 (CSS transition이나 별도 플러그인이 필요).

### 5. 콜백과 체이닝

```javascript
// 콜백 - 애니메이션이 끝난 뒤 실행된다
$('#demo-box').fadeOut(300, function () {
    $(this).text('내용을 교체했습니다').fadeIn(300);
});

// 체이닝 - 효과는 큐에 쌓여 순서대로 실행된다
$('#demo-box')
    .slideUp(300)
    .slideDown(300)
    .fadeTo(200, 0.5);

// stop() - 진행 중인 애니메이션 중단 (호버를 빠르게 반복할 때 밀리는 현상 방지)
$('#demo-box').stop().fadeIn(200);
```

> 💡 **CSS transition과 어떻게 고르나?** 호버 시 색·크기 변화처럼 단순한 상태 전환은 **CSS transition**(2장 2.10)이
> 성능도 코드도 유리하고, 순서대로 이어지는 동작이나 "끝난 뒤 무언가 하기"(콜백)가 필요하면 jQuery 효과가 편합니다.

---

## 📚 7.11 AJAX - 서버와 데이터 주고받기

> ⚠️ **먼저 알아둘 것**
> 이 절에서는 **"페이지를 새로고침하지 않고 서버에 요청해서 데이터를 받아온다"** 정도로만 이해하면 됩니다.
> HTTP 메서드(GET/POST), 상태 코드(200/404), CORS 같은 내용은 **바로 다음 장인
> [8장 HTTP 통신](../ch8_HTTP통신/강의노트_8장_HTTP통신.md)**에서 제대로 배웁니다. 지금은 문법에만 집중하세요.

### 강의 포인트
- AJAX = 화면 전체를 다시 그리지 않고 필요한 데이터만 받아오는 방식
- `$.ajax()`가 원형이고, `$.get()` / `$.post()`는 자주 쓰는 형태의 단축 버전
- 응답 처리는 `success`/`error` 옵션 또는 `.done()`/`.fail()` 체이닝
- 새로 짜는 코드는 `fetch`(6장), jQuery AJAX는 옛 코드를 읽기 위해

### 1. $.ajax() - 원형

```javascript
$.ajax({
    url: 'https://jsonplaceholder.typicode.com/posts/1',
    method: 'GET',              // 'POST', 'PUT', 'DELETE'도 가능
    dataType: 'json',           // 응답을 JSON으로 파싱해서 넘겨줌
    success: function (data) {  // 요청이 성공했을 때
        console.log('제목:', data.title);
    },
    error: function (xhr, status, error) {   // 실패했을 때
        console.log('에러:', error);
    }
});
```

### 2. $.get() / $.post() - 단축 버전

```javascript
// GET - 데이터 가져오기
$.get('https://jsonplaceholder.typicode.com/posts/1', function (data) {
    console.log(data.title);
});

// POST - 데이터 보내기 (두 번째 인자가 보낼 데이터)
$.post('https://jsonplaceholder.typicode.com/posts', {
    title: '새 게시글',
    body: '게시글 내용입니다.',
    userId: 1
}, function (response) {
    console.log('생성된 id:', response.id);
});
```

### 3. done() / fail() / always() - 체이닝 방식

`$.ajax()`, `$.get()`, `$.post()`는 모두 요청 객체를 **반환**하므로, 콜백을 옵션으로 넣는 대신
Promise(6장 6.4)처럼 이어 붙일 수 있습니다.

```javascript
$.get('https://jsonplaceholder.typicode.com/posts/1')
    .done(function (data) {           // 성공했을 때
        $('#ajax-result').text(data.title);
    })
    .fail(function () {               // 실패했을 때
        $('#ajax-result').text('불러오기에 실패했습니다.');
    })
    .always(function () {             // 성공이든 실패든 마지막에
        $('#loading').hide();
    });
```

| 방식 | 언제 쓰나 |
|---|---|
| `success` / `error` 옵션 | 옛 코드에서 가장 많이 보이는 형태 |
| `.done()` / `.fail()` / `.always()` | 콜백이 여러 개거나 요청을 함수로 분리할 때 읽기 좋음 |

### 4. fetch와 비교 (6장에서 배운 것)

```javascript
// 요즘 방식 - fetch (6장 6.9). 브라우저 기본 기능이라 라이브러리가 필요 없다
fetch('https://jsonplaceholder.typicode.com/posts/1')
    .then(function (response) { return response.json(); })
    .then(function (data) { console.log(data.title); });

// 옛 코드 - jQuery AJAX. JSON 파싱까지 알아서 해 준다
$.get('https://jsonplaceholder.typicode.com/posts/1', function (data) {
    console.log(data.title);
});
```

> **정리**: 새로 만드는 프로젝트는 `fetch`(또는 axios)를 쓰고, `$.ajax`는 **기존 코드를 읽고 고치기 위해** 배웁니다.
> 이미 jQuery가 들어가 있는 프로젝트라면 `$.ajax`를 그대로 쓰는 것도 괜찮습니다.

---

## 🎯 Vanilla JS vs jQuery 비교

### 강의 포인트
- jQuery가 얼마나 간결한지 체감시키기
- 하지만 최신 Vanilla JS도 많이 개선됨을 언급

### 예제 1: 요소 선택
```javascript
// Vanilla JS
document.getElementById('box');
document.querySelector('.box');
document.querySelectorAll('.box');

// jQuery
$('#box');
$('.box');
$('.box');  // 유사배열(array-like)인 jQuery 객체 반환 (진짜 Array는 아님)
```

### 예제 2: 텍스트 변경
```javascript
// Vanilla JS
document.getElementById('title').textContent = '새 제목';

// jQuery
$('#title').text('새 제목');
```

### 예제 3: 이벤트 핸들링
```javascript
// Vanilla JS
document.querySelector('.btn').addEventListener('click', function() {
    alert('클릭!');
});

// jQuery
$('.btn').on('click', function() {
    alert('클릭!');
});
```

### 예제 4: 여러 요소에 스타일 적용
```javascript
// Vanilla JS
let boxes = document.querySelectorAll('.box');
boxes.forEach(function(box) {
    box.style.color = 'red';
});

// jQuery
$('.box').css('color', 'red');  // 한 줄!
```

### 예제 5: AJAX
```javascript
// Vanilla JS
fetch('https://api.example.com/data')
    .then(response => response.json())
    .then(data => console.log(data));

// jQuery
$.get('https://api.example.com/data', function(data) {
    console.log(data);
});
```

---

## 💡 실무 팁

### 1. 메소드 체이닝 활용
```javascript
// ❌ 비효율적
$('#box').css('color', 'red');
$('#box').addClass('active');
$('#box').fadeIn();

// ✅ 체이닝 사용
$('#box')
    .css('color', 'red')
    .addClass('active')
    .fadeIn();
```

### 2. 변수에 저장 (캐싱)
```javascript
// ❌ 매번 DOM 검색
$('#box').css('color', 'red');
$('#box').addClass('active');
$('#box').text('내용');

// ✅ 한번만 검색
let $box = $('#box');
$box.css('color', 'red');
$box.addClass('active');
$box.text('내용');

// 💡 jQuery 객체는 변수명 앞에 $를 붙이는 관례
```

### 3. 존재 여부 확인
```javascript
// 요소가 있는지 확인
if ($('#box').length > 0) {
    $('#box').css('color', 'red');
}

// 더 간단하게
if ($('#box').length) {
    $('#box').css('color', 'red');
}
```

---

## 📝 자주하는 실수

### 실수 1: jQuery 로드 전에 사용
```html
❌ <script>
    $('#title').text('안녕');  // jQuery가 아직 로드 안됨!
</script>
<script src="jquery.js"></script>

✅ <script src="jquery.js"></script>
<script>
    $(function() {
        $('#title').text('안녕');
    });
</script>
```

### 실수 2: $(document).ready() 없이 사용
```javascript
❌ $('#title').text('안녕');  // DOM이 아직 준비 안됨!

✅ $(function() {
    $('#title').text('안녕');  // 안전!
});
```

### 실수 3: 선택자 오타
```javascript
❌ $('#titel').text('안녕');  // title 오타!
❌ $('.bxo').css('color', 'red');  // box 오타!

✅ $('#title').text('안녕');
✅ $('.box').css('color', 'red');
```

---

## 🎯 강의 진행 팁

### 1교시: jQuery 소개 (1시간)
- jQuery란?
- CDN 설정
- $ 기호
- $(document).ready()
- **실습**: `part01_jQuery소개와기본사용법.html`

### 2교시: 선택자 (1.5시간)
- 기본 선택자
- 필터 선택자
- **실습**: `part02_선택자와DOM조작.html` — 선택자 테스트

### 3교시: DOM 조작 (2시간)
- text(), html(), val()
- append(), remove()
- attr(), addClass()
- **실습**: `part02_선택자와DOM조작.html` — 할 일 목록 만들기

### 4교시: 이벤트와 효과 (1.5시간)
- on() / off(), $(this), preventDefault()
- 옛날 shorthand 읽기 (click, change, hover)
- 이벤트 위임 (동적 요소)
- show/hide, fade, slide, animate
- **실습**: `part03_이벤트와AJAX.html` — 이벤트·폼 이벤트 데모

### 5교시: AJAX와 종합 실습 (1.5시간)
- $.ajax / $.get / $.post, .done().fail()
- fetch와의 차이 (6장 복습)
- **실습**: `part03_이벤트와AJAX.html` — 공개 API 호출
- 디버깅 연습

---

## 🧪 실습 파일

소스 폴더 `javascript_basic/ch7_jQuery/`에서 직접 열어보며 실습하세요.
- `part01_jQuery소개와기본사용법.html` — 7.1~7.5 (CDN 로드, `$` 기호, ready, 기본 선택자, hide/show/toggle 맛보기)
- `part02_선택자와DOM조작.html` — 7.5~7.8 (선택자 총정리, 계층 선택자, text/html/val, 요소 추가·삭제, 속성 조작)
- `part03_이벤트와AJAX.html` — 7.9~7.11 (이벤트, on/off, 폼 이벤트, $.ajax/$.get/$.post로 공개 API 호출)

> 💡 실습 파일은 학습 편의를 위해 옛날 shorthand(`.click()`, `.change()` 등)로 쓰인 부분이 있습니다.
> 7.9에서 배운 대로 **읽을 때는 그대로 이해하고, 새로 쓸 때는 `.on()`으로** 바꿔 써 보세요.

**7장 jQuery를 완료했습니다! 💎**
