public class P10가변인자 {

    // int... : int를 0개 이상 받는다. 메소드 안에서는 int[] 배열로 다룬다
    static int sum(int... numbers) {
        int total = 0;
        for (int n : numbers) {
            total += n;
        }
        return total;
    }

    // 다른 매개변수와 함께 쓸 때 가변 인자는 맨 마지막에 하나만
    static String join(String separator, String... words) {
        String result = "";
        for (int i = 0; i < words.length; i++) {
            if (i > 0) result += separator;
            result += words[i];
        }
        return result;
    }

    public static void main(String[] args) {
        System.out.println(sum());              // 0   (0개도 가능 -> 길이 0인 배열)
        System.out.println(sum(10));            // 10
        System.out.println(sum(1, 2, 3, 4));    // 10

        int[] scores = {90, 80, 70};
        System.out.println(sum(scores));        // 240 (배열을 그대로 넘겨도 된다)

        System.out.println(join("-", "2026", "03", "01"));   // 2026-03-01

        // 이미 쓰고 있던 가변 인자: String.format(String format, Object... args)
        System.out.println(String.format("%s님 %d점", "김자바", 95));   // 김자바님 95점
    }
}
