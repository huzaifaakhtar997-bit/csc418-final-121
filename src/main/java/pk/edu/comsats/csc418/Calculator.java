package pk.edu.comsats.csc418;

public class Calculator {

    private static final int SCORE_K = 6;
    private static final int SCORE_C = 4;

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }

    /** Personalised score formula for N = 121: score(x) = x * 6 + 4. */
    public int score(int x) {
        return x * SCORE_K + SCORE_C;
    }
}
