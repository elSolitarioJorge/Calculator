package com.example.calculator;

import android.util.Log;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class ExpressionEvaluator {
    private final CalculatorModel model;

    public ExpressionEvaluator(CalculatorModel model) {
        this.model = model;
    }

    public void evaluateExpression(String expression) {
        try {
            if (expression == null || expression.trim().isEmpty()) {
                model.setCurrentResult("");
                return;
            }

            if (isOperator(expression.charAt(expression.length() - 1))) {
                expression = expression.substring(0, expression.length() - 1);
            }
            String balancedExpression = balanceBrackets(expression);
            if (balancedExpression == null) {
                model.setCurrentResult("括号不匹配");
                return;
            }
            if (model.isLastInputWasEqual()) {
                model.setCurrentInput(balancedExpression);
            }
            List<String> rpnTokens = infixToRPN(balancedExpression);
            model.setCurrentResult(rpnTokens == null ? "括号不能为空" : calculateRPN(rpnTokens));
        } catch (Exception e) {
            model.setCurrentResult("出错");
        }
    }

    private String balanceBrackets(String expression) {
        int bracketCount = 0;
        StringBuilder builder = new StringBuilder(expression);
        for (int i = 0; i < builder.length(); i++) {
            if (builder.charAt(i) == '(') {
                bracketCount++;
            }
            if (builder.charAt(i) == ')') {
                bracketCount--;
            }
        }
        while (bracketCount > 0) {
            builder.append(")");
            bracketCount--;
        }
        return bracketCount < 0 ? null : builder.toString();
    }

    private List<String> infixToRPN(String expression) {
        List<String> output = new ArrayList<>();
        Stack<String> operatorStack = new Stack<>();

        StringBuilder currentToken = new StringBuilder();
        boolean expectOperand = true;
        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);
            if (Character.isDigit(c) || c == '.') {
                currentToken.setLength(0);
                while (i < expression.length() &&
                        (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                    currentToken.append(expression.charAt(i++));
                }
                i--;
                output.add(currentToken.toString());
                expectOperand = false;
            } else if (isOperator(c) || c == '(' || c == ')') {
                if (c == '(') {
                    if (i + 1 < expression.length() && expression.charAt(i + 1) == ')') {
                        return null;
                    }
                    operatorStack.push("(");
                    expectOperand = true;
                } else if (c == ')') {
                    while (!operatorStack.isEmpty() && !operatorStack.peek().equals("(")) {
                        output.add(operatorStack.pop());
                    }
                    if (!operatorStack.isEmpty() && operatorStack.peek().equals("(")) {
                        operatorStack.pop();
                    }
                    expectOperand = false;
                } else {
                    String operator;
                    if (c == '-' && expectOperand) {
                        int negCount = 1;
                        while (i + 1 < expression.length() && expression.charAt(i + 1) == '-') {
                            negCount++;
                            i++;
                        }
                        if (negCount % 2 == 0) {
                            continue;
                        } else {
                            operator = "u-";
                        }
                    } else {
                        operator = String.valueOf(c);
                    }
                    while (!operatorStack.isEmpty() &&
                            !operatorStack.peek().equals("(") &&
                            model.getOperatorPrecedence().getOrDefault(operatorStack.peek(), 0) >=
                                    model.getOperatorPrecedence().getOrDefault(operator, 0)) {
                        output.add(operatorStack.pop());
                    }
                    operatorStack.push(operator);
                    expectOperand = true;
                }
            }
        }
        while (!operatorStack.isEmpty()) {
            output.add(operatorStack.pop());
        }
        return output;
    }

    private String calculateRPN(List<String> tokens) {
        try {
            Stack<BigDecimal> stack = new Stack<>();
            for (String token : tokens) {
                if (token.matches("-?\\d+(\\.\\d+)?")) {
                    stack.push(new BigDecimal(token));
                } else if (token.equals("u-")) {
                    if (stack.isEmpty()) {
                        return "出错";
                    }
                    BigDecimal operand = stack.pop();
                    stack.push(operand.negate());
                } else {
                    if (stack.size() < 2) {
                        return "出错";
                    }

                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    BigDecimal result = null;
                    switch(token) {
                        case "+":
                            result = a.add(b);
                            break;
                        case "-":
                            result = a.subtract(b);
                            break;
                        case "×":
                            result = a.multiply(b);
                            break;
                        case "÷":
                            if (b.compareTo(BigDecimal.ZERO) == 0) {
                                return "不能除以0";
                            }
                            result = a.divide(b, 20, RoundingMode.HALF_UP).stripTrailingZeros();
                            break;
                        default:
                            return "出错";
                    }
                    stack.push(result);
                }
            }
            while (stack.size() > 1) {
                BigDecimal b = stack.pop();
                BigDecimal a = stack.pop();
                stack.push(a.multiply(b));
            }
            return stack.pop().toString();
        } catch (Exception e) {
            return "出错";
        }
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '×' || c == '÷';
    }
}
