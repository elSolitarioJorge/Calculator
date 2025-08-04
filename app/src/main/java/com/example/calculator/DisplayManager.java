package com.example.calculator;

import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.LinkedList;
import java.util.Locale;

public class DisplayManager {
    private static final float MAX_EQUATION_TEXT_SIZE_SP = 50f;
    private static final float MIN_EQUATION_TEXT_SIZE_SP = 22f;
    private static final float MIN_EQUATION_SIZE_SP = 22f;
    private static final float MAX_RESULT_SIZE_SP = 48f;
    private static final float MAX_RESULT_TEXT_SIZE_SP = 25f;
    private static final float MIN_RESULT_TEXT_SIZE_SP = 22f;
    private static final int MAX_RESULT_LENGTH = 20;

    private final TextView tvEquation;
    private final TextView tvResult;
    private final LinearLayout historyContainer;
    private final Button clearStandard;
    private final Button clearScience;

    private int maxEquationWidth = 0;
    private int maxResultWidth = 0;

    public DisplayManager(TextView tvEquation, TextView tvResult, LinearLayout historyContainer,
                          Button clearStandard, Button clearScience) {
        this.tvEquation = tvEquation;
        this.tvResult = tvResult;
        this.historyContainer = historyContainer;
        this.clearStandard = clearStandard;
        this.clearScience = clearScience;
    }

    public void setMaxEquationWidth(int width) {
        this.maxEquationWidth = width;
    }

    public void setMaxResultWidth(int width) {
        this.maxResultWidth = width;
    }

    public void updateEquationDisplay(String expression, boolean isEqualPressed) {
        String displayText = TextUtils.isEmpty(expression) ? "0" : formatExpression(expression);
        tvEquation.setText(displayText);

        if (isEqualPressed) {
            tvEquation.setTextSize(TypedValue.COMPLEX_UNIT_SP, MIN_EQUATION_SIZE_SP);
            tvEquation.setTextColor(Color.GRAY);
        } else {
            adjustEquationTextSize(displayText);
            tvEquation.setTextColor(Color.BLACK);
        }
    }

    public void updateResultDisplay(String result, boolean isEqualPressed) {
        if (!TextUtils.isEmpty(result)) {
            String displayText = "= " + (result.length() > MAX_RESULT_LENGTH
                    ? convertToScientificNotation(result).replace('E', 'e')
                    : formatResult(result));

            tvResult.setText(displayText);
            if (isEqualPressed) {
                applyResultMaxSizeEffect(displayText);
                tvResult.setTextColor(Color.BLACK);
            } else {
                adjustResultTextSize(displayText);
                tvResult.setTextColor(Color.GRAY);
            }
            tvResult.setVisibility(TextView.VISIBLE);
        } else {
            tvResult.setVisibility(TextView.GONE);
        }
    }

    private void applyResultMaxSizeEffect(String text) {

        float targetSize = calculateOptimalResultSize(text);

        tvResult.setTextSize(TypedValue.COMPLEX_UNIT_SP, targetSize);
    }
    private float calculateOptimalResultSize(String text) {
        Paint paint = new Paint(tvResult.getPaint());

        paint.setTextSize(spToPx(MAX_RESULT_SIZE_SP));
        float maxSizeWidth = paint.measureText(text);

        if (maxSizeWidth <= maxEquationWidth) {
            return MAX_RESULT_SIZE_SP;
        }

        return findOptimalTextSize(
                paint,
                text,
                maxEquationWidth,
                MIN_RESULT_TEXT_SIZE_SP,
                MAX_RESULT_SIZE_SP
        );
    }

    private String convertToScientificNotation(String numberStr) {
        try {
            BigDecimal number = new BigDecimal(numberStr);

            DecimalFormat scientificFormat = new DecimalFormat("0.###############E0");
            scientificFormat.setRoundingMode(RoundingMode.HALF_UP);

            return scientificFormat.format(number);
        } catch (NumberFormatException e) {
            return numberStr;
        }
    }

    public String getHistory(String expression, String result) {
        return formatExpression(expression) + "= " + formatResult(result);
    }

    public void updateHistoryDisplay(LinkedList<String> historyRecords) {
        historyContainer.removeAllViews();

        if (historyRecords.isEmpty()) {
            historyContainer.setVisibility(LinearLayout.INVISIBLE);
            return;
        }

        historyContainer.setVisibility(LinearLayout.VISIBLE);
        for (String record : historyRecords) {
            TextView textView = new TextView(tvEquation.getContext());
            textView.setText(record);
            textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            textView.setGravity(Gravity.END);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.bottomMargin = 30;
            textView.setLayoutParams(params);
            historyContainer.addView(textView);
        }
    }

    public void updateClearButton(boolean isClearMode) {
        clearStandard.setText(isClearMode ? "C" : "AC");
        clearScience.setText(isClearMode ? "C" : "AC");
    }

