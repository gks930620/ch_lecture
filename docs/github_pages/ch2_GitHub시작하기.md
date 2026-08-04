---
layout: default
title: ch2_GitHub시작하기
description: GitHub 가입, 원격 저장소 생성, 로컬 저장소와 연결(remote/push/pull), README.md와 마크다운 기초
---

# GitHub 시작하기 — 내 저장소를 인터넷에 두기

## 학습 목표
- GitHub가 무엇이고 Git과 어떻게 다른지 설명할 수 있다.
- GitHub 계정을 만들고 원격 저장소(Repository)를 생성할 수 있다.
- 로컬 저장소와 원격 저장소를 연결하고 `push` / `pull` 할 수 있다.
- 마크다운 문법으로 `README.md`를 작성할 수 있다.

---

## 1. Git과 GitHub는 다르다

입문자가 가장 많이 헷갈리는 부분이다. 한 문장으로 정리하면 이렇다.

| | Git | GitHub |
|---|---|---|
| 정체 | 내 컴퓨터에 설치하는 **프로그램** | 인터넷에 있는 **웹 서비스** |
| 하는 일 | 버전 이력을 기록 | 그 이력을 **온라인에 보관·공유** |
| 비유 | 워드(문서 편집기) | 구글 드라이브(문서 보관·공유) |

ch1에서 만든 커밋들은 **전부 내 컴퓨터 안에만** 있다. 노트북이 고장 나면 함께 사라지고, 다른 사람에게 보여줄 수도 없다. 그래서 GitHub 같은 **원격 저장소**에 올려둔다.

```text
[내 컴퓨터]                        [GitHub]
로컬 저장소  ── git push ──▶   원격 저장소
            ◀── git pull ──
```

- **push(푸시)**: 내 커밋을 GitHub로 올려보내기
- **pull(풀)**: GitHub의 변경사항을 내 컴퓨터로 받아오기

> GitHub는 개발자에게 이력서 역할도 한다. 내가 만든 것들이 쌓이는 공간이니, 지금 만드는 계정을 앞으로도 계속 쓴다고 생각하고 아이디를 정하자.

---

## 2. GitHub 가입

