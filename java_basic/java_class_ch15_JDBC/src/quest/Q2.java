package quest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class Q2 {
    //인메모리 DB는 연결을 닫으면 사라지므로, 연결할 때마다 테이블을 먼저 만든다 (ch15 문서 2.2절)
    static final String CREATE_STUDENT = """
            CREATE TABLE student (
                id    BIGINT AUTO_INCREMENT PRIMARY KEY,
                name  VARCHAR(50) NOT NULL,
                score INT         NOT NULL
            )
            """;

    public static void main(String[] args) {
        String url = "jdbc:h2:mem:testdb";   //H2 인메모리 DB. 드라이버(h2 jar) 추가 방법은 ch15 문서 2.1절
        String user = "sa";
        String password = "";
        String sql = "INSERT INTO student(name, score) VALUES(?, ?)";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(CREATE_STUDENT);
            }

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, "Kim");
                pstmt.setInt(2, 95);
                int rows = pstmt.executeUpdate();
                System.out.println("삽입 행 수: " + rows);   //삽입 행 수: 1
            }
        } catch (SQLException e) {
            System.out.println("실행 실패: " + e.getMessage());
        }
    }
}
