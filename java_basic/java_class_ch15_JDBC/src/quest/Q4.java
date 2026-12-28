package quest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q4 {
    //인메모리 DB는 연결을 닫으면 사라지므로, 연결할 때마다 테이블을 먼저 만든다 (ch15 문서 2.2절)
    static final String CREATE_ACCOUNT = """
            CREATE TABLE account (
                id      BIGINT PRIMARY KEY,
                balance INT NOT NULL
            )
            """;

    public static void main(String[] args) {
        String url = "jdbc:h2:mem:testdb";   //H2 인메모리 DB. 드라이버(h2 jar) 추가 방법은 ch15 문서 2.1절
        String user = "sa";
        String password = "";
        String withdrawSql = "UPDATE account SET balance = balance - ? WHERE id = ?";
        String depositSql = "UPDATE account SET balance = balance + ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(CREATE_ACCOUNT);
                stmt.executeUpdate("INSERT INTO account(id, balance) VALUES (1, 10000), (2, 5000)");
            }

            conn.setAutoCommit(false);

            try (
                PreparedStatement withdraw = conn.prepareStatement(withdrawSql);
                PreparedStatement deposit = conn.prepareStatement(depositSql)
            ) {
                withdraw.setInt(1, 1000);
                withdraw.setLong(2, 1L);
                withdraw.executeUpdate();

                deposit.setInt(1, 1000);
                deposit.setLong(2, 2L);
                deposit.executeUpdate();

                conn.commit();
                System.out.println("트랜잭션 커밋 완료");
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("트랜잭션 롤백: " + e.getMessage());
            } finally {
                conn.setAutoCommit(true);   //커넥션 풀 환경이라면 반환 전 auto-commit 복원
            }

            //이체 결과 확인  1번: 9000   2번: 6000
            try (
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT id, balance FROM account ORDER BY id")
            ) {
                while (rs.next()) {
                    System.out.println(rs.getLong("id") + "번 계좌 잔액: " + rs.getInt("balance"));
                }
            }
        } catch (SQLException e) {
            System.out.println("연결 실패: " + e.getMessage());
        }
    }
}
