package com.sec.android.app.twlauncher;

import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;
import android.view.animation.Interpolator;

/* JADX INFO: loaded from: classes.dex */
public class DragAnimation {
    private static final int ANIMATION_STATE_DONE = 3;
    private static final int ANIMATION_STATE_RUNNING = 2;
    private static final int ANIMATION_STATE_STARTING = 1;
    int mAnimationDuration;
    float mAnimationFromX;
    float mAnimationFromY;
    long mAnimationStartTime;
    int mAnimationState = 3;
    float mAnimationToX;
    float mAnimationToY;
    View mAnimationView;
    private Interpolator mInterpolator;
    float mXOffset;
    float mYOffset;

    DragAnimation() {
    }

    DragAnimation(Interpolator interpolator) {
        this.mInterpolator = interpolator;
    }

    boolean draw(Canvas canvas) {
        if (this.mAnimationView == null) {
            return false;
        }
        if (this.mAnimationState == 1) {
            this.mAnimationStartTime = SystemClock.uptimeMillis();
            this.mAnimationState = 2;
        }
        if (this.mAnimationState != 2) {
            return false;
        }
        float normalized = (SystemClock.uptimeMillis() - this.mAnimationStartTime) / this.mAnimationDuration;
        if (normalized >= 1.0f) {
            this.mAnimationState = 3;
            normalized = 1.0f;
        } else if (this.mInterpolator != null) {
            normalized = this.mInterpolator.getInterpolation(normalized);
        }
        float valueX = this.mAnimationFromX + ((this.mAnimationToX - this.mAnimationFromX) * normalized);
        float valueY = this.mAnimationFromY + ((this.mAnimationToY - this.mAnimationFromY) * normalized);
        canvas.save();
        canvas.translate(valueX, valueY);
        this.mAnimationView.draw(canvas);
        canvas.restore();
        if (this.mAnimationState != 3) {
            return true;
        }
        this.mAnimationView.setVisibility(0);
        this.mAnimationView = null;
        return true;
    }

    public void setAnimation(View v, float fromX, float toX, float fromY, float toY, float xOffset, float yOffset, int duration) {
        this.mAnimationView = v;
        this.mAnimationFromX = fromX;
        this.mAnimationToX = toX;
        this.mAnimationFromY = fromY;
        this.mAnimationToY = toY;
        this.mXOffset = xOffset;
        this.mYOffset = yOffset;
        this.mAnimationState = 1;
        this.mAnimationDuration = duration;
    }
}
