package com.ornek.hesapmakinesi;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class MainActivity extends Activity {
    private String expression = "";
    private boolean showingResult = false;
    private TextView screen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setFitsSystemWindows(true);

        screen = new TextView(this);
        screen.setTextSize(44);
        screen.setTextColor(Color.WHITE);
        screen.setGravity(Gravity.END | Gravity.BOTTOM);
        screen.setMaxLines(4);
        root.addView(screen, new LinearLayout.LayoutParams(-1, 0, 2));

        String[][] keys = {
                {"C", "⌫", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "−"},
                {"1", "2", "3", "+"},
                {"0", ".", "="}
        };
        for (String[] line : keys) {
            LinearLayout row = new LinearLayout(this);
            root.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
            for (final String key : line) {
                Button button = new Button(this);
                button.setText(key);
                button.setTextSize(26);
                button.setOnClickListener(v -> press(key));
                int width = key.equals("C") || key.equals("0") ? 2 : 1;
                row.addView(button, new LinearLayout.LayoutParams(0, -1, width));
            }
        }
        setContentView(root);
        show();
    }

    private void press(String key) {
        switch (key) {
            case "C":
                expression = "";
                showingResult = false;
                break;
            case "⌫":
                if (showingResult) expression = "";
                else if (!expression.isEmpty())
                    expression = expression.substring(0, expression.length() - 1);
                showingResult = false;
                break;
            case "+": addOperator('+'); break;
            case "−": addOperator('-'); break;
            case "×": addOperator('*'); break;
            case "÷": addOperator('/'); break;
            case "=":
                calculate();
                return;
            default:
                addNumber(key);
        }
        show();
    }

    private void addNumber(String key) {
        if (showingResult) expression = "";
        showingResult = false;
        if (expression.length() >= 60) return;

        // Şu an yazılmakta olan sayı
        int start = expression.length();
        while (start > 0 && "0123456789.".indexOf(expression.charAt(start - 1)) >= 0) start--;
        String number = expression.substring(start);

        if (key.equals(".")) {
            if (!number.contains(".")) expression += number.isEmpty() ? "0." : ".";
        } else if (number.equals("0")) {
            expression = expression.substring(0, start) + key;
        } else if (number.length() < 15) {
            expression += key;
        }
    }

    private void addOperator(char operator) {
        showingResult = false;
        if (expression.isEmpty()) {
            if (operator == '-') expression = "-";
            return;
        }
        if (expression.equals("-")) return;
        char last = expression.charAt(expression.length() - 1);
        if ("+-*/".indexOf(last) >= 0) {
            expression = expression.substring(0, expression.length() - 1);
        }
        expression += operator;
    }

    private void calculate() {
        if (expression.isEmpty() || "+-*/".indexOf(expression.charAt(expression.length() - 1)) >= 0) {
            screen.setText("İşlem eksik");
            return;
        }
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal term = BigDecimal.ONE;
        char pending = '*';   // çarpma ve bölme önce yapılır
        int i = 0;
        while (i < expression.length()) {
            int end = i + 1;  // ilk karakter rakam ya da baştaki eksi
            while (end < expression.length() && "+-*/".indexOf(expression.charAt(end)) < 0) end++;
            BigDecimal number = new BigDecimal(expression.substring(i, end));

            if (pending == '*') {
                term = term.multiply(number, MathContext.DECIMAL64);
            } else if (pending == '/') {
                if (number.signum() == 0) {
                    showError("Sıfıra bölünemez");
                    return;
                }
                term = term.divide(number, MathContext.DECIMAL64);
            } else {
                sum = sum.add(term, MathContext.DECIMAL64);
                term = pending == '-' ? number.negate() : number;
            }
            if (end < expression.length()) pending = expression.charAt(end);
            i = end + 1;
        }
        BigDecimal result = sum.add(term, MathContext.DECIMAL64);
        if (result.abs().compareTo(new BigDecimal("1E30")) > 0) {
            showError("Sayı çok büyük");
            return;
        }
        result = result.setScale(10, RoundingMode.HALF_UP);
        expression = result.signum() == 0 ? "0" : result.stripTrailingZeros().toPlainString();
        showingResult = true;
        show();
    }

    private void showError(String text) {
        expression = "";
        showingResult = false;
        screen.setText(text);
    }

    private void show() {
        screen.setText(expression.isEmpty() ? "0"
                : expression.replace('*', '×').replace('/', '÷').replace('-', '−'));
    }
}
