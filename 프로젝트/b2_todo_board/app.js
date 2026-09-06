// ============================================================
// B-2. 오늘의 할 일 보드
//
// 상태: todos 배열 + currentFilter
// 상태가 바뀌면 render()로 화면을 다시 그립니다.
// ============================================================

// localStorage에 저장할 때 쓰는 키
const STORAGE_KEY = 'todoBoard';

// ----- 상태 -----
// 할 일 하나의 형태: { id: 1712345678901, text: '숙제하기', done: false }
// id는 삭제/토글할 때 "어떤 항목인지" 찾기 위해 필요합니다
let todos = [];
let currentFilter = 'all'; // 'all' | 'active' | 'done'

// ----- DOM 요소 -----
const todoInput = document.getElementById('todoInput');
const addBtn = document.getElementById('addBtn');
const todoList = document.getElementById('todoList');
const remainCount = document.getElementById('remainCount');
const filterBtns = document.querySelectorAll('.filter-btn');

// ============================================================
// 상태를 바꾸는 함수들 (바꾼 뒤 save + render)
// ============================================================

// 할 일 추가
function addTodo() {
    const text = todoInput.value.trim();

    // 규칙: 빈 내용은 추가 불가
    if (text === '') {
        alert('할 일 내용을 입력해 주세요!');
        return;
    }

    todos.push({
        id: Date.now(), // 현재 시각(밀리초)을 고유 id로 사용
        text: text,
        done: false
    });

    todoInput.value = '';
    todoInput.focus();
    saveTodos();
    render();
}

// 완료 <-> 진행중 토글
function toggleTodo(id) {
    const todo = todos.find(t => t.id === id);
    if (todo) {
        todo.done = !todo.done;
        saveTodos();
        render();
    }
}

// 할 일 삭제
function deleteTodo(id) {
    todos = todos.filter(t => t.id !== id);
    saveTodos();
    render();
}

// ============================================================
// localStorage 저장/불러오기 (JSON 직렬화)
// ============================================================

function saveTodos() {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(todos));
}

function loadTodos() {
    // 저장된 데이터는 항상 깨져 있을 수 있다(사용자가 지웠거나, 다른 형식으로 저장됐거나).
    // 못 읽으면 빈 목록으로 시작하는 게 화면이 아예 안 뜨는 것보다 낫다.
    try {
        const saved = JSON.parse(localStorage.getItem(STORAGE_KEY));
        if (Array.isArray(saved)) {
            todos = saved;
        }
    } catch (e) {
        todos = [];
    }
}

// ============================================================
// 화면 그리기
// ============================================================

function render() {
    // 1) 현재 필터에 맞는 항목만 골라내기
    let filtered = todos;
    if (currentFilter === 'active') {
        filtered = todos.filter(t => !t.done);
    } else if (currentFilter === 'done') {
        filtered = todos.filter(t => t.done);
    }

    // 2) 목록 그리기
    if (filtered.length === 0) {
        todoList.innerHTML = '<li class="empty-message">표시할 할 일이 없어요</li>';
    } else {
        todoList.innerHTML = filtered.map(todo => `
            <li class="todo-item ${todo.done ? 'done' : ''}" data-id="${todo.id}">
                <input type="checkbox" class="todo-checkbox" ${todo.done ? 'checked' : ''}>
                <span class="todo-text">${escapeHtml(todo.text)}</span>
                <button class="delete-btn" title="삭제">🗑️</button>
            </li>
        `).join('');
    }

    // 3) 남은 개수 표시 (완료되지 않은 것만 센다)
    const remain = todos.filter(t => !t.done).length;
    remainCount.textContent = `${remain}개 남음`;
}

// 사용자가 입력한 텍스트를 HTML로 해석하지 않도록 안전하게 바꾸기
function escapeHtml(str) {
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
}

// ============================================================
// 이벤트 연결
// ============================================================

// 추가 버튼 클릭
addBtn.addEventListener('click', addTodo);

// 규칙: Enter 키로도 추가
todoInput.addEventListener('keydown', (e) => {
    // 한글 입력 조합 중(IME)에 누른 Enter는 무시한다 — 안 그러면 같은 할 일이 두 번 추가된다
    if (e.isComposing) return;
    if (e.key === 'Enter') {
        addTodo();
    }
});

// 필터 탭 클릭
filterBtns.forEach(btn => {
    btn.addEventListener('click', () => {
        currentFilter = btn.dataset.filter;

        // active 표시를 클릭한 버튼으로 옮기기
        filterBtns.forEach(b => b.classList.remove('active'));
        btn.classList.add('active');

        render();
    });
});

// 이벤트 위임: 목록(ul)에 이벤트를 한 번만 걸고,
// 실제로 클릭된 것이 체크박스인지 삭제 버튼인지 구분합니다.
// (항목이 새로 그려질 때마다 이벤트를 다시 걸 필요가 없어집니다)
todoList.addEventListener('click', (e) => {
    const item = e.target.closest('.todo-item');
    if (!item) return; // 항목 바깥을 클릭한 경우

    const id = Number(item.dataset.id);

    if (e.target.classList.contains('todo-checkbox')) {
        toggleTodo(id);
    } else if (e.target.classList.contains('delete-btn')) {
        deleteTodo(id);
    }
});

// ============================================================
// 시작
// ============================================================
loadTodos();
render();
