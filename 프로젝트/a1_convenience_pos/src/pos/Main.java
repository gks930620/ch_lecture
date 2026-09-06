package pos;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * 편의점 POS + 재고 관리 (구간 A-1 참고 구현)
 * 메뉴 루프를 돌면서 사용자 입력을 받고, 실제 처리는 Store에 맡긴다.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Store store = new Store();

        System.out.println("=== 편의점 POS 프로그램 ===");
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
                switch (choice) {
                    case "1" -> store.printProducts();
                    case "2" -> {
                        int productNo = readInt(scanner, "상품번호 입력: ");
                        int quantity = readInt(scanner, "수량 입력: ");
                        store.sell(productNo, quantity);
                    }
                    case "3" -> {
                        int productNo = readInt(scanner, "상품번호 입력: ");
                        int quantity = readInt(scanner, "입고 수량 입력: ");
                        store.restock(productNo, quantity);
                    }
                    case "4" -> store.printSalesSummary();
                    case "0" -> {
                        System.out.println("프로그램을 종료합니다.");
                        return;
                    }
                    default -> System.out.println("메뉴 번호를 다시 확인해 주세요.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[오류] 숫자만 입력할 수 있습니다.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("[오류] " + e.getMessage());
            } catch (NoSuchElementException e) {
                // 숫자를 물어보는 도중 입력이 끝난(EOF) 경우도 죽지 않고 종료한다
                System.out.println();
                System.out.println("입력이 끝나 프로그램을 종료합니다.");
                return;
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1) 상품 목록 보기  2) 판매  3) 입고  4) 오늘 매출 요약  0) 종료");
        System.out.print("메뉴 선택: ");
    }

    private static int readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
    }
}
