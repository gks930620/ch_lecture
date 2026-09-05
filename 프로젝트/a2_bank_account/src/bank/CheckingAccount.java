package bank;

/** 보통예금 — 출금 수수료 없음 */
public class CheckingAccount extends Account {

    public CheckingAccount(String accountNumber, String owner) {
        super(accountNumber, owner);
    }

    @Override
    public String getType() {
        return "보통예금";
    }

    @Override
    protected long getWithdrawFee() {
        return 0;
    }
}
