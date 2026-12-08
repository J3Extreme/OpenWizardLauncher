package com.sec.android.app.twlauncher;

import android.app.ActivityGroup;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageItemInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Process;
import android.util.DisplayMetrics;
import android.util.Log;
import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/* JADX INFO: loaded from: classes.dex */
public class SamsungWidgetPackageManager {
    static final boolean DEBUG = false;
    private static final int DEFAULT_WIDGET_NUMBER = 10;
    static final String INTENT_ACTION = "com.samsung.sec.android.SAMSUNG_APP_WIDGET_ACTION";
    static final String INTENT_CATEGORY = "com.samsung.sec.android.SAMSUNG_APP_WIDGET";
    static String LOG_TAG = "SamsungWidgetPackageManager";
    static final String WIDGET_CLASS = "plug_in_class";
    static final String WIDGET_HEIGHT = "min_height";
    static final String WIDGET_NAME = "plug_in_name";
    private static final long WIDGET_NOT_RESPONDING_TIMEOUT = 5000;
    static final String WIDGET_PREVIEW = "preview";
    static final String WIDGET_WIDTH = "min_width";
    static final String YahooWidgetName = "com.sec.android.widgetapp.stockclock";
    private static SamsungWidgetPackageManager sWidgetPackageManager;
    private boolean mIsWidgetLoaded;
    private SamsungWidgetsLoader mWidgetLoader;
    private Thread mWidgetLoaderThread;
    private final HashMap<ComponentName, SamsungAppWidgetItem> mItemCache = new HashMap<>(DEFAULT_WIDGET_NUMBER);
    private ArrayList<SamsungAppWidgetItem> mSamsungAppWidgets = new ArrayList<>(DEFAULT_WIDGET_NUMBER);
    final DisplayMetrics mMetrics = new DisplayMetrics();

    public static SamsungWidgetPackageManager getInstance(ActivityGroup group) {
        if (sWidgetPackageManager == null) {
            sWidgetPackageManager = new SamsungWidgetPackageManager(group);
        } else {
            sWidgetPackageManager.initInstance(group);
        }
        return sWidgetPackageManager;
    }

    public void initInstance(ActivityGroup group) {
        group.getWindowManager().getDefaultDisplay().getMetrics(this.mMetrics);
    }

    public SamsungWidgetPackageManager(ActivityGroup group) {
        initInstance(group);
    }

    public long allocWidgetId() {
        long id = System.currentTimeMillis();
        return id;
    }

    synchronized void scanPackage(Context context) {
        this.mIsWidgetLoaded = DEBUG;
        stopAndWaitForWidgetsLoader();
        this.mWidgetLoader = new SamsungWidgetsLoader(context);
        this.mWidgetLoaderThread = new Thread(this.mWidgetLoader, "SamsungWidgets Loader");
        this.mWidgetLoaderThread.start();
    }

    synchronized void start(Context context, boolean localeChanged) {
        if (!localeChanged) {
            if (!this.mIsWidgetLoaded) {
            }
        }
        stopAndWaitForWidgetsLoader();
        if (localeChanged) {
            this.mItemCache.clear();
        }
        scanPackage(context);
    }

    private synchronized void stopAndWaitForWidgetsLoader() {
        if (this.mWidgetLoader != null && this.mWidgetLoader.isRunning()) {
            this.mWidgetLoader.stop();
            try {
                this.mWidgetLoaderThread.join(WIDGET_NOT_RESPONDING_TIMEOUT);
            } catch (InterruptedException e) {
            }
        }
    }

    synchronized void addPackage(Context context, String packageName) {
        if (packageName != null) {
            if (packageName.length() > 0) {
                List<ResolveInfo> matches = findWidgetForPackage(context, packageName);
                if (matches.size() > 0) {
                    if (this.mWidgetLoader != null && this.mWidgetLoader.isRunning()) {
                        scanPackage(context);
                    } else {
                        for (ResolveInfo info : matches) {
                            SamsungAppWidgetItem item = makeWidgetItem(context, info);
                            if (item != null) {
                                this.mSamsungAppWidgets.add(item);
                            }
                        }
                    }
                }
            }
        }
    }

    synchronized void removePackage(Context context, String packageName) {
        if (packageName != null) {
            if (packageName.length() > 0) {
                int count = this.mSamsungAppWidgets.size();
                ArrayList<SamsungAppWidgetItem> toRemove = new ArrayList<>();
                for (int i = 0; i < count; i++) {
                    SamsungAppWidgetItem item = this.mSamsungAppWidgets.get(i);
                    if (packageName.equals(item.mPackageName)) {
                        toRemove.add(item);
                    }
                }
                if (toRemove.size() > 0 && this.mWidgetLoader != null && this.mWidgetLoader.isRunning()) {
                    this.mItemCache.clear();
                    scanPackage(context);
                } else {
                    HashMap<ComponentName, SamsungAppWidgetItem> cache = this.mItemCache;
                    for (SamsungAppWidgetItem item2 : toRemove) {
                        unbindCachedIconDrawable(item2);
                        this.mSamsungAppWidgets.remove(item2);
                        cache.remove(new ComponentName(item2.mPackageName, item2.mClassName));
                    }
                }
            }
        }
    }

