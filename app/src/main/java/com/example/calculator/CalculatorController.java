package com.example.calculator;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.core.widget.NestedScrollView;

import java.util.List;

public class CalculatorController {
    private DatabaseHelper dbHelper;
    private static final int MAX_NUMBER_LENGTH = 20;
    private final CalculatorModel model;
    private final ExpressionEvaluator evaluator;
    private final HistoryManager historyManager;
    private final DisplayManager displayManager;
    private final NestedScrollView nsvDisplay;

    public CalculatorController(Context context, CalculatorModel model, ExpressionEvaluator evaluator,
                                HistoryManager historyManager, DisplayManager displayManager,
                                NestedScrollView nsvDisplay) {
        this.dbHelper = new DatabaseHelper(context);
        this.model = model;
        this.evaluator = evaluator;
        this.historyManager = historyManager;
        this.displayManager = displayManager;
        this.nsvDisplay = nsvDisplay;
    }

    public void onNumberClicked(String number) {
        if (model.isLastInputWasEqual()) {
            displayManager.updateHistoryDisplay(historyManager.getHistoryRecords());
            model.setCurrentInput("");
        }
        String lastNumber = getLastNumber();
        if (lastNumber.length() < MAX_NUMBER_LENGTH) {
            if (!model.getCurrentInput().isEmpty() || !"0".equals(number)) {
                model.setCurrentInput(model.getCurrentInput() + number);
            }
        }

        model.setLastInputWasEqual(false);
        model.setLastInputWasOperator(false);
        model.setClearMode(true);
        updateDisplay();
    }

    public void onOperatorClicked(String operator) {
        if (model.isLastInputWasEqual()) {
            displayManager.updateHistoryDisplay(historyManager.getHistoryRecords());
        }

        if ((model.getCurrentInput().isEmpty() || "-".equals(model.getCurrentInput())) && !"-".equals(operator)) {
            model.setCurrentInput("0");
        }

        if (!model.getCurrentInput().isEmpty() && isOperator(model.getCurrentInput().charAt(model.getCurrentInput().length() - 1))) {
            if (!"-".equals(operator)) {
                model.setCurrentInput(model.getCurrentInput().substring(0, model.getCurrentInput().length() - 1) + operator);
            } else if (model.getCurrentInput().charAt(model.getCurrentInput().length() - 1) != '-') {
                model.setCurrentInput(model.getCurrentInput() + "(-");
            }
        } else {
            model.setCurrentInput(model.getCurrentInput() + operator);
        }

        model.setLastInputWasOperator(true);
        model.setLastInputWasEqual(false);
        model.setClearMode(true);
        updateDisplay();
    }

    public void onParenthesisClicked(String parenthesis) {
        if (model.isLastInputWasEqual()) {
            model.setCurrentInput("");
            displayManager.updateHistoryDisplay(historyManager.getHistoryRecords());
        }
        model.setCurrentInput(model.getCurrentInput() + parenthesis);

        model.setLastInputWasEqual(false);
        model.setLastInputWasOperator(false);
        model.setClearMode(true);
        updateDisplay();
    }

    public void onClearClicked() {
        if (model.isClearMode()) {
            model.setCurrentInput("");
            model.setCurrentResult("");
            displayManager.updateEquationDisplay(model.getCurrentInput(), false);
            displayManager.updateResultDisplay(model.getCurrentResult(), false);
        } else {
            historyManager.clearHistory();
            displayManager.updateHistoryDisplay(historyManager.getHistoryRecords());
        }
        model.setClearMode(false);
        model.setLastInputWasOperator(false);
        model.setLastInputWasEqual(false);
        displayManager.updateClearButton(model.isClearMode());
    }

    public void onBackspaceClicked() {
        if (!model.getCurrentInput().isEmpty() && !model.isLastInputWasEqual()) {
            String newInput = model.getCurrentInput().substring(0, model.getCurrentInput().length() - 1);
            if (newInput.length() == 1 && newInput.charAt(0) == '-') {
                newInput = "";
            }
            model.setCurrentInput(newInput);

            if (!newInput.isEmpty()) {
                char lastChar = newInput.charAt(newInput.length() - 1);
                model.setLastInputWasOperator(isOperator(lastChar));
            }
        }

        model.setLastInputWasOperator(false);
        model.setClearMode(!model.getCurrentInput().isEmpty());
        updateDisplay();
    }

    public void onPointClicked() {
        if (model.isLastInputWasEqual()) {
            model.setCurrentInput("0.");
            displayManager.updateHistoryDisplay(historyManager.getHistoryRecords());
        } else if (model.getCurrentInput().isEmpty() || model.isLastInputWasOperator()) {
            model.setCurrentInput(model.getCurrentInput() + "0.");
        } else {
            String lastNumber = getLastNumber();
            if (!lastNumber.contains(".")) {
                model.setCurrentInput(model.getCurrentInput() + ".");
            }
        }

        model.setLastInputWasEqual(false);
        model.setLastInputWasOperator(false);
        model.setClearMode(true);
        updateDisplay();
    }

    public void onEqualClicked() {
        model.setLastInputWasEqual(true);
        model.setLastInputWasOperator(false);

        updateDisplay();

        String newHistory = displayManager.getHistory(model.getCurrentInput(), model.getCurrentResult());
        historyManager.addRecord(newHistory);

        dbHelper.addHistory(model.getCurrentInput(), model.getCurrentResult());

        if (!model.getCurrentResult().isEmpty() && !Character.isDigit(model.getCurrentResult().charAt(0))) {
            model.setCurrentInput("");
            model.setCurrentResult("");
        } else {
            model.setCurrentInput(model.getCurrentResult());
        }
    }

    public void updateDisplay() {
        evaluator.evaluateExpression(model.getCurrentInput());
        displayManager.updateEquationDisplay(model.getCurrentInput(), model.isLastInputWasEqual());
        displayManager.updateResultDisplay(model.getCurrentResult(), model.isLastInputWasEqual());
        displayManager.updateClearButton(model.isClearMode());
        nsvDisplay.post(() -> nsvDisplay.fullScroll(View.FOCUS_DOWN));
    }

    public List<DatabaseHelper.HistoryItem> getAllHistory() {
        return dbHelper.getAllHistory();
    }

    public void deleteHistoryItem(int id) {
        dbHelper.deleteHistoryItem(id);
    }

    public void clearAllHistory() {
        dbHelper.clearAllHistory();
    }

    public void setExpression(String expression) {
        model.setCurrentInput(expression);
        model.setLastInputWasEqual(false);
        model.setLastInputWasOperator(false);
        updateDisplay();
    }

    private String getLastNumber() {
        String input = model.getCurrentInput();
        int i = input.length() - 1;
        while (i >= 0) {
            char c = input.charAt(i);
            if (isOperator(c) || c == ')' || c == '(') {
                return input.substring(i + 1);
            }
            i--;
        }
        return input;
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '×' || c == '÷';
    }
}
