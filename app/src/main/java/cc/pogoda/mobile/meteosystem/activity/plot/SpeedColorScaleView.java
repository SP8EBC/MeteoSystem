package cc.pogoda.mobile.meteosystem.activity.plot;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import cc.pogoda.mobile.meteosystem.R;

/**
 * Horizontal legend for colours used by {@link DirectionHistogramView}: a bar with the colour
 * transition, 0 m/s below its left end and the maximum wind speed below the right one,
 * with a plus sign as all higher speeds have the last colour too. Nothing is drawn until the
 * maximum is set.
 */
public class SpeedColorScaleView extends View {

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF bar = new RectF();

    private final String unit;

    /** Wind speed at the right end of the scale in m/s, zero if not set yet */
    private int maxSpeed = 0;

    public SpeedColorScaleView(Context context) {
        this(context, null);
    }

    public SpeedColorScaleView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        unit = context.getString(R.string.meters_per_second);

        barPaint.setStyle(Paint.Style.FILL);

        textPaint.setColor(ContextCompat.getColor(context, R.color.summary_text));
        textPaint.setTextSize(sp(12));
    }

    /**
     * @param speed wind speed in m/s which corresponds to the last colour of the scale
     */
    public void setMaxSpeed(int speed) {
        maxSpeed = speed;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int height = (int) Math.ceil(barHeight() + dp(2) + textPaint.getFontSpacing())
                + getPaddingTop() + getPaddingBottom();
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), resolveSize(height, heightMeasureSpec));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        bar.set(getPaddingLeft(), getPaddingTop(), w - getPaddingRight(), getPaddingTop() + barHeight());
        // colours are evenly spaced, exactly as in the histogram
        barPaint.setShader(new LinearGradient(bar.left, 0, bar.right, 0,
                DirectionHistogramView.COLORS, null, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (maxSpeed <= 0) {
            return;
        }

        canvas.drawRoundRect(bar, dp(3), dp(3), barPaint);

        float baseline = bar.bottom + dp(2) - textPaint.ascent();

        textPaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("0 " + unit, bar.left, baseline, textPaint);

        textPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(maxSpeed + "+ " + unit, bar.right, baseline, textPaint);
    }

    private float barHeight() {
        return dp(14);
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
    }
}
