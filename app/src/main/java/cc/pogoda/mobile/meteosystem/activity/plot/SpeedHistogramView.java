package cc.pogoda.mobile.meteosystem.activity.plot;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.ColorUtils;

import cc.pogoda.mobile.meteosystem.R;

/**
 * Vertical bar plot of a wind speed (or gusts) histogram. There are {@link #BINS} bins, each one
 * 1 m/s wide: 0-1, 1-2 ... 9-10 and the last one for 10 m/s and above. The height of each bar
 * is proportional to the number of measurements in its bin, the highest bin fills the plot area.
 * Labels below the X axis are lower bounds of each bin in m/s, with the name of the unit
 * centered underneath them. Horizontal grid lines are drawn at
 * 25, 50, 75 and 100 % of the highest bin. Instead of exact numbers there is an arrow on the right,
 * pointing from "less" to "more", to show that a higher bar means more measurements in the bin.
 */
public class SpeedHistogramView extends View {

    public static final int BINS = 11;

    private static final int GRID_LINES = 4;

    /** How much the arrow is lighter than bars, 0 is the same color and 1 is white */
    private static final float ARROW_TINT = 0.25f;

    private final int[] counts = new int[BINS];

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint unitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF bar = new RectF();

    /** Name of the unit, drawn below bin labels */
    private final String unit;

    /** Captions above and below the arrow */
    private final String more;
    private final String less;

    private final Path arrow = new Path();

    public SpeedHistogramView(Context context) {
        this(context, null);
    }

    public SpeedHistogramView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        unit = context.getString(R.string.meters_per_second_full);
        more = context.getString(R.string.histogram_more);
        less = context.getString(R.string.histogram_less);

        int textColor = ContextCompat.getColor(context, R.color.summary_text);

        barPaint.setStyle(Paint.Style.FILL);

        axisPaint.setStyle(Paint.Style.STROKE);
        axisPaint.setStrokeWidth(dp(1));
        axisPaint.setColor(textColor);

        textPaint.setColor(textColor);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(sp(12));

        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(dp(1));
        gridPaint.setColor(ColorUtils.setAlphaComponent(textColor, 0x50));

        arrowPaint.setStyle(Paint.Style.FILL);

        setBarColor(ContextCompat.getColor(context, R.color.dark_blue));

        unitPaint.set(textPaint);

