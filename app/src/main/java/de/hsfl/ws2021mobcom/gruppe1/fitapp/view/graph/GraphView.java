package de.hsfl.ws2021mobcom.gruppe1.fitapp.view.graph;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;

import java.text.NumberFormat;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.R;

public class GraphView extends View {
    private static final String TAG = "GraphView";

    private final Paint paintLine = new Paint();
    private final Paint paintPointer = new Paint();
    private final Paint paintAxes = new Paint();
    private final Paint paintText = new Paint();
    private final Paint paintCorridor = new Paint();
    private final Path path = new Path();
    private final NumberFormat mFormat = NumberFormat.getNumberInstance();

    private final ValueAnimator pointerAnimator = ValueAnimator.ofFloat(0, 1);
    private Point pointerLocation = new Point();
    private float maxValue;
    private float minValue;
    private int maxIndex;
    private boolean down = false;
    private float[] data;
    private float currentValue;

    //Getters and Setters for these:
    private boolean showAxes;
    private boolean showPointer;
    //in ms
    private int pointerAnimationLength;
    private int axesColor;
    private int lineColor;
    private int pointerColor;
    private int lineWidthPx;
    private int textSizePx;
    private int pointerRadiusPx;
    private GraphType graphType = GraphType.BAR;

    protected enum GraphType {
        LINE,
        BAR;

        public static GraphType fromInteger(int x) {
            switch (x) {
                case 0:
                    return LINE;
                case 1:
                    return BAR;
            }
            return null;
        }
    }

    public GraphView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        TypedArray typedArray = context.getTheme().obtainStyledAttributes(
                attrs,
                R.styleable.GraphView,
                0, 0);

        try {
            graphType = GraphType.fromInteger(typedArray.getInteger(R.styleable.GraphView_graphType, 0));
            showAxes = typedArray.getBoolean(R.styleable.GraphView_showAxes, true);
            showPointer = typedArray.getBoolean(R.styleable.GraphView_showPointer, false);
            pointerAnimationLength = typedArray.getInteger(R.styleable.GraphView_animationDuration, 200);
            axesColor = typedArray.getColor(R.styleable.GraphView_axesColor, 0x053388);
            lineColor = typedArray.getColor(R.styleable.GraphView_lineColor, 0x119944);
            pointerColor = typedArray.getColor(R.styleable.GraphView_pointerColor, 0xaa3344);
            lineWidthPx = typedArray.getDimensionPixelSize(R.styleable.GraphView_lineWidth, (int) Utility.dpToPx(2, getResources()));
            textSizePx = typedArray.getDimensionPixelSize(R.styleable.GraphView_numberTextSize, (int) Utility.dpToPx(20, getResources()));
            pointerRadiusPx = typedArray.getDimensionPixelSize(R.styleable.GraphView_pointerRadius, (int) Utility.dpToPx(15, getResources()));
        } finally {
            typedArray.recycle();
        }

        paintLine.setColor(lineColor);
        paintLine.setStrokeWidth(lineWidthPx);
        paintLine.setStyle(Paint.Style.STROKE);
        paintLine.setAntiAlias(true);
        paintLine.setStrokeJoin(Paint.Join.ROUND);

        paintPointer.setColor(pointerColor);
        paintPointer.setStrokeWidth(lineWidthPx);
        paintPointer.setStyle(Paint.Style.STROKE);
        paintPointer.setAntiAlias(true);
        paintPointer.setStrokeJoin(Paint.Join.ROUND);

        paintAxes.setColor(axesColor);
        paintAxes.setStrokeWidth(lineWidthPx);
        paintAxes.setStyle(Paint.Style.STROKE);
        paintAxes.setAntiAlias(true);
        paintAxes.setStrokeJoin(Paint.Join.ROUND);

        paintText.setColor(pointerColor);
        paintText.setStrokeWidth(Utility.dpToPx(1, getResources()));
        paintText.setTextSize(textSizePx);
        paintText.setAntiAlias(true);

        paintCorridor.set(paintLine);
        paintCorridor.setAlpha(30);

