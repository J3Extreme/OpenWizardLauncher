package com.sec.android.app.twlauncher;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.text.Layout;
import android.util.AttributeSet;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class BubbleTextView extends TextView {
    private static final float CORNER_RADIUS = 8.0f;
    private static final float PADDING_H = 5.0f;
    private static final float PADDING_V = 1.0f;
    private Drawable mBackground;
    private boolean mBackgroundSizeChanged;
    private Drawable mBadgeDrawable;
    private ColorFilter mColorFilter;
    private Drawable mCompoundDrawable;
    private float mCornerRadius;
    private int mFontSizeDefault;
    private int mFontSizeSmall;
    private boolean mIsPressed;
    private float mPaddingH;
    private float mPaddingV;
    private Paint mPaint;
    private FastBitmapDrawable mPressDrawable;
    private final RectF mRect;
    private Paint mTextPaint;

    public BubbleTextView(Context context) {
        super(context);
        this.mRect = new RectF();
        init();
    }

    public BubbleTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mRect = new RectF();
        init();
    }

    public BubbleTextView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mRect = new RectF();
        init();
    }

    private void init() {
        setFocusable(true);
        this.mBackground = getBackground();
        setBackgroundDrawable(null);
        this.mBackground.setCallback(this);
        Resources res = getResources();
        this.mPaint = new Paint(1);
        this.mPaint.setColor(res.getColor(R.color.bubble_dark_background));
        float scale = res.getDisplayMetrics().density;
        this.mCornerRadius = CORNER_RADIUS * scale;
        this.mPaddingH = PADDING_H * scale;
        this.mPaddingV = PADDING_V * scale;
        this.mColorFilter = new PorterDuffColorFilter(2130706432, PorterDuff.Mode.SRC_ATOP);
        this.mBadgeDrawable = res.getDrawable(R.drawable.homescreen_menu_noti_bg);
        this.mFontSizeDefault = res.getDimensionPixelSize(R.dimen.badge_fontsize_default);
        this.mFontSizeSmall = res.getDimensionPixelSize(R.dimen.badge_fontsize_small);
        this.mTextPaint = new Paint();
        this.mTextPaint.setAntiAlias(true);
        this.mTextPaint.setTextSize(this.mFontSizeDefault);
        this.mTextPaint.setColor(-1);
        this.mTextPaint.setTextAlign(Paint.Align.CENTER);
    }

    @Override // android.widget.TextView
    protected boolean setFrame(int left, int top, int right, int bottom) {
        if (getLeft() != left || getRight() != right || getTop() != top || getBottom() != bottom) {
            this.mBackgroundSizeChanged = true;
        }
        return super.setFrame(left, top, right, bottom);
    }

    @Override // android.widget.TextView, android.view.View
    protected boolean verifyDrawable(Drawable who) {
        return who == this.mBackground || super.verifyDrawable(who);
    }

    @Override // android.widget.TextView, android.view.View
    protected void drawableStateChanged() {
        Drawable d = this.mBackground;
        int[] state = getDrawableState();
        boolean pressed = false;
        for (int i : state) {
            if (i == 16842919) {
                pressed = true;
                break;
            }
        }
        if (!pressed && d != null && d.isStateful()) {
            d.setState(state);
        }
        if (pressed) {
            this.mIsPressed = true;
            Drawable[] icon = getCompoundDrawables();
            if (icon != null && icon[1] != null && this.mPressDrawable == null) {
                this.mCompoundDrawable = icon[1];
                Rect oldRect = icon[1].copyBounds();
                Bitmap bmp = Bitmap.createBitmap(oldRect.width(), oldRect.height(), Bitmap.Config.ARGB_8888);
                Canvas c = new Canvas(bmp);
                icon[1].setBounds(0, 0, oldRect.width(), oldRect.height());
                icon[1].draw(c);
                icon[1].setBounds(oldRect);
                this.mPressDrawable = new FastBitmapDrawable(bmp);
                this.mPressDrawable.setColorFilter(this.mColorFilter);
                this.mPressDrawable.setCallback(null);
            }
            if (this.mPressDrawable != null) {
                setCompoundDrawablesWithIntrinsicBounds((Drawable) null, this.mPressDrawable, (Drawable) null, (Drawable) null);
                invalidate();
            }
        } else {
            if (this.mCompoundDrawable != null) {
                setCompoundDrawablesWithIntrinsicBounds((Drawable) null, this.mCompoundDrawable, (Drawable) null, (Drawable) null);
            }
            if (this.mIsPressed) {
                this.mIsPressed = false;
                invalidate();
            }
        }
        super.drawableStateChanged();
    }

    private boolean mHideLabels;

    public void setHideLabels(boolean hide) {
        this.mHideLabels = hide;
        invalidate();
    }

    @Override // android.widget.TextView, android.view.View
    protected void onDraw(Canvas canvas) {
        Drawable background = this.mBackground;
        if (background != null) {
            int scrollX = getScrollX();
            int scrollY = getScrollY();
            if (this.mBackgroundSizeChanged) {
                background.setBounds(0, 0, getRight() - getLeft(), getBottom() - getTop());
                this.mBackgroundSizeChanged = false;
            }
            if ((scrollX | scrollY) == 0) {
                background.draw(canvas);
            } else {
                canvas.translate(scrollX, scrollY);
                background.draw(canvas);
                canvas.translate(-scrollX, -scrollY);
            }
        }
        android.content.SharedPreferences prefs = getContext().getSharedPreferences(OpenWizardSettings.PREF_NAME, android.content.Context.MODE_PRIVATE);
        boolean hideLabels = prefs.getBoolean(OpenWizardSettings.KEY_FLAG_HIDE_LABELS, false) || this.mHideLabels;
        if (!hideLabels) {
            Layout layout = getLayout();
            if (layout != null) {
                int lineCount = layout.getLineCount();
                if (lineCount > 0) {
                    float lineLeft = layout.getLineLeft(0);
                    float lineRight = layout.getLineRight(0);
                    int lineTop = layout.getLineTop(0);
                    int lineBottom = layout.getLineBottom(lineCount - 1);
                    int top = getExtendedPaddingTop();

                    float rectLeft = (getWidth() - (lineRight - lineLeft)) / 2.0f - this.mPaddingH;
                    float rectRight = rectLeft + (lineRight - lineLeft) + (this.mPaddingH * 2.0f);
                    float rectTop = top + lineTop - this.mPaddingV;
                    float rectBottom = top + lineBottom + this.mPaddingV;

                    this.mRect.set(rectLeft, rectTop, rectRight, rectBottom);
                    canvas.drawRoundRect(this.mRect, this.mCornerRadius, this.mCornerRadius, this.mPaint);
                }
            }
            super.onDraw(canvas);
        } else {
            Drawable[] drawables = getCompoundDrawables();
            if (drawables != null && drawables[1] != null) {
                Drawable icon = drawables[1];
                int scrollX = getScrollX();
                int scrollY = getScrollY();
                int width = getWidth();
                int height = getHeight();
                int iconWidth = icon.getIntrinsicWidth();
                int iconHeight = icon.getIntrinsicHeight();
                int left = scrollX + (width - iconWidth) / 2;
                int top = scrollY + (height - iconHeight) / 2;
                icon.setBounds(left, top, left + iconWidth, top + iconHeight);
                icon.draw(canvas);
            }
        }
        drawBadge(canvas);
    }

    private void drawBadge(Canvas canvas) {
        Object tag = getTag();
        if (tag != null && (tag instanceof ApplicationInfo)) {
            ApplicationInfo info = (ApplicationInfo) tag;
            info.badgeCount = getBadgeCount(info);
            if (info.badgeCount > 0) {
                int width = this.mBadgeDrawable.getIntrinsicWidth();
                int height = this.mBadgeDrawable.getIntrinsicHeight();
                int left = (getScrollX() + getWidth()) - width;
                int top = getScrollY();
                if (this.mIsPressed) {
                    this.mBadgeDrawable.setColorFilter(this.mColorFilter);
                    this.mTextPaint.setColorFilter(this.mColorFilter);
                } else {
                    this.mBadgeDrawable.setColorFilter(null);
                    this.mTextPaint.setColorFilter(null);
                }
                this.mBadgeDrawable.setBounds(left, top, left + width, top + height);
                this.mBadgeDrawable.draw(canvas);
                if (info.badgeCount >= 100) {
                    this.mTextPaint.setTextSize(this.mFontSizeSmall);
                } else {
                    this.mTextPaint.setTextSize(this.mFontSizeDefault);
                }
                canvas.drawText("" + info.badgeCount, ((width / 2) + left) - 1, (((height / 2) + top) - ((this.mTextPaint.ascent() + this.mTextPaint.descent()) / 2.0f)) - PADDING_V, this.mTextPaint);
            }
        }
    }

    private int getBadgeCount(ApplicationInfo info) {
        if (info == null || info.intent == null || info.intent.getComponent() == null) {
            return 0;
        }
        ApplicationInfo appInfo = Launcher.getModel().getApplicationInfo(info.intent.getComponent());
        if (appInfo != null) {
            return appInfo.badgeCount;
        }
        return 0;
    }
}
