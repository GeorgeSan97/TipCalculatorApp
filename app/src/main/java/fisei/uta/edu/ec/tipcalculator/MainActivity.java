package fisei.uta.edu.ec.tipcalculator;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText amountEditText;
    private TextView percentTextView, tipTextView, totalTextView;
    private SeekBar percentSeekBar;
    private BigDecimal billAmount = BigDecimal.ZERO;
    private BigDecimal percent = new BigDecimal(0.15);

    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
    private final NumberFormat percentFormat = NumberFormat.getPercentInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        amountEditText = findViewById(R.id.amountEditText);
        percentTextView = findViewById(R.id.percentTextView);
        tipTextView = findViewById(R.id.tipTextView);
        totalTextView = findViewById(R.id.totalTextView);
        percentSeekBar = findViewById(R.id.percentSeekBar);

        percentSeekBar.setOnSeekBarChangeListener(seekBarChangeListener);
        amountEditText.addTextChangedListener(amountTextWatcher);

        tipTextView.setText(currencyFormat.format(0));
        totalTextView.setText(currencyFormat.format(0));
    }

    private void calculate() {
        BigDecimal tip = billAmount.multiply(percent);
        BigDecimal total = billAmount.add(tip);
        tipTextView.setText(currencyFormat.format(tip));
        totalTextView.setText(currencyFormat.format(total));
    }

    private final TextWatcher amountTextWatcher = new TextWatcher() {
        private String current = "";

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void afterTextChanged(Editable s) {
            if (!s.toString().equals(current)) {
                amountEditText.removeTextChangedListener(this);

                String cleanString = s.toString().replaceAll("[^\\d]", "");

                if (cleanString.isEmpty()) {
                    billAmount = BigDecimal.ZERO;
                } else {
                    try {
                        BigDecimal parsed = new BigDecimal(cleanString)
                                .setScale(2, BigDecimal.ROUND_FLOOR)
                                .divide(new BigDecimal(100), BigDecimal.ROUND_FLOOR);
                        billAmount = parsed;
                    } catch (NumberFormatException e) {
                        billAmount = BigDecimal.ZERO;
                    }
                }

                String formatted = currencyFormat.format(billAmount);
                current = formatted;
                amountEditText.setText(formatted);
                amountEditText.setSelection(formatted.length());
                amountEditText.addTextChangedListener(this);

                calculate();
            }
        }
    };

    private final SeekBar.OnSeekBarChangeListener seekBarChangeListener =
            new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    percent = new BigDecimal(progress).divide(new BigDecimal(100));
                    percentTextView.setText(percentFormat.format(percent));
                    calculate();
                }

                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            };
}
