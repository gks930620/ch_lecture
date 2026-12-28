// ============================================================
// B-3. 날씨 대시보드
//
// fetch + async/await로 공개 날씨 API(Open-Meteo)를 호출합니다.
// 핵심: 로딩 / 성공 / 실패 — 3가지 상태를 모두 화면으로 처리합니다.
//
// Open-Meteo는 API 키가 필요 없어서 파일만 열면 바로 동작합니다.
// (키 발급형 API로 바꾸는 실습은 README.md 참고)
// ============================================================

// ----- 고정 데이터: 도시 5개 (스펙에 정해진 도시) -----
// 위도/경도는 Open-Meteo에 넘겨줄 값입니다
const CITIES = [
    { name: '서울', lat: 37.5665, lon: 126.9780 },
    { name: '부산', lat: 35.1796, lon: 129.0756 },
    { name: '제주', lat: 33.4996, lon: 126.5312 },
    { name: '도쿄', lat: 35.6762, lon: 139.6503 },
    { name: '뉴욕', lat: 40.7128, lon: -74.0060 }
];

// 날씨 코드(WMO) → 아이콘과 설명
// Open-Meteo는 날씨를 숫자 코드로 알려주기 때문에 우리가 직접 바꿔야 합니다
const WEATHER_CODES = {
    0: { icon: '☀️', desc: '맑음' },
    1: { icon: '🌤️', desc: '대체로 맑음' },
    2: { icon: '⛅', desc: '구름 조금' },
    3: { icon: '☁️', desc: '흐림' },
    45: { icon: '🌫️', desc: '안개' },
    48: { icon: '🌫️', desc: '짙은 안개' },
    51: { icon: '🌦️', desc: '가랑비' },
    53: { icon: '🌦️', desc: '이슬비' },
    55: { icon: '🌧️', desc: '굵은 이슬비' },
    56: { icon: '🌧️', desc: '약한 어는 이슬비' },
    57: { icon: '🌧️', desc: '강한 어는 이슬비' },
    61: { icon: '🌧️', desc: '약한 비' },
    63: { icon: '🌧️', desc: '비' },
    65: { icon: '🌧️', desc: '강한 비' },
    66: { icon: '🌧️', desc: '약한 어는 비' },
    67: { icon: '🌧️', desc: '강한 어는 비' },
    71: { icon: '🌨️', desc: '약한 눈' },
    73: { icon: '🌨️', desc: '눈' },
    75: { icon: '❄️', desc: '강한 눈' },
    77: { icon: '🌨️', desc: '쌀알눈' },
    80: { icon: '🌦️', desc: '소나기' },
    81: { icon: '🌧️', desc: '소나기' },
    82: { icon: '⛈️', desc: '강한 소나기' },
    85: { icon: '🌨️', desc: '약한 소낙눈' },
    86: { icon: '❄️', desc: '강한 소낙눈' },
    95: { icon: '⛈️', desc: '뇌우' },
    96: { icon: '⛈️', desc: '뇌우(우박)' },
    99: { icon: '⛈️', desc: '강한 뇌우(우박)' }
};

// ----- 상태 -----
let currentCity = null; // 지금 선택된 도시 (재시도 버튼에서 사용)

// ----- DOM 요소 -----
const cityTabs = document.getElementById('cityTabs');
const weatherCard = document.getElementById('weatherCard');

// ============================================================
// 날씨 불러오기 (async/await)
// ============================================================

async function loadWeather(city) {
    currentCity = city;

    // 선택된 도시 버튼에 active 표시
    document.querySelectorAll('.city-btn').forEach(btn => {
        btn.classList.toggle('active', btn.textContent === city.name);
    });

    // [상태 1] 로딩: 응답을 기다리는 동안 보여줄 화면
    renderLoading(city);

    try {
        // 키 없이 쓸 수 있는 공개 API (current_weather=true → 현재 날씨 포함)
        const url = 'https://api.open-meteo.com/v1/forecast'
            + `?latitude=${city.lat}&longitude=${city.lon}&current_weather=true`;

        const response = await fetch(url);

        // fetch는 404, 500이어도 에러를 던지지 않으므로 직접 확인해야 합니다
        if (!response.ok) {
            throw new Error('서버 응답 오류: ' + response.status);
        }

        const data = await response.json();

        // 응답을 기다리는 동안 사용자가 다른 도시를 눌렀다면,
        // 이 응답은 이미 옛날 것이므로 화면에 그리지 않습니다
        if (currentCity !== city) return;

        // [상태 2] 성공: 받아온 데이터로 카드 그리기
        renderWeather(city, data.current_weather);

    } catch (error) {
        // 인터넷이 끊겼거나 서버가 응답하지 못한 경우 여기로 옵니다
        if (currentCity !== city) return;

        // [상태 3] 실패: 에러 메시지 + 재시도 버튼
        renderError(city, error);
    }
}

// ============================================================
// 화면 그리기 — 상태별 3가지
// ============================================================

// [상태 1] 로딩 화면
function renderLoading(city) {
    weatherCard.innerHTML = `
        <div class="loading-spinner"></div>
        <p class="loading-text">${city.name}의 날씨를 불러오는 중…</p>
    `;
}

// [상태 2] 성공 화면
function renderWeather(city, weather) {
    // 응답 형태: { temperature: 21.0, windspeed: 6.8, weathercode: 0, is_day: 1, ... }
    const info = WEATHER_CODES[weather.weathercode] || { icon: '❓', desc: '알 수 없음' };

    weatherCard.innerHTML = `
        <div class="weather-icon">${info.icon}</div>
        <div class="city-name">${city.name}</div>
        <div class="temperature">${weather.temperature}°C</div>
        <div class="weather-desc">${info.desc}</div>
        <div class="weather-extra">
            바람 ${weather.windspeed}km/h · ${weather.is_day === 1 ? '낮 🌞' : '밤 🌙'}
        </div>
    `;
}

// [상태 3] 실패 화면 (에러 메시지 + 재시도 버튼)
function renderError(city, error) {
    console.error('날씨 불러오기 실패:', error);

    weatherCard.innerHTML = `
        <div class="error-icon">😢</div>
        <p class="error-message">
            ${city.name}의 날씨를 불러오지 못했어요.<br>
            인터넷 연결을 확인해 주세요.
        </p>
        <button class="retry-btn" onclick="retry()">다시 시도</button>
    `;
}

// 재시도: 마지막에 선택했던 도시로 다시 요청
function retry() {
    if (currentCity) {
        loadWeather(currentCity);
    }
}

// ============================================================
// 시작: 도시 버튼 그리기
// ============================================================

CITIES.forEach(city => {
    const btn = document.createElement('button');
    btn.className = 'city-btn';
    btn.textContent = city.name;
    btn.addEventListener('click', () => loadWeather(city));
    cityTabs.appendChild(btn);
});