    synchronized void updatePackage(Context context, String packageName) {
        if (this.mWidgetLoader != null && this.mWidgetLoader.isRunning()) {
            scanPackage(context);
        } else if (packageName != null && packageName.length() > 0) {
            int count = this.mSamsungAppWidgets.size();
            SamsungAppWidgetItem matchItem = null;
            for (int i = 0; i < count; i++) {
                SamsungAppWidgetItem item = this.mSamsungAppWidgets.get(i);
                if (packageName.equals(item.mPackageName)) {
                    matchItem = item;
                    break;
                }
            }
            if (matchItem != null) {
                List<ResolveInfo> matches = findWidgetForPackage(context, packageName);
                if (matches.size() > 0) {
                    for (ResolveInfo info : matches) {
                        if (updateWidgetItem(context, matchItem, info)) {
                            break;
                        }
                    }
                }
            }
        }
    }

    public ArrayList<SamsungAppWidgetItem> getWidgetItems() {
        return this.mSamsungAppWidgets;
    }

    public Bitmap loadWidgetPreview(Context context, SamsungAppWidgetItem item) {
        Bitmap bmp = null;
        Context packageContext = null;
        try {
            packageContext = context.createPackageContext(item.mPackageName, 3);
        } catch (PackageManager.NameNotFoundException e1) {
            e1.printStackTrace();
        }
        if (packageContext != null && item.mWidgetPreview != 0) {
            bmp = BitmapFactory.decodeResource(packageContext.getResources(), item.mWidgetPreview);
        }
        return bmp == null ? makeFailPreviewImage(context, item) : bmp;
    }

    private Bitmap makeFailPreviewImage(Context context, SamsungAppWidgetItem item) {
        int width = item.mVerticalWidth > 0 ? item.mVerticalWidth : context.getResources().getDimensionPixelSize(R.dimen.cell_width) * 2;
        int height = item.mVerticalHeight > 0 ? item.mVerticalHeight : context.getResources().getDimensionPixelSize(R.dimen.cell_height) * 2;
        if (context instanceof Launcher) {
            Launcher launcher = (Launcher) context;
            int orientation = launcher.getResOrientation();
            if (orientation == 2) {
                width = item.mHorizontalWidth > 0 ? item.mHorizontalWidth : context.getResources().getDimensionPixelSize(R.dimen.cell_width) * 2;
                height = item.mHorizontalHeight > 0 ? item.mHorizontalHeight : context.getResources().getDimensionPixelSize(R.dimen.cell_height) * 2;
            }
        }
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Paint paint = new Paint();
        paint.setColor(-1);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setAntiAlias(true);
        paint.setTextSize(context.getResources().getDimension(R.dimen.widgetpreview_textsize));
        Canvas canvas = new Canvas(bmp);
        Drawable d = context.getResources().getDrawable(R.drawable.bg_appwidget_error);
        d.setBounds(0, 0, width, height);
        d.draw(canvas);
        canvas.drawText(item.mWidgetTitle, width / 2, (height / 2) - ((paint.ascent() + paint.descent()) / 2.0f), paint);
        return bmp;
    }

    public SamsungAppWidgetInfo createWidget(Context context, SamsungAppWidgetItem item) {
        return SamsungAppWidgetInfo.makeSamsungWidget(context, item, allocWidgetId());
    }

    public SamsungAppWidgetInfo createWidget(Context context, SamsungAppWidgetItem item, SamsungAppWidgetInfo info) {
        return SamsungAppWidgetInfo.makeSamsungWidget(context, item, allocWidgetId(), info);
    }

    public void destroyWidget(ActivityGroup group, SamsungAppWidgetInfo info) {
        long widgetId = info.widgetId;
        group.getLocalActivityManager().destroyActivity("" + widgetId, true);
    }

    public void pauseWidget(ActivityGroup group, SamsungAppWidgetInfo info) {
        info.fireOnPause(group);
    }

    public void resumeWidget(ActivityGroup group, SamsungAppWidgetInfo info) {
        info.fireOnResume(group);
    }

    public boolean isWidgetLoaded() {
        return this.mIsWidgetLoaded;
    }

