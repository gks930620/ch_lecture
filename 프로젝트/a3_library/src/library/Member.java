package library;

/**
 * 회원. "이 회원이 빌린 책 목록"은 여기 두지 않고
 * Library의 대출(Loan) 리스트에서 조회한다.
 * 양쪽(회원·도서)에 같은 정보를 두면 둘이 어긋나는 버그가 생기기 쉽다.
 */
public class Member {
    private final int id;
    private final String name;

    public Member(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
