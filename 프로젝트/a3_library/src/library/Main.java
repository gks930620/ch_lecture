package library;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * 도서관 대출 관리 (구간 A-3 참고 구현)
 * 메뉴 루프를 돌면서 사용자 입력을 받고, 실제 처리는 Library에 맡긴다.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Library library = new Library();

        System.out.println("=== 도서관 대출 관리 프로그램 ===");
        System.out.println("(회원: 1 김철수, 2 이영희, 3 박민수)");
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
                    case "1" -> {
                        System.out.print("검색어 입력 (제목 일부, 빈 입력이면 전체 목록): ");
                        String keyword = scanner.nextLine().trim();
                        if (keyword.isEmpty()) {
                            library.printAllBooks();
                        } else {
                            library.search(keyword);
                        }
                    }
                    case "2" -> {
                        int bookId = readInt(scanner, "도서번호 입력: ");
                        int memberId = readInt(scanner, "회원번호 입력: ");
                        library.loan(bookId, memberId);
                    }
                    case "3" -> library.returnBook(readInt(scanner, "도서번호 입력: "));
                    case "4" -> library.printMemberStatus();
                    case "5" -> library.printOverdueList();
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
                // 번호를 물어보는 도중 입력이 끝난(EOF) 경우도 죽지 않고 종료한다
                System.out.println();
                System.out.println("입력이 끝나 프로그램을 종료합니다.");
                return;
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1) 도서 검색  2) 대출  3) 반납  4) 회원별 대출 현황  5) 연체 도서 목록  0) 종료");
        System.out.print("메뉴 선택: ");
    }

    private static int readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
    }
}
