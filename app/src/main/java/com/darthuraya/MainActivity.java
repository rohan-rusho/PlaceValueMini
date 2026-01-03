package com.darthuraya;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextNumber, editTextPosition;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextNumber = findViewById(R.id.editTextNumber);
        editTextPosition = findViewById(R.id.editTextPosition);
        btnCalculate = findViewById(R.id.btnCalculatePlaceValue);
        btnCopy = findViewById(R.id.btnCopyPlaceValue);
        btnShare = findViewById(R.id.btnSharePlaceValue);
        btnReset = findViewById(R.id.btnResetPlaceValue);
        resultCard = findViewById(R.id.resultCardPlaceValueMini);
        textResult = findViewById(R.id.textPlaceValueResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculatePlaceValue());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculatePlaceValue() {
        String numStr = editTextNumber.getText().toString().trim();
        String posStr = editTextPosition.getText().toString().trim();

        if (numStr.isEmpty() || posStr.isEmpty()) {
            Toast.makeText(this, "Enter a number and position.", Toast.LENGTH_SHORT).show();
            return;
        }

        int position;
        try {
            position = Integer.parseInt(posStr.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            Toast.makeText(this, "Enter a valid position.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isNegative = numStr.startsWith("-");
        String n = isNegative ? numStr.substring(1) : numStr;

        // Reverse string for right-to-left indexing
        n = new StringBuilder(n).reverse().toString();

        if (position < 1 || position > n.length()) {
            Toast.makeText(this, "Position must be 1 to " + n.length(), Toast.LENGTH_SHORT).show();
            return;
        }

        char digitChar = n.charAt(position - 1);
        int digit = Character.getNumericValue(digitChar);

        double placeValue = digit * Math.pow(10, position - 1);
        if (isNegative) placeValue *= -1;

        DecimalFormat df = new DecimalFormat("#.######");
        resultText = "Place value = " + df.format(placeValue);
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PlaceValueMini Result", resultText);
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
        editTextNumber.setText("");
        editTextPosition.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}