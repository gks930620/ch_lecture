package P4제네릭메소드;

public class 제네릭메소드Main {
    public static void main(String[] args) {
        //제네릭 메소드는  리턴타입 앞에 <T>를 직접 선언한 메소드. (아래 boxing의  static <T> Box<T> 에서 맨 앞 <T>)
        //  리턴타입이 제네릭인지는 상관없다. void여도 <T>를 선언했으면 제네릭 메소드 (ch11 문서 2.2의 swap)
        //  T에 해당하는 걸 그냥 return하는 메소드랑  Box<T>를 return하는 메소드는 다르다.
        // Box<String> 이랑 Box<Integer>는 엄연히 다른 타입.

        Box<String> boxString = boxing("boxString");
        System.out.println(boxString.getContent());

        Box<Integer> boxInteger = boxing(500);
        System.out.println(boxInteger.getContent());
    }
    private  static <T> Box<T> boxing(T t){
        Box<T> box = new Box<>(t);
        return box;
    }

}
