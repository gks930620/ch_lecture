// ============================================================
// B-1. 문구점 장바구니
//
// 이 프로젝트의 핵심 패턴:
//   "상태(cart 배열)를 바꾸고 → render()로 화면을 다시 그린다"
//
// 담기/수량변경/삭제마다 화면 갱신 코드를 따로 짜지 않고,
// 어떤 변경이든 마지막에 render() 한 번만 부르면 됩니다.
// ============================================================

// ----- 고정 상품 데이터 (스펙에 정해진 6종) -----
const PRODUCTS = [
    { id: 1, name: 'A4노트', price: 2500, emoji: '📓' },
    { id: 2, name: '젤펜 3종 세트', price: 4800, emoji: '🖊️' },
    { id: 3, name: '형광펜', price: 1900, emoji: '🖍️' },
    { id: 4, name: '스티커 팩', price: 3200, emoji: '🏷️' },
    { id: 5, name: '데스크 정리함', price: 12000, emoji: '🗂️' },
    { id: 6, name: '다이어리', price: 9500, emoji: '📔' }
];

// 무료배송 기준 금액
const FREE_SHIPPING_LIMIT = 30000;

// localStorage에 저장할 때 쓰는 키
const STORAGE_KEY = 'stationeryCart';

// ----- 상태 (이 배열이 이 앱의 유일한 "진실") -----
// 형태: [{ id: 1, quantity: 2 }, ...]
let cart = [];

// ----- 자주 쓰는 DOM 요소 미리 찾아두기 -----
const productGrid = document.getElementById('productGrid');
const cartList = document.getElementById('cartList');
const totalPriceEl = document.getElementById('totalPrice');
const freeShippingEl = document.getElementById('freeShipping');
const shippingHintEl = document.getElementById('shippingHint');

// ============================================================
// 상태를 바꾸는 함수들
// 규칙: 상태(cart)를 바꾼 뒤 반드시 saveCart() + render()를 부른다
// ============================================================

// 장바구니에 상품 담기
function addToCart(productId) {
    // 이미 담긴 상품이면 수량만 +1
    const item = cart.find(i => i.id === productId);
    if (item) {
        item.quantity++;
    } else {
        cart.push({ id: productId, quantity: 1 });
    }
    saveCart();
    render();
}

// 수량 변경 (+1 또는 -1)
function changeQuantity(productId, amount) {
    const item = cart.find(i => i.id === productId);
    if (!item) return;

    item.quantity += amount;

    // 규칙: 수량은 1 미만으로 내려가지 않는다
    if (item.quantity < 1) {
        item.quantity = 1;
    }
    saveCart();
    render();
}

// 장바구니에서 삭제
function removeFromCart(productId) {
    cart = cart.filter(i => i.id !== productId);
    saveCart();
    render();
}

// ============================================================
// localStorage 저장/불러오기
// ============================================================

function saveCart() {
    // 배열은 문자열로 바꿔서(JSON.stringify) 저장해야 합니다
    localStorage.setItem(STORAGE_KEY, JSON.stringify(cart));
}

function loadCart() {
    // 저장된 데이터는 항상 깨져 있을 수 있다(사용자가 지웠거나, 다른 형식으로 저장됐거나).
    // 못 읽으면 빈 장바구니로 시작하는 게 화면이 아예 안 뜨는 것보다 낫다.
    try {
        const saved = JSON.parse(localStorage.getItem(STORAGE_KEY));
        if (Array.isArray(saved)) {
            // PRODUCTS에 없는 상품 id가 섞여 있으면 걸러낸다
            cart = saved.filter(item => item && PRODUCTS.some(p => p.id === item.id));
        }
    } catch (e) {
        cart = [];
    }
}

// ============================================================
// 화면 그리기
// render()는 "현재 상태(cart)"만 보고 화면 전체를 다시 그립니다
// ============================================================

// 상품 카드 그리드 그리기 (상품은 변하지 않으므로 처음 한 번만 호출)
function renderProducts() {
    productGrid.innerHTML = PRODUCTS.map(product => `
        <div class="product-card">
            <div class="product-emoji">${product.emoji}</div>
            <div class="product-name">${product.name}</div>
            <div class="product-price">${product.price.toLocaleString()}원</div>
            <button class="add-btn" onclick="addToCart(${product.id})">담기</button>
        </div>
    `).join('');
}

// 장바구니 + 합계 영역 그리기
function render() {
    // 1) 장바구니가 비었을 때 안내 문구
    if (cart.length === 0) {
        cartList.innerHTML = '<p class="empty-cart">장바구니가 비어 있어요.<br>상품을 담아 보세요!</p>';
    } else {
        // 2) 장바구니 품목 목록
        cartList.innerHTML = cart.map(item => {
            // 장바구니에는 id와 수량만 있으므로, 상품 정보는 PRODUCTS에서 찾습니다
            const product = PRODUCTS.find(p => p.id === item.id);
            return `
                <div class="cart-item">
                    <div class="cart-item-info">
                        <div class="cart-item-name">${product.name}</div>
                        <div class="cart-item-price">${(product.price * item.quantity).toLocaleString()}원</div>
                    </div>
                    <div class="qty-controls">
                        <button class="qty-btn" onclick="changeQuantity(${item.id}, -1)">−</button>
                        <span class="qty-number">${item.quantity}</span>
                        <button class="qty-btn" onclick="changeQuantity(${item.id}, 1)">+</button>
                    </div>
                    <button class="remove-btn" onclick="removeFromCart(${item.id})" title="삭제">🗑️</button>
                </div>
            `;
        }).join('');
    }

    // 3) 합계 계산 (reduce: 배열을 하나의 값으로 줄이기)
    const total = cart.reduce((sum, item) => {
        const product = PRODUCTS.find(p => p.id === item.id);
        return sum + product.price * item.quantity;
    }, 0);

    totalPriceEl.textContent = total.toLocaleString() + '원';

    // 4) 3만원 이상이면 무료배송 표시 (조건부 표시)
    if (total >= FREE_SHIPPING_LIMIT) {
        freeShippingEl.classList.remove('hidden');
        shippingHintEl.textContent = '';
    } else {
        freeShippingEl.classList.add('hidden');
        if (total > 0) {
            const remain = FREE_SHIPPING_LIMIT - total;
            shippingHintEl.textContent = `${remain.toLocaleString()}원 더 담으면 무료배송!`;
        } else {
            shippingHintEl.textContent = '';
        }
    }
}

// ============================================================
// 시작: 저장된 장바구니 불러오기 → 화면 그리기
// ============================================================
loadCart();
renderProducts();
render();
