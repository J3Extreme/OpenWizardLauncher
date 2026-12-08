package com.sec.android.app.twlauncher;

import android.app.Activity;
import android.app.ActivityGroup;
import android.app.LocalActivityManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import com.sec.android.touchwiz.appwidget.IWidgetObserver;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes.dex */
class SamsungAppWidgetInfo extends ItemInfo {
    static final int WIDGET_STATE_NONE = 0;
    static final int WIDGET_STATE_PAUSED = 2;
    static final int WIDGET_STATE_RESUMED = 1;
    Intent intent;
    long widgetId = -1;
    SamsungAppWidgetView widgetView = null;
    int state = 0;

    public SamsungAppWidgetInfo() {
        this.itemType = 5;
    }

    final void setIntent(String packageName, String className) {
        this.intent = new Intent();
        this.intent.setClassName(packageName, className);
    }

    @Override // com.sec.android.app.twlauncher.ItemInfo
    void onAddToDatabase(ContentValues values) {
        super.onAddToDatabase(values);
        String uri = this.intent != null ? this.intent.toUri(0) : null;
        values.put(LauncherSettings.BaseLauncherColumns.INTENT, uri);
    }

    public String toString() {
        return Long.toString(this.widgetId);
    }

    public void fireOnPause(Context context) {
        if (this.state == 1 && context != null && (context instanceof ActivityGroup) && this.widgetId != -1) {
            ActivityGroup ag = (ActivityGroup) context;
            Activity app = ag.getLocalActivityManager().getActivity("" + this.widgetId);
            if (app != null) {
                Class<?>[] interfaces = app.getClass().getInterfaces();
                Class<?> cls = null;
                for (int i = 0; i < interfaces.length; i++) {
                    if (interfaces[i].toString().equals(IWidgetObserver.class.toString())) {
                        cls = interfaces[i];
                    }
                }
                if (cls != null) {
                    try {
                        Method m = cls.getMethod("fireOnPause", null);
                        if (m != null) {
                            this.state = 2;
                            m.invoke(app, null);
                        }
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    } catch (IllegalArgumentException e2) {
                        e2.printStackTrace();
                    } catch (NoSuchMethodException e3) {
                        e3.printStackTrace();
                    } catch (SecurityException e4) {
                        e4.printStackTrace();
                    } catch (InvocationTargetException e5) {
                        e5.printStackTrace();
                    }
                }
            }
        }
    }

    public void fireOnResume(Context context) {
        if (this.state != 1 && context != null && (context instanceof ActivityGroup) && this.widgetId != -1) {
            ActivityGroup ag = (ActivityGroup) context;
            Activity app = ag.getLocalActivityManager().getActivity("" + this.widgetId);
            if (app != null) {
                Class<?>[] interfaces = app.getClass().getInterfaces();
                Class<?> cls = null;
                for (int i = 0; i < interfaces.length; i++) {
                    if (interfaces[i].toString().equals(IWidgetObserver.class.toString())) {
                        cls = interfaces[i];
                    }
                }
                if (cls != null) {
                    try {
                        Method m = cls.getMethod("fireOnResume", null);
                        if (m != null) {
                            m.invoke(app, null);
                            this.state = 1;
                        }
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    } catch (IllegalArgumentException e2) {
                        e2.printStackTrace();
                    } catch (NoSuchMethodException e3) {
                        e3.printStackTrace();
                    } catch (SecurityException e4) {
                        e4.printStackTrace();
                    } catch (InvocationTargetException e5) {
                        e5.printStackTrace();
                    }
                }
            }
        }
    }

    static SamsungAppWidgetInfo makeSamsungWidget(Context context, SamsungAppWidgetItem item, long widgetId) {
        return makeSamsungWidget(context, item, widgetId, null);
    }

    static SamsungAppWidgetInfo makeSamsungWidget(Context context, SamsungAppWidgetItem item, long widgetId, SamsungAppWidgetInfo widgetInfo) {
        SamsungAppWidgetInfo widgetInfo2;
        Window w;
        if (widgetInfo == null) {
            widgetInfo2 = new SamsungAppWidgetInfo();
            widgetInfo2.widgetId = widgetId;
        } else {
            widgetInfo2 = widgetInfo;
            if (widgetInfo2.widgetId == -1) {
                widgetInfo2.widgetId = widgetId;
            }
        }
        View contentView = null;
        int orientation = 0;
        if ((context instanceof ActivityGroup) && item.mPackageName != null && item.mClassName != null) {
            ActivityGroup group = (ActivityGroup) context;
            LocalActivityManager manager = group.getLocalActivityManager();
            Context c = null;
            try {
                c = context.createPackageContext(item.mPackageName, 3);
            } catch (PackageManager.NameNotFoundException e1) {
                e1.printStackTrace();
            }
            if (c != null && (context instanceof Launcher)) {
                Launcher launcher = (Launcher) context;
                orientation = launcher.getResOrientation();
                Configuration config = c.getResources().getConfiguration();
                if (config.orientation != orientation) {
                    config.orientation = orientation;
                    c.getResources().updateConfiguration(config, c.getResources().getDisplayMetrics());
                }
            }
            Intent intent = new Intent();
            intent.setClassName(item.mPackageName, item.mClassName);
            try {
                w = manager.startActivity("" + widgetInfo2.widgetId, intent);
            } catch (Exception e) {
                Log.e("SamsungAppWidgetInfo", "failed startActivity(" + e + ")");
                e.printStackTrace();
                w = null;
            }
            View mainView = w != null ? w.findViewById(android.R.id.content) : null;
            contentView = mainView != null ? ((ViewGroup) mainView).getChildAt(0) : null;
            if (contentView != null) {
                ((ViewGroup) mainView).removeView(contentView);
            }
            widgetInfo2.setIntent(item.mPackageName, item.mClassName);
        }
        int orientation2 = orientation;
        SamsungAppWidgetView widgetView = new SamsungAppWidgetView(context);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(item.getWidth(orientation2), item.getHeight(orientation2));
        lp.gravity = 17;
        if (contentView != null) {
            widgetView.addView(contentView, lp);
        } else {
            widgetView.addView(widgetView.getErrorView(), lp);
        }
        widgetInfo2.widgetView = widgetView;
        return widgetInfo2;
    }
}
