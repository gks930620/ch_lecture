package quest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Q1 {
    public static void main(String[] args) {
        String url = "jdbc:h2:mem:testdb";   //H2 인메모리 DB. 드라이버(h2 jar) 추가 방법은 ch15 문서 2.1절
        String user = "sa";
        String password = "";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("연결 성공: " + !conn.isClosed());
        } catch (SQLException e) {
            System.out.println("연결 실패: " + e.getMessage());
        }
    }
}