        pointerAnimator.setDuration(pointerAnimationLength);
        pointerAnimator.setInterpolator(new DecelerateInterpolator());
        pointerAnimator.addUpdateListener(valueAnimator -> {
            invalidate();
        });
        if (isInEditMode()) {
            setData(new float[]{80.0f, 90.0f, 73.0f, 88f, 81f, 88f, 90.3f, 100.3f, 110.3f});
            down = true;
            currentValue = 12;
            pointerLocation = new Point(200, 200);
        }
    }

    public void setData(float[] data) {
        maxValue = Utility.findMax(data);
        minValue = Utility.findMin(data);
        this.data = data;
        maxIndex = data.length;
        path.reset();
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        //Log.i(TAG, "Event: " + event.getAction() + " (" + event.getX() + ", " + event.getY() + ")");
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                pointerAnimator.start();
                down = true;
            case MotionEvent.ACTION_MOVE:
                setPointerLocation(event);
                invalidate();
                break;

            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_UP:
                down = false;
                pointerAnimator.reverse();
                invalidate();
                break;
        }
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (showAxes) {
            drawAxes(canvas);
        }
        switch (graphType) {
            case LINE:
                drawLineGraph(canvas);
                break;
            case BAR:
                drawBarGraph(canvas);
                break;
        }
        if ((down || pointerAnimator.isRunning()) && data != null && showPointer) {
            drawPointerCircle(canvas);
            drawPointerX(canvas);
            drawTextValue(canvas);
        }
        super.onDraw(canvas);
    }

    private void drawBarGraph(Canvas canvas) {
        if (data == null) return;
        for (int i = 0; i < data.length; i++) {
            int x = (int) getXFromIndex(i);
            canvas.drawLine(x, getYFromValue(data[i]), x, getHeight(), paintLine);
        }
    }

    private void drawTextValue(Canvas canvas) {
        if (pointerAnimator.isRunning()) {
            paintText.setAlpha((int) (pointerAnimator.getAnimatedFraction() * 255));  //fade in
        } else {
            paintText.setAlpha(255);
        }
        canvas.drawText(mFormat.format(currentValue), pointerLocation.x + pointerRadiusPx * 1.2f, pointerLocation.y - 2 * lineWidthPx, paintText);
    }

    private void drawPointerX(Canvas canvas) {
        //X Marks the spot
        if (pointerAnimator.isRunning()) {
            canvas.drawLine(pointerLocation.x, pointerLocation.y, pointerLocation.x, pointerLocation.y - (pointerAnimator.getAnimatedFraction() * pointerLocation.y), paintPointer); //vertical line top
            canvas.drawLine(pointerLocation.x, pointerLocation.y, pointerLocation.x, pointerLocation.y + (pointerAnimator.getAnimatedFraction() * (canvas.getHeight() - pointerLocation.y)), paintPointer); //vertical line bottom
            canvas.drawLine(pointerLocation.x - (pointerAnimator.getAnimatedFraction() * pointerLocation.x), pointerLocation.y, pointerLocation.x, pointerLocation.y, paintPointer); //horizontal line left
            canvas.drawLine(pointerLocation.x + (pointerAnimator.getAnimatedFraction() * (canvas.getWidth() - pointerLocation.x)), pointerLocation.y, pointerLocation.x, pointerLocation.y, paintPointer); //horizontal line right

        } else {
            // Vertical Line
            canvas.drawLine(pointerLocation.x, 0, pointerLocation.x, canvas.getHeight(), paintPointer);
            // Horizontal line
            canvas.drawLine(0, pointerLocation.y, canvas.getWidth(), pointerLocation.y, paintPointer);
        }
    }

    private void drawPointerCircle(Canvas canvas) {
        if (pointerAnimator.isRunning()) {
            paintPointer.setAlpha((int) (pointerAnimator.getAnimatedFraction() * 255));
        } else {
            paintPointer.setAlpha(255);
        }
        canvas.drawCircle(pointerLocation.x, pointerLocation.y, pointerRadiusPx, paintPointer);
        paintPointer.setAlpha(255);
    }

    private void drawLineGraph(Canvas canvas) {
        if (path.isEmpty()) {
            buildPath(); //
        }
        canvas.drawPath(path, paintLine);
        canvas.drawLine(0f, getYFromValue(100), (float)canvas.getWidth(), getYFromValue(100), paintAxes);
        canvas.drawLine(0f, getYFromValue(140), (float)canvas.getWidth(), getYFromValue(140), paintAxes);
    }

    private void buildPath() {
        //creating path from data
        if (data == null) {
            return;
        }
        path.reset();
        path.rMoveTo(getXFromIndex(0), getYFromValue(data[0]));
        for (int i = 1; i < data.length; i++) {
            path.lineTo(getXFromIndex(i), getYFromValue(data[i]));
        }
    }

    private void drawAxes(Canvas canvas) {
        canvas.drawLine(0, 0, 0, canvas.getHeight(), paintAxes);
        canvas.drawLine(0, canvas.getHeight(), canvas.getWidth(), canvas.getHeight(), paintAxes);
    }

    private float getYFromValue(float value) {
        if (graphType == GraphType.LINE) {
            return (maxValue - value) * (getHeight()) / (maxValue - minValue);//if line the smallest point is at the bottom of the graph
        } else {
            return (maxValue - value) * (getHeight()) / (maxValue - minValue * .9f);//if bar make the smallest point above the bottom of the graph so there is a bar
        }
    }

    private float getXFromIndex(int i) {
        return ((float) i * ((getWidth()) / ((float) maxIndex - 1.0f)));
    }

    private void setPointerLocation(MotionEvent event) {
        if (data == null) {
            return;
        }
        //Using the width and the x of the event we find the corresponding data index
        int index = (int) (((event.getX()) * (maxIndex - 1.0f) / ((float) getWidth())) + 1f);
        if (index < 0) {
            index = 0;
        }
        if (index > maxIndex - 1) {
            index = maxIndex - 1;
        }
        currentValue = data[index];
        pointerLocation.set((int) getXFromIndex(index), (int) getYFromValue(currentValue));
    }

    public boolean showAxes() {
        return showAxes;
    }

    public void setShowAxes(boolean showAxes) {
        this.showAxes = showAxes;
        invalidate();
    }

    public boolean showPointer() {
        return showPointer;
    }

    public void setShowPointer(boolean showPointer) {
        this.showPointer = showPointer;
        invalidate();
    }

    public int getPointerAnimationLength() {
        return pointerAnimationLength;
    }

    public void setPointerAnimationLength(int pointerAnimationLength) {
        this.pointerAnimationLength = pointerAnimationLength;
        invalidate();
    }

    public int getAxesColor() {
        return axesColor;
    }

    public void setAxesColor(int axesColor) {
        this.axesColor = axesColor;
        invalidate();
    }

    public int getLineColor() {
        return lineColor;
    }

    public void setLineColor(int lineColor) {
        this.lineColor = lineColor;
        invalidate();
    }

    public int getPointerColor() {
        return pointerColor;
    }

    public void setPointerColor(int pointerColor) {
        this.pointerColor = pointerColor;
        invalidate();
    }

    public int getLineWidth() {
        return lineWidthPx;
    }

    public void setLineWidth(int lineWidth) {
        this.lineWidthPx = lineWidth;
        invalidate();
    }

    public int getTextSize() {
        return textSizePx;
    }

    public void setTextSize(int textSize) {
        this.textSizePx = textSize;
        invalidate();
    }

    public int getPointerRadiusPx() {
        return pointerRadiusPx;
    }

    public void setPointerRadiusPx(int mPointerRadiusPx) {
        this.pointerRadiusPx = mPointerRadiusPx;
        invalidate();
    }

    public GraphType getGraphType() {
        return graphType;
    }

    public void setGraphType(GraphType graphType) {
        this.graphType = graphType;
        invalidate();
    }

    static final class Utility {

        static float dpToPx(float value, Resources resources) {
            return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.getDisplayMetrics());
        }

        static float findMax(float[] data) {
            float max = Float.MIN_VALUE;
            for (float aData : data) {
                if (aData > max) {
                    max = aData;
                }
            }
            return max;
        }

        static float findMin(float[] data) {
            float min = Float.MAX_VALUE;
            for (float aData : data) {
                if (aData < min) {
                    min = aData;
                }
            }
            return min;
        }
    }
}
