package 큐;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.PriorityQueue;
import java.util.Queue;

public class 큐Main {
    record Task(String name, int priority) { }

    public static void main(String[] args) {
        // 1. Queue : 먼저 넣은 것이 먼저 나온다 (줄 서기)
        Queue<String> waiting = new ArrayDeque<>();
        waiting.offer("김자바");
        waiting.offer("이코딩");
        waiting.offer("박서버");
        System.out.println(waiting.peek());     // 김자바   (보기만 한다)
        System.out.println(waiting.poll());     // 김자바   (꺼내면서 제거)
        System.out.println(waiting);            // [이코딩, 박서버]

        waiting.clear();
        System.out.println(waiting.poll());     // null     (비어 있으면 null. remove()는 예외)

        // 2. Deque를 스택으로 : 나중에 넣은 것이 먼저 나온다 (뒤로 가기)
        Deque<String> history = new ArrayDeque<>();
        history.push("메인");
        history.push("목록");
        history.push("상세");
        System.out.println(history.pop());      // 상세
        System.out.println(history.peek());     // 목록

        // 3. PriorityQueue : 넣은 순서와 상관없이 우선순위가 가장 앞선 것부터 나온다
        Queue<Task> tasks = new PriorityQueue<>(Comparator.comparingInt(Task::priority));
        tasks.offer(new Task("문서 정리", 3));
        tasks.offer(new Task("장애 대응", 1));
        tasks.offer(new Task("코드 리뷰", 2));
        while (!tasks.isEmpty()) {
            System.out.println(tasks.poll().name());   // 장애 대응 -> 코드 리뷰 -> 문서 정리
        }
    }
}
