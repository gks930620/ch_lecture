package bank;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 계좌 공통 기능(부모 클래스).
 * 잔액(balance)은 private으로 감춰서 입금/출금 메서드를 통해서만
 * 바뀌게 한다(캡슐화). 외부에서 balance를 직접 고칠 방법이 없다.
 *
 * 금액은 원 단위 정수(long)만 쓴다.
 * double은 0.1 + 0.2 != 0.3 같은 오차가 있어 돈 계산에 쓰면 안 된다.
 */
public abstract class Account {
    // 1회 거래 한도(1조 원). long도 끝이 있어서, 한도가 없으면 "amount + fee"가 넘쳐 음수가 되고
    // 잔액이 0원인데도 출금 검사를 통과해 버린다.
    public static final long MAX_AMOUNT = 1_000_000_000_000L;

    private final String accountNumber;
    private final String owner;
    private long balance;
    private final List<Transaction> history = new ArrayList<>();

    public Account(String accountNumber, String owner) {
        this.accountNumber = accountNumber;
        this.owner = owner;
        this.balance = 0;
    }

    /** 계좌 타입 이름 ("보통예금" / "적금") — 자식 클래스가 정한다 */
    public abstract String getType();

    /** 출금 수수료 — 자식 클래스가 오버라이딩으로 정한다 */
    protected abstract long getWithdrawFee();

    public void deposit(long amount) {
        validateAmount(amount);
        balance += amount;
        record("입금", amount);
    }

    public void withdraw(long amount) {
        validateAmount(amount);
        long fee = getWithdrawFee();
        if (balance < amount + fee) {
            throw new InsufficientBalanceException(
                    String.format("잔액이 부족합니다. (잔액: %,d원, 필요 금액: %,d원%s)",
                            balance, amount + fee,
                            fee > 0 ? " — 수수료 " + fee + "원 포함" : ""));
        }
        balance -= amount;
        record("출금", amount);
        if (fee > 0) {
            balance -= fee;
            record("수수료", fee);
        }
    }

    private void validateAmount(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("금액은 1원 이상이어야 합니다.");
        }
        if (amount > MAX_AMOUNT) {
            throw new IllegalArgumentException(
                    String.format("1회 거래 한도는 %,d원입니다.", MAX_AMOUNT));
        }
    }

    // 거래가 일어날 때마다 시간순으로 내역을 쌓는다
    private void record(String type, long amount) {
        history.add(new Transaction(LocalDateTime.now(), type, amount, balance));
    }

    public void printHistory() {
        System.out.printf("=== 거래내역 [%s] %s (%s) ===%n", accountNumber, owner, getType());
        if (history.isEmpty()) {
            System.out.println("거래내역이 없습니다.");
            return;
        }
        for (Transaction transaction : history) {
            System.out.println(transaction);
        }
        System.out.printf("현재 잔액: %,d원%n", balance);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getOwner() {
        return owner;
    }

    public long getBalance() {
        return balance;
    }
}
