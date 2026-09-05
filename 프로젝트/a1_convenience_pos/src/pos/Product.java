package pos;

/**
 * 상품 한 개의 정보(번호/이름/가격/재고).
 * 재고는 반드시 addStock/removeStock을 통해서만 바뀌게 해서
 * 음수 재고 같은 잘못된 상태를 원천 차단한다.
 */
public class Product {
    private final int productNo;
    private final String name;
    private final int price;
    private int stock;

    public Product(int productNo, String name, int price, int stock) {
        this.productNo = productNo;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public void addStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("입고 수량은 1개 이상이어야 합니다.");
        }
        stock += quantity;
    }

    public void removeStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("판매 수량은 1개 이상이어야 합니다.");
        }
        if (quantity > stock) {
            throw new IllegalStateException("재고가 부족합니다. (현재 재고: " + stock + "개)");
        }
        stock -= quantity;
    }

    public int getProductNo() {
        return productNo;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }
}
