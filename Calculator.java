import java.util.Scanner;

/**
 * Console calculator that evaluates typed expressions.
 *
 * Examples:  2+2   |   10 / 4   |   (3 + 5) * 2   |   ٢+٢   |   2^3   |   -5 * 4
 *
 * Supports: + - * / % ^ , parentheses, decimals, negative numbers,
 * and Arabic-Indic digits (٠١٢٣٤٥٦٧٨٩).
 */
public class Calculator {

    // ---------- Recursive-descent expression parser ----------
    private static class Parser {
        private final String input;
        private int pos = 0;

        Parser(String input) {
            this.input = input;
        }

        double parse() {
            if (input.isEmpty()) {
                throw new IllegalArgumentException("Empty expression");
            }
            double value = parseExpression();
            if (pos < input.length()) {
                throw new IllegalArgumentException("Unexpected character '" + input.charAt(pos) + "'");
            }
            return value;
        }

        private char peek() {
            return pos < input.length() ? input.charAt(pos) : '\0';
        }

        // expression := term (('+' | '-') term)*
        private double parseExpression() {
            double value = parseTerm();
            while (true) {
                char c = peek();
                switch (c) {
                    case '+':
                        pos++;
                        value += parseTerm();
                        break;
                    case '-':
                        pos++;
                        value -= parseTerm();
                        break;
                    default:
                        return value;
                }
            }
        }

        
        /**
         * @return
         */
        private double parseTerm() {
            double value = parseUnary();
            while (true) {
                char c = peek();
                switch (c) {
                    case '*':
                        pos++;
                        value *= parseUnary();
                        break;
                    case '/':
                        pos++;
                        double divisor = parseUnary();
                        if (divisor == 0) {
                            throw new ArithmeticException("Cannot divide by zero");
                        }
                        value /= divisor;
                        break;
                    case '%':
                        pos++;
                        divisor = parseUnary();
                        if (divisor == 0) {
                            throw new ArithmeticException("Cannot take modulus by zero");
                        }
                        value %= divisor;
                        break;
                    default:
                        return value;
                }
            }
        }

        
        private double parseUnary() {
            char c = peek();
            if (c == '-') {
                pos++;
                return -parseUnary();
            }
            if (c == '+') {
                pos++;
                return parseUnary();
            }
            return parsePower();
        }

        // power := primary ('^' unary)?
        private double parsePower() {
            double base = parsePrimary();
            if (peek() == '^') {
                pos++;
                double exponent = parseUnary();
                return Math.pow(base, exponent);
            }
            return base;
        }

        
        private double parsePrimary() {
            char c = peek();

            if (c == '(') {
                pos++;
                double value = parseExpression();
                if (peek() != ')') {
                    throw new IllegalArgumentException("Missing closing parenthesis");
                }
                pos++;
                return value;
            }

            if (Character.isDigit(c) || c == '.') {
                int start = pos;
                while (Character.isDigit(peek()) || peek() == '.') {
                    pos++;
                }
                try {
                    return Double.parseDouble(input.substring(start, pos));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid number '" + input.substring(start, pos) + "'");
                }
            }

            if (pos >= input.length()) {
                throw new IllegalArgumentException("Unexpected end of expression");
            }
            throw new IllegalArgumentException("Unexpected character '" + c + "'");
        }
    }

    

    static String normalize(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c >= '\u0660' && c <= '\u0669') {         
                sb.append((char) ('0' + (c - '\u0660')));
            } else if (c >= '\u06F0' && c <= '\u06F9') {   
                sb.append((char) ('0' + (c - '\u06F0')));
            } else if (c == '\u00D7') {                    
                sb.append('*');
            } else if (c == '\u00F7') {                    
                sb.append('/');
            } else if (c == '\u066B') {                   
                sb.append('.');
            } else if (!Character.isWhitespace(c)) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static double evaluate(String expression) {
        double result = new Parser(normalize(expression)).parse();
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            throw new ArithmeticException("Result is not a valid number");
        }
        return result;
    }

    static String format(double value) {
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }


    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in, "UTF-8")) {
            System.out.println("===== Java Calculator =====");
            System.out.println("Type an expression like: 2+2  |  10/4  |  (3+5)*2  |  2^3  |  \u0662+\u0662");
            System.out.println("Operators: + - * / % ^   and parentheses ( )");
            System.out.println("Type 'exit' to quit.\n");
            
            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String line = scanner.nextLine().trim();
                
                if (line.isEmpty()) {
                    continue;
                }
                if (line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("quit")
                        || line.equals("q") || line.equals("\u062E\u0631\u0648\u062C")) {
                    System.out.println("Goodbye!");
                    break;
                }
                
                try {
                    System.out.println("= " + format(evaluate(line)));
                } catch (ArithmeticException | IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
    }
}