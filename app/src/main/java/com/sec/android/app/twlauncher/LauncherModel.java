package com.sec.android.app.twlauncher;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageItemInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.database.Cursor;
import android.database.sqlite.SQLiteException;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Process;
import android.os.SystemProperties;
import android.telephony.TelephonyManager;
import android.util.Log;
import java.lang.ref.WeakReference;
import java.net.URISyntaxException;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/* JADX INFO: loaded from: classes.dex */
public class LauncherModel {
    private static final long APPLICATION_NOT_RESPONDING_TIMEOUT = 5000;
    static final boolean DEBUG_LOADERS = false;
    private static final int DEFAULT_APPLICATIONS_NUMBER = 42;
    public static final int DEFAULT_NUMBER = 65535;
    private static final int INITIAL_ICON_CACHE_CAPACITY = 50;
    static final String LOG_TAG = "TwLauncherLoaders";
    public static final int TOPAPP_COUNT = 3;
    private static final int UI_NOTIFICATION_RATE = 4;
    private ArrayList<ApplicationInfo> mApplications;
    private ApplicationsAdapter mApplicationsAdapter;
    private ArrayList<ApplicationInfo> mApplicationsList;
    private boolean mApplicationsLoaded;
    private ApplicationsLoader mApplicationsLoader;
    private Thread mApplicationsLoaderThread;
    private ArrayList<LauncherAppWidgetInfo> mDesktopAppWidgets;
    private ArrayList<ItemInfo> mDesktopItems;
    private boolean mDesktopItemsLoaded;
    private DesktopItemsLoader mDesktopItemsLoader;
    private Thread mDesktopLoaderThread;
    private ArrayList<SamsungAppWidgetInfo> mDesktopSamsungAppWidgets;
    private HashMap<Long, FolderInfo> mFolders;
    private static final Collator sCollator = Collator.getInstance();
    private static final AtomicInteger sAppsLoaderCount = new AtomicInteger(1);
    private static final AtomicInteger sWorkspaceLoaderCount = new AtomicInteger(1);
    private final HashMap<ComponentName, ApplicationInfo> mAppInfoCache = new HashMap<>(INITIAL_ICON_CACHE_CAPACITY);
    private final HashMap<ComponentName, ApplicationInfo> mTopAppInfoCache = new HashMap<>(3);

    synchronized void abortLoaders() {
        if (this.mApplicationsLoader != null && this.mApplicationsLoader.isRunning()) {
            this.mApplicationsLoader.stop();
            this.mApplicationsLoaded = DEBUG_LOADERS;
        }
        if (this.mDesktopItemsLoader != null && this.mDesktopItemsLoader.isRunning()) {
            this.mDesktopItemsLoader.stop();
            this.mDesktopItemsLoaded = DEBUG_LOADERS;
        }
    }

    synchronized void dropApplicationCache() {
        this.mAppInfoCache.clear();
    }

    synchronized void dropTopApplicationCache() {
        this.mTopAppInfoCache.clear();
    }

    synchronized boolean loadApplications(boolean isLaunching, Launcher launcher, boolean localeChanged) {
        boolean z;
        if (this.mApplicationsList == null) {
            this.mApplicationsList = new ArrayList<>(DEFAULT_APPLICATIONS_NUMBER);
        }
        if (isLaunching && this.mApplicationsLoaded && !localeChanged) {
            this.mApplicationsAdapter = new ApplicationsAdapter(launcher, this.mApplications);
            z = false;
        } else {
            stopAndWaitForApplicationsLoader();
            if (localeChanged) {
                dropApplicationCache();
            }
            if (this.mApplicationsAdapter == null || isLaunching || localeChanged) {
                this.mApplications = new ArrayList<>(DEFAULT_APPLICATIONS_NUMBER);
                this.mApplicationsAdapter = new ApplicationsAdapter(launcher, this.mApplications);
            }
            this.mApplicationsLoaded = DEBUG_LOADERS;
            if (!isLaunching) {
                startApplicationsLoaderLocked(launcher, DEBUG_LOADERS);
                z = false;
            } else {
                z = true;
            }
        }
        return z;
    }

    private synchronized void stopAndWaitForApplicationsLoader() {
        if (this.mApplicationsLoader != null && this.mApplicationsLoader.isRunning()) {
            this.mApplicationsLoader.stop();
            try {
                this.mApplicationsLoaderThread.join(APPLICATION_NOT_RESPONDING_TIMEOUT);
            } catch (InterruptedException e) {
            }
        }
    }

    public synchronized void startApplicationsLoader(Launcher launcher, boolean isLaunching) {
        startApplicationsLoaderLocked(launcher, isLaunching);
    }

    private void startApplicationsLoaderLocked(Launcher launcher, boolean isLaunching) {
        stopAndWaitForApplicationsLoader();
        this.mApplicationsLoader = new ApplicationsLoader(launcher, isLaunching);
        this.mApplicationsLoaderThread = new Thread(this.mApplicationsLoader, "Applications Loader");
        this.mApplicationsLoaderThread.start();
    }

    public class PackageInfo {
        private List<ApplicationInfo> mAppInfos = new ArrayList();
        private boolean mChanged = LauncherModel.DEBUG_LOADERS;
        private String mPackageName;
        private List<ResolveInfo> mResolveInfos;

        public PackageInfo() {
        }

        public String getName() {
            return this.mPackageName;
        }
    }

    PackageInfo getPackageInfo(PackageManager packageManager, String packageName) {
        ApplicationInfo applicationInfo;
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.mPackageName = packageName;
        if (packageName != null && packageName.length() != 0) {
            ApplicationsAdapter adapter = this.mApplicationsAdapter;
            packageInfo.mResolveInfos = findActivitiesForPackage(packageManager, packageName);
            int count = packageInfo.mResolveInfos.size();
            boolean changed = DEBUG_LOADERS;
            for (int i = 0; i < count; i++) {
                ResolveInfo info = (ResolveInfo) packageInfo.mResolveInfos.get(i);
                synchronized (this) {
                    applicationInfo = findIntent(adapter, ((PackageItemInfo) ((ComponentInfo) info.activityInfo).applicationInfo).packageName, ((PackageItemInfo) info.activityInfo).name);
                }
                if (applicationInfo != null) {
                    changed = true;
                }
                packageInfo.mAppInfos.add(applicationInfo);
            }
            packageInfo.mChanged = changed;
        }
        return packageInfo;
    }

    synchronized void addPackageBackground(Launcher launcher, PackageInfo packageInfo) {
        List<ResolveInfo> matches = packageInfo.mResolveInfos;
        if (matches.size() > 0) {
            PackageManager packageManager = launcher.getPackageManager();
            ApplicationsAdapter adapter = this.mApplicationsAdapter;
            HashMap<ComponentName, ApplicationInfo> cache = this.mAppInfoCache;
            for (ResolveInfo info : matches) {
                adapter.setNotifyOnChange(DEBUG_LOADERS);
                addAppToDatabase(launcher, info);
                adapter.add(makeAndCacheApplicationInfo(packageManager, cache, info, launcher));
            }
        }
    }

    synchronized void addPackageUi(Launcher launcher, PackageInfo packageInfo) {
        if (this.mApplicationsLoader == null || !this.mApplicationsLoader.isRunning()) {
            List<ResolveInfo> matches = packageInfo.mResolveInfos;
            if (matches.size() > 0) {
                ApplicationsAdapter adapter = this.mApplicationsAdapter;
                adapter.notifyDataSetChanged();
            }
        } else {
            startApplicationsLoaderLocked(launcher, DEBUG_LOADERS);
        }
    }

    synchronized void addPackage(Launcher launcher, String packageName) {
        if (this.mApplicationsLoader != null && this.mApplicationsLoader.isRunning()) {
            startApplicationsLoaderLocked(launcher, DEBUG_LOADERS);
        } else if (packageName != null && packageName.length() > 0) {
            PackageManager packageManager = launcher.getPackageManager();
            List<ResolveInfo> matches = findActivitiesForPackage(packageManager, packageName);
            if (matches.size() > 0) {
                ApplicationsAdapter adapter = this.mApplicationsAdapter;
                HashMap<ComponentName, ApplicationInfo> cache = this.mAppInfoCache;
                for (ResolveInfo info : matches) {
                    adapter.setNotifyOnChange(DEBUG_LOADERS);
                    addAppToDatabase(launcher, info);
                    adapter.add(makeAndCacheApplicationInfo(packageManager, cache, info, launcher));
                }
                adapter.notifyDataSetChanged();
            }
        }
    }

