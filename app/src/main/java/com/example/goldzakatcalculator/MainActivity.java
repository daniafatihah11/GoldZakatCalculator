package com.example.goldzakatcalculator;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.*;

public class MainActivity extends AppCompatActivity {

    EditText etWeight, etGoldValue;
    RadioGroup rgGoldType;
    RadioButton rbKeep, rbWear;
    Button btnCalculate, btnReset;
    TextView tvTotalValue, tvZakatPayable, tvTotalZakat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        etWeight = findViewById(R.id.etWeight);
        etGoldValue = findViewById(R.id.etGoldValue);
        rgGoldType = findViewById(R.id.rgGoldType);
        rbKeep = findViewById(R.id.rbKeep);
        rbWear = findViewById(R.id.rbWear);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);
        tvTotalValue = findViewById(R.id.tvTotalValue);
        tvZakatPayable = findViewById(R.id.tvZakatPayable);
        tvTotalZakat = findViewById(R.id.tvTotalZakat);

        rgGoldType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbKeep) {
                rbKeep.setTextColor(getResources().getColor(R.color.text_dark));
                rbWear.setTextColor(getResources().getColor(R.color.text_gray));
            } else {
                rbWear.setTextColor(getResources().getColor(R.color.text_dark));
                rbKeep.setTextColor(getResources().getColor(R.color.text_gray));
            }
        });

        btnCalculate.setOnClickListener(v -> calculateZakat());
        btnReset.setOnClickListener(v -> resetForm());
    }

    private void calculateZakat() {
        String weightStr = etWeight.getText().toString().trim();
        String valueStr = etGoldValue.getText().toString().trim();

        if (weightStr.isEmpty()) {
            etWeight.setError("⚠️ Gold weight is required. Please enter weight in gram.");
            etWeight.requestFocus();
            return;
        }

        double weight = Double.parseDouble(weightStr);
        if (weight <= 0) {
            etWeight.setError("⚠️ Weight must be more than 0 gram");
            etWeight.requestFocus();
            return;
        }

        if (rgGoldType.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "⚠️ Please select type of gold", Toast.LENGTH_SHORT).show();
            return;
        }

        if (valueStr.isEmpty()) {
            etGoldValue.setError("⚠️ Gold value is required. Please enter current gold price per gram.");
            etGoldValue.requestFocus();
            return;
        }

        double valuePerGram = Double.parseDouble(valueStr);
        if (valuePerGram <= 0) {
            etGoldValue.setError("⚠️ Gold value must be more than RM 0");
            etGoldValue.requestFocus();
            return;
        }

        int uruf = (rbKeep.isChecked()) ? 85 : 200;

        double totalGoldValue = weight * valuePerGram;
        double zakatableWeight = weight - uruf;
        double zakatPayable = (zakatableWeight > 0) ? zakatableWeight * valuePerGram : 0;
        double totalZakat = zakatPayable * 0.025;

        tvTotalValue.setText(String.format("RM %.2f", totalGoldValue));
        tvZakatPayable.setText(String.format("RM %.2f", zakatPayable));
        tvTotalZakat.setText(String.format("RM %.2f", totalZakat));

        if (zakatableWeight <= 0) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("ℹ️ Below Nisab")
                    .setMessage("Your gold is below the nisab threshold.\n\nNo zakat is required at this time.")
                    .setPositiveButton("OK", null)
                    .show();
        } else {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("✅ Calculation Complete")
                    .setMessage("Zakat has been calculated successfully\n\nPlease refer to the result below.")
                    .setPositiveButton("OK", null)
                    .show();
        }
    }

    private void resetForm() {
        etWeight.setText("");
        etGoldValue.setText("");
        rgGoldType.clearCheck();
        rbKeep.setTextColor(getResources().getColor(R.color.text_dark));
        rbWear.setTextColor(getResources().getColor(R.color.text_dark));
        tvTotalValue.setText("RM 0.00");
        tvZakatPayable.setText("RM 0.00");
        tvTotalZakat.setText("RM 0.00");
        Toast.makeText(this, "🔄 Form has been reset", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menuShare) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out Gold Zakat Calculator https://github.com/daniafatihah11/GoldZakatCalculator");
            startActivity(Intent.createChooser(shareIntent, "Share via"));
            return true;
        } else if (id == R.id.menuAbout) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}