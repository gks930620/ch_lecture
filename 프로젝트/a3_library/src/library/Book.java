package library;

/** 도서 1권 (각 제목당 1권씩만 있다) */
public class Book {
    private final int id;
    private final String title;
    private boolean loaned; // 대출 중 여부

    public Book(int id, String title) {
        this.id = id;
        this.title = title;
        this.loaned = false;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public boolean isLoaned() {
        return loaned;
    }

    public void setLoaned(boolean loaned) {
        this.loaned = loaned;
    }
}
