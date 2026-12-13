package com.example.czerwiec25zp1;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int MAX_QUICK_PALETTE_ITEMS = 20;

    private static class RgbColorItem {
        final int red;
        final int green;
        final int blue;

        RgbColorItem(int red, int green, int blue) {
            this.red = red;
            this.green = green;
            this.blue = blue;
        }

        int toColorInt() {
            return Color.rgb(red, green, blue);
        }

        String toCommaString() {
            return red + ", " + green + ", " + blue;
        }

        String toHexString() {
            return String.format(Locale.US, "#%02X%02X%02X", red, green, blue);
        }
    }

    private SeekBar sbRed;
    private SeekBar sbGreen;
    private SeekBar sbBlue;
    private TextView tvRedValue;
    private TextView tvGreenValue;
    private TextView tvBlueValue;
    private View vLivePreview;
    private LinearLayout pickedColorBox;
    private TextView tvPickedRgb;
    private LinearLayout quickPaletteContainer;
    private LinearLayout colorHistoryContainer;

    private final Deque<RgbColorItem> quickPaletteQueue = new ArrayDeque<>();
    private final List<RgbColorItem> fullColorHistory = new ArrayList<>();

    private int currentRed = 255;
    private int currentGreen = 255;
    private int currentBlue = 255;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sbRed = findViewById(R.id.sbRed);
        sbGreen = findViewById(R.id.sbGreen);
        sbBlue = findViewById(R.id.sbBlue);
        tvRedValue = findViewById(R.id.tvRedValue);
        tvGreenValue = findViewById(R.id.tvGreenValue);
        tvBlueValue = findViewById(R.id.tvBlueValue);
        vLivePreview = findViewById(R.id.vLivePreview);
        pickedColorBox = findViewById(R.id.pickedColorBox);
        tvPickedRgb = findViewById(R.id.tvPickedRgb);
        quickPaletteContainer = findViewById(R.id.quickPaletteContainer);
        colorHistoryContainer = findViewById(R.id.colorHistoryContainer);
        Button btnPickColor = findViewById(R.id.btnPickColor);

        setupSliders();
        updateLivePreviewFromSliders();
        applyPickedColor(new RgbColorItem(255, 255, 255), false);

        btnPickColor.setOnClickListener(v -> {
            RgbColorItem picked = new RgbColorItem(currentRed, currentGreen, currentBlue);
            applyPickedColor(picked, true);
        });
    }

    private void setupSliders() {
        SeekBar.OnSeekBarChangeListener listener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentRed = sbRed.getProgress();
                currentGreen = sbGreen.getProgress();
                currentBlue = sbBlue.getProgress();
                updateLivePreviewFromSliders();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        };

        sbRed.setOnSeekBarChangeListener(listener);
        sbGreen.setOnSeekBarChangeListener(listener);
        sbBlue.setOnSeekBarChangeListener(listener);
    }

    private void updateLivePreviewFromSliders() {
        tvRedValue.setText(String.valueOf(currentRed));
        tvGreenValue.setText(String.valueOf(currentGreen));
        tvBlueValue.setText(String.valueOf(currentBlue));
        vLivePreview.setBackgroundColor(Color.rgb(currentRed, currentGreen, currentBlue));
    }

    private void applyPickedColor(RgbColorItem colorItem, boolean recordInHistoryAndPalette) {
        int colorInt = colorItem.toColorInt();
        pickedColorBox.setBackgroundColor(colorInt);
        tvPickedRgb.setText(colorItem.toCommaString());
        tvPickedRgb.setTextColor(getContrastingTextColor(colorItem));

        if (!recordInHistoryAndPalette) {
            return;
        }

        if (quickPaletteQueue.size() >= MAX_QUICK_PALETTE_ITEMS) {
            quickPaletteQueue.removeLast();
        }
        quickPaletteQueue.addFirst(colorItem);
        fullColorHistory.add(0, colorItem);

        renderQuickPalette();
        renderGraphicalHistory();
    }

    private void selectColorFromPalette(RgbColorItem colorItem) {
        sbRed.setProgress(colorItem.red);
        sbGreen.setProgress(colorItem.green);
        sbBlue.setProgress(colorItem.blue);
        currentRed = colorItem.red;
        currentGreen = colorItem.green;
        currentBlue = colorItem.blue;
        updateLivePreviewFromSliders();
        applyPickedColor(colorItem, false);
    }

    private void renderQuickPalette() {
        quickPaletteContainer.removeAllViews();

        float density = getResources().getDisplayMetrics().density;
        int swatchSizePx = (int) (44 * density);
        int marginPx = (int) (6 * density);

        for (RgbColorItem item : quickPaletteQueue) {
            View swatch = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(swatchSizePx, swatchSizePx);
            params.setMargins(0, 0, marginPx, 0);
            swatch.setLayoutParams(params);
            swatch.setBackgroundColor(item.toColorInt());
            swatch.setOnClickListener(v -> selectColorFromPalette(item));
            quickPaletteContainer.addView(swatch);
        }
    }

    private void renderGraphicalHistory() {
        colorHistoryContainer.removeAllViews();

        float density = getResources().getDisplayMetrics().density;
        int rowPaddingPx = (int) (8 * density);
        int badgeSizePx = (int) (40 * density);
        int marginPx = (int) (6 * density);

        for (int i = 0; i < fullColorHistory.size(); i++) {
            RgbColorItem item = fullColorHistory.get(i);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackgroundColor(Color.WHITE);
            row.setPadding(rowPaddingPx, rowPaddingPx, rowPaddingPx, rowPaddingPx);

            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            rowParams.setMargins(0, 0, 0, marginPx);
            row.setLayoutParams(rowParams);

            View colorBlock = new View(this);
            LinearLayout.LayoutParams blockParams = new LinearLayout.LayoutParams(badgeSizePx, badgeSizePx);
            blockParams.setMargins(0, 0, marginPx * 2, 0);
            colorBlock.setLayoutParams(blockParams);
            colorBlock.setBackgroundColor(item.toColorInt());

            TextView details = new TextView(this);
            details.setText("RGB(" + item.toCommaString() + ")  •  " + item.toHexString());
            details.setTextColor(Color.BLACK);
            details.setTextSize(14);

            row.addView(colorBlock);
            row.addView(details);
            row.setOnClickListener(v -> selectColorFromPalette(item));

            colorHistoryContainer.addView(row);
        }
    }

    private int getContrastingTextColor(RgbColorItem item) {
        double luminance = 0.299 * item.red + 0.587 * item.green + 0.114 * item.blue;
        return luminance > 140 ? Color.BLACK : Color.WHITE;
    }
}