    synchronized PackageInfo removePackageUi(Launcher launcher, String packageName) {
        PackageInfo packageInfo;
        if (this.mApplicationsLoader != null && this.mApplicationsLoader.isRunning()) {
            dropApplicationCache();
            startApplicationsLoaderLocked(launcher, DEBUG_LOADERS);
            packageInfo = null;
        } else {
            PackageInfo packageInfo2 = new PackageInfo();
            packageInfo2.mPackageName = packageName;
            if (packageName != null && packageName.length() > 0) {
                ApplicationsAdapter adapter = this.mApplicationsAdapter;
                int count = adapter.getCount();
                for (int i = 0; i < count; i++) {
                    ApplicationInfo applicationInfo = adapter.getItem(i);
                    Intent intent = applicationInfo.intent;
                    ComponentName component = intent.getComponent();
                    if (packageName.equals(component.getPackageName())) {
                        packageInfo2.mAppInfos.add(applicationInfo);
                    }
                }
                HashMap<ComponentName, ApplicationInfo> cache = this.mAppInfoCache;
                for (ApplicationInfo info : packageInfo2.mAppInfos) {
                    adapter.setNotifyOnChange(DEBUG_LOADERS);
                    adapter.remove(info);
                    cache.remove(info.intent.getComponent());
                }
                if (packageInfo2.mAppInfos.size() > 0) {
                    adapter.notifyDataSetChanged();
                }
            }
            packageInfo = packageInfo2;
        }
        return packageInfo;
    }

    static void removePackageBackground(Launcher launcher, PackageInfo packageInfo) {
        for (ApplicationInfo applicationInfo : packageInfo.mAppInfos) {
            Intent intent = applicationInfo.intent;
            ComponentName component = intent.getComponent();
            removeAppToDatabase(launcher, component);
        }
    }

    synchronized void removePackage(Launcher launcher, String packageName) {
        if (this.mApplicationsLoader != null && this.mApplicationsLoader.isRunning()) {
            dropApplicationCache();
            startApplicationsLoaderLocked(launcher, DEBUG_LOADERS);
        } else if (packageName != null && packageName.length() > 0) {
            ApplicationsAdapter adapter = this.mApplicationsAdapter;
            List<ApplicationInfo> toRemove = new ArrayList<>();
            int count = adapter.getCount();
            for (int i = 0; i < count; i++) {
                ApplicationInfo applicationInfo = adapter.getItem(i);
                Intent intent = applicationInfo.intent;
                ComponentName component = intent.getComponent();
                if (packageName.equals(component.getPackageName())) {
                    toRemove.add(applicationInfo);
                    removeAppToDatabase(launcher, component);
                }
            }
            HashMap<ComponentName, ApplicationInfo> cache = this.mAppInfoCache;
            for (ApplicationInfo info : toRemove) {
                adapter.setNotifyOnChange(DEBUG_LOADERS);
                adapter.remove(info);
                cache.remove(info.intent.getComponent());
            }
            if (toRemove.size() > 0) {
                adapter.notifyDataSetChanged();
            }
        }
    }

    synchronized void updatePackageBackground(Launcher launcher, PackageInfo packageInfo) {
        PackageManager packageManager = launcher.getPackageManager();
        int count = packageInfo.mResolveInfos.size();
        for (int i = 0; i < count; i++) {
            ResolveInfo info = (ResolveInfo) packageInfo.mResolveInfos.get(i);
            ApplicationInfo applicationInfo = (ApplicationInfo) packageInfo.mAppInfos.get(i);
            if (applicationInfo != null) {
                updateAndCacheApplicationInfo(packageManager, info, applicationInfo, launcher);
            }
        }
    }

    synchronized void updatePackageUi(Launcher launcher, PackageInfo packageInfo) {
        if (this.mApplicationsLoader != null && this.mApplicationsLoader.isRunning()) {
            startApplicationsLoaderLocked(launcher, DEBUG_LOADERS);
        } else {
            ApplicationsAdapter adapter = this.mApplicationsAdapter;
            boolean changed = packageInfo.mChanged;
            if (syncLocked(launcher, packageInfo.mPackageName)) {
                changed = true;
            }
            if (changed) {
                adapter.notifyDataSetChanged();
            }
        }
    }

    synchronized void updatePackage(Launcher launcher, String packageName) {
        if (this.mApplicationsLoader != null && this.mApplicationsLoader.isRunning()) {
            startApplicationsLoaderLocked(launcher, DEBUG_LOADERS);
        } else if (packageName != null && packageName.length() > 0) {
            PackageManager packageManager = launcher.getPackageManager();
            ApplicationsAdapter adapter = this.mApplicationsAdapter;
            List<ResolveInfo> matches = findActivitiesForPackage(packageManager, packageName);
            int count = matches.size();
            boolean changed = DEBUG_LOADERS;
            for (int i = 0; i < count; i++) {
                ResolveInfo info = matches.get(i);
                ApplicationInfo applicationInfo = findIntent(adapter, ((PackageItemInfo) ((ComponentInfo) info.activityInfo).applicationInfo).packageName, ((PackageItemInfo) info.activityInfo).name);
                if (applicationInfo != null) {
                    updateAndCacheApplicationInfo(packageManager, info, applicationInfo, launcher);
                    changed = true;
                }
            }
            if (syncLocked(launcher, packageName)) {
                changed = true;
            }
            if (changed) {
                adapter.notifyDataSetChanged();
            }
        }
    }

    private void updateAndCacheApplicationInfo(PackageManager packageManager, ResolveInfo info, ApplicationInfo applicationInfo, Context context) {
        updateApplicationInfoTitleAndIcon(packageManager, info, applicationInfo, context);
        ComponentName componentName = new ComponentName(((PackageItemInfo) ((ComponentInfo) info.activityInfo).applicationInfo).packageName, ((PackageItemInfo) info.activityInfo).name);
        this.mAppInfoCache.put(componentName, applicationInfo);
    }

    synchronized void syncPackage(Launcher launcher, String packageName) {
        if (this.mApplicationsLoader != null && this.mApplicationsLoader.isRunning()) {
            startApplicationsLoaderLocked(launcher, DEBUG_LOADERS);
        } else if (packageName != null && packageName.length() > 0 && syncLocked(launcher, packageName)) {
            ApplicationsAdapter adapter = this.mApplicationsAdapter;
            adapter.notifyDataSetChanged();
        }
    }

    private boolean syncLocked(Launcher launcher, String packageName) {
        PackageManager packageManager = launcher.getPackageManager();
        List<ResolveInfo> matches = findActivitiesForPackage(packageManager, packageName);
        if (matches.size() <= 0) {
            return DEBUG_LOADERS;
        }
        ApplicationsAdapter adapter = this.mApplicationsAdapter;
        boolean removed = removeDisabledActivities(packageName, matches, adapter);
        boolean added = addEnabledAndUpdateActivities(matches, adapter, launcher);
        if (added || removed) {
            return true;
        }
        return DEBUG_LOADERS;
    }

