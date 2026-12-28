// =====================================================================
// 공통 fetch 래퍼 (spring_csr_final 강의의 callApi/authFetch와 같은 흐름)
//
// 토큰은 httpOnly 쿠키에 있으므로 JS가 직접 헤더에 붙일 필요가 없다.
// (같은 서버(same-origin)로 보내는 요청에는 브라우저가 쿠키를 자동으로 실어 보낸다)
//
// 핵심 흐름: 요청 → 401 {code: "TOKEN_EXPIRED"} → POST /api/tokens/refresh → 원래 요청 재시도
// =====================================================================

// 토큰 재발급 시도. 성공하면 true (새 토큰이 쿠키로 다시 내려온다)
async function tryRefreshToken() {
    try {
        const response = await fetch('/api/tokens/refresh', { method: 'POST' });
        return response.ok;
    } catch (e) {
        return false;
    }
}

/**
 * API 호출 래퍼. 성공하면 파싱된 JSON을 return, 실패하면 {status, code, message}를 throw.
 *
 * 사용 예:
 *   const products = await apiFetch('/api/products');
 *   await apiFetch('/api/cart', { method: 'POST', body: { productId: 1, quantity: 2 } });
 *
 * ⚠️ 참고: 여러 요청이 "동시에" 401을 받으면 재발급도 중복 시도된다.
 *    Refresh Token은 한 번 쓰면 폐기(Rotation)되므로 두 번째 재발급은 실패한다.
 *    이 참고 구현의 화면들은 요청을 순차 실행하므로 문제가 없지만,
 *    실서비스에서는 "재발급 중이면 대기" 처리를 추가한다. (spring_csr_final의 refreshTokenOnce 참고)
 */
async function apiFetch(url, options = {}) {
    const fetchOptions = {
        method: options.method || 'GET',
        headers: { ...(options.headers || {}) },
    };
    if (options.body !== undefined) {
        fetchOptions.headers['Content-Type'] = 'application/json';
        fetchOptions.body = JSON.stringify(options.body);
    }

    let response = await fetch(url, fetchOptions);

    // 401이고 원인이 Access Token 만료라면 → 재발급 → 원래 요청 1회 재시도
    if (response.status === 401) {
        let errorData = null;
        try {
            errorData = await response.clone().json();
        } catch (e) { /* JSON이 아니면 무시 */ }

        if (errorData && errorData.code === 'TOKEN_EXPIRED') {
            const refreshed = await tryRefreshToken();
            if (refreshed) {
                response = await fetch(url, fetchOptions);  // 재시도
            } else {
                // Refresh Token도 만료/폐기됨 → 다시 로그인해야 한다
                alert('로그인이 만료되었습니다. 다시 로그인해 주세요.');
                location.href = 'login.html';
                throw { status: 401, code: 'SESSION_EXPIRED', message: '세션 만료' };
            }
        }
    }

    if (!response.ok) {
        // 에러 응답은 전부 {code, message} 형식으로 통일되어 있다 → 그대로 throw
        let errorData;
        try {
            errorData = await response.json();
        } catch (e) {
            errorData = { code: 'UNKNOWN_ERROR', message: '오류가 발생했습니다. (' + response.status + ')' };
        }
        throw { status: response.status, code: errorData.code, message: errorData.message };
    }

    return response.json();
}
