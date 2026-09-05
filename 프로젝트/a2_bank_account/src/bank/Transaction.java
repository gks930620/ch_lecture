package bank;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** 거래 1건의 기록 (일시 / 종류 / 금액 / 거래 후 잔액) */
public class Transaction {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final LocalDateTime dateTime;
    private final String type;
    private final long amount;
    private final long balanceAfter;

    public Transaction(LocalDateTime dateTime, String type, long amount, long balanceAfter) {
        this.dateTime = dateTime;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    @Override
    public String toString() {
        return String.format("%s | %-3s | %,10d원 | 잔액 %,10d원",
                dateTime.format(FORMATTER), type, amount, balanceAfter);
    }
}
