package calculator;

import java.math.BigInteger;
import java.util.*;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, BigInteger> vars = new HashMap<>();
        while (true) {
            String s = scanner.nextLine().trim();
            switch (s) {
                case "" -> {
                    continue;
                }
                case "/help" -> {
                    System.out.println("The program calculates the sum of numbers");
                    continue;
                }
                case "/exit" -> {
                    System.out.println("Bye!");
                    return;
                }
            }
            if (s.startsWith("/")) {
                System.out.println("Unknown command");
                continue;
            }

            s = s.replaceFirst("^\\++", "").trim();
            String[] elements;
            if (s.matches("[a-zA-Z]+")) {
                if (vars.containsKey(s)) {
                    System.out.println(vars.get(s));
                } else {
                    System.out.println("Unknown variable");
                }
            } else if (s.contains("=")) {
                elements = s.replace("\\s+", "").split("=");
                if (elements.length > 2) {
                    System.out.println("Invalid assignment");
                    continue;
                }
                String left = elements[0].trim();
                String right = elements[1].trim();
                if (!left.matches("[a-zA-Z]+")) {
                    System.out.println("Invalid identifier");
                    continue;
                } else if (right.matches("-*\\d+")) {
                    vars.put(left, new BigInteger(right));
                    continue;
                } else if (!vars.containsKey(right)) {
                    System.out.println("Invalid identifier");
                    continue;
                }
                vars.put(left, vars.get(right));
            } else {
                if (s.replace("(", "").length() != s.replace(")", "").length()
                    || s.contains("**")
                    || s.contains("//")
                ){
                    System.out.println("Invalid expression");
                    continue;
                }
                s = s.replace("(", " ( ").replace(")", " ) ");
                elements = s.split("\\s+");
                Stack<String> operators = new Stack<>();
                Deque<String> reversePolishNotation = new ArrayDeque<>();
                // Creating RNP
                for (String e : elements) {
                    if (e.matches("-*\\d+")) {
                        reversePolishNotation.addLast(e);
                    } else if (e.matches("[a-zA-Z]+")) {
                        if (!vars.containsKey(e)) {
                            System.out.println("Unknown variable");
                        } else {
                            reversePolishNotation.addLast(String.valueOf(vars.get(e)));
                        }
                    } else if (e.equals("(")) {
                        operators.add(e);
                    } else if (e.equals(")")) {
                        while (!operators.isEmpty() && !operators.peek().equals("(")) {
                            reversePolishNotation.addLast(operators.pop());
                        }
                        if (!operators.isEmpty() && operators.peek().equals("(")) operators.pop();
                    } else if (e.matches("[+\\-*/^]+")) {
                        if (e.contains("+") && e.length() > 1) e = "+";
                        else if (e.contains("-") && e.length() > 1) e = e.length() % 2 == 1 ? "-" : "+";

                        if (operators.isEmpty()) operators.add(e);
                        else if (e.equals("^")) operators.add(e);
                        else if (e.matches("[*/]") && operators.peek().matches("[+-]")) operators.add(e);
                        else if (e.matches("[+-]")) {
                            while (!operators.isEmpty() && !operators.peek().equals("(")) {
                                reversePolishNotation.addLast(operators.pop());
                            }
                            operators.add(e);
                        } else {
                            while (!operators.isEmpty() && !operators.peek().matches("[(+-]")) {
                                reversePolishNotation.addLast(operators.pop());
                            }
                            operators.add(e);
                        }
                    }
                }
                while (!operators.isEmpty()) {
                    reversePolishNotation.addLast(operators.pop());
                }
                // Evaluating RNP
                Stack<BigInteger> nums = new Stack<>();
                for (String num : reversePolishNotation) {
                    if (num.matches("-*\\d+")) nums.add(new BigInteger(num));
                    else {
                        BigInteger b = nums.pop();
                        BigInteger a = nums.pop();
                        BigInteger res = BigInteger.ZERO;
                        switch (num) {
                            case "+" -> res = a.add(b);
                            case "-" -> res = a.subtract(b);
                            case "*" -> res = a.multiply(b);
                            case "/" -> res = a.divide(b);
                            case "^" -> {
                                if (Objects.equals(b, BigInteger.ZERO)) res = BigInteger.ONE;
                                else if (Objects.equals(b, BigInteger.ONE)) res = a;
                                res = BigInteger.ONE;
                                while (b.compareTo(BigInteger.ZERO) > 0) {
                                    res = res.multiply(a);
                                    b = b.subtract(BigInteger.ONE);
                                }
                            }
                        }
                        nums.push(res);
                    }
                }
                System.out.println(nums.pop());
            }
        }
    }
}