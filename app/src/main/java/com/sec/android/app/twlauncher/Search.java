package com.sec.android.app.twlauncher;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.AttributeSet;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.Interpolator;
import android.view.animation.Transformation;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class Search extends LinearLayout implements View.OnClickListener, View.OnKeyListener, View.OnLongClickListener {
    private static final float ANIMATION_VELOCITY = 1.0f;
    private static final float WIDGET_TOP_OFFSET = 9.0f;
    private final String TAG;
    private Bundle mAppSearchData;
    private boolean mGlobalSearch;
    private String mInitialQuery;
    private Launcher mLauncher;
    private Animation mMorphAnimation;
    private TextView mSearchText;
    private boolean mSelectInitialQuery;
    private Animation mUnmorphAnimation;
    private ImageButton mVoiceButton;
    private Intent mVoiceSearchIntent;
    private int mWidgetTopOffset;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public Search(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.TAG = "SearchWidget";
        float scale = context.getResources().getDisplayMetrics().density;
        this.mWidgetTopOffset = Math.round(WIDGET_TOP_OFFSET * scale);
        Interpolator interpolator = new AccelerateDecelerateInterpolator();
        this.mMorphAnimation = new ToParentOriginAnimation();
        this.mMorphAnimation.setFillBefore(false);
        this.mMorphAnimation.setFillAfter(true);
        this.mMorphAnimation.setInterpolator(interpolator);
        this.mMorphAnimation.setAnimationListener(new Animation.AnimationListener() { // from class: com.sec.android.app.twlauncher.Search.1
            private static final long TIME_BEFORE_ANIMATION_END = 80;
            private final Runnable mShowSearchDialogRunnable = new Runnable() { // from class: com.sec.android.app.twlauncher.Search.1.1
                @Override // java.lang.Runnable
                public void run() {
                    Search.this.showSearchDialog();
                }
            };

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationRepeat(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
                Search.this.getHandler().postDelayed(this.mShowSearchDialogRunnable, Math.max(Search.this.mMorphAnimation.getDuration() - TIME_BEFORE_ANIMATION_END, 0L));
            }
        });
        this.mUnmorphAnimation = new FromParentOriginAnimation();
        this.mUnmorphAnimation.setFillBefore(true);
        this.mUnmorphAnimation.setFillAfter(false);
        this.mUnmorphAnimation.setInterpolator(interpolator);
        this.mUnmorphAnimation.setAnimationListener(new Animation.AnimationListener() { // from class: com.sec.android.app.twlauncher.Search.2
            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
                Search.this.clearAnimation();
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationRepeat(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
            }
        });
        this.mVoiceSearchIntent = new Intent("android.speech.action.WEB_SEARCH");
        this.mVoiceSearchIntent.putExtra("android.speech.extra.LANGUAGE_MODEL", "web_search");
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        if (v == this.mVoiceButton) {
            startVoiceSearch();
        } else {
            this.mLauncher.onSearchRequested();
        }
    }

    private void startVoiceSearch() {
        try {
            getContext().startActivity(this.mVoiceSearchIntent);
        } catch (ActivityNotFoundException e) {
            Log.w("SearchWidget", "Could not find voice search activity");
        }
    }

    public void setQuery(String query) {
        this.mSearchText.setText(query, TextView.BufferType.NORMAL);
    }

    public void startSearch(String initialQuery, boolean selectInitialQuery, Bundle appSearchData, boolean globalSearch) {
        this.mInitialQuery = initialQuery;
        this.mSelectInitialQuery = selectInitialQuery;
        this.mAppSearchData = appSearchData;
        this.mGlobalSearch = globalSearch;
        if (isAtTop()) {
            showSearchDialog();
            return;
        }
        if (getContext().getResources().getConfiguration().hardKeyboardHidden == 2) {
            InputMethodManager inputManager = (InputMethodManager) getContext().getSystemService("input_method");
            inputManager.showSoftInput(this, 0);
        }
        if (getAnimation() != this.mMorphAnimation) {
            this.mMorphAnimation.setDuration(getAnimationDuration());
            startAnimation(this.mMorphAnimation);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showSearchDialog() {
        this.mLauncher.showSearchDialog(this.mInitialQuery, this.mSelectInitialQuery, this.mAppSearchData, this.mGlobalSearch);
    }

    public void stopSearch(boolean animate) {
        setQuery("");
        super.clearAnimation();
        if (this.mMorphAnimation != null) {
            this.mMorphAnimation.reset();
        }
        if (animate && !isAtTop()) {
            this.mUnmorphAnimation.setDuration(getAnimationDuration());
            startAnimation(this.mUnmorphAnimation);
        } else {
            clearAnimation();
        }
    }

    private boolean isAtTop() {
        return getWidgetTop() == 0;
    }

    private int getAnimationDuration() {
        return (int) (getWidgetTop() / ANIMATION_VELOCITY);
    }

    @Override // android.view.View
    public void clearAnimation() {
        super.clearAnimation();
        if (this.mMorphAnimation != null) {
            this.mMorphAnimation.reset();
        }
        if (this.mUnmorphAnimation != null) {
            this.mUnmorphAnimation.reset();
        }
        invalidate();
        if (getParent() != null) {
            ((View) getParent()).invalidate();
        }
    }

    @Override // android.view.View.OnKeyListener
    public boolean onKey(View v, int keyCode, KeyEvent event) {
        if (!event.isSystem() && keyCode != 19 && keyCode != 20 && keyCode != 21 && keyCode != 22 && keyCode != 23) {
            switch (event.getAction()) {
                case 0:
                    return this.mLauncher.onKeyDown(keyCode, event);
                case 1:
                    return this.mLauncher.onKeyUp(keyCode, event);
                case 2:
                    return this.mLauncher.onKeyMultiple(keyCode, event.getRepeatCount(), event);
            }
        }
        return false;
    }

    @Override // android.view.View.OnLongClickListener
    public boolean onLongClick(View v) {
        return performLongClick();
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mSearchText = (TextView) findViewById(R.id.search_src_text);
        this.mVoiceButton = (ImageButton) findViewById(R.id.search_voice_btn);
        this.mSearchText.setOnKeyListener(this);
        this.mSearchText.setOnClickListener(this);
        this.mVoiceButton.setOnClickListener(this);
        setOnClickListener(this);
        this.mSearchText.setOnLongClickListener(this);
        this.mVoiceButton.setOnLongClickListener(this);
        Drawable googlePlaceholder = getContext().getResources().getDrawable(R.drawable.placeholder_google);
        this.mSearchText.setCompoundDrawablesWithIntrinsicBounds(googlePlaceholder, (Drawable) null, (Drawable) null, (Drawable) null);
        configureVoiceSearchButton();
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
    }

    private void configureVoiceSearchButton() {
        PackageManager pm = getContext().getPackageManager();
        ResolveInfo ri = pm.resolveActivity(this.mVoiceSearchIntent, 65536);
        boolean voiceSearchVisible = ri != null;
        this.mVoiceButton.setVisibility(voiceSearchVisible ? 0 : 8);
    }

    public void setLauncher(Launcher launcher) {
        this.mLauncher = launcher;
    }

    private class ToParentOriginAnimation extends Animation {
        private ToParentOriginAnimation() {
        }

        @Override // android.view.animation.Animation
        protected void applyTransformation(float interpolatedTime, Transformation t) {
            float dx = (-Search.this.getLeft()) * interpolatedTime;
            float dy = (-Search.this.getWidgetTop()) * interpolatedTime;
            t.getMatrix().setTranslate(dx, dy);
        }
    }

    private class FromParentOriginAnimation extends Animation {
        private FromParentOriginAnimation() {
        }

        @Override // android.view.animation.Animation
        protected void applyTransformation(float interpolatedTime, Transformation t) {
            float dx = (-Search.this.getLeft()) * (Search.ANIMATION_VELOCITY - interpolatedTime);
            float dy = (-Search.this.getWidgetTop()) * (Search.ANIMATION_VELOCITY - interpolatedTime);
            t.getMatrix().setTranslate(dx, dy);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getWidgetTop() {
        return getTop() + getChildAt(0).getTop() + this.mWidgetTopOffset;
    }
}
