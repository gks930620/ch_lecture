// =====================================================================
// 모든 페이지 공통: 헤더 렌더링 + 로그인 상태 확인 + 유틸
// =====================================================================

// 가격 표시: 4000 → "4,000원"
function formatPrice(price) {
    return price.toLocaleString('ko-KR') + '원';
}

// 날짜 표시: "2026-09-05T14:30:00" → "2026-09-05 14:30"
function formatDate(isoString) {
    if (!isoString) return '';
    return isoString.replace('T', ' ').substring(0, 16);
}

// ===== XSS 방지 이스케이프 =====
// 아이디·상품명처럼 서버에서 받아온 문자열을 innerHTML에 그대로 넣으면
// 누군가 이름에 심어 둔 <script>가 실행될 수 있다(저장형 XSS). 넣기 전에 항상 이 함수를 거친다.
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text == null ? '' : String(text);
    return div.innerHTML;
}

/**
 * 현재 로그인 사용자 조회. 비로그인이면 null.
 * (토큰이 httpOnly 쿠키라 JS로 읽을 수 없으므로, 로그인 여부는 서버에 물어봐서 판단한다)
 */
async function getCurrentUser() {
    try {
        return await apiFetch('/api/users/me');   // 만료 시 재발급까지 래퍼가 알아서 처리
    } catch (e) {
        return null;   // 401 = 비로그인
    }
}

// 헤더 렌더링. 각 페이지의 <header id="header"></header>를 채운다.
async function renderHeader() {
    const user = await getCurrentUser();

    let rightMenu;
    if (user) {
        const adminLink = user.roles.includes('ROLE_ADMIN')
            ? '<a href="admin.html">관리자</a>' : '';
        rightMenu = `
            ${adminLink}
            <a href="cart.html">장바구니</a>
            <a href="orders.html">주문내역</a>
            <span class="username">${escapeHtml(user.username)}님</span>
            <a href="#" id="logout-link">로그아웃</a>
        `;
    } else {
        rightMenu = `
            <a href="login.html">로그인</a>
            <a href="join.html">회원가입</a>
        `;
    }

    document.getElementById('header').innerHTML = `
        <div class="header-inner">
            <a class="logo" href="index.html">🛒 개발자 굿즈샵</a>
            <nav>
                <a href="index.html">상품 목록</a>
                ${rightMenu}
            </nav>
        </div>
    `;

    const logoutLink = document.getElementById('logout-link');
    if (logoutLink) {
        logoutLink.addEventListener('click', async (e) => {
            e.preventDefault();
            await apiFetch('/api/logout', { method: 'POST' });
            alert('로그아웃되었습니다.');
            location.href = 'index.html';
        });
    }

    return user;   // 페이지별 스크립트에서 로그인 정보가 필요하면 사용
}
