package ai.tech5.digitalid.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.util.Preconditions;


import java.util.ArrayList;
import java.util.List;

import Tech5.OmniMatch.FaceCommon;
import com.tech5.safetynet.R;
import ai.tech5.digitalid.preferences.AppSharedPreference;


public class GraphicOverlay extends View {

    private final Object lock = new Object();
    private int imageWidth;
    private int imageHeight;
    // The factor of overlay View size to image size. Anything in the image coordinates need to be
    // scaled by this amount to fit with the area of overlay View.
    private float scaleFactor = 1.0f;
    // The number of horizontal pixels needed to be cropped on each side to fit the image with the
    // area of overlay View after scaling.
    private float postScaleWidthOffset;
    // The number of vertical pixels needed to be cropped on each side to fit the image with the
    // area of overlay View after scaling.
    private float postScaleHeightOffset;

    private int topStatusTextPosition;


    private List<FaceCommon.DetectedFace> detectedFaces = new ArrayList<>();


    // Matrix for transforming from image coordinates to overlay view coordinates.
    private final Matrix transformationMatrix = new Matrix();
    private boolean isImageFlipped;
    private boolean needUpdateTransformation = true;

    private final Paint mBorderPaint;

    private final Paint faceBoxPaintFail;
    private final Paint faceBoxPaintSuccess;
    private final Paint mTransparentViewPaint;

    private final TextPaint textPaint;

    private int boxWidth;
    private int minFaceWidth;
    private int maxFaceWidth;


    public GraphicOverlay(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> needUpdateTransformation = true);

        setLayerType(View.LAYER_TYPE_SOFTWARE, null);

        mBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mBorderPaint.setStyle(Paint.Style.STROKE);
        mBorderPaint.setStrokeWidth(15);
        mBorderPaint.setColor(getResources().getColor(R.color.deep_dark_blue, null));



        faceBoxPaintFail = new Paint(Paint.ANTI_ALIAS_FLAG);
        faceBoxPaintFail.setStyle(Paint.Style.STROKE);
        faceBoxPaintFail.setStrokeWidth(5);
        faceBoxPaintFail.setColor(Color.RED);


        faceBoxPaintSuccess = new Paint(Paint.ANTI_ALIAS_FLAG);
        faceBoxPaintSuccess.setStyle(Paint.Style.STROKE);
        faceBoxPaintSuccess.setStrokeWidth(5);
        faceBoxPaintSuccess.setColor(Color.GREEN);


        mTransparentViewPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mTransparentViewPaint.setStyle(Paint.Style.FILL);
        mTransparentViewPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));


        textPaint = new TextPaint();
        textPaint.setAntiAlias(true);
        textPaint.setTextSize(20 * getResources().getDisplayMetrics().density);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);


    }


    /**
     * Sets the source information of the image being processed by detectors, including size and
     * whether it is flipped, which informs how to transform image coordinates later.
     *
     * @param imageWidth  the width of the image sent to ML Kit detectors
     * @param imageHeight the height of the image sent to ML Kit detectors
     * @param isFlipped   whether the image is flipped. Should set it to true when the image is from the
     *                    front camera.
     */
    @SuppressLint("RestrictedApi")
    public void setImageSourceInfo(int imageWidth, int imageHeight, boolean isFlipped) {
        Preconditions.checkState(imageWidth > 0, "image width must be positive");
        Preconditions.checkState(imageHeight > 0, "image height must be positive");
        synchronized (lock) {
            this.imageWidth = imageWidth;
            this.imageHeight = imageHeight;
            this.isImageFlipped = isFlipped;
            needUpdateTransformation = true;
        }
        postInvalidate();
    }

    public int getImageWidth() {
        return imageWidth;
    }

    public int getImageHeight() {
        return imageHeight;
    }

    private void updateTransformationIfNeeded() {
        if (!needUpdateTransformation || imageWidth <= 0 || imageHeight <= 0) {
            return;
        }
        float viewAspectRatio = (float) getWidth() / getHeight();
        float imageAspectRatio = (float) imageWidth / imageHeight;
        postScaleWidthOffset = 0;
        postScaleHeightOffset = 0;
        if (viewAspectRatio > imageAspectRatio) {
            // The image needs to be vertically cropped to be displayed in this view.
            scaleFactor = (float) getWidth() / imageWidth;
            postScaleHeightOffset = (getWidth() / imageAspectRatio - getHeight()) / 2;
        } else {
            // The image needs to be horizontally cropped to be displayed in this view.
            scaleFactor = (float) getHeight() / imageHeight;
            postScaleWidthOffset = (getHeight() * imageAspectRatio - getWidth()) / 2;
        }

        transformationMatrix.reset();
        transformationMatrix.setScale(scaleFactor, scaleFactor);
        transformationMatrix.postTranslate(-postScaleWidthOffset, -postScaleHeightOffset);

        if (isImageFlipped) {
            transformationMatrix.postScale(-1f, 1f, getWidth() / 2f, getHeight() / 2f);
        }

        needUpdateTransformation = false;
    }


    /**
     * Adjusts the supplied value from the image scale to the view scale.
     */
    public float scale(float imagePixel) {
        return imagePixel * scaleFactor;
    }

    /**
     * Returns the application context of the app.
     */
    public Context getApplicationContext() {
        return getContext().getApplicationContext();
    }

    public boolean isImageFlipped() {
        return isImageFlipped;
    }

    /**
     * Adjusts the x coordinate from the image's coordinate system to the view coordinate system.
     */
    public float translateX(float x) {
        if (isImageFlipped) {
            return getWidth() - (scale(x) - postScaleWidthOffset);
        } else {
            return scale(x) - postScaleWidthOffset;
        }
    }

    /**
     * Adjusts the y coordinate from the image's coordinate system to the view coordinate system.
     */
    public float translateY(float y) {
        return scale(y) - postScaleHeightOffset;
    }


    public void init(AppSharedPreference appSharedPreferences) {

        this.boxWidth = appSharedPreferences.getBoxWidth();
        this.minFaceWidth = appSharedPreferences.getMinFaceWidth();
        this.maxFaceWidth = appSharedPreferences.getMaxFaceWidth();
    }


    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        Log.d("TAG", "Draw onDraw()");

        synchronized (lock) {
            updateTransformationIfNeeded();

            drawOuterSquare(canvas);

            drawFaceBoundingBoxes(canvas, detectedFaces);
        }


    }


    public void drawFaceBoundingBoxes(List<FaceCommon.DetectedFace> faces) {


        detectedFaces.clear();
        if (faces != null && !faces.isEmpty()) {
            detectedFaces.addAll(faces);
        }


        invalidate();


    }


    private void drawFaceBoundingBoxes(Canvas canvas, List<FaceCommon.DetectedFace> faces) {


        if (faces == null || faces.isEmpty()) {

            canvas.drawText("Face Not detected", (this.getWidth() / 2f), topStatusTextPosition, textPaint);
            canvas.drawText("Face width : -", (this.getWidth() / 2f), topStatusTextPosition + 50f, textPaint);

            return;
        }


        for (FaceCommon.DetectedFace detectedFace : faces) {


            float left = translateX(detectedFace.getBbox().getLeft());
            float top = translateY(detectedFace.getBbox().getTop());
            float right = translateX(detectedFace.getBbox().getRight());
            float bottom = translateY(detectedFace.getBbox().getBottom());

            Paint faceBoxBorderPaintColor = faceBoxPaintFail;

            int faceWidth = Math.abs(detectedFace.getBbox().getLeft() - detectedFace.getBbox().getRight());

            String statusText = "Bring Phone closer towards card";

            if (faceWidth < minFaceWidth) {
                statusText = "Bring Phone closer towards card";
            }

            if (faceWidth > maxFaceWidth) {
                statusText = "Bring Phone far from card";
            }

            if (faceWidth >= minFaceWidth && faceWidth <= maxFaceWidth) {
                statusText = "Hold Phone still";
                faceBoxBorderPaintColor = faceBoxPaintSuccess;
            }

            canvas.drawText(statusText, (this.getWidth() / 2f), topStatusTextPosition, textPaint);
            canvas.drawText("Face width : " + faceWidth, (this.getWidth() / 2f), topStatusTextPosition + 50f, textPaint);
            canvas.drawRect(left, top, right, bottom, faceBoxBorderPaintColor);

        }

    }


    private void drawOuterSquare(Canvas canvas) {


        int minOfWidthAndHeight = Math.min(this.getWidth(), this.getHeight());


        Point centerOfCanvas = new Point(this.getWidth() / 2, this.getHeight() / 2);

        float boxWidthInPercentage = boxWidth / 100f;


        int widthOfRect = (int) (minOfWidthAndHeight * boxWidthInPercentage);

        int heightOfRect = (int) (minOfWidthAndHeight * boxWidthInPercentage);


        int startX = centerOfCanvas.x - (widthOfRect / 2);
        int endX = centerOfCanvas.x + (widthOfRect / 2);


        int startY = centerOfCanvas.y - (heightOfRect / 2);
        int endY = centerOfCanvas.y + (heightOfRect / 2);


        topStatusTextPosition = (startY - 130);

        if (topStatusTextPosition < 0) {
            topStatusTextPosition = 0;
        }


        canvas.drawColor(getResources().getColor(R.color.facelink_overlay_color, null));
        canvas.drawRect(startX, startY, endX, endY, mTransparentViewPaint);
        canvas.drawRect(startX, startY, endX, endY, mBorderPaint);


        canvas.drawText("Fit Face and cryptograph inside Square", (this.getWidth() / 2f), endY + 100f, textPaint);
    }


}
