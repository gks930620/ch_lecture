package bank;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 계좌들을 보관하고 개설/조회/이체를 담당한다.
 */
public class Bank {
    // 계좌번호로 바로 찾을 수 있게 Map 사용
    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private int nextNumber = 1;

    /** 계좌 개설: 타입(1=보통예금, 2=적금)과 예금주 이름으로 새 계좌를 만든다 */
    public Account open(int typeChoice, String owner) {
        // 타입 검증을 채번(nextNumber++)보다 먼저 한다.
        // 채번을 먼저 하면 개설 실패 시 그 계좌번호가 결번이 된다.
        if (typeChoice != 1 && typeChoice != 2) {
            throw new IllegalArgumentException("계좌 타입은 1(보통예금) 또는 2(적금)만 가능합니다.");
        }
        String accountNumber = String.format("110-%04d", nextNumber++);
        Account account;
        if (typeChoice == 1) {
            account = new CheckingAccount(accountNumber, owner);
        } else {
            account = new SavingsAccount(accountNumber, owner);
        }
        accounts.put(accountNumber, account);
        return account;
    }

    public Account find(String accountNumber) {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("존재하지 않는 계좌번호입니다: " + accountNumber);
        }
        return account;
    }

    /** 이체: 내 계좌에서 출금 → 상대 계좌에 입금 */
    public void transfer(String fromNumber, String toNumber, long amount) {
        Account from = find(fromNumber);
        // 출금하기 "전에" 받는 계좌부터 확인한다.
        // 출금 후에 확인하면, 받는 계좌가 없을 때 돈만 빠져나가는 사고가 난다.
        Account to = find(toNumber);

        from.withdraw(amount);
        to.deposit(amount);
        System.out.printf("이체 완료: %s → %s, %,d원%n", fromNumber, toNumber, amount);
    }
}