1. [github.com](https://github.com) 접속 후 `Sign up` 클릭
2. 이메일 → 비밀번호 → **Username(아이디)** 순서로 입력
3. 이메일로 온 인증 코드를 입력해 가입 완료

(화면: github.com 회원가입 폼)

### Username 정하기 — 신중하게
이 아이디는 앞으로 만들 사이트 주소에 **그대로 들어간다.**

```text
https://아이디.github.io/저장소명/
```

예를 들어 아이디가 `hong-gildong`이면 주소는 `https://hong-gildong.github.io/...`가 된다. 남에게 보여줄 주소라는 점을 생각해서, 영문 소문자와 하이픈(`-`) 정도로 짧고 단정하게 정하자.

---

## 3. 원격 저장소 만들기

1. GitHub 로그인 후 우측 상단 `+` → `New repository` 클릭
2. 아래처럼 입력한다

(화면: New repository 생성 폼)

| 항목 | 입력값 | 설명 |
|---|---|---|
| Repository name | `my-first-site` | ch1에서 만든 폴더와 같은 이름으로 하면 헷갈리지 않는다 |
| Description | (비워도 됨) | 저장소 한 줄 설명 |
| Public / Private | **Public** | GitHub Pages로 무료 배포하려면 Public이 편하다 |
| Add a README file | **체크하지 않음** | 우리는 로컬 저장소를 올릴 것이므로 비워둔다 |
| .gitignore / license | 선택 안 함 | 지금은 필요 없다 |

3. `Create repository` 클릭

빈 저장소가 만들어지고, 안내 화면에 `https://github.com/아이디/my-first-site.git` 같은 주소가 보인다. 이 주소가 **원격 저장소 주소(URL)** 다. 다음 단계에서 쓴다.

> **Public이면 아무나 내 코드를 볼 수 있나요?** → 볼 수 있다. 그래서 비밀번호나 개인정보가 든 파일은 절대 올리지 않는다. 실습용 파일에는 문제될 게 없다.

---

## 4. 로컬 저장소와 연결하기

ch1에서 만든 `my-first-site` 폴더로 이동한 뒤 진행한다.

```text
cd ~/my-first-site
```

### 4.1 브랜치 이름을 main으로 맞추기
GitHub의 기본 브랜치 이름은 `main`이다. Git 버전에 따라 로컬은 `master`일 수 있으니 맞춰 준다.

```text
git branch -M main
```

> **브랜치가 뭔가요?** 작업 흐름의 갈래다. 지금은 "기본 흐름의 이름이 `main`이구나" 정도만 알면 된다. 협업에서 브랜치를 나눠 쓰는 방법은 이후 강의에서 배운다.

### 4.2 원격 저장소 등록 — git remote
```text
git remote add origin https://github.com/아이디/my-first-site.git
```

- `아이디` 부분은 **본인 GitHub 아이디로 바꿔서** 입력한다
- `origin`: 원격 저장소에 붙이는 별명이다. 관례적으로 `origin`을 쓴다

제대로 등록됐는지 확인:

```text
git remote -v
```

```text
origin  https://github.com/아이디/my-first-site.git (fetch)
origin  https://github.com/아이디/my-first-site.git (push)
```

### 4.3 첫 푸시 — git push
```text
git push -u origin main
```

- `origin`(GitHub)의 `main` 브랜치로 커밋을 올려보낸다
- `-u`: "앞으로 이 조합을 기본으로 기억해" 라는 옵션. **처음 한 번만** 붙이면 되고, 이후로는 `git push`만 쳐도 된다

### 4.4 인증 — 브라우저 로그인
처음 push하면 인증 창이 뜬다.

(화면: Git Credential Manager 로그인 창)

1. `Sign in with your browser` 버튼 클릭
2. 브라우저가 열리면서 GitHub 로그인 화면이 나온다 → 로그인
3. `Authorize` 버튼을 눌러 권한 허용
4. "인증이 완료되었습니다" 문구가 뜨면 브라우저를 닫는다

터미널로 돌아오면 push가 진행된다. **이 인증은 처음 한 번만** 하면 되고, 이후에는 자동으로 처리된다.

> 인증 창에서 GitHub **비밀번호를 그대로 입력하는 방식은 더 이상 지원되지 않는다.** 반드시 `Sign in with your browser`를 사용하자.

### 4.5 확인
브라우저에서 `https://github.com/아이디/my-first-site` 를 새로고침해 보자. ch1에서 만든 `memo.txt`와 커밋 메시지가 그대로 올라와 있다. **내 컴퓨터의 작업물이 인터넷에 올라간 첫 순간**이다.

---

## 5. README.md 작성하기 — 마크다운 맛보기

GitHub 저장소 첫 화면에는 `README.md` 파일의 내용이 자동으로 표시된다. 저장소의 표지이자 설명서다.

### 5.1 마크다운이란
`.md`는 **마크다운(Markdown)** 파일이다. 기호 몇 개로 서식을 표현하는 아주 간단한 문법이고, GitHub가 이를 예쁜 문서로 렌더링해 준다.

자주 쓰는 문법은 이 정도다.

```text
# 큰 제목
## 중간 제목
### 작은 제목

일반 문장이다. **굵게**, *기울임*으로 강조할 수 있다.

- 목록 1
- 목록 2
  - 들여쓴 하위 목록

1. 순서 있는 목록
2. 두 번째

[링크 텍스트](https://github.com)

`코드 한 조각`은 백틱으로 감싼다.

> 인용문은 꺾쇠로 시작한다.
```

- `#`의 개수가 제목의 크기를 결정한다 (`#`이 가장 큼)
- 목록의 `-`, 제목의 `#` 뒤에는 **반드시 공백 한 칸**을 넣어야 한다

> 지금 읽고 있는 이 강의 문서들도 전부 마크다운으로 작성되어 있다.

### 5.2 README.md 만들기
```text
notepad README.md
```

아래 내용을 붙여넣고 저장한다. (`홍길동` 자리는 본인 이름으로)

```text
# my-first-site

Git과 GitHub를 처음 배우면서 만든 연습 저장소입니다.

## 배운 것

- Git으로 버전 기록하기 (add, commit)
- GitHub 원격 저장소에 push 하기
- 마크다운으로 README 작성하기

## 만든 사람

- 홍길동
```

### 5.3 커밋하고 푸시
ch1에서 익힌 리듬 그대로다.

```text
git status
git add README.md
git commit -m "README 추가"
git push
```

> 4.3에서 `-u` 옵션을 붙였기 때문에 이제 `git push`만 쳐도 된다.

브라우저에서 저장소를 새로고침하면, 파일 목록 아래에 README 내용이 **서식이 적용된 문서로** 표시된다.

---

## 6. pull — GitHub의 변경사항 받아오기

GitHub 웹사이트에서도 파일을 직접 수정할 수 있다. 그렇게 하면 GitHub 쪽에만 새 커밋이 생기므로, 내 컴퓨터로 받아와야 한다.

1. GitHub 저장소에서 `README.md` 클릭
2. 연필 아이콘(Edit) 클릭 → 아무 줄이나 한 줄 추가
3. 아래 `Commit changes` 버튼 클릭

(화면: 저장소 > README.md > 연필 아이콘)

이제 터미널에서:

```text
git pull
```

방금 웹에서 한 수정이 내 컴퓨터 파일에도 반영된다.

> **작업 시작 전에는 `git pull`, 작업이 끝나면 `git push`.** 혼자 할 때는 와닿지 않지만, 여러 명이 같은 저장소를 쓸 때 이 습관이 충돌을 막아 준다.

---

## 정리
- **Git은 내 컴퓨터의 프로그램, GitHub는 인터넷의 보관소**다.
- 원격 저장소를 만들고 `git remote add origin <주소>`로 로컬과 연결한다.
- `git push`로 올리고 `git pull`로 받아온다. 인증은 브라우저 로그인으로 최초 1회만.
- `README.md`는 저장소의 표지다. 마크다운은 기호 몇 개로 서식을 만드는 간단한 문법이다.

---

## 확인 문제

1. Git과 GitHub의 차이를 각각 한 문장으로 설명하시오.
2. `git remote add origin https://github.com/아이디/my-first-site.git` 명령에서 `origin`은 무엇을 의미하는가?
3. 내 컴퓨터에서 `git commit`까지 마쳤는데 GitHub 저장소 화면에는 변경사항이 보이지 않는다. 무엇을 하지 않았기 때문인가?

이전 챕터: [ch1 Git 기초](ch1_Git기초.md)
다음 챕터: [ch3 GitHub Pages로 배포하기](ch3_GitHub_Pages로_배포하기.md)