        // the same font as in the plot title. It is a downloadable one, so it may come later or
        // not at all (no Google Play Services), the default font is used until then
        ResourcesCompat.getFont(context, R.font.alegreya_sans_sc_medium, new ResourcesCompat.FontCallback() {
            @Override
            public void onFontRetrieved(@NonNull Typeface typeface) {
                unitPaint.setTypeface(typeface);
                // the new font may have a different line height
                requestLayout();
                invalidate();
            }

            @Override
            public void onFontRetrievalFailed(int reason) {
                // stay with the default font
            }
        }, null);
    }

    /**
     * @param values number of measurements in each bin, from 0-1 m/s up to 10 m/s and above.
     *               Shorter arrays leave remaining bins empty, longer ones are truncated.
     */
    public void setData(int[] values) {
        for (int i = 0; i < BINS; i++) {
            counts[i] = (values != null && i < values.length) ? Math.max(0, values[i]) : 0;
        }
        invalidate();
    }

    /** Sets the color of bars, the arrow gets a softer tint of it */
    public void setBarColor(int color) {
        barPaint.setColor(color);
        arrowPaint.setColor(ColorUtils.blendARGB(color, Color.WHITE, ARROW_TINT));
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        // 2:1 aspect ratio plus a line for the unit, unless the layout forces something else
        int height = resolveSize(width / 2 + (int) Math.ceil(unitHeight()), heightMeasureSpec);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float textHeight = textPaint.getFontSpacing();

        int max = 0;
        for (int c : counts) {
            max = Math.max(max, c);
        }

        float left = getPaddingLeft();
        float right = getWidth() - getPaddingRight();
        // keeps the topmost grid line inside the view
        float top = getPaddingTop() + dp(1);
        // room for bin labels and the unit below the axis
        float bottom = getHeight() - getPaddingBottom() - unitHeight() - textHeight - dp(4);

        // room for the arrow and its captions on the right side of the plot
        float arrowWidth = Math.max(dp(40), Math.max(unitPaint.measureText(more), unitPaint.measureText(less)));
        drawArrow(canvas, right - arrowWidth / 2, top, bottom);
        right -= arrowWidth + dp(6);

        // grid is drawn first, to keep it behind the bars. There is nothing to scale it to without data
        if (max > 0) {
            for (int i = 0; i < GRID_LINES; i++) {
                float y = bottom - (bottom - top) * (i + 1) / GRID_LINES;
                canvas.drawLine(left, y, right, y, gridPaint);
            }
        }

        float slot = (right - left) / BINS;
        float gap = slot * 0.15f;

        for (int i = 0; i < BINS; i++) {
            float x0 = left + i * slot;
            float centerX = x0 + slot / 2;

            if (max > 0 && counts[i] > 0) {
                float h = (bottom - top) * counts[i] / max;
                bar.set(x0 + gap, bottom - h, x0 + slot - gap, bottom);
                canvas.drawRect(bar, barPaint);
            }

            String label = (i == BINS - 1) ? "10+" : String.valueOf(i);
            canvas.drawText(label, centerX, bottom + dp(2) + textHeight - textPaint.descent(), textPaint);
        }

        canvas.drawLine(left, bottom, right, bottom, axisPaint);

        canvas.drawText(unit, (left + right) / 2, getHeight() - getPaddingBottom() - unitPaint.descent(), unitPaint);
    }

    /** Draws "more" at the top, "less" at the bottom and an arrow pointing up between them */
    private void drawArrow(Canvas canvas, float centerX, float top, float bottom) {
        canvas.drawText(more, centerX, top - unitPaint.ascent(), unitPaint);
        canvas.drawText(less, centerX, bottom - unitPaint.descent(), unitPaint);

        float tip = top - unitPaint.ascent() + unitPaint.descent() + dp(3);
        float tail = bottom - unitPaint.descent() + unitPaint.ascent() - dp(3);
        if (tail <= tip) {
            // not enough space
            return;
        }

        // all proportions are relative to a half of the head width
        float half = Math.min(dp(20), (tail - tip) / 2.4f);
        float barbs = half * 1.42f;
        float notch = half * 0.84f;
        float shaftOuter = half * 0.46f;
        float shaftInner = half * 0.045f;
        float slant = half * 0.23f;
        float gap = half * 0.09f;

        arrow.rewind();

        // head
        arrow.moveTo(centerX, tip);
        arrow.lineTo(centerX + half, tip + barbs);
        arrow.lineTo(centerX, tip + notch);
        arrow.lineTo(centerX - half, tip + barbs);
        arrow.close();

        // shaft, made of pairs of slanted segments. There are as many of them as needed to fill the length
        float shaftTop = tip + half;
        float shaftLength = tail - slant - shaftTop;
        int segments = Math.max(1, Math.round(shaftLength / (half * 0.55f)));
        float pitch = (shaftLength + gap) / segments;

        for (int i = 0; i < segments; i++) {
            float y0 = shaftTop + i * pitch;
            float y1 = y0 + pitch - gap;

            for (int side = -1; side <= 1; side += 2) {
                arrow.moveTo(centerX + side * shaftInner, y0);
                arrow.lineTo(centerX + side * shaftOuter, y0 + slant);
                arrow.lineTo(centerX + side * shaftOuter, y1 + slant);
                arrow.lineTo(centerX + side * shaftInner, y1);
                arrow.close();
            }
        }

        canvas.drawPath(arrow, arrowPaint);
    }

    /** Height of the line with the unit, including the space above it */
    private float unitHeight() {
        return unitPaint.getFontSpacing() + dp(2);
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
    }
}
