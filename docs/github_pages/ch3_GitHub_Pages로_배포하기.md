---
layout: default
title: ch3_GitHub_Pages로_배포하기
description: HTML 한 장 만들기, GitHub Pages 설정, 내 사이트 접속 확인, 수정-커밋-푸시-반영 사이클 체험
---

# GitHub Pages로 배포하기 — 내 페이지가 인터넷에 뜬다

## 학습 목표
- 정적 사이트와 배포(deploy)가 무엇인지 설명할 수 있다.
- GitHub Pages 설정으로 저장소를 웹사이트로 공개할 수 있다.
- `https://아이디.github.io/저장소명/` 주소로 내 페이지에 접속할 수 있다.
- 수정 → 커밋 → 푸시 → 사이트 반영으로 이어지는 배포 사이클을 체험한다.

---

## 1. 배포란 무엇인가

지금까지 만든 파일은 GitHub에 **저장**되어 있을 뿐이다. 저장소 화면은 "파일 보관함"이라서, 남에게 링크를 보내면 소스 코드가 보일 뿐 **웹페이지로 보이지는 않는다.**

**배포(deploy)** 는 내가 만든 결과물을 실제 사용자가 접속할 수 있는 서버에 올려 **서비스 상태로 만드는 것**이다.

**GitHub Pages** 는 GitHub가 무료로 제공하는 배포 기능이다. 저장소에 들어 있는 HTML 파일을 그대로 웹사이트로 띄워 준다.

![GitHub Pages 배포 흐름]({{ '/github_pages/github_pages_images/github-pages-flow.svg' | relative_url }})

흐름은 이렇다.

1. 내 컴퓨터에서 파일을 만들고 커밋한다
2. `git push`로 GitHub 저장소에 올린다
3. GitHub Pages가 저장소 내용을 **자동으로 웹사이트로 만들어** 서버에 올린다
4. 전 세계 누구나 주소로 접속할 수 있다

> **정적 사이트(Static Site)** 란 미리 만들어 둔 파일을 그대로 보여주는 사이트다. 로그인·검색·댓글처럼 서버가 매번 계산해서 응답하는 기능은 **동적 사이트**의 영역이고, 그건 이후 Java/Spring 강의에서 배운다. 지금은 "미리 만들어 둔 페이지를 그대로 보여주는 것"부터 시작한다.

---

## 2. HTML 한 장 만들기

배포하려면 보여줄 페이지가 있어야 한다. `index.html` 파일을 만들자.

> **HTML은 이 강의에서 배우지 않는다.** 아래 코드는 그냥 **복사해서 붙여넣기만** 하면 된다.
> 태그 하나하나의 의미는 다음 커리큘럼인 [웹 프론트 기초(HTML/CSS)](../javascript_basic/) 강의에서 제대로 배운다.
> 지금 목표는 "이 파일이 인터넷에 어떻게 뜨는가"를 경험하는 것이다.

터미널에서 `my-first-site` 폴더로 이동한 뒤:

```text
cd ~/my-first-site
notepad index.html
```

"새 파일을 만들겠냐"는 창이 뜨면 예를 누르고, 아래 내용을 통째로 붙여넣은 뒤 저장한다.

```html
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>홍길동의 첫 페이지</title>
    <style>
        body {
            font-family: sans-serif;
            max-width: 640px;
            margin: 60px auto;
            padding: 0 20px;
            line-height: 1.7;
            color: #1f2937;
        }
        h1 { color: #b91c1c; }
        .card {
            border: 1px solid #d1d5db;
            border-radius: 12px;
            padding: 20px;
            background: #f8fafc;
        }
    </style>
</head>
<body>
    <h1>안녕하세요, 홍길동입니다</h1>
    <p>이 페이지는 제가 만든 첫 번째 웹페이지입니다.</p>

    <div class="card">
        <h2>지금까지 배운 것</h2>
        <ul>
            <li>Git으로 버전 기록하기</li>
            <li>GitHub에 저장소 올리기</li>
            <li>GitHub Pages로 배포하기</li>
        </ul>
    </div>

    <p>앞으로 공부하며 이 페이지를 계속 고쳐 나갈 예정입니다.</p>
</body>
</html>
```

- `홍길동` 부분은 본인 이름으로 바꾸자
- **파일 이름은 반드시 `index.html`** 이어야 한다. Pages는 주소로 접속했을 때 `index.html`을 대표 페이지로 보여준다

> 메모장으로 저장할 때 파일 형식이 `.txt`로 붙지 않게 주의하자. `notepad index.html`로 열었다면 그대로 저장하면 된다.

### 2.1 브라우저에서 먼저 확인
배포 전에 내 컴퓨터에서 확인할 수 있다. 파일 탐색기에서 `index.html`을 더블클릭하면 브라우저가 열리면서 페이지가 보인다.

주소창을 보면 `file:///C:/Users/.../index.html` 처럼 되어 있다. **내 컴퓨터 안의 파일**을 열었다는 뜻이라, 이 주소는 남에게 보내도 열리지 않는다. 이것을 인터넷 주소로 바꾸는 것이 바로 배포다.

### 2.2 커밋하고 푸시
```text
git status
git add index.html
git commit -m "첫 페이지 index.html 추가"
git push
```

---

## 3. GitHub Pages 설정

이제 GitHub 웹사이트에서 배포를 켠다.

1. 브라우저에서 내 저장소로 접속: `https://github.com/아이디/my-first-site`
2. 상단 메뉴에서 **`Settings`** 클릭
3. 왼쪽 사이드바에서 **`Pages`** 클릭

(화면: 저장소 > Settings > Pages)

4. `Build and deployment` 영역에서

