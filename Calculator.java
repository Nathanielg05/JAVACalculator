
import java.util.Scanner;
import java.util.Stack;
import java.util.*;

public class Calculator {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter a mathematical expression:");
        String input = scanner.nextLine();

        try {
            checkExpression(input);
            double result = evaluateExpression(input);
            System.out.println("Result: " + result);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //Checks if the expression is correctly formatted for calculations
    public static void checkExpression(String expr) {
        Stack<Character> stack = new Stack<>();
        for (int i = 0; i < expr.length(); i++) {
            char ch = expr.charAt(i);
            if (!Character.isDigit(ch) && "+-*/^() ".indexOf(ch) == -1) {
                throw new IllegalArgumentException("Invalid character '" + ch + "' at position " + i);
            }
            if (ch == '(') stack.push(ch);
            if (ch == ')') {
                if (stack.isEmpty()) throw new IllegalArgumentException("Unmpaired closing parenthesis at position " + i);
                stack.pop();
            }
        }
        if (!stack.isEmpty()) {
            throw new IllegalArgumentException("Missing closing parenthesis.");
        }
    }

   //Converts infix to postfix
    public static double evaluateExpression(String expr) {
        List<String> postfix = infixToPostfix(expr);
        return evaluatePostfix(postfix);
    }

    private static List<String> infixToPostfix(String expr) {
        List<String> output = new ArrayList<>();
        Stack<Character> operators = new Stack<>();
        StringTokenizer tokenizer = new StringTokenizer(expr, "+-*/^() ", true);

        String prevToken = "";
        while (tokenizer.hasMoreTokens()) {
            String token = tokenizer.nextToken().trim();
            if (token.isEmpty()) continue;

            if (token.matches("\\d+")) { // Number
                output.add(token);
            } else if (token.equals("(")) {
                operators.push(token.charAt(0));
            } else if (token.equals(")")) {
                while (!operators.isEmpty() && operators.peek() != '(') {
                    output.add(String.valueOf(operators.pop()));
                }
                if (operators.isEmpty()) {
                    throw new IllegalArgumentException("Unmatched closing parenthesis.");
                }
                operators.pop(); // Remove '('
            } else if ("+-*/^".contains(token)) {
                while (!operators.isEmpty() && precedence(operators.peek()) >= precedence(token.charAt(0))) {
                    output.add(String.valueOf(operators.pop()));
                }
                operators.push(token.charAt(0));
            } else {
                throw new IllegalArgumentException("Unexpected token '" + token + "'");
            }
            prevToken = token;
        }

        while (!operators.isEmpty()) {
            char op = operators.pop();
            if (op == '(') throw new IllegalArgumentException("Missing closing parenthesis.");
            output.add(String.valueOf(op));
        }

        return output;
    }

    //calculates the expression in postfix notation
    private static double evaluatePostfix(List<String> postfix) {
        Stack<Double> stack = new Stack<>();

        for (String token : postfix) {
            if (token.matches("\\d+")) {
                stack.push(Double.parseDouble(token));
            } else {
                if (stack.size() < 2) throw new IllegalArgumentException("Invalid expression.");
                double b = stack.pop();
                double a = stack.pop();
                switch (token) {
                    case "+": stack.push(a + b); break;
                    case "-": stack.push(a - b); break;
                    case "*": stack.push(a * b); break;
                    case "/":
                        if (b == 0) throw new ArithmeticException("Division by zero ERR.");
                        stack.push(a / b);
                        break;
                    case "^": stack.push(Math.pow(a, b)); break;
                    default: throw new IllegalArgumentException("Unexpected operator " + token);
                }
            }
        }

        if (stack.size() != 1) throw new IllegalArgumentException("Malformed expression.");
        return stack.pop();
    }

    //operator predence
    private static int precedence(char operator) {
        switch (operator) {
            case '+': case '-': return 1;
            case '*': case '/': return 2;
            case '^': return 3;
            default: return -1;
        }
    }
}
