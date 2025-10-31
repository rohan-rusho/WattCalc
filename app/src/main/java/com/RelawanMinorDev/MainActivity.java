package com.RelawanMinorDev;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText inputPower, inputHours, inputRate;
    private AppCompatButton btnCalculateWattCalc, btnCopyWattCalc, btnShareWattCalc, btnResetWattCalc;
    private CardView resultCardWattCalc;
    private TextView textWattCalcResult;
    private String wattCalcResultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputPower = findViewById(R.id.inputPower);
        inputHours = findViewById(R.id.inputHours);
        inputRate = findViewById(R.id.inputRate);
        btnCalculateWattCalc = findViewById(R.id.btnCalculateWattCalc);
        btnCopyWattCalc = findViewById(R.id.btnCopyWattCalc);
        btnShareWattCalc = findViewById(R.id.btnShareWattCalc);
        btnResetWattCalc = findViewById(R.id.btnResetWattCalc);
        resultCardWattCalc = findViewById(R.id.resultCardWattCalc);
        textWattCalcResult = findViewById(R.id.textWattCalcResult);

        btnCalculateWattCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateWattCalc();
            }
        });

        btnCopyWattCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyWattCalcResult();
            }
        });

        btnShareWattCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareWattCalcResult();
            }
        });

        btnResetWattCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetAll();
            }
        });

        btnCopyWattCalc.setVisibility(View.GONE);
        btnShareWattCalc.setVisibility(View.GONE);
        resultCardWattCalc.setVisibility(View.GONE);
    }

    private void calculateWattCalc() {
        String powerStr = inputPower.getText().toString().trim();
        String hoursStr = inputHours.getText().toString().trim();
        String rateStr = inputRate.getText().toString().trim();

        if (TextUtils.isEmpty(powerStr) || TextUtils.isEmpty(hoursStr) || TextUtils.isEmpty(rateStr)) {
            wattCalcResultText = "Please enter power, usage hours, and rate.";
            textWattCalcResult.setText(wattCalcResultText);
            resultCardWattCalc.setVisibility(View.VISIBLE);
            btnCopyWattCalc.setVisibility(View.GONE);
            btnShareWattCalc.setVisibility(View.GONE);
            return;
        }

        double power = Double.parseDouble(powerStr); // in Watts
        double hours = Double.parseDouble(hoursStr); // per day
        double rate = Double.parseDouble(rateStr);   // per kWh

        if (power <= 0 || hours <= 0 || rate <= 0) {
            wattCalcResultText = "Please enter valid positive values.";
            textWattCalcResult.setText(wattCalcResultText);
            resultCardWattCalc.setVisibility(View.VISIBLE);
            btnCopyWattCalc.setVisibility(View.GONE);
            btnShareWattCalc.setVisibility(View.GONE);
            return;
        }

        // Calculate energy consumed per day (Wh), convert to kWh
        double dailyKWh = (power * hours) / 1000.0;
        double monthlyKWh = dailyKWh * 30; // Approximate for 30 days
        double monthlyCost = monthlyKWh * rate;

        wattCalcResultText = String.format(
                "Power: %.2f W\nUsage: %.2f hrs/day\nRate: %.2f per kWh\n\nMonthly Usage: %.2f kWh\nMonthly Cost: %.2f",
                power, hours, rate, monthlyKWh, monthlyCost
        );

        textWattCalcResult.setText(wattCalcResultText);
        resultCardWattCalc.setVisibility(View.VISIBLE);
        btnCopyWattCalc.setVisibility(View.VISIBLE);
        btnShareWattCalc.setVisibility(View.VISIBLE);
    }

    private void copyWattCalcResult() {
        if (!TextUtils.isEmpty(wattCalcResultText)) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("WattCalc Result", wattCalcResultText);
            clipboard.setPrimaryClip(clip);
            showToast("Result copied to clipboard");
        }
    }

    private void shareWattCalcResult() {
        if (!TextUtils.isEmpty(wattCalcResultText)) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, wattCalcResultText);
            startActivity(Intent.createChooser(shareIntent, "Share Electricity Cost"));
        }
    }

    private void resetAll() {
        inputPower.setText("");
        inputHours.setText("");
        inputRate.setText("");
        resultCardWattCalc.setVisibility(View.GONE);
        btnCopyWattCalc.setVisibility(View.GONE);
        btnShareWattCalc.setVisibility(View.GONE);
        wattCalcResultText = "";
    }

    private void showToast(String msg) {
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show();
    }
}