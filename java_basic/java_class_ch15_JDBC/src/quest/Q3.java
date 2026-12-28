package quest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Q3 {
    record Student(long id, String name, int score) {}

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
        String sql = "SELECT id, name, score FROM student ORDER BY id";

        List<Student> students = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(CREATE_STUDENT);
                stmt.executeUpdate("INSERT INTO student(name, score) VALUES ('Kim', 95), ('Lee', 88)");
            }

            try (
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()
            ) {
                while (rs.next()) {
                    students.add(new Student(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getInt("score")
                    ));
                }
            }
            System.out.println(students);
            //[Student[id=1, name=Kim, score=95], Student[id=2, name=Lee, score=88]]
        } catch (SQLException e) {
            System.out.println("조회 실패: " + e.getMessage());
        }
    }
}
