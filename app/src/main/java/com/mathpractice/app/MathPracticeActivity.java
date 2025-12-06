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

public class MathPracticeActivity extends AppCompatActivity {
    private TextView questionText, statsText, parentOverrideBtn;
    private EditText answerInput;
    private Button submitBtn;
    private String mathType;
    private int currentAnswer;
    private int totalQuestions = 0;
    private boolean canExit = false;
    private int correctAnswers = 0;
    private Random random = new Random();
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;
    private KeyguardManager keyguardManager;
    private static final int REQUEST_CODE_CONFIRM_DEVICE_CREDENTIALS = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_math_practice);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        mathType = getIntent().getStringExtra("type");

        questionText = findViewById(R.id.questionText);
        answerInput = findViewById(R.id.answerInput);
        submitBtn = findViewById(R.id.submitBtn);
        parentOverrideBtn = findViewById(R.id.parentOverrideBtn);
        statsText = findViewById(R.id.statsText);

        setupAuthentication();
        generateQuestion();

        submitBtn.setOnClickListener(v -> checkAnswer());
        parentOverrideBtn.setOnClickListener(v -> authenticateParent());

        updateStats();

        // Handle back button press
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Toast.makeText(MathPracticeActivity.this, "Ask parent to exit", Toast.LENGTH_SHORT).show();
            }
        });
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
                showParentStats();
                canExit = true;
            }

            @Override
            public void onAuthenticationError(int errorCode, CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                // Fallback to lock screen
                fallbackToLockScreen();
            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Parent Override")
                .setSubtitle("Use fingerprint to access parent controls")
                .setNegativeButtonText("Use Lock Screen")
                .build();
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
                showParentStats();
            } else {
                Toast.makeText(this, "Authentication failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showParentStats() {
        String stats = "Total Questions: " + totalQuestions + "\nCorrect Answers: " + correctAnswers +
                "\nAccuracy: " + (totalQuestions > 0 ? (correctAnswers * 100 / totalQuestions) : 0) + "%";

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

    private void generateQuestion() {
        int num1, num2;
        String formattedQuestion;

        switch (mathType) {
            case "addition":
                num1 = random.nextInt(400000) + 100000; // 1,00,000 to 4,99,999
                num2 = random.nextInt(400000) + 100000;
                formattedQuestion = formatNumbersVertically(num1, num2, "+");
                questionText.setText(formattedQuestion);
                currentAnswer = num1 + num2;
                break;

            case "subtraction":
                num1 = random.nextInt(500000) + 300000; // 3,00,000 to 7,99,999
                num2 = random.nextInt(num1 - 100000) + 50000;
                formattedQuestion = formatNumbersVertically(num1, num2, "-");
                questionText.setText(formattedQuestion);
                currentAnswer = num1 - num2;
                break;

            case "multiplication":
                num1 = random.nextInt(20) + 10; // 10-29
                num2 = random.nextInt(20) + 10;
                formattedQuestion = formatNumbersVertically(num1, num2, "×");
                questionText.setText(formattedQuestion);
                currentAnswer = num1 * num2;
                break;

            case "division":
                currentAnswer = random.nextInt(50) + 10; // 10-59
                num2 = random.nextInt(15) + 5; // 5-19
                num1 = currentAnswer * num2;
                questionText.setText(String.format("%,d ÷ %,d = ?", num1, num2));
                break;
        }

        answerInput.setText("");
        answerInput.requestFocus();
    }

    private String formatNumbersVertically(int num1, int num2, String operator) {
        String num1Str = String.format("%,d", num1);
        String num2Str = String.format("%,d", num2);

        int maxLength = Math.max(num1Str.length(), num2Str.length() + 2); // +2 for operator and space

        String paddedNum1 = String.format("%" + maxLength + "s", num1Str);
        String paddedNum2 = String.format("%" + (maxLength-1) + "s", operator + " " + num2Str);
        String line = "-".repeat(maxLength);

        return paddedNum1 + "\n" + paddedNum2 + "\n" + line + "\n?";
    }

    private void checkAnswer() {
        String input = answerInput.getText().toString().trim();
        if (input.isEmpty()) {
            Toast.makeText(this, "Please enter an answer!", Toast.LENGTH_SHORT).show();
            return;
        }

        totalQuestions++;

        try {
            int userAnswer = Integer.parseInt(input.replace(",", "")); // Remove commas if entered
            if (userAnswer == currentAnswer) {
                correctAnswers++;
                playSound(true);
                Toast.makeText(this, "Correct! Great job! 🎉", Toast.LENGTH_SHORT).show();
                generateQuestion();
            } else {
                playSound(false);
                if (mathType.equals("addition") || mathType.equals("subtraction")) {
                    Toast.makeText(this, "Try again! Work column by column 💪", Toast.LENGTH_LONG).show();
                } else {
                    playSound(false);
                    Toast.makeText(this, "Try again! You can do it! 💪", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number!", Toast.LENGTH_SHORT).show();
        }

        updateStats();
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

    private void updateStats() {
        statsText.setText(String.format("Questions: %d | Correct: %d", totalQuestions, correctAnswers));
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
