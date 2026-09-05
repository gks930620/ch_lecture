package library;

import java.time.LocalDate;

/** 대출 1건 — 회원과 도서를 이어 주는 기록 */
public class Loan {
    public static final int LOAN_DAYS = 14; // 대출 기간 14일

    private final Book book;
    private final Member member;
    private final LocalDate loanDate;
    private final LocalDate dueDate; // 반납 예정일 = 대출일 + 14일
    private boolean returned;

    public Loan(Book book, Member member, LocalDate loanDate) {
        this.book = book;
        this.member = member;
        this.loanDate = loanDate;
        this.dueDate = loanDate.plusDays(LOAN_DAYS);
        this.returned = false;
    }

    public void markReturned() {
        this.returned = true;
    }

    /** 오늘 기준 연체일 수. 연체가 아니면 0 */
    public long overdueDays(LocalDate today) {
        if (today.isAfter(dueDate)) {
            return java.time.temporal.ChronoUnit.DAYS.between(dueDate, today);
        }
        return 0;
    }

    public Book getBook() {
        return book;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isReturned() {
        return returned;
    }
}
