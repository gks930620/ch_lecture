package bank;

/** 존재하지 않는 계좌번호 예외 — 직접 정의한 예외 클래스 */
public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(String message) {
        super(message);
    }
}