    private static List<ResolveInfo> findActivitiesForPackage(PackageManager packageManager, String packageName) {
        Intent mainIntent = new Intent("android.intent.action.MAIN", (Uri) null);
        mainIntent.addCategory("android.intent.category.LAUNCHER");
        List<ResolveInfo> apps = packageManager.queryIntentActivities(mainIntent, 0);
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

    private boolean addEnabledAndUpdateActivities(List<ResolveInfo> matches, ApplicationsAdapter adapter, Launcher launcher) {
        List<ApplicationInfo> toAdd = new ArrayList<>();
        int count = matches.size();
        boolean changed = DEBUG_LOADERS;
        for (int i = 0; i < count; i++) {
            ResolveInfo info = matches.get(i);
            ApplicationInfo applicationInfo = findIntent(adapter, ((PackageItemInfo) ((ComponentInfo) info.activityInfo).applicationInfo).packageName, ((PackageItemInfo) info.activityInfo).name);
            if (applicationInfo == null) {
                toAdd.add(makeAndCacheApplicationInfo(launcher.getPackageManager(), this.mAppInfoCache, info, launcher));
            } else {
                updateAndCacheApplicationInfo(launcher.getPackageManager(), info, applicationInfo, launcher);
            }
            changed = true;
        }
        for (ApplicationInfo info2 : toAdd) {
            adapter.setNotifyOnChange(DEBUG_LOADERS);
            adapter.add(info2);
        }
        return changed;
    }

    private boolean removeDisabledActivities(String packageName, List<ResolveInfo> matches, ApplicationsAdapter adapter) {
        List<ApplicationInfo> toRemove = new ArrayList<>();
        int count = adapter.getCount();
        boolean changed = DEBUG_LOADERS;
        for (int i = 0; i < count; i++) {
            ApplicationInfo applicationInfo = adapter.getItem(i);
            Intent intent = applicationInfo.intent;
            ComponentName component = intent.getComponent();
            if (packageName.equals(component.getPackageName()) && !findIntent(matches, component)) {
                toRemove.add(applicationInfo);
                changed = true;
            }
        }
        HashMap<ComponentName, ApplicationInfo> cache = this.mAppInfoCache;
        for (ApplicationInfo info : toRemove) {
            adapter.setNotifyOnChange(DEBUG_LOADERS);
            adapter.remove(info);
            cache.remove(info.intent.getComponent());
        }
        return changed;
    }

    private static ApplicationInfo findIntent(ApplicationsAdapter adapter, String packageName, String name) {
        int count = adapter.getCount();
        for (int i = 0; i < count; i++) {
            ApplicationInfo applicationInfo = adapter.getItem(i);
            Intent intent = applicationInfo.intent;
            ComponentName component = intent.getComponent();
            if (packageName.equals(component.getPackageName()) && name.equals(component.getClassName())) {
                return applicationInfo;
            }
        }
        return null;
    }

    private static boolean findIntent(List<ResolveInfo> apps, ComponentName component) {
        String className = component.getClassName();
        for (ResolveInfo info : apps) {
            ActivityInfo activityInfo = info.activityInfo;
            if (((PackageItemInfo) activityInfo).name.equals(className)) {
                return true;
            }
        }
        return DEBUG_LOADERS;
    }

    Drawable getApplicationInfoIcon(PackageManager manager, ApplicationInfo info) {
        ResolveInfo resolveInfo = manager.resolveActivity(info.intent, 0);
        if (resolveInfo == null) {
            return null;
        }
        ComponentName componentName = new ComponentName(((PackageItemInfo) ((ComponentInfo) resolveInfo.activityInfo).applicationInfo).packageName, ((PackageItemInfo) resolveInfo.activityInfo).name);
        ApplicationInfo application = this.mAppInfoCache.get(componentName);
        if (application == null) {
            return resolveInfo.activityInfo.loadIcon(manager);
        }
        return application.icon;
    }

    public static ApplicationInfo makeAndCacheApplicationInfo(PackageManager manager, HashMap<ComponentName, ApplicationInfo> appInfoCache, ResolveInfo info, Context context) {
        ComponentName componentName = new ComponentName(((PackageItemInfo) ((ComponentInfo) info.activityInfo).applicationInfo).packageName, ((PackageItemInfo) info.activityInfo).name);
        ApplicationInfo application = appInfoCache.get(componentName);
        if (application == null) {
            application = new ApplicationInfo();
            application.container = -1L;
            updateApplicationInfoTitleAndIcon(manager, info, application, context);
            application.setActivity(componentName, 270532608);
            int flag = ((ComponentInfo) info.activityInfo).applicationInfo.flags;
            if ((flag & 1) != 0 || (flag & 128) != 0) {
                application.systemApp = true;
            } else {
                application.systemApp = DEBUG_LOADERS;
            }
            appInfoCache.put(componentName, application);
        }
        updateApplicationInfoBadgeCount(application, context);
        return application;
    }

    private static void updateApplicationInfoTitleAndIcon(PackageManager manager, ResolveInfo info, ApplicationInfo application, Context context) {
        application.title = info.loadLabel(manager);
        if (application.title == null) {
            application.title = ((PackageItemInfo) info.activityInfo).name;
        }
        String pkg = info.activityInfo.packageName;
        Drawable customIcon = Utilities.getCustomIcon(context, pkg);
        Drawable defaultIcon = customIcon != null ? customIcon : info.activityInfo.loadIcon(manager);
        application.icon = Utilities.createIconThumbnail(defaultIcon, context);
        application.filtered = DEBUG_LOADERS;
    }

    private class ApplicationsLoader implements Runnable {
        private final boolean mIsLaunching;
        private final WeakReference<Launcher> mLauncher;
        private volatile boolean mStopped;
        private volatile boolean mRunning = true;
        private final int mId = LauncherModel.sAppsLoaderCount.getAndIncrement();

        ApplicationsLoader(Launcher launcher, boolean isLaunching) {
            this.mIsLaunching = isLaunching;
            this.mLauncher = new WeakReference<>(launcher);
        }

        void stop() {
            this.mStopped = true;
        }

        boolean isRunning() {
            return this.mRunning;
        }

        @Override // java.lang.Runnable
        public void run() {
            Cursor cursor;
            Process.setThreadPriority(this.mIsLaunching ? 0 : 10);
            Intent mainIntent = new Intent("android.intent.action.MAIN", (Uri) null);
            mainIntent.addCategory("android.intent.category.LAUNCHER");
            Launcher launcher = this.mLauncher.get();
            PackageManager manager = launcher.getPackageManager();
            List<ResolveInfo> apps = manager.queryIntentActivities(mainIntent, 0);
            ApplicationsAdapter applicationList = LauncherModel.this.mApplicationsAdapter;
            ChangeNotifier action = new ChangeNotifier(applicationList, true);
            List<String> toRemove = new ArrayList<>();
            if (apps != null && !this.mStopped) {
                int count = apps.size();
                HashMap<ComponentName, ApplicationInfo> appMainInfoCache = LauncherModel.this.mAppInfoCache;
                for (int i = 0; i < count && !this.mStopped; i++) {
                    ResolveInfo info = apps.get(i);
                    action.add(LauncherModel.makeAndCacheApplicationInfo(manager, appMainInfoCache, info, launcher));
                }
                if (!this.mStopped && (cursor = LauncherModel.loadAppToDatabase(launcher)) != null) {
                    int dbcount = cursor.getCount();
                    if (dbcount > 0) {
                        cursor.moveToFirst();
                        do {
                            long id = cursor.getLong(0);
                            String strComponentName = cursor.getString(1);
                            int topNum = cursor.getInt(2);
                            int pageNum = cursor.getInt(3);
                            int cellNum = cursor.getInt(4);
                            ComponentName comp = ComponentName.unflattenFromString(strComponentName);
                            ApplicationInfo application = comp != null ? appMainInfoCache.get(comp) : null;
                            android.content.SharedPreferences prefs = launcher.getSharedPreferences(OpenWizardSettings.PREF_NAME, Context.MODE_PRIVATE);
                            boolean showDeadApps = prefs.getBoolean(OpenWizardSettings.KEY_FLAG_SHOW_DEAD_APPS, false);
                            if (application == null && showDeadApps && comp != null) {
                                application = new ApplicationInfo();
                                application.title = comp.getPackageName();
                                application.intent = new Intent("android.intent.action.MAIN").setComponent(comp);
                                application.icon = manager.getDefaultActivityIcon();
                                application.topNum = topNum;
                                application.pageNum = pageNum;
                                application.cellNum = cellNum;
                                application.editTopNum = topNum;
                                application.editPageNum = pageNum;
                                application.editCellNum = cellNum;
                                application.isUpdated = true;
                                appMainInfoCache.put(comp, application);
                                action.add(application);
                            } else if (application != null) {
                                application.topNum = topNum;
                                application.pageNum = pageNum;
                                application.cellNum = cellNum;
                                application.editTopNum = topNum;
                                application.editPageNum = pageNum;
                                application.editCellNum = cellNum;
                                application.isUpdated = true;
                            } else {
                                toRemove.add("" + id);
                            }
                            if (!cursor.moveToNext()) {
                                break;
                            }
                        } while (!this.mStopped);
                    }
                    cursor.close();
                }
            }
            if (!this.mStopped) {
                for (String str : toRemove) {
                    LauncherModel.removeAppToDatabase(launcher, str);
                }
                launcher.runOnUiThread(action);
                LauncherModel.this.mApplicationsLoaded = true;
            }
            this.mRunning = LauncherModel.DEBUG_LOADERS;
        }
    }

    private static class ChangeNotifier implements Runnable {
        private final ApplicationsAdapter mApplicationList;
        private final ArrayList<ApplicationInfo> mBuffer = new ArrayList<>(4);
        private boolean mFirst;

        ChangeNotifier(ApplicationsAdapter applicationList, boolean first) {
            this.mFirst = true;
            this.mApplicationList = applicationList;
            this.mFirst = first;
        }

        @Override // java.lang.Runnable
        public void run() {
            ApplicationsAdapter applicationList = this.mApplicationList;
            if (applicationList != null) {
                if (this.mFirst) {
                    applicationList.setNotifyOnChange(LauncherModel.DEBUG_LOADERS);
                    applicationList.clear();
                    this.mFirst = LauncherModel.DEBUG_LOADERS;
                }
                ArrayList<ApplicationInfo> buffer = this.mBuffer;
                int count = buffer.size();
                for (int i = 0; i < count; i++) {
                    applicationList.setNotifyOnChange(LauncherModel.DEBUG_LOADERS);
                    applicationList.add(buffer.get(i));
                }
                buffer.clear();
                applicationList.sort(new TopApplicationInfoComparator());
                applicationList.notifyDataSetChanged();
            }
        }

        boolean add(ApplicationInfo application) {
            ArrayList<ApplicationInfo> buffer = this.mBuffer;
            buffer.add(application);
            if (buffer.size() >= 4) {
                return true;
            }
            return LauncherModel.DEBUG_LOADERS;
        }
    }

    static class SamsungAppWidgetItemComparator implements Comparator<SamsungAppWidgetItem> {
        SamsungAppWidgetItemComparator() {
        }

        @Override // java.util.Comparator
        public final int compare(SamsungAppWidgetItem a, SamsungAppWidgetItem b) {
            if (a.mIntent == null && b.mIntent != null) {
                return -1;
            }
            if (a.mIntent != null && b.mIntent == null) {
                return 1;
            }
            if (a.mWidgetTitle != null && b.mWidgetTitle != null) {
                return LauncherModel.sCollator.compare(a.mWidgetTitle.toString(), b.mWidgetTitle.toString());
            }
            return 0;
        }
    }

    static class ApplicationInfoComparator implements Comparator<ApplicationInfo> {
        ApplicationInfoComparator() {
        }

        @Override // java.util.Comparator
        public final int compare(ApplicationInfo a, ApplicationInfo b) {
            return LauncherModel.sCollator.compare(a.title.toString(), b.title.toString());
        }
    }

    static class TopApplicationInfoComparator implements Comparator<ApplicationInfo> {
        private int mMode;

        TopApplicationInfoComparator() {
        }

        TopApplicationInfoComparator(int mode) {
            this.mMode = mode;
        }

        @Override // java.util.Comparator
        public final int compare(ApplicationInfo a, ApplicationInfo b) {
            int ret;
            if (this.mMode == 2) {
                ret = integerCompare(a.editTopNum, b.editTopNum);
                if (ret == 0 && (ret = integerCompare(a.editPageNum, b.editPageNum)) == 0) {
                    ret = integerCompare(a.editCellNum, b.editCellNum);
                }
            } else {
                ret = integerCompare(a.topNum, b.topNum);
                if (ret == 0 && (ret = integerCompare(a.pageNum, b.pageNum)) == 0) {
                    ret = integerCompare(a.cellNum, b.cellNum);
                }
            }
            if (ret == 0) {
                return LauncherModel.sCollator.compare(a.title.toString(), b.title.toString());
            }
            return ret;
        }

        private int integerCompare(int a, int b) {
            if (a > b) {
                return 1;
            }
            if (a >= b) {
                return 0;
            }
            return -1;
        }
    }

    boolean isDesktopLoaded() {
        if (this.mDesktopItems == null || this.mDesktopAppWidgets == null || this.mDesktopSamsungAppWidgets == null || !this.mDesktopItemsLoaded) {
            return DEBUG_LOADERS;
        }
        return true;
    }

    boolean isApplicationsLoaded() {
        return this.mApplicationsLoaded;
    }

    void loadUserItems(boolean isLaunching, Launcher launcher, boolean localeChanged, boolean loadApplications) {
        if (isLaunching && isDesktopLoaded()) {
            if (loadApplications) {
                startApplicationsLoader(launcher, true);
            }
            launcher.onDesktopItemsLoaded(this.mDesktopItems, this.mDesktopAppWidgets, this.mDesktopSamsungAppWidgets);
            return;
        }
        if (this.mDesktopItemsLoader != null && this.mDesktopItemsLoader.isRunning()) {
            this.mDesktopItemsLoader.stop();
            try {
                this.mDesktopLoaderThread.join(APPLICATION_NOT_RESPONDING_TIMEOUT);
            } catch (InterruptedException e) {
            }
            loadApplications = this.mDesktopItemsLoader.mLoadApplications;
        }
        this.mDesktopItemsLoaded = DEBUG_LOADERS;
        this.mDesktopItemsLoader = new DesktopItemsLoader(launcher, localeChanged, loadApplications, isLaunching);
        this.mDesktopLoaderThread = new Thread(this.mDesktopItemsLoader, "Desktop Items Loader");
        this.mDesktopLoaderThread.start();
    }

    public static void updateShortcutLabels(ContentResolver resolver, PackageManager manager) {
        ComponentName name;
        Cursor c = resolver.query(LauncherSettings.Favorites.CONTENT_URI, new String[]{"_id", LauncherSettings.BaseLauncherColumns.TITLE, LauncherSettings.BaseLauncherColumns.INTENT, LauncherSettings.BaseLauncherColumns.ITEM_TYPE}, null, null, null);
        int idIndex = c.getColumnIndexOrThrow("_id");
        int intentIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.INTENT);
        int itemTypeIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.ITEM_TYPE);
        int titleIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.TITLE);
        while (c.moveToNext()) {
            try {
                try {
                    if (c.getInt(itemTypeIndex) == 0 || (c.getInt(itemTypeIndex) == 1 && c.getString(intentIndex).contains("com.android.settings.SHORTCUT"))) {
                        String intentUri = c.getString(intentIndex);
                        if (intentUri != null) {
                            Intent shortcut = Intent.parseUri(intentUri, 0);
                            if ("android.intent.action.MAIN".equals(shortcut.getAction()) && (name = shortcut.getComponent()) != null) {
                                ActivityInfo activityInfo = manager.getActivityInfo(name, 0);
                                String title = c.getString(titleIndex);
                                String label = getLabel(manager, activityInfo);
                                if (title == null || !title.equals(label)) {
                                    ContentValues values = new ContentValues();
                                    values.put(LauncherSettings.BaseLauncherColumns.TITLE, label);
                                    resolver.update(LauncherSettings.Favorites.CONTENT_URI_NO_NOTIFICATION, values, "_id=?", new String[]{String.valueOf(c.getLong(idIndex))});
                                }
                            }
                        }
                    }
                } catch (PackageManager.NameNotFoundException e) {
                } catch (URISyntaxException e2) {
                }
            } catch (Throwable th) {
                c.close();
                throw th;
            }
        }
        c.close();
    }

    private static String getLabel(PackageManager manager, ActivityInfo activityInfo) {
        String label = activityInfo.loadLabel(manager).toString();
        if (label == null) {
            String label2 = manager.getApplicationLabel(((ComponentInfo) activityInfo).applicationInfo).toString();
            if (label2 == null) {
                return ((PackageItemInfo) activityInfo).name;
            }
            return label2;
        }
        return label;
    }

    private class DesktopItemsLoader implements Runnable {
        private final int mId = LauncherModel.sWorkspaceLoaderCount.getAndIncrement();
        private final boolean mIsLaunching;
        private final WeakReference<Launcher> mLauncher;
        private final boolean mLoadApplications;
        private final boolean mLocaleChanged;
        private volatile boolean mRunning;
        private volatile boolean mStopped;

        DesktopItemsLoader(Launcher launcher, boolean localeChanged, boolean loadApplications, boolean isLaunching) {
            this.mLoadApplications = loadApplications;
            this.mIsLaunching = isLaunching;
            this.mLauncher = new WeakReference<>(launcher);
            this.mLocaleChanged = localeChanged;
        }

        void stop() {
            this.mStopped = true;
        }

        boolean isRunning() {
            return this.mRunning;
        }

        @Override // java.lang.Runnable
        public void run() {
            this.mRunning = true;
            Process.setThreadPriority(0);
            Launcher launcher = this.mLauncher.get();
            ContentResolver contentResolver = launcher.getContentResolver();
            PackageManager manager = launcher.getPackageManager();
            if (this.mLocaleChanged) {
                LauncherModel.updateShortcutLabels(contentResolver, manager);
            }
            LauncherModel.this.mDesktopItems = new ArrayList();
            LauncherModel.this.mDesktopAppWidgets = new ArrayList();
            LauncherModel.this.mDesktopSamsungAppWidgets = new ArrayList();
            LauncherModel.this.mFolders = new HashMap();
            ArrayList<ItemInfo> desktopItems = LauncherModel.this.mDesktopItems;
            ArrayList<LauncherAppWidgetInfo> desktopAppWidgets = LauncherModel.this.mDesktopAppWidgets;
            ArrayList<SamsungAppWidgetInfo> desktopSamsungAppWidgets = LauncherModel.this.mDesktopSamsungAppWidgets;
            Cursor c = contentResolver.query(LauncherSettings.Favorites.CONTENT_URI, null, null, null, null);
            int screenCount = launcher.getWorkspace().getChildCount();
            ArrayList<Long> removedLists = new ArrayList<>();
            try {
                int idIndex = c.getColumnIndexOrThrow("_id");
                int intentIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.INTENT);
                int titleIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.TITLE);
                int iconTypeIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.ICON_TYPE);
                int iconIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.ICON);
                int iconPackageIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.ICON_PACKAGE);
                int iconResourceIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.ICON_RESOURCE);
                int containerIndex = c.getColumnIndexOrThrow("container");
                int itemTypeIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.ITEM_TYPE);
                int appWidgetIdIndex = c.getColumnIndexOrThrow("appWidgetId");
                int screenIndex = c.getColumnIndexOrThrow("screen");
                int cellXIndex = c.getColumnIndexOrThrow("cellX");
                int cellYIndex = c.getColumnIndexOrThrow("cellY");
                int spanXIndex = c.getColumnIndexOrThrow("spanX");
                int spanYIndex = c.getColumnIndexOrThrow("spanY");
                int uriIndex = c.getColumnIndexOrThrow("uri");
                int displayModeIndex = c.getColumnIndexOrThrow("displayMode");
                HashMap<Long, FolderInfo> folders = LauncherModel.this.mFolders;
                while (!this.mStopped && c.moveToNext()) {
                    try {
                        int itemType = c.getInt(itemTypeIndex);
                        if (c.getInt(screenIndex) >= screenCount) {
                            removedLists.add(Long.valueOf(c.getLong(idIndex)));
                        } else {
                            switch (itemType) {
                                case 0:
                                case 1:
                                    try {
                                        Intent intent = Intent.parseUri(c.getString(intentIndex), 0);
                                        ApplicationInfo info = itemType == 0 ? LauncherModel.getApplicationInfo(manager, intent, launcher) : LauncherModel.this.getApplicationInfoShortcut(c, launcher, iconTypeIndex, iconPackageIndex, iconResourceIndex, iconIndex);
                                        if (info == null) {
                                            info = new ApplicationInfo();
                                            info.icon = manager.getDefaultActivityIcon();
                                        }
                                        if (info != null) {
                                            ResolveInfo resolveInfo = manager.resolveActivity(intent, 0);
                                            android.content.SharedPreferences prefs = launcher.getSharedPreferences(OpenWizardSettings.PREF_NAME, Context.MODE_PRIVATE);
                                            boolean showDeadApps = prefs.getBoolean(OpenWizardSettings.KEY_FLAG_SHOW_DEAD_APPS, false);
                                            if (resolveInfo == null && showDeadApps) {
                                                ComponentName comp = intent.getComponent();
                                                String pkgName = comp != null ? comp.getPackageName() : c.getString(titleIndex);
                                                if (pkgName == null) pkgName = "dead.app";
                                                info.title = pkgName;
                                                info.intent = intent;
                                                info.id = c.getLong(idIndex);
                                                int container = c.getInt(containerIndex);
                                                info.container = container;
                                                info.screen = c.getInt(screenIndex);
                                                info.cellX = c.getInt(cellXIndex);
                                                info.cellY = c.getInt(cellYIndex);
                                                info.systemApp = false;
                                                info.icon = manager.getDefaultActivityIcon();
                                                if (container == -100) {
                                                    desktopItems.add(info);
                                                } else {
                                                    LauncherModel.this.findOrMakeUserFolder(folders, container).add(info);
                                                }
                                                LauncherModel.updateApplicationInfoBadgeCount(info, launcher);
                                                continue;
                                            }
                                            if (resolveInfo == null) {
                                                continue;
                                            }
                                            String gmailTitle = "";
                                            ComponentName googlemailcn = new ComponentName("com.google.android.gm", "com.google.android.gm.ConversationListActivityGoogleMail");
                                            ComponentName gmailcn = new ComponentName("com.google.android.gm", "com.google.android.gm.ConversationListActivityGmail");
                                            PackageManager packageManager = launcher.getPackageManager();
                                            try {
                                                ActivityInfo ginfo = packageManager.getActivityInfo(gmailcn, 0);
                                                gmailTitle = ginfo.loadLabel(packageManager).toString();
                                            } catch (PackageManager.NameNotFoundException e) {
                                                e.printStackTrace();
                                            }
                                            if (gmailTitle.equals("")) {
                                                try {
                                                    ActivityInfo googlemailinfo = packageManager.getActivityInfo(googlemailcn, 0);
                                                    gmailTitle = googlemailinfo.loadLabel(packageManager).toString();
                                                } catch (PackageManager.NameNotFoundException e2) {
                                                    e2.printStackTrace();
                                                }
                                            }
                                            if (((PackageItemInfo) resolveInfo.activityInfo).packageName.equals("com.google.android.gm")) {
                                                info.title = gmailTitle;
                                            } else {
                                                info.title = c.getString(titleIndex);
                                            }
                                            info.intent = intent;
                                            info.id = c.getLong(idIndex);
                                            int container = c.getInt(containerIndex);
                                            info.container = container;
                                            info.screen = c.getInt(screenIndex);
                                            info.cellX = c.getInt(cellXIndex);
                                            info.cellY = c.getInt(cellYIndex);
                                            int flag = ((ComponentInfo) resolveInfo.activityInfo).applicationInfo.flags;
                                            if ((flag & 1) != 0 || (flag & 128) != 0) {
                                                info.systemApp = true;
                                            } else {
                                                info.systemApp = LauncherModel.DEBUG_LOADERS;
                                            }
                                            boolean STKExistInfo = LauncherModel.DEBUG_LOADERS;
                                            TelephonyManager tm = (TelephonyManager) launcher.getSystemService("phone");
                                            if (((PackageItemInfo) resolveInfo.activityInfo).packageName.equals("com.android.stk")) {
                                                if (SystemProperties.get("gsm.STK_SETUP_MENU").length() > 0) {
                                                    Log.i(LauncherModel.LOG_TAG, "STK enabled");
                                                } else {
                                                    if (tm.getSimState() != 1 && tm.getSimState() == 5) {
                                                        Log.i(LauncherModel.LOG_TAG, "SIM Exists");
                                                    } else {
                                                        STKExistInfo = true;
                                                    }
                                                    if (STKExistInfo) {
                                                        LauncherModel.this.removeDesktopItem(info);
                                                        LauncherModel.deleteItemFromDatabase(launcher, info);
                                                    }
                                                }
                                                break;
                                            }
                                            switch (container) {
                                                case -100:
                                                    desktopItems.add(info);
                                                    break;
                                                default:
                                                    LauncherModel.this.findOrMakeUserFolder(folders, container).add(info);
                                                    break;
                                            }
                                            LauncherModel.updateApplicationInfoBadgeCount(info, launcher);
                                            break;
                                        }
                                    } catch (URISyntaxException e3) {
                                    }
                                    break;
                                case 2:
                                    long id = c.getLong(idIndex);
                                    UserFolderInfo folderInfo = LauncherModel.this.findOrMakeUserFolder(folders, id);
                                    folderInfo.title = c.getString(titleIndex);
                                    folderInfo.id = id;
                                    int container2 = c.getInt(containerIndex);
                                    folderInfo.container = container2;
                                    folderInfo.screen = c.getInt(screenIndex);
                                    folderInfo.cellX = c.getInt(cellXIndex);
                                    folderInfo.cellY = c.getInt(cellYIndex);
                                    switch (container2) {
                                        case -100:
                                            desktopItems.add(folderInfo);
                                            break;
                                    }
                                    break;
                                case 3:
                                    long id2 = c.getLong(idIndex);
                                    LiveFolderInfo liveFolderInfo = LauncherModel.this.findOrMakeLiveFolder(folders, id2);
                                    String intentDescription = c.getString(intentIndex);
                                    Intent intent2 = null;
                                    if (intentDescription != null) {
                                        try {
                                            intent2 = Intent.parseUri(intentDescription, 0);
                                            break;
                                        } catch (URISyntaxException e4) {
                                        }
                                    }
                                    liveFolderInfo.title = c.getString(titleIndex);
                                    liveFolderInfo.id = id2;
                                    int container3 = c.getInt(containerIndex);
                                    liveFolderInfo.container = container3;
                                    liveFolderInfo.screen = c.getInt(screenIndex);
                                    liveFolderInfo.cellX = c.getInt(cellXIndex);
                                    liveFolderInfo.cellY = c.getInt(cellYIndex);
                                    liveFolderInfo.uri = Uri.parse(c.getString(uriIndex));
                                    liveFolderInfo.baseIntent = intent2;
                                    liveFolderInfo.displayMode = c.getInt(displayModeIndex);
                                    LauncherModel.loadLiveFolderIcon(launcher, c, iconTypeIndex, iconPackageIndex, iconResourceIndex, liveFolderInfo);
                                    switch (container3) {
                                        case -100:
                                            desktopItems.add(liveFolderInfo);
                                            break;
                                    }
                                    break;
                                case 4:
                                    int appWidgetId = c.getInt(appWidgetIdIndex);
                                    LauncherAppWidgetInfo appWidgetInfo = new LauncherAppWidgetInfo(appWidgetId);
                                    appWidgetInfo.id = c.getLong(idIndex);
                                    appWidgetInfo.screen = c.getInt(screenIndex);
                                    appWidgetInfo.cellX = c.getInt(cellXIndex);
                                    appWidgetInfo.cellY = c.getInt(cellYIndex);
                                    appWidgetInfo.spanX = c.getInt(spanXIndex);
                                    appWidgetInfo.spanY = c.getInt(spanYIndex);
                                    int container4 = c.getInt(containerIndex);
                                    if (container4 != -100) {
                                        Log.e("Launcher", "Widget found where container != CONTAINER_DESKTOP -- ignoring!");
                                    } else {
                                        appWidgetInfo.container = c.getInt(containerIndex);
                                        desktopAppWidgets.add(appWidgetInfo);
                                    }
                                    break;
                                case 5:
                                    SamsungAppWidgetInfo sappWidgetInfo = new SamsungAppWidgetInfo();
                                    sappWidgetInfo.id = c.getLong(idIndex);
                                    sappWidgetInfo.screen = c.getInt(screenIndex);
                                    sappWidgetInfo.cellX = c.getInt(cellXIndex);
                                    sappWidgetInfo.cellY = c.getInt(cellYIndex);
                                    sappWidgetInfo.spanX = c.getInt(spanXIndex);
                                    sappWidgetInfo.spanY = c.getInt(spanYIndex);
                                    int container5 = c.getInt(containerIndex);
                                    if (container5 != -100) {
                                        Log.e("Launcher", "Widget found where container != CONTAINER_DESKTOP -- ignoring!");
                                    } else {
                                        sappWidgetInfo.container = c.getInt(containerIndex);
                                        try {
                                            sappWidgetInfo.intent = Intent.parseUri(c.getString(intentIndex), 0);
                                            desktopSamsungAppWidgets.add(sappWidgetInfo);
                                        } catch (URISyntaxException e5) {
                                        }
                                    }
                                    break;
                                case 1001:
                                    Widget widgetInfo = Widget.makeSearch();
                                    int container6 = c.getInt(containerIndex);
                                    if (container6 != -100) {
                                        Log.e("Launcher", "Widget found where container != CONTAINER_DESKTOP  ignoring!");
                                    } else {
                                        widgetInfo.id = c.getLong(idIndex);
                                        widgetInfo.screen = c.getInt(screenIndex);
                                        widgetInfo.container = container6;
                                        widgetInfo.cellX = c.getInt(cellXIndex);
                                        widgetInfo.cellY = c.getInt(cellYIndex);
                                        desktopItems.add(widgetInfo);
                                    }
                                    break;
                            }
                        }
                    } catch (Exception e6) {
                        Log.w("Launcher", "Desktop items loading interrupted:", e6);
                    }
                }
                c.close();
                if (!this.mStopped) {
                    int removedCount = removedLists.size();
                    if (removedCount > 0) {
                        ContentResolver cr = launcher.getContentResolver();
                        for (int i = 0; i < removedCount; i++) {
                            cr.delete(LauncherSettings.Favorites.getContentUri(removedLists.get(i).longValue(), LauncherModel.DEBUG_LOADERS), null, null);
                        }
                        removedLists.clear();
                    }
                    ArrayList<ItemInfo> uiDesktopItems = new ArrayList<>(desktopItems);
                    ArrayList<LauncherAppWidgetInfo> uiDesktopWidgets = new ArrayList<>(desktopAppWidgets);
                    ArrayList<SamsungAppWidgetInfo> uiDesktopSamsungAppWidgets = new ArrayList<>(desktopSamsungAppWidgets);
                    if (!this.mStopped) {
                        Log.d(LauncherModel.LOG_TAG, "  ----> items cloned, ready to refresh UI");
                        launcher.runOnUiThread(new Runnable() { // from class: com.sec.android.app.twlauncher.LauncherModel.DesktopItemsLoader.1
                            @Override // java.lang.Runnable
                            public void run() {
                                launcher.onDesktopItemsLoaded(uiDesktopItems, uiDesktopWidgets, uiDesktopSamsungAppWidgets);
                            }
                        });
                    }
                    if (this.mLoadApplications) {
                        LauncherModel.this.startApplicationsLoader(launcher, this.mIsLaunching);
                    }
                    LauncherModel.this.mDesktopItemsLoaded = true;
                }
                this.mRunning = LauncherModel.DEBUG_LOADERS;
            } catch (Throwable th) {
                c.close();
                throw th;
            }
        }
    }

    public static void loadLiveFolderIcon(Launcher launcher, Cursor c, int iconTypeIndex, int iconPackageIndex, int iconResourceIndex, LiveFolderInfo liveFolderInfo) {
        int iconType = c.getInt(iconTypeIndex);
        switch (iconType) {
            case 0:
                String packageName = c.getString(iconPackageIndex);
                String resourceName = c.getString(iconResourceIndex);
                PackageManager packageManager = launcher.getPackageManager();
                try {
                    Resources resources = packageManager.getResourcesForApplication(packageName);
                    int id = resources.getIdentifier(resourceName, null, null);
                    liveFolderInfo.icon = resources.getDrawable(id);
                } catch (Exception e) {
                    liveFolderInfo.icon = launcher.getResources().getDrawable(R.drawable.ic_launcher_folder);
                }
                liveFolderInfo.iconResource = new Intent.ShortcutIconResource();
                liveFolderInfo.iconResource.packageName = packageName;
                liveFolderInfo.iconResource.resourceName = resourceName;
                break;
            default:
                liveFolderInfo.icon = launcher.getResources().getDrawable(R.drawable.ic_launcher_folder);
                break;
        }
    }

    FolderInfo findFolderById(long id) {
        return this.mFolders.get(Long.valueOf(id));
    }

    void addFolder(FolderInfo info) {
        this.mFolders.put(Long.valueOf(info.id), info);
    }

    public UserFolderInfo findOrMakeUserFolder(HashMap<Long, FolderInfo> folders, long id) {
        FolderInfo folderInfo = folders.get(Long.valueOf(id));
        if (folderInfo == null || !(folderInfo instanceof UserFolderInfo)) {
            folderInfo = new UserFolderInfo();
            folders.put(Long.valueOf(id), folderInfo);
        }
        return (UserFolderInfo) folderInfo;
    }

    public LiveFolderInfo findOrMakeLiveFolder(HashMap<Long, FolderInfo> folders, long id) {
        FolderInfo folderInfo = folders.get(Long.valueOf(id));
        if (folderInfo == null || !(folderInfo instanceof LiveFolderInfo)) {
            folderInfo = new LiveFolderInfo();
            folders.put(Long.valueOf(id), folderInfo);
        }
        return (LiveFolderInfo) folderInfo;
    }

    void unbind() {
        stopAndWaitForApplicationsLoader();
        this.mApplicationsAdapter = null;
        unbindAppDrawables(this.mApplications);
        unbindDrawables(this.mDesktopItems);
        unbindAppWidgetHostViews(this.mDesktopAppWidgets);
        unbindSamsungAppWidgetViews(this.mDesktopSamsungAppWidgets);
        unbindCachedIconDrawables();
    }

    private void unbindDrawables(ArrayList<ItemInfo> desktopItems) {
        if (desktopItems != null) {
            int count = desktopItems.size();
            for (int i = 0; i < count; i++) {
                ItemInfo item = desktopItems.get(i);
                switch (item.itemType) {
                    case 0:
                    case 1:
                        ((ApplicationInfo) item).icon.setCallback(null);
                        break;
                }
            }
        }
    }

    private void unbindAppDrawables(ArrayList<ApplicationInfo> applications) {
        if (applications != null) {
            int count = applications.size();
            for (int i = 0; i < count; i++) {
                applications.get(i).icon.setCallback(null);
                Drawable bg = applications.get(i).bg;
                if (bg != null) {
                    bg.setCallback(null);
                }
            }
        }
    }

    private void unbindAppWidgetHostViews(ArrayList<LauncherAppWidgetInfo> appWidgets) {
        if (appWidgets != null) {
            int count = appWidgets.size();
            for (int i = 0; i < count; i++) {
                LauncherAppWidgetInfo launcherInfo = appWidgets.get(i);
                launcherInfo.hostView = null;
            }
        }
    }

    private void unbindSamsungAppWidgetViews(ArrayList<SamsungAppWidgetInfo> sappWidgets) {
        if (sappWidgets != null) {
            int count = sappWidgets.size();
            for (int i = 0; i < count; i++) {
                SamsungAppWidgetInfo info = sappWidgets.get(i);
                info.widgetView = null;
            }
        }
    }

    private void unbindCachedIconDrawables() {
        for (ApplicationInfo appInfo : this.mAppInfoCache.values()) {
            appInfo.icon.setCallback(null);
        }
    }

    void findAllOccupiedCells(boolean[][] occupied, int countX, int countY, int screen) {
        ArrayList<ItemInfo> desktopItems = this.mDesktopItems;
        if (desktopItems != null) {
            int count = desktopItems.size();
            for (int i = 0; i < count; i++) {
                addOccupiedCells(occupied, screen, desktopItems.get(i));
            }
        }
        ArrayList<LauncherAppWidgetInfo> desktopAppWidgets = this.mDesktopAppWidgets;
        if (desktopAppWidgets != null) {
            int count2 = desktopAppWidgets.size();
            for (int i2 = 0; i2 < count2; i2++) {
                addOccupiedCells(occupied, screen, desktopAppWidgets.get(i2));
            }
        }
        ArrayList<SamsungAppWidgetInfo> desktopSamsungAppWidgets = this.mDesktopSamsungAppWidgets;
        if (desktopSamsungAppWidgets != null) {
            int count3 = desktopSamsungAppWidgets.size();
            for (int i3 = 0; i3 < count3; i3++) {
                addOccupiedCells(occupied, screen, desktopSamsungAppWidgets.get(i3));
            }
        }
    }

    private void addOccupiedCells(boolean[][] occupied, int screen, ItemInfo item) {
        if (item.screen == screen) {
            for (int xx = item.cellX; xx < item.cellX + item.spanX; xx++) {
                for (int yy = item.cellY; yy < item.cellY + item.spanY; yy++) {
                    occupied[xx][yy] = true;
                }
            }
        }
    }

    ApplicationsAdapter getApplicationsAdapter() {
        return this.mApplicationsAdapter;
    }

    void addDesktopItem(ItemInfo info) {
        this.mDesktopItems.add(info);
    }

    void removeDesktopItem(ItemInfo info) {
        this.mDesktopItems.remove(info);
    }

    void addDesktopAppWidget(LauncherAppWidgetInfo info) {
        this.mDesktopAppWidgets.add(info);
    }

    void removeDesktopAppWidget(LauncherAppWidgetInfo info) {
        this.mDesktopAppWidgets.remove(info);
    }

    void addDesktopSamsungAppWidget(SamsungAppWidgetInfo info) {
        this.mDesktopSamsungAppWidgets.add(info);
    }

    void removeDesktopSamsungAppWidget(SamsungAppWidgetInfo info) {
        this.mDesktopSamsungAppWidgets.remove(info);
    }

    public static ApplicationInfo getApplicationInfo(PackageManager manager, Intent intent, Context context) {
        ResolveInfo resolveInfo = manager.resolveActivity(intent, 0);
        if (resolveInfo == null) {
            return null;
        }
        ApplicationInfo info = new ApplicationInfo();
        ActivityInfo activityInfo = resolveInfo.activityInfo;
        info.icon = Utilities.createIconThumbnail(activityInfo.loadIcon(manager), context);
        if (info.title == null || info.title.length() == 0) {
            info.title = activityInfo.loadLabel(manager);
        }
        if (info.title == null) {
            info.title = "";
        }
        info.itemType = 0;
        return info;
    }

    public ApplicationInfo getApplicationInfoShortcut(Cursor c, Context context, int iconTypeIndex, int iconPackageIndex, int iconResourceIndex, int iconIndex) {
        ApplicationInfo info = new ApplicationInfo();
        info.itemType = 1;
        int iconType = c.getInt(iconTypeIndex);
        switch (iconType) {
            case 0:
                String packageName = c.getString(iconPackageIndex);
                String resourceName = c.getString(iconResourceIndex);
                PackageManager packageManager = context.getPackageManager();
                try {
                    Resources resources = packageManager.getResourcesForApplication(packageName);
                    int id = resources.getIdentifier(resourceName, null, null);
                    info.icon = Utilities.createIconThumbnail(resources.getDrawable(id), context);
                } catch (Exception e) {
                    info.icon = packageManager.getDefaultActivityIcon();
                }
                info.iconResource = new Intent.ShortcutIconResource();
                info.iconResource.packageName = packageName;
                info.iconResource.resourceName = resourceName;
                info.customIcon = DEBUG_LOADERS;
                return info;
            case 1:
                byte[] data = c.getBlob(iconIndex);
                try {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
                    info.icon = new FastBitmapDrawable(Utilities.createBitmapThumbnail(bitmap, context));
                } catch (Exception e2) {
                    info.icon = context.getPackageManager().getDefaultActivityIcon();
                }
                info.filtered = true;
                info.customIcon = true;
                return info;
            default:
                info.icon = context.getPackageManager().getDefaultActivityIcon();
                info.customIcon = DEBUG_LOADERS;
                return info;
        }
    }

    void removeUserFolderItem(UserFolderInfo folder, ItemInfo info) {
        folder.contents.remove(info);
    }

    void removeUserFolder(UserFolderInfo userFolderInfo) {
        this.mFolders.remove(Long.valueOf(userFolderInfo.id));
    }

    static void addOrMoveItemInDatabase(Context context, ItemInfo item, long container, int screen, int cellX, int cellY) {
        if (item.container == -1) {
            addItemToDatabase(context, item, container, screen, cellX, cellY, DEBUG_LOADERS);
        } else {
            moveItemInDatabase(context, item, container, screen, cellX, cellY);
        }
    }

    static void moveItemInDatabase(Context context, ItemInfo item, long container, int screen, int cellX, int cellY) {
        item.container = container;
        item.screen = screen;
        item.cellX = cellX;
        item.cellY = cellY;
        ContentValues values = new ContentValues();
        ContentResolver cr = context.getContentResolver();
        values.put("container", Long.valueOf(item.container));
        values.put("cellX", Integer.valueOf(item.cellX));
        values.put("cellY", Integer.valueOf(item.cellY));
        values.put("screen", Integer.valueOf(item.screen));
        cr.update(LauncherSettings.Favorites.getContentUri(item.id, DEBUG_LOADERS), values, null, null);
    }

    static boolean shortcutExists(Context context, String title, Intent intent) {
        ContentResolver cr = context.getContentResolver();
        Cursor c = cr.query(LauncherSettings.Favorites.CONTENT_URI, new String[]{LauncherSettings.BaseLauncherColumns.TITLE, LauncherSettings.BaseLauncherColumns.INTENT}, "title=? and intent=?", new String[]{title, intent.toUri(0)}, null);
        try {
            boolean result = c.moveToFirst();
            return result;
        } finally {
            c.close();
        }
    }

    FolderInfo getFolderById(Context context, long id) {
        ContentResolver cr = context.getContentResolver();
        Cursor c = cr.query(LauncherSettings.Favorites.CONTENT_URI, null, "_id=? and (itemType=? or itemType=?)", new String[]{String.valueOf(id), String.valueOf(2), String.valueOf(3)}, null);
        try {
            if (c.moveToFirst()) {
                int itemTypeIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.ITEM_TYPE);
                int titleIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.TITLE);
                int containerIndex = c.getColumnIndexOrThrow("container");
                int screenIndex = c.getColumnIndexOrThrow("screen");
                int cellXIndex = c.getColumnIndexOrThrow("cellX");
                int cellYIndex = c.getColumnIndexOrThrow("cellY");
                FolderInfo folderInfo = null;
                switch (c.getInt(itemTypeIndex)) {
                    case 2:
                        folderInfo = findOrMakeUserFolder(this.mFolders, id);
                        break;
                    case 3:
                        folderInfo = findOrMakeLiveFolder(this.mFolders, id);
                        break;
                }
                if (folderInfo != null) {
                    folderInfo.title = c.getString(titleIndex);
                    folderInfo.id = id;
                    folderInfo.container = c.getInt(containerIndex);
                    folderInfo.screen = c.getInt(screenIndex);
                    folderInfo.cellX = c.getInt(cellXIndex);
                    folderInfo.cellY = c.getInt(cellYIndex);
                }
                return folderInfo;
            }
            return null;
        } finally {
            c.close();
        }
    }

    static void addItemToDatabase(Context context, ItemInfo item, long container, int screen, int cellX, int cellY, boolean notify) {
        item.container = container;
        item.screen = screen;
        item.cellX = cellX;
        item.cellY = cellY;
        ContentValues values = new ContentValues();
        ContentResolver cr = context.getContentResolver();
        item.onAddToDatabase(values);
        Uri result = cr.insert(notify ? LauncherSettings.Favorites.CONTENT_URI : LauncherSettings.Favorites.CONTENT_URI_NO_NOTIFICATION, values);
        if (result != null) {
            item.id = Integer.parseInt(result.getPathSegments().get(1));
        }
        Log.i("Launcher", "added a item in workspace (type=" + item.itemType + ")");
        if (item.itemType == 0 || item.itemType == 1) {
            ApplicationInfo info = (ApplicationInfo) item;
            Log.i("Launcher", "--> title=" + ((Object) info.title));
        } else if (item.itemType == 4) {
            LauncherAppWidgetInfo info2 = (LauncherAppWidgetInfo) item;
            Log.i("Launcher", "--> id=" + info2.appWidgetId);
        } else if (item.itemType == 5) {
            SamsungAppWidgetInfo info3 = (SamsungAppWidgetInfo) item;
            Log.i("Launcher", "--> intent=" + info3.intent);
        }
    }

    static void updateItemInDatabase(Context context, ItemInfo item) {
        ContentValues values = new ContentValues();
        ContentResolver cr = context.getContentResolver();
        item.onAddToDatabase(values);
        cr.update(LauncherSettings.Favorites.getContentUri(item.id, DEBUG_LOADERS), values, null, null);
    }

    static void deleteItemFromDatabase(Context context, ItemInfo item) {
        ContentResolver cr = context.getContentResolver();
        cr.delete(LauncherSettings.Favorites.getContentUri(item.id, DEBUG_LOADERS), null, null);
        Log.i("Launcher", "removed a item in workspace (type=" + item.itemType + ")");
        if (item.itemType == 0 || item.itemType == 1) {
            ApplicationInfo info = (ApplicationInfo) item;
            Log.i("Launcher", "--> title=" + ((Object) info.title));
        } else if (item.itemType == 4) {
            LauncherAppWidgetInfo info2 = (LauncherAppWidgetInfo) item;
            Log.i("Launcher", "--> id=" + info2.appWidgetId);
        } else if (item.itemType == 5) {
            SamsungAppWidgetInfo info3 = (SamsungAppWidgetInfo) item;
            Log.i("Launcher", "--> intent=" + info3.intent);
        }
    }

    static void deleteUserFolderContentsFromDatabase(Context context, UserFolderInfo info) {
        ContentResolver cr = context.getContentResolver();
        cr.delete(LauncherSettings.Favorites.getContentUri(info.id, DEBUG_LOADERS), null, null);
        cr.delete(LauncherSettings.Favorites.CONTENT_URI, "container=" + info.id, null);
    }

    static void addAppToDatabase(Context context, ResolveInfo info) {
        ContentValues values = new ContentValues();
        ContentResolver cr = context.getContentResolver();
        ComponentName componentName = new ComponentName(((PackageItemInfo) ((ComponentInfo) info.activityInfo).applicationInfo).packageName, ((PackageItemInfo) info.activityInfo).name);
        Cursor cursor = null;
        boolean isAdd = true;
        try {
            try {
                cursor = cr.query(LauncherSettings.Apps.CONTENT_URI, new String[]{"_id"}, "componentname='" + componentName.flattenToString() + "'", null, null);
                if (cursor != null) {
                    isAdd = cursor.getCount() > 0 ? DEBUG_LOADERS : true;
                    cursor.close();
                }
            } catch (SQLiteException e) {
                Log.e(LOG_TAG, "addAppToDatabase() " + e);
                if (0 != 0) {
                    isAdd = cursor.getCount() > 0 ? DEBUG_LOADERS : true;
                    cursor.close();
                }
            } catch (IllegalStateException e2) {
                Log.e(LOG_TAG, "addAppToDatabase() " + e2);
                if (0 != 0) {
                    isAdd = cursor.getCount() > 0 ? DEBUG_LOADERS : true;
                    cursor.close();
                }
            }
            if (isAdd) {
                values.put("componentname", componentName.flattenToString());
                cr.insert(LauncherSettings.Apps.CONTENT_URI, values);
            }
        } catch (Throwable th) {
            if (cursor != null) {
                if (cursor.getCount() > 0) {
                }
                cursor.close();
            }
            throw th;
        }
    }

    static void removeAppToDatabase(Context context, ComponentName componentName) {
        ContentResolver cr = context.getContentResolver();
        cr.delete(LauncherSettings.Apps.CONTENT_URI, "componentname='" + componentName.flattenToString() + "'", null);
    }

    static void removeAppToDatabase(Context context, String strId) {
        ContentResolver cr = context.getContentResolver();
        cr.delete(LauncherSettings.Apps.CONTENT_URI, "_id='" + strId + "'", null);
    }

    static Cursor loadTopAppToDatabase(Context context) {
        Cursor c = null;
        ContentResolver cr = context.getContentResolver();
        try {
            c = cr.query(LauncherSettings.Apps.CONTENT_URI, new String[]{"_id", "componentname", "top_number"}, "top_number!=65535", null, "top_number ASC");
        } catch (SQLiteException e) {
            Log.e(LOG_TAG, "loadTopAppToDatabase() " + e);
        } catch (IllegalStateException e2) {
            Log.e(LOG_TAG, "loadTopAppToDatabase() " + e2);
        }
        return c;
    }

    static Cursor loadMenuAppToDatabase(Context context) {
        Cursor c = null;
        ContentResolver cr = context.getContentResolver();
        try {
            c = cr.query(LauncherSettings.Apps.CONTENT_URI, new String[]{"_id", "componentname"}, "top_number=65535", null, "page_number ASC, cell_number ASC");
        } catch (SQLiteException e) {
            Log.e(LOG_TAG, "loadMenuAppToDatabase() " + e);
        } catch (IllegalStateException e2) {
            Log.e(LOG_TAG, "loadMenuAppToDatabase() " + e2);
        }
        return c;
    }

    static Cursor loadAppToDatabase(Context context) {
        Cursor c = null;
        ContentResolver cr = context.getContentResolver();
        try {
            c = cr.query(LauncherSettings.Apps.CONTENT_URI, new String[]{"_id", "componentname", "top_number", "page_number", "cell_number"}, null, null, "top_number ASC, page_number ASC, cell_number ASC");
        } catch (SQLiteException e) {
            Log.e(LOG_TAG, "loadAppToDatabase() " + e);
        } catch (IllegalStateException e2) {
            Log.e(LOG_TAG, "loadAppToDatabase() " + e2);
        }
        return c;
    }

    static int getAppCountToDatabase(Context context) {
        Cursor c = null;
        ContentResolver cr = context.getContentResolver();
        try {
            try {
                c = cr.query(LauncherSettings.Apps.CONTENT_URI, new String[]{"_id"}, null, null, null);
            } catch (SQLiteException e) {
                Log.e(LOG_TAG, "getCountAppToDatabase() " + e);
            }
        } catch (IllegalStateException e2) {
            Log.e(LOG_TAG, "getCountAppToDatabase() " + e2);
        }
        if (c == null) {
            return 0;
        }
        int count = c.getCount();
        c.close();
        return count;
    }

    /* JADX WARN: Code duplicated, block: B:42:0x0117  */
    static int updateAppToDatabase(Context context, ApplicationInfo info) {
        int id;
        int id2;
        int id3;
        if (info.isUpdated) {
            return -1;
        }
        ContentValues values = new ContentValues();
        ContentResolver cr = context.getContentResolver();
        Intent intent = info.intent;
        ComponentName componentName = intent.getComponent();
        Cursor cursor = null;
        try {
            try {
                try {
                    Cursor cursor2 = cr.query(LauncherSettings.Apps.CONTENT_URI, new String[]{"_id"}, "componentname='" + componentName.flattenToString() + "'", null, null);
                    if (cursor2 != null) {
                        if (cursor2.getCount() > 0) {
                            cursor2.moveToFirst();
                            id2 = cursor2.getInt(0);
                        } else {
                            id2 = -1;
                        }
                        cursor2.close();
                    } else {
                        id2 = -1;
                    }
                } catch (SQLiteException e) {
                    Log.e(LOG_TAG, "updatePageNumberToDatabase() " + e);
                    if (0 != 0) {
                        if (cursor.getCount() > 0) {
                            cursor.moveToFirst();
                            id = cursor.getInt(0);
                        } else {
                            id = -1;
                        }
                        cursor.close();
                        id2 = id;
                    } else {
                        id2 = -1;
                    }
                }
            } catch (IllegalStateException e2) {
                Log.e(LOG_TAG, "updatePageNumberToDatabase() " + e2);
                if (0 != 0) {
                    if (cursor.getCount() > 0) {
                        cursor.moveToFirst();
                        id3 = cursor.getInt(0);
                    } else {
                        id3 = -1;
                    }
                    cursor.close();
                    id2 = id3;
                } else {
                    id2 = -1;
                }
            }
            values.put("top_number", Integer.valueOf(info.topNum));
            values.put("page_number", Integer.valueOf(info.pageNum));
            values.put("cell_number", Integer.valueOf(info.cellNum));
            info.isUpdated = true;
            if (id2 != -1) {
                return cr.update(LauncherSettings.Apps.getContentUri(id2), values, null, null);
            }
            values.put("componentname", componentName.flattenToString());
            cr.insert(LauncherSettings.Apps.CONTENT_URI, values);
            return -1;
        } catch (Throwable th) {
            if (0 == 0) {
                throw th;
            }
            if (cursor.getCount() > 0) {
                cursor.moveToFirst();
                cursor.getInt(0);
            }
            cursor.close();
            throw th;
        }
    }

    ArrayList<ApplicationInfo> getApplicationsList() {
        return this.mApplicationsList;
    }

    ApplicationInfo initTopApp(Context context, ComponentName componentName) {
        Intent mainIntent = new Intent("android.intent.action.MAIN", (Uri) null);
        mainIntent.addCategory("android.intent.category.LAUNCHER");
        mainIntent.setComponent(componentName);
        PackageManager manager = context.getPackageManager();
        List<ResolveInfo> apps = manager.queryIntentActivities(mainIntent, 0);
        if (apps != null) {
            int count = apps.size();
            HashMap<ComponentName, ApplicationInfo> appSubInfoCache = this.mTopAppInfoCache;
            if (0 < count) {
                ResolveInfo info = apps.get(0);
                ApplicationInfo application = makeAndCacheApplicationInfo(manager, appSubInfoCache, info, context);
                return application;
            }
        }
        return null;
    }

    public ApplicationInfo getApplicationInfo(ComponentName componentName) {
        HashMap<ComponentName, ApplicationInfo> appInfoCache = this.mAppInfoCache;
        return appInfoCache.get(componentName);
    }

    public static void updateApplicationInfoBadgeCount(ApplicationInfo info, Context context) {
        if (info == null || info.intent == null || info.intent.getComponent() == null) {
            return;
        }
        Cursor cursor = null;
        int badgeCount = 0;
        try {
            try {
                try {
                    cursor = context.getContentResolver().query(Uri.parse("content://com.sec.badge/apps"), new String[]{Launcher.BADGE_APPS_COUNT}, "package='" + info.intent.getComponent().getPackageName() + "' AND " + Launcher.BADGE_APPS_CLASS + "='" + info.intent.getComponent().getClassName() + "'", null, null);
                    if (cursor != null) {
                        if (cursor.getCount() > 0) {
                            cursor.moveToFirst();
                            badgeCount = cursor.getInt(0);
                        }
                        cursor.close();
                    }
                } catch (SQLiteException e) {
                    Log.e(LOG_TAG, "updateApplicationInfoBadgeCount() " + e);
                    if (0 != 0) {
                        if (cursor.getCount() > 0) {
                            cursor.moveToFirst();
                            badgeCount = cursor.getInt(0);
                        }
                        cursor.close();
                    }
                }
            } catch (IllegalStateException e2) {
                Log.e(LOG_TAG, "updateApplicationInfoBadgeCount() " + e2);
                if (0 != 0) {
                    if (cursor.getCount() > 0) {
                        cursor.moveToFirst();
                        badgeCount = cursor.getInt(0);
                    }
                    cursor.close();
                }
            }
            info.badgeCount = badgeCount;
        } catch (Throwable th) {
            if (cursor != null) {
                if (cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    cursor.getInt(0);
                }
                cursor.close();
            }
            throw th;
        }
    }
}