| 항목 | 선택값 |
|---|---|
| Source | `Deploy from a branch` |
| Branch | `main` / 폴더는 `/ (root)` |

5. **`Save`** 클릭

(화면: Settings > Pages > Branch 선택과 Save 버튼)

저장하면 상단에 "Your site is live at ..." 또는 "Your site is being built..." 메시지가 나타난다.

> **처음 배포는 1~3분 정도 걸린다.** 바로 접속하면 404 화면이 나올 수 있으니, 잠시 기다렸다가 새로고침하자. 저장소 상단 `Actions` 탭에 들어가면 배포 작업이 진행 중인 것을 확인할 수 있다.

---

## 4. 내 사이트 접속하기

주소 규칙은 이렇다.

```text
https://아이디.github.io/저장소명/
```

아이디가 `hong-gildong`, 저장소명이 `my-first-site`라면:

```text
https://hong-gildong.github.io/my-first-site/
```

브라우저 주소창에 입력해 보자. 조금 전에 만든 페이지가 뜬다.

**축하한다. 방금 첫 배포를 끝냈다.** 이 주소는 내 컴퓨터를 꺼도 살아 있고, 친구에게 보내면 그대로 열린다. 휴대폰으로도 접속해 보자.

> **404 페이지가 뜬다면 확인할 것**
> - 아직 빌드 중일 수 있다 → 2~3분 기다린 뒤 새로고침
> - 파일 이름이 `index.html`이 맞는가 (`Index.html`, `index.html.txt` 아님)
> - `git push`가 실제로 됐는가 → GitHub 저장소 화면에 `index.html`이 보이는지 확인
> - Settings > Pages에서 Branch가 `main` / `/ (root)`로 저장됐는가
> - 주소 끝에 저장소명과 슬래시(`/`)를 빠뜨리지 않았는가

---

## 5. 수정 → 반영 사이클 체험하기

배포는 한 번 하고 끝이 아니다. **고칠 때마다 자동으로 다시 배포되는 흐름**이 진짜 핵심이다.

### 5.1 페이지 고치기
```text
notepad index.html
```

`<body>` 안에 아무 문장이나 한 줄 추가해 보자.

```html
    <p>이 문장은 나중에 추가한 내용입니다. 배포가 다시 되는지 확인해 봅니다.</p>
```

저장하고 브라우저에서 로컬 파일을 새로고침하면 바뀐 것이 보인다. 하지만 **인터넷 주소로 접속하면 아직 예전 내용**이다. 아직 GitHub에 올리지 않았기 때문이다.

### 5.2 커밋하고 푸시
```text
git add index.html
git commit -m "소개 문장 한 줄 추가"
git push
```

### 5.3 반영 확인
1~2분 뒤 `https://아이디.github.io/저장소명/` 를 **새로고침**한다. 방금 추가한 문장이 인터넷에 반영되어 있다.

```text
파일 수정 → git add → git commit → git push → (자동 빌드) → 사이트 반영
```

이 사이클이 이 강의에서 얻어 갈 가장 중요한 감각이다. 앞으로 Java든 Spring이든 무엇을 만들든, **"내가 만든 것을 사용자가 볼 수 있는 곳까지 보내는 흐름"** 은 늘 이 모양이다.

> 변경사항이 반영되지 않아 보인다면 브라우저 캐시 때문일 수 있다. `Ctrl + F5`로 강력 새로고침을 해 보자.

---

## 6. 지금 보고 있는 이 사이트도 마찬가지다

한 가지 더 알아두면 재미있는 사실이 있다.

**지금 읽고 있는 이 강의 사이트 자체가 GitHub Pages로 배포되어 있다.**

- 강의 문서는 전부 마크다운(`.md`) 파일로 작성되어 GitHub 저장소에 들어 있다 (ch2에서 배운 그 마크다운이다)
- 저장소에 `push`하면 GitHub Pages가 마크다운을 HTML로 변환해 사이트로 만들어 준다
- 강의 내용을 수정하면 방금 여러분이 체험한 것과 **똑같은 사이클**로 이 사이트가 갱신된다

여러분이 방금 만든 페이지와 이 강의 사이트는 규모만 다를 뿐 **원리가 완전히 같다.** 0단계 워밍업의 목표는 여기까지다 — 개발이 무엇인지 배우기 전에, 개발의 결과물이 세상에 나가는 길을 먼저 걸어 본 것이다.

---

## 정리
- **배포**는 만든 결과물을 사용자가 접속할 수 있는 상태로 올리는 일이다.
- GitHub Pages는 저장소의 `index.html`을 그대로 웹사이트로 띄워 주는 무료 배포 기능이다.
- 주소 규칙은 `https://아이디.github.io/저장소명/` 이다.
- **수정 → add → commit → push → 자동 반영**, 이 사이클이 배포의 본질이다.

---

## 확인 문제

1. GitHub 저장소에 파일을 push한 것과, 그 파일이 GitHub Pages로 배포된 것은 어떻게 다른가?
2. 아이디가 `codehong`, 저장소명이 `my-portfolio`일 때 배포된 사이트 주소를 쓰시오.
3. 로컬에서 `index.html`을 수정했는데 인터넷 주소로 접속하면 예전 화면이 그대로다. 어떤 단계를 확인해야 하는가? (두 가지 이상)

---

## 다음 단계

이제 커리큘럼 1단계로 넘어간다.

- [Java 기초](../java_basic/) — 프로그래밍 문법의 시작
- [웹 프론트 기초 (HTML/CSS/JavaScript)](../javascript_basic/) — 오늘 복붙했던 HTML을 제대로 배우는 곳

이전 챕터: [ch2 GitHub 시작하기](ch2_GitHub시작하기.md)
