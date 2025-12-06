package com.mathpractice.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Keep screen awake
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        Button btnAddition = findViewById(R.id.btnAddition);
        Button btnSubtraction = findViewById(R.id.btnSubtraction);
        Button btnMultiplication = findViewById(R.id.btnMultiplication);
        Button btnDivision = findViewById(R.id.btnDivision);
        Button btnMultiplicationTable = findViewById(R.id.btnMultiplicationTable);

        btnAddition.setOnClickListener(v -> startMathActivity("addition"));
        btnSubtraction.setOnClickListener(v -> startMathActivity("subtraction"));
        btnMultiplication.setOnClickListener(v -> startMathActivity("multiplication"));
        btnDivision.setOnClickListener(v -> startMathActivity("division"));
        btnMultiplicationTable.setOnClickListener(v -> startActivity(new Intent(this, MultiplicationTableActivity.class)));
    }

    private void startMathActivity(String type) {
        Intent intent = new Intent(this, MathPracticeActivity.class);
        intent.putExtra("type", type);
        startActivity(intent);
    }
}
