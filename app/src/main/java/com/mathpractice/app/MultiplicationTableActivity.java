package com.mathpractice.app;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import java.util.Random;
import java.util.concurrent.Executor;

public class MultiplicationTableActivity extends AppCompatActivity {
    private EditText tableInput, answerInput;
    private TextView tableDisplay, questionText, statsText, parentOverrideBtn;
    private Button generateBtn, testBtn, submitBtn, backToTableBtn;
    private int tableNumber;
    private boolean inTestMode = false, canExit = false;
    private int currentMultiplier, currentAnswer;
    private int totalQuestions = 0, correctAnswers = 0;
    private Random random = new Random();
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;
    private KeyguardManager keyguardManager;
    private static final int REQUEST_CODE_CONFIRM_DEVICE_CREDENTIALS = 1002;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multiplication_table);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        initViews();
        setupAuthentication();
        setupClickListeners();

        // Handle back button press
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (inTestMode) {
                    Toast.makeText(MultiplicationTableActivity.this, "Use 'Back to Table' button or ask parent to exit", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MultiplicationTableActivity.this, "Ask parent to exit", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void initViews() {
        tableInput = findViewById(R.id.tableInput);
        answerInput = findViewById(R.id.answerInput);
        tableDisplay = findViewById(R.id.tableDisplay);
        questionText = findViewById(R.id.questionText);
        statsText = findViewById(R.id.statsText);
        generateBtn = findViewById(R.id.generateBtn);
        testBtn = findViewById(R.id.testBtn);
        submitBtn = findViewById(R.id.submitBtn);
        parentOverrideBtn = findViewById(R.id.parentOverrideBtn);
        backToTableBtn = findViewById(R.id.backToTableBtn);
    }

    private void setupAuthentication() {
        keyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);

        BiometricManager biometricManager = BiometricManager.from(this);
        if (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS) {
            setupBiometric();
        }
    }

    private void setupBiometric() {
        Executor executor = ContextCompat.getMainExecutor(this);
        biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                showParentOptions();
            }

            @Override
            public void onAuthenticationError(int errorCode, CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                fallbackToLockScreen();
            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Parent Override")
                .setSubtitle("Use fingerprint to access parent controls")
                .setNegativeButtonText("Use Lock Screen")
                .build();
    }

    private void setupClickListeners() {
        generateBtn.setOnClickListener(v -> generateTable());
        testBtn.setOnClickListener(v -> startTest());
        submitBtn.setOnClickListener(v -> checkTestAnswer());
        backToTableBtn.setOnClickListener(v -> backToTable());
        parentOverrideBtn.setOnClickListener(v -> authenticateParent());
    }

    private void authenticateParent() {
        BiometricManager biometricManager = BiometricManager.from(this);
        if (biometricPrompt != null && biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS) {
            biometricPrompt.authenticate(promptInfo);
        } else {
            fallbackToLockScreen();
        }
    }

    private void fallbackToLockScreen() {
        if (keyguardManager.isKeyguardSecure()) {
            Intent intent = keyguardManager.createConfirmDeviceCredentialIntent("Parent Override", "Unlock to access parent controls");
            if (intent != null) {
                startActivityForResult(intent, REQUEST_CODE_CONFIRM_DEVICE_CREDENTIALS);
            }
        } else {
            Toast.makeText(this, "No lock screen security set up", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_CONFIRM_DEVICE_CREDENTIALS) {
            if (resultCode == RESULT_OK) {
                showParentOptions();
            } else {
                Toast.makeText(this, "Authentication failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void generateTable() {
        String input = tableInput.getText().toString().trim();
        if (input.isEmpty()) {
            Toast.makeText(this, "Please enter a table number!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            tableNumber = Integer.parseInt(input);
            if (tableNumber < 1 || tableNumber > 20) {
                Toast.makeText(this, "Please enter a number between 1 and 20", Toast.LENGTH_SHORT).show();
                return;
            }

            StringBuilder table = new StringBuilder();
            table.append(String.format("Multiplication Table of %d\n\n", tableNumber));

            for (int i = 1; i <= 12; i++) {
                table.append(String.format("%2d × %2d = %3d\n", tableNumber, i, tableNumber * i));
            }

            tableDisplay.setText(table.toString());
            tableDisplay.setVisibility(View.VISIBLE);
            testBtn.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number!", Toast.LENGTH_SHORT).show();
        }
    }

    private void startTest() {
        if (tableNumber == 0) {
            Toast.makeText(this, "Please generate a table first!", Toast.LENGTH_SHORT).show();
            return;
        }

        inTestMode = true;
        tableDisplay.setVisibility(View.GONE);
        testBtn.setVisibility(View.GONE);
        generateBtn.setVisibility(View.GONE);
        tableInput.setVisibility(View.GONE);

        questionText.setVisibility(View.VISIBLE);
        answerInput.setVisibility(View.VISIBLE);
        submitBtn.setVisibility(View.VISIBLE);
        backToTableBtn.setVisibility(View.VISIBLE);
        statsText.setVisibility(View.VISIBLE);

        generateTestQuestion();
        updateStats();
    }

    private void generateTestQuestion() {
        currentMultiplier = random.nextInt(12) + 1; // 1-12
        currentAnswer = tableNumber * currentMultiplier;
        questionText.setText(String.format("%d × %d = ?", tableNumber, currentMultiplier));
        answerInput.setText("");
        answerInput.requestFocus();
    }

    private void playSound(boolean correct) {
        try {
            MediaPlayer mp = MediaPlayer.create(this, correct ?
                    R.raw.correct :
                    R.raw.wrong);
            if (mp != null) {
                mp.start();
                mp.setOnCompletionListener(MediaPlayer::release);
            }
        } catch (Exception e) {
            // Sound not available
        }
    }

    private void checkTestAnswer() {
        String input = answerInput.getText().toString().trim();
        if (input.isEmpty()) {
            Toast.makeText(this, "Please enter an answer!", Toast.LENGTH_SHORT).show();
            return;
        }

        totalQuestions++;

        try {
            int userAnswer = Integer.parseInt(input);
            if (userAnswer == currentAnswer) {
                correctAnswers++;
                Toast.makeText(this, "Excellent! 🌟", Toast.LENGTH_SHORT).show();
                generateTestQuestion();
                playSound(true);

            } else {
                Toast.makeText(this, "Try again! 🤔", Toast.LENGTH_SHORT).show();
                playSound(false);
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number!", Toast.LENGTH_SHORT).show();
        }

        updateStats();
    }

    private void backToTable() {
        inTestMode = false;

        tableDisplay.setVisibility(View.VISIBLE);
        testBtn.setVisibility(View.VISIBLE);
        generateBtn.setVisibility(View.VISIBLE);
        tableInput.setVisibility(View.VISIBLE);

        questionText.setVisibility(View.GONE);
        answerInput.setVisibility(View.GONE);
        submitBtn.setVisibility(View.GONE);
        backToTableBtn.setVisibility(View.GONE);
        statsText.setVisibility(View.GONE);
    }

    private void updateStats() {
        statsText.setText(String.format("Questions: %d | Correct: %d", totalQuestions, correctAnswers));
    }

    private void showParentOptions() {
        String stats = "Multiplication Table Practice Stats\n\n" +
                "Table: " + tableNumber + "\n" +
                "Total Questions: " + totalQuestions + "\n" +
                "Correct Answers: " + correctAnswers + "\n" +
                "Accuracy: " + (totalQuestions > 0 ? (correctAnswers * 100 / totalQuestions) : 0) + "%";

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Learning Statistics")
                .setMessage(stats)
                .setPositiveButton("Continue Practice", null)
                .setNegativeButton("Exit to Main Menu", (dialog, which) -> {
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    canExit = true;
                    finish();
                })
                .show();
    }




    @Override
    protected void onStop() {
        super.onStop();
        if (!canExit) {
            new Handler().postDelayed(() -> {
                Intent intent = new Intent(this, MathPracticeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }, 300); // Delay to allow transition
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUI(); // Re-hide system UI in case user pulled it
    }

    private void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
        );
    }


}
