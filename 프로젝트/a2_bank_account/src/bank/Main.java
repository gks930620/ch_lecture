package bank;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * 은행 계좌 관리 (구간 A-2 참고 구현)
 * 메뉴 루프를 돌면서 사용자 입력을 받고, 실제 처리는 Bank/Account에 맡긴다.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Bank bank = new Bank();

        System.out.println("=== 은행 계좌 관리 프로그램 ===");
        while (true) {
            printMenu();
            // 입력 스트림이 끝나면(EOF) 더 읽을 게 없으므로 조용히 종료한다
            if (!scanner.hasNextLine()) {
                System.out.println();
                System.out.println("입력이 끝나 프로그램을 종료합니다.");
                return;
            }
            String choice = scanner.nextLine().trim();

            // 어떤 입력이 와도 프로그램이 죽지 않도록, 한 바퀴 전체를 try로 감싼다
            try {
                // [문법 메모] 아래 switch는 Java 14+에서 들어온 화살표(->) 문법이다. 이 강의는 Java 17 기준이라 이 형태로 쓴다.
                // 예전 코드에서는 `case "1": ... break;` 형태의 전통 switch를 만나게 되는데,
                // break를 빠뜨리면 다음 case로 그대로 흘러가는(fall-through) 실수가 자주 난다.
                // 두 문법의 비교는 docs/java_basic/ch4_제어문과반복문.md, docs/java_basic/참고_옛날코드읽기.md 참고.
                switch (choice) {
                    case "1" -> openAccount(scanner, bank);
                    case "2" -> {
                        Account account = bank.find(readLine(scanner, "계좌번호 입력: "));
                        long amount = readLong(scanner, "입금액 입력: ");
                        account.deposit(amount);
                        System.out.printf("입금 완료. 잔액: %,d원%n", account.getBalance());
                    }
                    case "3" -> {
                        Account account = bank.find(readLine(scanner, "계좌번호 입력: "));
                        long amount = readLong(scanner, "출금액 입력: ");
                        account.withdraw(amount);
                        System.out.printf("출금 완료. 잔액: %,d원%n", account.getBalance());
                    }
                    case "4" -> {
                        String from = readLine(scanner, "보내는 계좌번호 입력: ");
                        String to = readLine(scanner, "받는 계좌번호 입력: ");
                        long amount = readLong(scanner, "이체 금액 입력: ");
                        bank.transfer(from, to, amount);
                    }
                    case "5" -> bank.find(readLine(scanner, "계좌번호 입력: ")).printHistory();
                    case "0" -> {
                        System.out.println("프로그램을 종료합니다.");
                        return;
                    }
                    default -> System.out.println("메뉴 번호를 다시 확인해 주세요.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[오류] 숫자만 입력할 수 있습니다.");
            } catch (InsufficientBalanceException | AccountNotFoundException
                     | IllegalArgumentException e) {
                System.out.println("[오류] " + e.getMessage());
            } catch (NoSuchElementException e) {
                // 금액/이름을 물어보는 도중 입력이 끝난(EOF) 경우도 죽지 않고 종료한다
                System.out.println();
                System.out.println("입력이 끝나 프로그램을 종료합니다.");
                return;
            }
        }
    }

    private static void openAccount(Scanner scanner, Bank bank) {
        int typeChoice = (int) readLong(scanner, "계좌 타입 선택 (1: 보통예금, 2: 적금): ");
        String owner = readLine(scanner, "예금주 이름 입력: ");
        Account account = bank.open(typeChoice, owner);
        System.out.printf("계좌 개설 완료: [%s] %s (%s)%n",
                account.getAccountNumber(), account.getOwner(), account.getType());
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1) 계좌 개설  2) 입금  3) 출금  4) 이체  5) 거래내역 조회  0) 종료");
        System.out.print("메뉴 선택: ");
    }

    private static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static long readLong(Scanner scanner, String prompt) {
        return Long.parseLong(readLine(scanner, prompt));
    }
}
