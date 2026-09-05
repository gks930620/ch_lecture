# B-3. 날씨 대시보드

도시 5개(서울/부산/제주/도쿄/뉴욕)의 현재 날씨를 보여주는 대시보드입니다.
fetch + async/await로 공개 API를 호출하고, 로딩/성공/실패 3가지 상태를 화면으로 처리합니다.
API 키 없이 동작하는 [Open-Meteo](https://open-meteo.com/)를 사용해서 파일만 열면 바로 됩니다.

## 여는 법

`index.html` 파일을 브라우저로 열면 바로 동작합니다. (서버 필요 없음, 인터넷 연결 필요)

## 수업에서 키 발급형 API(OpenWeatherMap)로 바꿔 실습하기

실무의 대부분 API는 **키(API Key)** 를 발급받아야 씁니다. 그 경험을 위해 이렇게 바꿔 보세요.

1. https://openweathermap.org/ 회원가입 → My API Keys에서 키 발급 (활성화까지 최대 몇 시간 걸릴 수 있음)
2. `app.js`의 URL을 다음으로 교체:
   ```js
   const url = 'https://api.openweathermap.org/data/2.5/weather'
       + `?lat=${city.lat}&lon=${city.lon}&appid=발급받은키&units=metric&lang=kr`;
   ```
3. 응답 형태가 다르므로 `renderWeather`에서 쓰는 필드도 바꿔야 합니다:
   - 기온: `data.main.temp` / 설명: `data.weather[0].description` / 아이콘 코드: `data.weather[0].icon`
4. 바꿔 보면 체감하게 되는 것: **API 키가 코드에 그대로 노출된다** → 나중에 배우는 "서버가 키를 숨겨야 하는 이유"의 예고편입니다.

## 스펙 문서

[구간별 미니 프로젝트 주제 — 구간 B](../../docs/프로젝트주제/index.md)