    private void adjustResultTextSize(String text) {
        Paint paint = new Paint(tvResult.getPaint());
        float targetSize = findOptimalTextSize(
                paint,
                text,
                maxResultWidth,
                MIN_RESULT_TEXT_SIZE_SP,
                MAX_RESULT_TEXT_SIZE_SP
        );
        tvResult.setTextSize(TypedValue.COMPLEX_UNIT_SP, targetSize);
    }

    private void adjustEquationTextSize(String text) {
        if (maxEquationWidth <= 0) return;

        Paint paint = new Paint(tvEquation.getPaint());
        float targetSize = findOptimalTextSize(
                paint,
                text,
                maxEquationWidth,
                MIN_EQUATION_TEXT_SIZE_SP,
                MAX_EQUATION_TEXT_SIZE_SP
        );

        tvEquation.setTextSize(TypedValue.COMPLEX_UNIT_SP, targetSize);

        if (targetSize <= MIN_EQUATION_TEXT_SIZE_SP) {
            String newText = insertLineBreaks(text);
            tvEquation.setText(newText);
        }
    }

    private float findOptimalTextSize(Paint paint, String text, float maxWidth, float minSp, float maxSp) {
        float low = minSp;
        float high = maxSp;
        float precision = 0.5f;

        while (high - low > precision) {
            float mid = (low + high) / 2;
            paint.setTextSize(spToPx(mid));
            float width = paint.measureText(text);

            if (width < maxWidth) {
                low = mid;
            } else {
                high = mid;
            }
        }
        return low;
    }

    private float spToPx(float sp) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                sp,
                tvEquation.getResources().getDisplayMetrics()
        );
    }

    private String insertLineBreaks(String text) {
        if (text.isEmpty() || maxEquationWidth <= 0) {
            return text;
        }

        Paint paint = tvEquation.getPaint();
        StringBuilder builder = new StringBuilder(text.length() * 2);
        int start = 0;
        int length = text.length();
        while (start < length) {
            int charCount = paint.breakText(text, start, length, true, maxEquationWidth, null);
            if (charCount <= 0) {
                builder.append(text, start, length);
                break;
            }

            int end = start + charCount;
            if (end >= length) {
                builder.append(text, start, length);
                break;
            }

            int operatorPos = findLastOperatorIndex(text, start, end - 1);
            int breakIndex = operatorPos != -1 ? operatorPos : end;
            builder.append(text, start, breakIndex);
            if (breakIndex < length) {
                builder.append('\n');
            }
            start = breakIndex;
        }
        return builder.toString();
    }

    private int findLastOperatorIndex(CharSequence text, int start, int end) {
        char[] operators = {'+', '-', '×', '÷', '(', ')'};
        for (int i = end; i >= start; i--) {
            for (char op : operators) {
                if (text.charAt(i) == op) {
                    return i;
                }
            }
        }
        return -1;
    }

    private String formatExpression(String expression) {
        StringBuilder result = new StringBuilder();
        StringBuilder currentNumber = new StringBuilder();
        boolean isDecimal = false;

        for (char c : expression.toCharArray()) {
            if (Character.isDigit(c) || c == '.') {
                currentNumber.append(c);
                if (c == '.') isDecimal = true;
            } else {
                if (currentNumber.length() > 0) {
                    result.append(formatNumber(currentNumber.toString(), isDecimal));
                    currentNumber.setLength(0);
                    isDecimal = false;
                }
                result.append(c);
            }
        }

        if (currentNumber.length() > 0) {
            result.append(formatNumber(currentNumber.toString(), isDecimal));
        }

        return result.toString();
    }

    private String formatNumber(String number, boolean isDecimal) {
        try {
            if (isDecimal) {
                int dotIndex = number.indexOf('.');
                String integerPart = number.substring(0, dotIndex);
                String decimalPart = number.substring(dotIndex);
                return formatIntegerPart(integerPart) + decimalPart;
            } else {
                return formatIntegerPart(number);
            }
        } catch (Exception e) {
            return number;
        }
    }

    private String formatIntegerPart(String integerPart) {
        if (integerPart.isEmpty()) return "0";

        try {
            DecimalFormat formatter = new DecimalFormat("#,###", new DecimalFormatSymbols(Locale.US));
            return formatter.format(new BigDecimal(integerPart));
        } catch (NumberFormatException e) {
            return integerPart;
        }
    }

    private String formatResult(String result) {
        try {
            String[] parts = result.split("\\.");
            String integerPart = formatIntegerPart(parts[0]);
            if (parts.length == 1) {
                return integerPart;
            }
            String decimalPart = parts[1];

            int endIndex = decimalPart.length();
            while (endIndex > 0 && decimalPart.charAt(endIndex - 1) == '0') {
                endIndex--;
            }
            decimalPart = decimalPart.substring(0, endIndex);

            if (decimalPart.isEmpty()) {
                return integerPart;
            }
            return integerPart + "." + decimalPart;
        } catch (Exception e) {
            return result;
        }
    }
}
