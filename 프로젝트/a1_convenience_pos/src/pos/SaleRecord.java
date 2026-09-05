package pos;

/**
 * 판매 1건의 기록. 매출 요약(총액/건수/최다 판매 상품)을 내려면
 * 판매할 때마다 이 기록을 리스트에 쌓아 두어야 한다.
 */
public class SaleRecord {
    private final String productName;
    private final int quantity;
    private final int amount; // 판매 금액 = 단가 x 수량

    public SaleRecord(String productName, int quantity, int amount) {
        this.productName = productName;
        this.quantity = quantity;
        this.amount = amount;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getAmount() {
        return amount;
    }
}
