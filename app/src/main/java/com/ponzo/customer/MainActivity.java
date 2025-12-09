package com.ponzo.customer;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextHeartRate, editTextAge;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textFitIntensityResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextHeartRate = findViewById(R.id.editTextHeartRate);
        editTextAge = findViewById(R.id.editTextAge);
        btnCalc = findViewById(R.id.btnCalculateFitIntensity);
        btnCopy = findViewById(R.id.btnCopyFitIntensity);
        btnShare = findViewById(R.id.btnShareFitIntensity);
        btnReset = findViewById(R.id.btnResetFitIntensity);
        resultCard = findViewById(R.id.resultCardFitIntensity);
        textFitIntensityResult = findViewById(R.id.textFitIntensityResult);

        resultCard.setVisibility(View.VISIBLE);
        textFitIntensityResult.setText("Workout zone will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateFitIntensity();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateFitIntensity() {
        String hrStr = editTextHeartRate.getText().toString().trim();
        String ageStr = editTextAge.getText().toString().trim();

        if (hrStr.isEmpty() || ageStr.isEmpty()) {
            Toast.makeText(this, "Enter both heart rate and age.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            int heartRate = Integer.parseInt(hrStr);
            int age = Integer.parseInt(ageStr);

            if (heartRate <= 0 || age <= 0) {
                Toast.makeText(this, "Values must be positive.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Basic zone detection (max HR = 220 - age)
            int maxHR = 220 - age;
            double percent = (double) heartRate / maxHR * 100.0;

            String zone;
            if (percent < 50) {
                zone = "Very Light";
            } else if (percent < 60) {
                zone = "Light";
            } else if (percent < 70) {
                zone = "Moderate";
            } else if (percent < 80) {
                zone = "Hard";
            } else {
                zone = "Maximum";
            }
            resultText = "HR Zone: " + zone + " (" + String.format("%.1f", percent) + "% of max)";
            textFitIntensityResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("FitIntensity Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextHeartRate.setText("");
        editTextAge.setText("");
        resultText = "";
        textFitIntensityResult.setText("Workout zone will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}