    public SamsungAppWidgetItem findWidget(String packageName, String className) {
        int count = this.mSamsungAppWidgets.size();
        for (int i = 0; i < count; i++) {
            SamsungAppWidgetItem item = this.mSamsungAppWidgets.get(i);
            if (item.mPackageName.equals(packageName) && item.mClassName.equals(className)) {
                return item;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List<ResolveInfo> loadWidgets(Context context) {
        Intent intent = new Intent();
        intent.setAction(INTENT_ACTION);
        intent.addCategory(INTENT_CATEGORY);
        List<ResolveInfo> apps = context.getPackageManager().queryIntentActivities(intent, 0);
        return apps;
    }

    private List<ResolveInfo> findWidgetForPackage(Context context, String packageName) {
        Intent mainIntent = new Intent();
        mainIntent.setAction(INTENT_ACTION);
        mainIntent.addCategory(INTENT_CATEGORY);
        List<ResolveInfo> apps = context.getPackageManager().queryIntentActivities(mainIntent, 0);
        List<ResolveInfo> matches = new ArrayList<>();
        if (apps != null) {
            int count = apps.size();
            for (int i = 0; i < count; i++) {
                ResolveInfo info = apps.get(i);
                ActivityInfo activityInfo = info.activityInfo;
                if (packageName.equals(((PackageItemInfo) activityInfo).packageName)) {
                    matches.add(info);
                }
            }
        }
        return matches;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public SamsungAppWidgetItem makeWidgetItem(Context context, ResolveInfo info) {
        ComponentName componentName = new ComponentName(((PackageItemInfo) info.activityInfo).packageName, ((PackageItemInfo) info.activityInfo).name);
        SamsungAppWidgetItem item = this.mItemCache.get(componentName);
        if (item != null) {
            return item;
        }
        SamsungAppWidgetItem item2 = new SamsungAppWidgetItem(((PackageItemInfo) info.activityInfo).packageName);
        if (updateWidgetItem(context, item2, info)) {
            this.mItemCache.put(componentName, item2);
            return item2;
        }
        return null;
    }

    private boolean updateWidgetItem(Context context, SamsungAppWidgetItem item, ResolveInfo info) {
        String[] classNames;
        PackageManager manager = context.getPackageManager();
        Context c = null;
        try {
            c = context.createPackageContext(((PackageItemInfo) info.activityInfo).packageName, 3);
        } catch (PackageManager.NameNotFoundException e1) {
            e1.printStackTrace();
        }
        if (c == null) {
            return DEBUG;
        }
        Configuration config = c.getResources().getConfiguration();
        if (context instanceof Launcher) {
            Launcher launcher = (Launcher) context;
            int orientation = launcher.getResOrientation();
            if (config.orientation != orientation) {
                config.orientation = orientation;
                c.getResources().updateConfiguration(config, c.getResources().getDisplayMetrics());
            }
        }
        int resClassName = c.getResources().getIdentifier(WIDGET_CLASS, "array", ((PackageItemInfo) info.activityInfo).packageName);
        if (resClassName == 0 || (classNames = c.getResources().getStringArray(resClassName)) == null || classNames.length <= 0 || classNames[0] == null || classNames[0].length() <= 0 || !classNames[0].equals(((PackageItemInfo) info.activityInfo).name)) {
            return DEBUG;
        }
        int resPreview = c.getResources().getIdentifier(WIDGET_PREVIEW, "drawable", ((PackageItemInfo) info.activityInfo).packageName);
        int resWidth = c.getResources().getIdentifier(WIDGET_WIDTH, "string", ((PackageItemInfo) info.activityInfo).packageName);
        int resHeight = c.getResources().getIdentifier(WIDGET_HEIGHT, "string", ((PackageItemInfo) info.activityInfo).packageName);
        int resName = c.getResources().getIdentifier(WIDGET_NAME, "string", ((PackageItemInfo) info.activityInfo).packageName);
        String title = resName != 0 ? c.getResources().getString(resName) : info.loadLabel(manager).toString();
        Drawable icon = Utilities.createIconThumbnail(info.activityInfo.loadIcon(manager), context);
        item.mClassName = classNames[0];
        item.mWidgetIcon = icon;
        item.mWidgetTitle = title;
        item.mWidgetPreview = resPreview;
        DisplayMetrics metrics = this.mMetrics;
        int curOrientation = config.orientation;
        int tmpOrientation = 2;
        if (curOrientation == 2) {
            item.mHorizontalWidth = resWidth != 0 ? (int) (Integer.valueOf(c.getResources().getString(resWidth)).intValue() * metrics.density) : 0;
            item.mHorizontalHeight = resHeight != 0 ? (int) (Integer.valueOf(c.getResources().getString(resHeight)).intValue() * metrics.density) : 0;
            tmpOrientation = 1;
        } else {
            item.mVerticalWidth = resWidth != 0 ? (int) (Integer.valueOf(c.getResources().getString(resWidth)).intValue() * metrics.density) : 0;
            item.mVerticalHeight = resHeight != 0 ? (int) (Integer.valueOf(c.getResources().getString(resHeight)).intValue() * metrics.density) : 0;
        }
        config.orientation = tmpOrientation;
        c.getResources().updateConfiguration(config, c.getResources().getDisplayMetrics());
        int resWidth2 = c.getResources().getIdentifier(WIDGET_WIDTH, "string", ((PackageItemInfo) info.activityInfo).packageName);
        int resHeight2 = c.getResources().getIdentifier(WIDGET_HEIGHT, "string", ((PackageItemInfo) info.activityInfo).packageName);
        if (tmpOrientation == 2) {
            item.mHorizontalWidth = resWidth2 != 0 ? (int) (Integer.valueOf(c.getResources().getString(resWidth2)).intValue() * metrics.density) : 0;
            item.mHorizontalHeight = resHeight2 != 0 ? (int) (Integer.valueOf(c.getResources().getString(resHeight2)).intValue() * metrics.density) : 0;
        } else {
            item.mVerticalWidth = resWidth2 != 0 ? (int) (Integer.valueOf(c.getResources().getString(resWidth2)).intValue() * metrics.density) : 0;
            item.mVerticalHeight = resHeight2 != 0 ? (int) (Integer.valueOf(c.getResources().getString(resHeight2)).intValue() * metrics.density) : 0;
        }
        config.orientation = curOrientation;
        c.getResources().updateConfiguration(config, c.getResources().getDisplayMetrics());
        return true;
    }

    public void unbind() {
        stopAndWaitForWidgetsLoader();
        unbindCachedIconDrawables();
    }

    private void unbindCachedIconDrawables() {
        for (SamsungAppWidgetItem item : this.mItemCache.values()) {
            item.mWidgetIcon.setCallback(null);
        }
    }

    private void unbindCachedIconDrawable(SamsungAppWidgetItem item) {
        if (item != null) {
            item.mWidgetIcon.setCallback(null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean loadYahooWidgetForCsc() {
        NodeList children2;
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        try {
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document mDoc = builder.parse(new File("/system/csc/others.xml"));
            Node mRoot = mDoc.getDocumentElement();
            NodeList children = mRoot.getChildNodes();
            if (children != null) {
                int n = children.getLength();
                for (int i = 0; i < n; i++) {
                    Node child = children.item(i);
                    if ("AppWidget".equals(child.getNodeName()) && (children2 = child.getChildNodes()) != null) {
                        int m = children2.getLength();
                        for (int j = 0; j < m; j++) {
                            Node child2 = children2.item(j);
                            if ("Yahoo".equals(child2.getNodeName())) {
                                if (!child2.getFirstChild().getNodeValue().equals("On") && child2.getFirstChild().getNodeValue().equals("Off")) {
                                    return DEBUG;
                                }
                                return true;
                            }
                        }
                    }
                }
            }
        } catch (IOException ex) {
            Log.e(LOG_TAG, "IOException: " + ex);
        } catch (ParserConfigurationException ex2) {
            Log.e(LOG_TAG, "ParserConfigurationException:" + ex2);
        } catch (SAXException ex3) {
            Log.e(LOG_TAG, "SAXException: " + ex3);
        }
        return true;
    }

    private class SamsungWidgetsLoader implements Runnable {
        private final WeakReference<Context> mContext;
        private volatile boolean mRunning = true;
        private volatile boolean mStopped;

        SamsungWidgetsLoader(Context context) {
            this.mContext = new WeakReference<>(context);
        }

        void stop() {
            this.mStopped = true;
        }

        boolean isRunning() {
            return this.mRunning;
        }

        @Override // java.lang.Runnable
        public void run() {
            Process.setThreadPriority(0);
            Context context = this.mContext.get();
            if (context != null) {
                List<ResolveInfo> loadWidgets = SamsungWidgetPackageManager.this.loadWidgets(context);
                SamsungWidgetPackageManager.this.mSamsungAppWidgets.clear();
                for (ResolveInfo info : loadWidgets) {
                    if (this.mStopped) {
                        break;
                    }
                    SamsungAppWidgetItem item = SamsungWidgetPackageManager.this.makeWidgetItem(context, info);
                    if (item != null && (!((PackageItemInfo) ((ComponentInfo) info.activityInfo).applicationInfo).packageName.equals(SamsungWidgetPackageManager.YahooWidgetName) || SamsungWidgetPackageManager.this.loadYahooWidgetForCsc())) {
                        SamsungWidgetPackageManager.this.mSamsungAppWidgets.add(item);
                    }
                }
                if (!this.mStopped) {
                    SamsungWidgetPackageManager.this.mIsWidgetLoaded = true;
                }
                this.mRunning = SamsungWidgetPackageManager.DEBUG;
            }
        }
    }
}
