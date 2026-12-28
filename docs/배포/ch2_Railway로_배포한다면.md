---
layout: default
title: ch2 Railway로 배포한다면
description: Railway 하나로 끝내는 가장 간단한 구성과 단계별 이유, 자주 막히는 문제
---

{% raw %}
# ch2 Railway로 배포한다면

> 이 문서는 "Railway에 올린다면 이렇게 한다"는 **설명**입니다.
> `spring_csr_final`이 아래 환경변수 구성(운영 프로파일, Supabase 끔, 소셜 키는 `none`)으로 뜨는 것은 로컬에서 확인했지만,
> 실제 Railway에 올려 본 기록은 아닙니다. 화면 이름이나 요금은 바뀔 수 있으니 [공식 문서](https://docs.railway.com/)를 함께 보세요.

## 1. 전체 그림

가장 단순한 구성은 이렇습니다. 필요한 외부 서비스는 **GitHub와 Railway 둘뿐**입니다.

```
[내 컴퓨터] ──git push──▶ [GitHub] ──자동 감지──▶ [Railway]
                                                  ├─ 앱   (Dockerfile로 빌드)
                                                  │   └─ 볼륨 /app/uploads (업로드 파일)
                                                  └─ MySQL
                                                       ▲
[사용자 브라우저] ──HTTPS──▶ [Railway 프록시] ──HTTP──▶ 앱 ─┘
```

카카오·구글 로그인과 Supabase는 **일부러 뺐습니다.** 처음부터 전부 넣으면 실패했을 때 어디가 문제인지 찾기 어렵습니다.
먼저 "가입, 로그인, 글쓰기"가 되는 상태를 만들고 하나씩 붙이는 것이 좋습니다.

---

## 2. 순서와 이유

### 1단계. MySQL을 먼저 만든다
프로젝트를 만들고 **Database → MySQL**을 추가합니다.

**왜 먼저?** 앱의 환경변수가 `${{MySQL.MYSQLHOST}}`처럼 MySQL 서비스의 값을 참조합니다. 참조할 대상이 먼저 있어야 합니다.

### 2단계. 앱 서비스를 만들고 저장소를 연결한다
빈 서비스를 만든 뒤 **Settings → Root Directory**를 `spring_csr_final`로 지정하고 GitHub 저장소를 연결합니다.

**왜 Root Directory를 지정하나?** 이 저장소에는 여러 프로젝트가 함께 들어 있고(모노레포), `Dockerfile`은 `spring_csr_final/` 안에 있습니다. 지정하지 않으면 Railway가 `Dockerfile`을 찾지 못합니다.

### 3단계. 환경변수를 넣는다
앱 서비스의 **Variables**에 입력합니다.

| 변수 | 값 | 설명 |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:mariadb://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?allowPublicKeyRetrieval=true&useSSL=false` | 같은 Railway 프로젝트 안의 DB 주소 |
| `SPRING_DATASOURCE_USERNAME` | `${{MySQL.MYSQLUSER}}` | |
| `SPRING_DATASOURCE_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` | |
| `JWT_SECRET_KEY` | 32자 이상의 **무작위** 문자열 | 로컬에서 쓰던 값을 재사용하지 않는다 |
| `SUPABASE_ENABLED` | `false` | 업로드 파일을 외부 저장소 대신 디스크에 저장 |
| `KAKAO_CLIENT_ID`, `KAKAO_CLIENT_SECRET`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | `none` | 자리만 채운다. 소셜 로그인 버튼은 동작하지 않는다 |

**왜 `jdbc:mariadb`인가?** 이 프로젝트에는 MariaDB 드라이버만 들어 있고, 이 드라이버로 MySQL에도 접속할 수 있습니다.

**무작위 키는 어떻게 만드나?** PowerShell에서 아래를 실행합니다.

```powershell
$b = New-Object byte[] 48; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

### 4단계. 볼륨을 붙인다
앱 서비스에 **Volume**을 추가하고 마운트 경로를 `/app/uploads`로 지정합니다.

**왜?** 재배포하면 컨테이너가 새로 만들어져 안의 파일이 사라집니다. 볼륨은 컨테이너 밖의 저장 공간이라 남습니다.
경로가 `/app/uploads`인 이유는 `application-prod.yml`의 `file.upload-dir`이 그 경로이기 때문입니다.

### 5단계. 도메인을 만든다
**Settings → Networking → Generate Domain**을 누르고, 포트를 물으면 `8080`을 입력합니다. `https://xxx.up.railway.app` 주소가 생깁니다.

HTTPS 인증서는 Railway가 처리합니다. 앱은 HTTPS를 몰라도 됩니다.

### 6단계. 확인한다

- [ ] `https://내주소/actuator/health` → `{"status":"UP"}`
- [ ] 회원가입 → 로그인
- [ ] 글쓰기에서 이미지 업로드
- [ ] **재배포한 뒤에도** 방금 쓴 글과 이미지가 남아 있는지

마지막 항목이 중요합니다. DB와 볼륨이 제대로 연결됐는지는 재배포해 봐야 알 수 있습니다.

운영 프로파일은 초기 데이터 SQL을 실행하지 않으므로 `user4 / 1234` 같은 테스트 계정은 없습니다. 직접 가입해야 합니다.

### 이후에는 push만 하면 된다
GitHub에 push하면 Railway가 감지해 다시 빌드하고 배포합니다.

---

## 3. 자주 막히는 문제

### 로그인하면 `Invalid CORS request` (403)
같은 사이트인데 왜 CORS 오류가 날까요?

```
브라우저 ──HTTPS──▶ Railway 프록시 ──HTTP──▶ 우리 서버
Origin: https://xxx.up.railway.app          "나는 http://xxx.up.railway.app 인데?"
```

브라우저는 POST 요청에 `Origin` 헤더를 붙입니다. 같은 사이트여도 붙입니다.
서버는 이 값을 자기 주소와 비교하는데, 프록시가 HTTP로 바꿔 전달했기 때문에 서버는 자기 주소를 `http://`로 알고 있습니다.
`https`와 `http`가 달라서 **다른 사이트의 요청으로 오해**하고 막는 것입니다.

해결은 `application-prod.yml`의 이 설정입니다. (이미 들어 있습니다)

```yaml
server:
  forward-headers-strategy: framework
```

프록시는 원래 주소를 `X-Forwarded-Proto: https` 같은 헤더로 알려 줍니다. 이 설정은 서버가 그 헤더를 읽어 원래 주소로 복원하게 합니다.

| 설정 | 로그인 요청 결과 (프록시 상황을 재현해 확인) |
|---|---|
| 없음 | `403 Invalid CORS request` |
| 있음 | 정상 처리 |

> 허용 목록(`CorsConfig`)에 도메인을 추가하는 방법도 있지만, 그건 프론트엔드가 **정말로 다른 주소**에 있을 때 필요한 설정입니다.

### `Could not resolve placeholder 'XXX'`
환경변수 `XXX`가 없습니다. Variables에서 이름의 오타까지 확인합니다.

### DB 연결 실패
- `${{MySQL.…}}`의 `MySQL`은 **서비스 이름**입니다. 이름을 바꿨다면 여기도 바꿔야 합니다.
- `${MYSQL_HOST}`처럼 중괄호가 하나면 값이 채워지지 않습니다. 다른 서비스의 값은 `${{서비스.변수}}`로 참조합니다.

### 빌드는 됐는데 접속이 안 된다
도메인의 포트가 `8080`인지 확인합니다. 앱이 듣고 있는 포트와 같아야 합니다.

### 메모리 부족으로 자꾸 재시작된다
Spring Boot는 메모리를 많이 쓰는 편이고, 무료 요금제는 메모리가 적습니다. 요금제별 한도는 [Railway 요금제 문서](https://docs.railway.com/pricing/plans)에서 확인하세요.

---

## 4. 그다음 단계

기본 구성이 동작하면 하나씩 추가합니다. 자세한 방법은 [Railway 배포 가이드](../spring_csr_final/배포/2.RAILWAY_배포_가이드.md)에 있습니다.

| 추가할 것 | 해야 할 일 |
|---|---|
| 카카오·구글 로그인 | 실제 키 입력, `APP_BASE_URL`에 배포 주소 입력, 각 콘솔에 Redirect URI 등록 |
| 외부 파일 저장소 (Supabase) | `SUPABASE_ENABLED`를 지우고 `SUPABASE_URL`, `SUPABASE_ANON_KEY` 입력 |
| 내 도메인 연결 | DNS에 CNAME 등록, `APP_BASE_URL`과 Redirect URI 변경 |

---

## 정리

- 가장 단순한 구성은 **앱 + MySQL + 볼륨**이다. 소셜 로그인과 외부 저장소는 나중에 붙인다.
- 순서가 있다: DB → 앱(Root Directory) → 환경변수 → 볼륨 → 도메인 → 확인.
- HTTPS 프록시 뒤에서는 `forward-headers-strategy`가 없으면 같은 사이트의 로그인도 막힌다.
- 제대로 됐는지는 **재배포한 뒤에도 데이터가 남는지**로 확인한다.

## 확인 문제

1. 환경변수에 `SUPABASE_ENABLED=false`만 넣고 볼륨은 붙이지 않았습니다. 배포 직후에는 이미지 업로드가 잘 됩니다. 언제, 어떤 문제가 생기나요?
2. 프론트엔드와 백엔드가 같은 주소인데도 `Invalid CORS request`가 난 이유를 설명해 보세요.

<details>
<summary>답 보기</summary>

1. 다음 재배포 때 컨테이너가 새로 만들어지면서 업로드한 이미지가 모두 사라집니다. DB에는 경로가 남아 있어 이미지가 깨져 보입니다.
2. 브라우저는 `https://` 주소를 `Origin`으로 보내지만, 프록시가 HTTP로 전달해서 서버는 자기 주소를 `http://`로 압니다. 두 값이 달라 다른 사이트의 요청으로 판단한 것입니다. `server.forward-headers-strategy: framework`로 해결합니다.

</details>
{% endraw %}
