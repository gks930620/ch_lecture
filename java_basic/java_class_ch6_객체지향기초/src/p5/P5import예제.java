package p5;     // 1) 이 파일이 속한 패키지. 항상 맨 첫 줄, 폴더 위치(src/p5)와 같아야 한다

import p5.basic.Calculator;          // 2) 이제 Calculator 라고만 써도 p5.basic.Calculator 를 뜻한다
import java.time.LocalDate;          //    자바가 제공하는 클래스도 마찬가지
import static java.lang.Math.max;    // 3) static import : 클래스 이름 없이 static 메소드를 바로 쓴다

public class P5import예제 {
    public static void main(String[] args) {
        Calculator cal = new Calculator();          // import 했으므로 짧은 이름
        System.out.println(cal.sum(2, 3));          // 5

        // 이름이 같은 다른 클래스는 import 할 수 없다(둘 중 무엇인지 알 수 없으므로) -> 전체 이름으로 쓴다
        p5.engineer.Calculator eng = new p5.engineer.Calculator();
        System.out.println(eng.pow(2, 3));          // 8

        LocalDate date = LocalDate.of(2026, 3, 1);
        System.out.println(date.plusDays(1));       // 2026-03-02

        System.out.println(max(10, 20));            // 20   (Math.max 를 짧게)

        String s = "import 안 했는데 되는 이유";      // String, System, Math 등 java.lang 패키지는 자동으로 import 된다
        System.out.println(s.length());             // 18
    }
}
