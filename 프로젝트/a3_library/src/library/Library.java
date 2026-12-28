package library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 도서/회원/대출 기록을 관리한다.
 * 회원-도서 관계는 Loan 리스트 하나에만 기록해 두고,
 * "회원이 빌린 책"도 "빌려간 회원"도 모두 여기서 걸러서(stream filter) 찾는다.
 */
public class Library {
    public static final int MAX_LOANS_PER_MEMBER = 3; // 1인 최대 3권

    private final List<Book> books = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();

    public Library() {
        // 스펙의 고정 데이터: 도서 10권, 회원 3명
        String[] titles = {
                "자바의 정석", "클린 코드", "이펙티브 자바", "객체지향의 사실과 오해",
                "토비의 스프링", "모던 자바 인 액션", "HTTP 완벽 가이드",
                "데이터베이스 첫걸음", "그림으로 배우는 알고리즘", "커리어 스킬"
        };
        for (int i = 0; i < titles.length; i++) {
            books.add(new Book(i + 1, titles[i]));
        }
        members.add(new Member(1, "김철수"));
        members.add(new Member(2, "이영희"));
        members.add(new Member(3, "박민수"));
    }

    /** 연체 시연용 데이터: 박민수가 20일 전에 "HTTP 완벽 가이드"를 빌린 상태(6일 연체)를 만든다 */
    public void addOverdueSample() {
        Book book = findBook(7);
        book.setLoaned(true);
        loans.add(new Loan(book, findMember(3), LocalDate.now().minusDays(20)));
    }

    /** 1) 도서 검색 (제목 일부로) */
    public void search(String keyword) {
        // [문법 메모] .toList()는 Java 16+ 문법이고, 결과가 읽기 전용(불변) 리스트라 add/remove 하면 예외가 난다.
        // 예전 코드에서는 .collect(Collectors.toList())를 쓰는데, 그건 수정 가능한 리스트라는 점이 다르다.
        // 자세한 비교는 docs/java_basic/참고_옛날코드읽기.md 참고.
        List<Book> found = books.stream()
                .filter(book -> book.getTitle().contains(keyword))
                .toList();
        if (found.isEmpty()) {
            System.out.println("'" + keyword + "' 검색 결과가 없습니다.");
            return;
        }
        for (Book book : found) {
            System.out.printf("[%2d] %s — %s%n",
                    book.getId(), book.getTitle(), book.isLoaned() ? "대출 중" : "대출 가능");
        }
    }

    /** 2) 대출 */
    public void loan(int bookId, int memberId) {
        Book book = findBook(bookId);
        Member member = findMember(memberId);

        if (book.isLoaned()) {
            throw new IllegalStateException("이미 대출 중인 책입니다: " + book.getTitle());
        }
        long activeCount = activeLoansOf(member).size();
        if (activeCount >= MAX_LOANS_PER_MEMBER) {
            throw new IllegalStateException(
                    member.getName() + " 회원은 이미 " + MAX_LOANS_PER_MEMBER + "권을 대출 중입니다.");
        }

        Loan loan = new Loan(book, member, LocalDate.now());
        book.setLoaned(true);
        loans.add(loan);
        System.out.printf("대출 완료: %s → %s (반납 예정일: %s)%n",
                book.getTitle(), member.getName(), loan.getDueDate());
    }

    /** 3) 반납 — 연체일을 계산해서 알려 준다 */
    public void returnBook(int bookId) {
        Loan loan = loans.stream()
                .filter(l -> !l.isReturned() && l.getBook().getId() == bookId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("대출 중인 책이 아닙니다. (도서번호: " + bookId + ")"));

        loan.markReturned();
        loan.getBook().setLoaned(false);

        long overdue = loan.overdueDays(LocalDate.now());
        System.out.printf("반납 완료: %s (%s)%n", loan.getBook().getTitle(), loan.getMember().getName());
        if (overdue > 0) {
            System.out.printf("※ 반납 예정일(%s)보다 %d일 연체되었습니다.%n", loan.getDueDate(), overdue);
        } else {
            System.out.println("연체 없이 반납되었습니다.");
        }
    }

    /** 4) 회원별 대출 현황 */
    public void printMemberStatus() {
        for (Member member : members) {
            List<Loan> active = activeLoansOf(member);
            System.out.printf("[%d] %s — 대출 중 %d권%n", member.getId(), member.getName(), active.size());
            for (Loan loan : active) {
                System.out.printf("    - %s (반납 예정일: %s)%n",
                        loan.getBook().getTitle(), loan.getDueDate());
            }
        }
    }

    /** 5) 연체 도서 목록 (오늘 기준) */
    public void printOverdueList() {
        LocalDate today = LocalDate.now();
        List<Loan> overdue = loans.stream()
                .filter(loan -> !loan.isReturned() && loan.overdueDays(today) > 0)
                .toList();
        if (overdue.isEmpty()) {
            System.out.println("연체 중인 도서가 없습니다.");
            return;
        }
        for (Loan loan : overdue) {
            System.out.printf("%s — %s, %d일 연체 (반납 예정일: %s)%n",
                    loan.getBook().getTitle(), loan.getMember().getName(),
                    loan.overdueDays(today), loan.getDueDate());
        }
    }

    private List<Loan> activeLoansOf(Member member) {
        return loans.stream()
                .filter(loan -> !loan.isReturned() && loan.getMember().getId() == member.getId())
                .toList();
    }

    private Book findBook(int bookId) {
        return books.stream()
                .filter(book -> book.getId() == bookId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 도서번호입니다: " + bookId));
    }

    private Member findMember(int memberId) {
        return members.stream()
                .filter(member -> member.getId() == memberId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원번호입니다: " + memberId));
    }

    /** 도서 전체 목록 — 검색어를 모를 때를 위한 보조 출력 */
    public void printAllBooks() {
        for (Book book : books) {
            System.out.printf("[%2d] %s — %s%n",
                    book.getId(), book.getTitle(), book.isLoaned() ? "대출 중" : "대출 가능");
        }
    }
}
