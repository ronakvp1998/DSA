package StreamProblems.ImpProblems;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Test {
    int instanceVariable = 10;
    static int staticVariable = 20;

    class NestedClass{
        public void print(){
            System.out.println("staticVariable " + staticVariable);
            System.out.println("instanceVariable " + instanceVariable);
        }

        static void print2(){
            System.out.println("staticVariable " + staticVariable);
        }
    }

    public static void main(String[] args) {
        Test n1 = new Test();
        Test.NestedClass nestedClass = n1.new NestedClass();
        nestedClass.print();

        Test.NestedClass.print2();
    }
}

class Test2{
    public static void main( String[] args) {
        Test.NestedClass t1 = new Test().new NestedClass();
        t1.print();

        Test.NestedClass.print2();
    }
}
