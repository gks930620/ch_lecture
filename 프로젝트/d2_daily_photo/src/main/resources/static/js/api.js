// ============================================================
// 공통 API 유틸 — 토큰 보관, 헤더 첨부, Access 만료 시 Refresh 재발급
// (spring_csr_jwt_access_refresh 강의의 토큰 처리 방식: 토큰을 JSON으로 받아
//  localStorage에 보관하고, 요청마다 Authorization: Bearer 헤더로 첨부한다)
// ============================================================

// ----- 토큰 보관 -----
function saveTokens(accessToken, refreshToken) {
    localStorage.setItem('access_token', accessToken);
    localStorage.setItem('refresh_token', refreshToken);
}
function getAccessToken() { return localStorage.getItem('access_token'); }
function getRefreshToken() { return localStorage.getItem('refresh_token'); }
function clearTokens() {
    localStorage.removeItem('access_token');
    localStorage.removeItem('refresh_token');
}

// 로그인 안 했으면 로그인 페이지로 보낸다 (각 페이지 시작 시 호출)
function requireLogin() {
    if (!getAccessToken()) {
        location.href = 'login.html';
    }
}

// ----- 인증이 필요한 API 호출 공통 함수 -----
// 1) Access Token을 Authorization 헤더에 붙여 요청
// 2) 401(Access 만료)이면 → Refresh Token으로 재발급 시도 → 성공하면 원래 요청 1회 재시도
// 3) 재발급도 실패(Refresh 만료·폐기)하면 → 토큰 지우고 로그인 페이지로
// options.headers에는 객체 대신 "객체를 돌려주는 함수"도 넣을 수 있다 — 보낼 때마다 다시 계산되므로
// 재발급 뒤 재시도할 때도 최신 값이 실린다 (로그아웃의 RefreshToken 헤더 참고)
async function apiFetch(url, options = {}) {
    const doFetch = () => {
        const extra = typeof options.headers === 'function' ? options.headers() : options.headers;
        const headers = { ...(extra || {}) };
        headers['Authorization'] = 'Bearer ' + getAccessToken();
        // 주의: FormData(파일 업로드)일 때 Content-Type을 직접 지정하면 안 된다.
        // 브라우저가 boundary를 포함해 자동으로 넣어야 하기 때문.
        return fetch(url, { ...options, headers });
    };

    let response = await doFetch();

    if (response.status === 401) {
        const ok = await reissueOnce();
        if (!ok) {
            // 여러 요청이 함께 실패해도 안내는 한 번만 (먼저 온 요청이 토큰을 지웠으면 건너뛴다)
            if (getRefreshToken() !== null || getAccessToken() !== null) {
                clearTokens();
                alert('로그인이 만료되었습니다. 다시 로그인해주세요.');
                location.href = 'login.html';
            }
            return response;  // redirect 전 안전장치
        }
        response = await doFetch();  // 새 Access Token으로 딱 한 번 재시도
    }

    return response;
}

// 재발급을 "한 번만" 실행하고, 동시에 부른 요청들은 그 결과를 함께 기다린다.
// 페이지를 열 때 API 두 개가 동시에 나가면 둘 다 401을 받는다. 이때 각자 재발급하면
// Refresh Token은 한 번 쓰면 폐기되므로(Rotation) 늦은 쪽이 실패하고, 멀쩡한 사용자가 로그아웃된다.
let reissuePromise = null;
function reissueOnce() {
    if (!reissuePromise) {
        reissuePromise = tryReissue().finally(() => { reissuePromise = null; });
    }
    return reissuePromise;
}

// Refresh Token으로 Access/Refresh 재발급 (강의의 /api/refresh/reissue + Rotation 방식)
async function tryReissue() {
    const refreshToken = getRefreshToken();
    if (!refreshToken) return false;

    const response = await fetch('/api/refresh/reissue', {
        method: 'POST',
        headers: { 'Authorization': 'Bearer ' + refreshToken }  // refresh도 Authorization 헤더로
    });

    if (!response.ok) {
        // 다른 탭이 먼저 재발급했다면 localStorage에 이미 새 토큰이 있다 → 그 토큰으로 재시도하면 된다
        const current = getRefreshToken();
        return current !== null && current !== refreshToken;
    }

    const data = await response.json();
    saveTokens(data.access_token, data.refresh_token);  // Rotation: 둘 다 새것으로 교체
    return true;
}

// 에러 응답({code, message})에서 메시지를 꺼낸다 — 형식이 통일돼 있어 이 한 곳이면 된다.
async function extractErrorMessage(response) {
    try {
        const data = await response.json();
        return data.message || '오류가 발생했습니다.';
    } catch (e) {
        return '오류가 발생했습니다. (' + response.status + ')';
    }
}

// ----- 화면 공통 -----

// 사용자 입력(문구·댓글)을 HTML에 넣기 전 이스케이프 — <script> 주입(XSS) 방지
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// "2026-09-05T12:34:56" → "2026-09-05 12:34"
function formatDate(isoString) {
    if (!isoString) return '';
    return isoString.substring(0, 16).replace('T', ' ');
}

// 상단 바에 로그인한 사용자 이름 표시 + 로그아웃 처리
async function initTopbar() {
    const response = await apiFetch('/api/my/info');
    if (response.ok) {
        const info = await response.json();
        const badge = document.getElementById('usernameBadge');
        if (badge) badge.textContent = info.username + ' 님';
    }

    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', async () => {
            // 서버의 Refresh Token 폐기 (실패해도 로컬 토큰은 지우고 나간다)
            try {
                await apiFetch('/api/logout', {
                    method: 'POST',
                    // 함수로 넘긴다: 도중에 재발급되면 옛 토큰이 아니라 새 Refresh Token을 폐기해야 하기 때문
                    headers: () => ({ 'RefreshToken': getRefreshToken() })
                });
            } catch (e) { /* 무시 */ }
            clearTokens();
            location.href = 'login.html';
        });
    }
}
