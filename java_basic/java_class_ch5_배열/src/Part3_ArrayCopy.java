
import java.util.Arrays;

public class Part3_ArrayCopy {
    public static void main(String[] args) {
        System.out.println("=== 참조 복사 vs 실제 복사 ===");

        int[] original = {1, 2, 3, 4, 5};

        // 참조 복사 : 배열은 하나, 가리키는 변수만 둘
        System.out.println("\n1. 참조 복사 (주소만 복사)");
        int[] ref = original;
        ref[0] = 100;
        System.out.println("original[0]: " + original[0]);  // 100 (같이 변경됨!)
        System.out.println("ref[0]: " + ref[0]);    // 100

        // 다시 원상복구
        original[0] = 1;

        // 실제 복사 1: 반복문 (여기부터는 배열이 새로 만들어진다)
        System.out.println("\n2. 실제 복사 - 반복문");
        int[] copy1 = new int[original.length];
        for (int i = 0; i < original.length; i++) {
            copy1[i] = original[i];
        }
        copy1[0] = 200;
        System.out.println("original: " + Arrays.toString(original));
        System.out.println("copy1: " + Arrays.toString(copy1));

        // 실제 복사 2: System.arraycopy
        System.out.println("\n3. 실제 복사 - System.arraycopy");
        int[] copy2 = new int[original.length];
        System.arraycopy(original, 0, copy2, 0, original.length);
        copy2[0] = 300;
        System.out.println("original: " + Arrays.toString(original));
        System.out.println("copy2: " + Arrays.toString(copy2));

        // 실제 복사 3: Arrays.copyOf
        System.out.println("\n4. 실제 복사 - Arrays.copyOf");
        int[] copy3 = Arrays.copyOf(original, original.length);
        copy3[0] = 400;
        System.out.println("original: " + Arrays.toString(original));
        System.out.println("copy3: " + Arrays.toString(copy3));

        // 실제 복사 4: clone
        System.out.println("\n5. 실제 복사 - clone");
        int[] copy4 = original.clone();
        copy4[0] = 500;
        System.out.println("original: " + Arrays.toString(original));
        System.out.println("copy4: " + Arrays.toString(copy4));

        // 참고: int 처럼 기본형 배열은 값이 통째로 복사되므로 위 방법만으로 완전히 독립된다.
        // 객체 배열(User[] 등)에 clone/copyOf/arraycopy 를 쓰면 배열만 새것이고 요소 객체는 공유된다 -> 이것이 "얕은 복사"
        // 요소 객체까지 새로 만들어야 "깊은 복사"다 (ch5 문서 배열 6절, 문제 E-3)

        // 부분 복사
        System.out.println("\n6. 부분 복사");
        int[] partial = Arrays.copyOfRange(original, 1, 4);  // 인덱스 1~3
        System.out.println("partial: " + Arrays.toString(partial));
    }
}

