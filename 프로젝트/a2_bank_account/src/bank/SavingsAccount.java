package bank;

/** 적금 — 출금할 때마다 수수료 500원 */
public class SavingsAccount extends Account {

    public static final long WITHDRAW_FEE = 500;

    public SavingsAccount(String accountNumber, String owner) {
        super(accountNumber, owner);
    }

    @Override
    public String getType() {
        return "적금";
    }

    @Override
    protected long getWithdrawFee() {
        return WITHDRAW_FEE;
    }
}
