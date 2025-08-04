package com.example.calculator;

import android.content.Intent;
import android.os.Bundle;
import android.transition.ChangeBounds;
import android.transition.Fade;
import android.transition.Slide;
import android.transition.TransitionManager;
import android.transition.TransitionSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.PopupMenu;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;

import com.example.calculator.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private CalculatorController controller;
    private boolean isSimpleMode = true;

    private static final int REQUEST_HISTORY = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        // 初始化MVC组件
        CalculatorModel model = new CalculatorModel();
        ExpressionEvaluator evaluator = new ExpressionEvaluator(model);
        HistoryManager historyManager = new HistoryManager();

        DisplayManager displayManager = new DisplayManager(
                binding.tvEquation,
                binding.tvResult,
                binding.history,
                binding.btnClearStandard,
                binding.btnClearScience
        );

        controller = new CalculatorController(
                this,
                model,
                evaluator,
                historyManager,
                displayManager,
                binding.nsvDisplay
        );
        binding.menuMain.setOnClickListener(v -> setMenuListener());
        setupButtonListeners();
        binding.tvEquation.getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        binding.tvEquation.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        binding.tvResult.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        int maxEquationWidth = binding.tvEquation.getWidth() -
                                binding.tvEquation.getPaddingLeft() -
                                binding.tvEquation.getPaddingRight();
                        int maxResultWidth = binding.tvResult.getWidth() -
                                binding.tvResult.getPaddingLeft() -
                                binding.tvResult.getPaddingRight();
                        displayManager.setMaxEquationWidth(maxEquationWidth);
                        displayManager.setMaxResultWidth(maxResultWidth);
                    }
                });
        controller.updateDisplay();
    }

    private void setupButtonListeners() {
        Button[] numberButtons = {
                binding.btn0Standard, binding.btn1Standard, binding.btn2Standard,
                binding.btn3Standard, binding.btn4Standard, binding.btn5Standard,
                binding.btn6Standard, binding.btn7Standard, binding.btn8Standard,
                binding.btn9Standard, binding.btn0Science, binding.btn1Science,
                binding.btn2Science, binding.btn3Science, binding.btn4Science,
                binding.btn5Science, binding.btn6Science, binding.btn7Science,
                binding.btn8Science, binding.btn9Science
        };

        for (Button btn : numberButtons) {
            btn.setOnClickListener(v -> controller.onNumberClicked(btn.getText().toString()));
        }

        Button[] operatorButtons = {
                binding.btnAddStandard, binding.btnSubStandard,
                binding.btnMultiplyStandard, binding.btnDivideStandard,
                binding.btnAddScience, binding.btnSubScience,
                binding.btnMultiplyScience, binding.btnDivideScience,
        };

        for (Button btn : operatorButtons) {
            btn.setOnClickListener(v -> controller.onOperatorClicked(btn.getText().toString()));
        }

        binding.btnClearStandard.setOnClickListener(v -> controller.onClearClicked());
        binding.btnBackspaceStandard.setOnClickListener(v -> controller.onBackspaceClicked());
        binding.btnPointStandard.setOnClickListener(v -> controller.onPointClicked());
        binding.btnEqualStandard.setOnClickListener(v -> controller.onEqualClicked());
        binding.btnSwitchStandard.setOnClickListener(v -> onSwitchModeClicked());

        binding.btnClearScience.setOnClickListener(v -> controller.onClearClicked());
        binding.btnBackspaceScience.setOnClickListener(v -> controller.onBackspaceClicked());
        binding.btnPointScience.setOnClickListener(v -> controller.onPointClicked());
        binding.btnEqualScience.setOnClickListener(v -> controller.onEqualClicked());
        binding.btnSwitchScience.setOnClickListener(v -> onSwitchModeClicked());
        binding.btnLeftParenthesis.setOnClickListener(v->controller.onParenthesisClicked("("));
        binding.btnRightParenthesis.setOnClickListener(v->controller.onParenthesisClicked(")"));

    }

    private void setMenuListener() {
        PopupMenu popupMenu = new PopupMenu(MainActivity.this, binding.menuMain);
        popupMenu.getMenuInflater().inflate(R.menu.menu_main, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_history) {
                Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                startActivityForResult(intent, REQUEST_HISTORY);
                return true;
            } else {
                return false;
            }
        });

        popupMenu.show();
    }

    private void onSwitchModeClicked() {
        ConstraintSet set = new ConstraintSet();
        set.clone(binding.main);

        if (isSimpleMode) {
            set.connect(R.id.display, ConstraintSet.BOTTOM, R.id.keyboard_science, ConstraintSet.TOP);
            set.applyTo(binding.main);
            binding.keyboardStandard.setVisibility(View.GONE);
            binding.keyboardScience.setVisibility(View.VISIBLE);
        } else {
            set.connect(R.id.display, ConstraintSet.BOTTOM, R.id.keyboard_standard, ConstraintSet.TOP);
            set.applyTo(binding.main);
            binding.keyboardScience.setVisibility(View.GONE);
            binding.keyboardStandard.setVisibility(View.VISIBLE);
        }
        isSimpleMode = !isSimpleMode;
        binding.nsvDisplay.post(() -> binding.nsvDisplay.fullScroll(View.FOCUS_DOWN));
    }

    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_HISTORY && resultCode == RESULT_OK && data != null) {
            String expression = data.getStringExtra("expression");
            if (expression != null) {
                binding.tvEquation.setText(expression);
                controller.setExpression(expression);
                controller.updateDisplay();
            }
        }
    }
}