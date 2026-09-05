package bank;

/** 잔액 부족 예외 — 직접 정의한 예외 클래스 */
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
