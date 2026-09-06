package pos;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 상품 재고와 판매 내역을 관리하는 클래스.
 * 메뉴(화면)는 Main이, 실제 동작은 여기가 맡도록 나눠서
 * main 메서드가 비대해지는 것을 막는다.
 */
public class Store {
    // 상품번호로 바로 찾을 수 있게 Map 사용. LinkedHashMap이라 등록 순서대로 출력된다.
    private final Map<Integer, Product> products = new LinkedHashMap<>();
    private final List<SaleRecord> sales = new ArrayList<>();

    public Store() {
        // 스펙의 고정 데이터 6종
        addProduct(new Product(1001, "삼각김밥", 1200, 10));
        addProduct(new Product(1002, "컵라면", 1500, 8));
        addProduct(new Product(1003, "콜라", 2000, 12));
        addProduct(new Product(1004, "바나나우유", 1800, 6));
        addProduct(new Product(1005, "도시락", 4500, 5));
        addProduct(new Product(1006, "생수", 1000, 20));
    }

    private void addProduct(Product product) {
        products.put(product.getProductNo(), product);
    }

    /** 1) 상품 목록 보기 */
    public void printProducts() {
        System.out.println("---------------------------------------------");
        System.out.println("상품번호 | 상품명       | 가격     | 재고");
        System.out.println("---------------------------------------------");
        for (Product product : products.values()) {
            System.out.printf("%-8d | %-8s | %,6d원 | %d개%n",
                    product.getProductNo(), product.getName(), product.getPrice(), product.getStock());
        }
        System.out.println("---------------------------------------------");
    }

    /** 2) 판매: 재고 차감 후 영수증 출력. 재고 부족/없는 상품이면 예외가 난다. */
    public void sell(int productNo, int quantity) {
        Product product = findProduct(productNo);
        product.removeStock(quantity); // 재고보다 많으면 여기서 예외 발생 → 판매 거부
        int amount = product.getPrice() * quantity;
        sales.add(new SaleRecord(product.getName(), quantity, amount));

        System.out.println("========== 영수증 ==========");
        System.out.printf("%s  %,d원 x %d개%n", product.getName(), product.getPrice(), quantity);
        System.out.printf("합계: %,d원%n", amount);
        System.out.printf("(남은 재고: %d개)%n", product.getStock());
        System.out.println("============================");
    }

    /** 3) 입고 */
    public void restock(int productNo, int quantity) {
        // 입고 상한을 두는 이유: 수십억 개처럼 비현실적인 수량을 받아 주면
        // 판매 합계(int) 계산이 넘쳐서 음수 영수증이 나올 수 있다.
        if (quantity < 1 || quantity > 1000) {
            throw new IllegalArgumentException("입고 수량은 1~1,000개 사이여야 합니다.");
        }
        Product product = findProduct(productNo);
        product.addStock(quantity);
        System.out.printf("%s %d개 입고 완료. (현재 재고: %d개)%n",
                product.getName(), quantity, product.getStock());
    }

    /** 4) 오늘 매출 요약: 총액, 판매 건수, 가장 많이 팔린 상품 */
    public void printSalesSummary() {
        if (sales.isEmpty()) {
            System.out.println("아직 판매 내역이 없습니다.");
            return;
        }

        // [문법 메모] 아래 스트림 집계(합계·그룹핑)는 Java 8부터 쓸 수 있는 문법이다.
        // 그 이전 코드는 for문을 돌며 변수에 하나씩 누적해서 같은 결과를 만든다. 결과는 같고 표현만 다르다.
        // 비교는 docs/java_basic/참고_옛날코드읽기.md 참고.
        int totalAmount = sales.stream()
                .mapToInt(SaleRecord::getAmount)
                .sum();

        // 상품명별로 판매 수량을 합산한 뒤, 수량이 가장 큰 상품을 찾는다
        Map<String, Integer> quantityByName = sales.stream()
                .collect(Collectors.groupingBy(SaleRecord::getProductName,
                        Collectors.summingInt(SaleRecord::getQuantity)));
        Map.Entry<String, Integer> best = quantityByName.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElseThrow();

        System.out.println("========== 오늘 매출 요약 ==========");
        System.out.printf("총 매출액   : %,d원%n", totalAmount);
        System.out.printf("판매 건수   : %d건%n", sales.size());
        System.out.printf("최다 판매   : %s (%d개)%n", best.getKey(), best.getValue());
        System.out.println("====================================");
    }

    private Product findProduct(int productNo) {
        Product product = products.get(productNo);
        if (product == null) {
            throw new IllegalArgumentException("존재하지 않는 상품번호입니다: " + productNo);
        }
        return product;
    }
}
