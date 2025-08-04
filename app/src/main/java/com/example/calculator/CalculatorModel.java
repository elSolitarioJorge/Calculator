package com.example.calculator;

import java.util.HashMap;
import java.util.Map;

public class CalculatorModel {
    private String currentInput = "";
    private String currentResult = "";
    private boolean lastInputWasOperator = false;
    private boolean lastInputWasEqual = false;
    private boolean isClearMode = false;

    private static final Map<String, Integer> OPERATOR_PRECEDENCE = new HashMap<>();

    static {
        OPERATOR_PRECEDENCE.put("+", 1);
        OPERATOR_PRECEDENCE.put("-", 1);
        OPERATOR_PRECEDENCE.put("×", 2);
        OPERATOR_PRECEDENCE.put("÷", 2);
        OPERATOR_PRECEDENCE.put("u-", 3);
    }

    // Getter 和 Setter
    public String getCurrentInput() {
        return currentInput;
    }

    public void setCurrentInput(String input) {
        this.currentInput = input;
    }

    public String getCurrentResult() {
        return currentResult;
    }

    public void setCurrentResult(String result) {
        this.currentResult = result;
    }

    public boolean isLastInputWasOperator() {
        return lastInputWasOperator;
    }

    public void setLastInputWasOperator(boolean value) {
        this.lastInputWasOperator = value;
    }

    public boolean isLastInputWasEqual() {
        return lastInputWasEqual;
    }

    public void setLastInputWasEqual(boolean value) {
        this.lastInputWasEqual = value;
    }

    public boolean isClearMode() {
        return isClearMode;
    }

    public void setClearMode(boolean value) {
        this.isClearMode = value;
    }

    public Map<String, Integer> getOperatorPrecedence() {
        return OPERATOR_PRECEDENCE;
    }
}
