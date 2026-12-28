// 공통 유틸 — 모든 페이지에서 <script src="/js/common.js"> 로 로드

// ===== 토큰 보관 (localStorage) =====
// 강의(spring_csr_*)와 동일하게 localStorage에 둔다.
// localStorage는 XSS에 털릴 수 있다는 한계가 있다 — D-1 주제의 고민거리. 여기선 강의 방식 그대로.
function saveTokens(accessToken, refreshToken) {
  localStorage.setItem("accessToken", accessToken);
  localStorage.setItem("refreshToken", refreshToken);
}

function clearTokens() {
  localStorage.removeItem("accessToken");
  localStorage.removeItem("refreshToken");
}

function isLoggedIn() {
  return !!localStorage.getItem("accessToken");
}

// ===== 인증이 필요한 API 호출 =====
// Access Token을 헤더에 붙이고, 만료(TOKEN_EXPIRED)면 Refresh로 재발급 후 1번 재시도한다.
// (JWT Access/Refresh 강의의 핵심 흐름을 함수 하나로 정리한 것)
// options.headers에는 객체 대신 "객체를 돌려주는 함수"도 넣을 수 있다 — 보낼 때마다 다시 계산되므로
// 재발급 뒤 재시도할 때도 최신 값이 실린다 (로그아웃의 RefreshToken 헤더 참고)
async function apiFetch(url, options = {}) {
  const doFetch = () => {
    const extra = typeof options.headers === "function" ? options.headers() : options.headers;
    const headers = { "Content-Type": "application/json", ...(extra || {}) };
    const token = localStorage.getItem("accessToken");
    if (token) {
      headers["Authorization"] = "Bearer " + token;
    }
    return fetch(url, { ...options, headers });
  };

  let res = await doFetch();

  if (res.status === 401) {
    const body = await res.clone().json().catch(() => null);
    if (body && body.code === "TOKEN_EXPIRED") {
      const ok = await reissueTokens();
      if (ok) {
        res = await doFetch();  // 새 Access Token으로 재시도
      }
    }
  }
  return res;
}

// Refresh Token으로 Access/Refresh 재발급
async function reissueTokens() {
  const refreshToken = localStorage.getItem("refreshToken");
  if (!refreshToken) return false;

  const res = await fetch("/api/refresh/reissue", {
    method: "POST",
    headers: { "Authorization": "Bearer " + refreshToken },
  });
  if (!res.ok) {
    clearTokens();  // Refresh도 만료/폐기 → 다시 로그인해야 한다
    return false;
  }
  const data = await res.json();
  saveTokens(data.access_token, data.refresh_token);
  return true;
}

// ===== 비로그인 투표자 식별용 uuid =====
// 처음 한 번 만들어 localStorage에 저장해 두고 계속 같은 값을 쓴다.
// 서버는 (투표 id, 이 uuid) 유니크 제약으로 "한 브라우저 1회"를 판별한다.
// ※ localStorage를 지우거나 다른 브라우저를 쓰면 새 uuid가 생겨 또 투표할 수 있다.
//   비로그인 중복 방지는 이 정도가 한계다. (README의 "비로그인 중복 방지의 한계" 참고)
function getVoterUuid() {
  let uuid = localStorage.getItem("voterUuid");
  if (!uuid) {
    // crypto.randomUUID()는 https 또는 localhost에서만 제공되므로 폴백도 준비
    uuid = (crypto.randomUUID)
      ? crypto.randomUUID()
      : Date.now() + "-" + Math.random().toString(36).slice(2, 12);
    localStorage.setItem("voterUuid", uuid);
  }
  return uuid;
}

// ===== XSS 방지 이스케이프 =====
// 질문·보기는 다른 사용자가 입력한 값 → innerHTML에 그대로 넣으면 스크립트가 실행될 수 있다.
function escapeHtml(text) {
  const div = document.createElement("div");
  div.textContent = text == null ? "" : String(text);
  return div.innerHTML;
}

// 에러 응답은 전부 {code, message} 형식 → 어디서든 이 함수로 메시지를 꺼낸다
async function errorMessageOf(res) {
  const body = await res.json().catch(() => null);
  return (body && body.message) ? body.message : "요청에 실패했습니다. (" + res.status + ")";
}

// 상단 네비게이션 (로그인 여부에 따라 다르게)
function renderNav(el) {
  if (isLoggedIn()) {
    el.innerHTML = `
      <a href="/create.html">투표 만들기</a>
      <a href="/my.html">내 투표</a>
      <a href="#" id="navLogout">로그아웃</a>`;
    el.querySelector("#navLogout").addEventListener("click", async (e) => {
      e.preventDefault();
      if (localStorage.getItem("refreshToken")) {
        await apiFetch("/api/logout", {
          method: "POST",
          // 함수로 넘긴다: 도중에 재발급되면 옛 토큰이 아니라 새 Refresh Token을 폐기해야 하기 때문
          headers: () => ({ "RefreshToken": localStorage.getItem("refreshToken") }),
        }).catch(() => {});
      }
      clearTokens();
      location.href = "/index.html";
    });
  } else {
    el.innerHTML = `<a href="/login.html">로그인</a>`;
  }
}
