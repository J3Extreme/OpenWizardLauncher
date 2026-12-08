package com.sec.android.app.twlauncher;

import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.ContentProvider;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.Xml;
import android.view.WindowManager;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* JADX INFO: loaded from: classes.dex */
public class LauncherProvider extends ContentProvider {
    static final String AUTHORITY = "com.sec.android.app.twlauncher.settings";
    static final Uri CONTENT_APPWIDGET_RESET_URI = Uri.parse("content://com.sec.android.app.twlauncher.settings/appWidgetReset");
    static final String DATABASE_NAME = "launcher.db";
    private static final int DATABASE_VERSION = 8;
    static final String EXTRA_BIND_SOURCES = "com.sec.android.app.twlauncher.settings.bindsources";
    static final String EXTRA_BIND_TARGETS = "com.sec.android.app.twlauncher.settings.bindtargets";
    private static final boolean LOGD = true;
    private static final String LOG_TAG = "LauncherProvider";
    static final String PARAMETER_NOTIFY = "notify";
    static final String TABLE_APPS = "apps";
    static final String TABLE_FAVORITES = "favorites";
    static final String TABLE_GESTURES = "gestures";
    private SQLiteOpenHelper mOpenHelper;

    public static void bindAppWidgetId(AppWidgetManager appWidgetManager, int appWidgetId, ComponentName cn) {
        if (appWidgetManager == null || cn == null) return;
        try {
            java.lang.reflect.Method method = appWidgetManager.getClass().getMethod("bindAppWidgetIdIfAllowed", int.class, ComponentName.class);
            method.invoke(appWidgetManager, appWidgetId, cn);
        } catch (Exception e) {
            try {
                java.lang.reflect.Method method = appWidgetManager.getClass().getMethod("bindAppWidgetId", int.class, ComponentName.class);
                method.invoke(appWidgetManager, appWidgetId, cn);
            } catch (Exception ex) {
                // Ignore
            }
        }
    }

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        this.mOpenHelper = new DatabaseHelper(getContext());
        return LOGD;
    }

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        SqlArguments args = new SqlArguments(uri, null, null);
        return TextUtils.isEmpty(args.where) ? "vnd.android.cursor.dir/" + args.table : "vnd.android.cursor.item/" + args.table;
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        SqlArguments args = new SqlArguments(uri, selection, selectionArgs);
        SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
        qb.setTables(args.table);
        SQLiteDatabase db = this.mOpenHelper.getWritableDatabase();
        Cursor result = qb.query(db, projection, args.where, args.args, null, null, sortOrder);
        result.setNotificationUri(getContext().getContentResolver(), uri);
        return result;
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues initialValues) {
        SqlArguments args = new SqlArguments(uri);
        SQLiteDatabase db = this.mOpenHelper.getWritableDatabase();
        long rowId = db.insert(args.table, null, initialValues);
        if (rowId <= 0) {
            return null;
        }
        Uri uri2 = ContentUris.withAppendedId(uri, rowId);
        sendNotify(uri2);
        return uri2;
    }

    @Override // android.content.ContentProvider
    public int bulkInsert(Uri uri, ContentValues[] values) {
        SqlArguments args = new SqlArguments(uri);
        SQLiteDatabase db = this.mOpenHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (ContentValues contentValues : values) {
                if (db.insert(args.table, null, contentValues) < 0) {
                    db.endTransaction();
                    return 0;
                }
            }
            db.setTransactionSuccessful();
            db.endTransaction();
            sendNotify(uri);
            return values.length;
        } catch (Throwable th) {
            db.endTransaction();
            throw th;
        }
    }

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        SqlArguments args = new SqlArguments(uri, selection, selectionArgs);
        SQLiteDatabase db = this.mOpenHelper.getWritableDatabase();
        int count = db.delete(args.table, args.where, args.args);
        if (count > 0) {
            sendNotify(uri);
        }
        return count;
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        SqlArguments args = new SqlArguments(uri, selection, selectionArgs);
        SQLiteDatabase db = this.mOpenHelper.getWritableDatabase();
        int count = db.update(args.table, values, args.where, args.args);
        if (count > 0) {
            sendNotify(uri);
        }
        return count;
    }

    private void sendNotify(Uri uri) {
        String notify = uri.getQueryParameter(PARAMETER_NOTIFY);
        if (notify == null || "true".equals(notify)) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
    }

    private static class DatabaseHelper extends SQLiteOpenHelper {
        private static final String TAG_APPWIDGET = "appwidget";
        private static final String TAG_CLOCK = "clock";
        private static final String TAG_FAVORITE = "favorite";
        private static final String TAG_FAVORITES = "favorites";
        private static final String TAG_MAINAPP = "mainapp";
        private static final String TAG_MAINAPPS = "mainapps";
        private static final String TAG_SAMSUNGAPPWIDGET = "samsungappwidget";
        private static final String TAG_SEARCH = "search";
        private static final String TAG_SHORTCUT = "shortcut";
        private static final String TAG_TOPAPP = "topapp";
        private static final String TAG_TOPAPPS = "topapps";
        private final AppWidgetHost mAppWidgetHost;
        private final Context mContext;
        private LauncherCustomer mCustomer;

        DatabaseHelper(Context context) {
            super(context, LauncherProvider.DATABASE_NAME, (SQLiteDatabase.CursorFactory) null, 8);
            this.mContext = context;
            this.mAppWidgetHost = new AppWidgetHost(context, 1024);
        }

        private static void beginDocument(XmlPullParser parser, String firstElementName) throws XmlPullParserException, IOException {
            int type;
            while ((type = parser.next()) != XmlPullParser.START_TAG && type != XmlPullParser.END_DOCUMENT) {
            }
            if (type != XmlPullParser.START_TAG) {
                throw new XmlPullParserException("No start tag found");
            }
            if (!parser.getName().equals(firstElementName)) {
                throw new XmlPullParserException("Unexpected start tag: found " + parser.getName() + ", expected " + firstElementName);
            }
        }

        private void sendAppWidgetResetNotify() {
            ContentResolver resolver = this.mContext.getContentResolver();
            resolver.notifyChange(LauncherProvider.CONTENT_APPWIDGET_RESET_URI, null);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onCreate(SQLiteDatabase db) {
            Log.d(LauncherProvider.LOG_TAG, "creating new launcher database");
            db.execSQL("CREATE TABLE favorites (_id INTEGER PRIMARY KEY,title TEXT,intent TEXT,container INTEGER,screen INTEGER,cellX INTEGER,cellY INTEGER,spanX INTEGER,spanY INTEGER,itemType INTEGER,appWidgetId INTEGER NOT NULL DEFAULT -1,isShortcut INTEGER,iconType INTEGER,iconPackage TEXT,iconResource TEXT,icon BLOB,uri TEXT,displayMode INTEGER);");
            db.execSQL("CREATE TABLE gestures (_id INTEGER PRIMARY KEY,title TEXT,intent TEXT,itemType INTEGER,iconType INTEGER,iconPackage TEXT,iconResource TEXT,icon BLOB);");
            db.execSQL("CREATE TABLE apps (_id INTEGER PRIMARY KEY,componentname TEXT,top_number INTEGER NOT NULL DEFAULT 65535,page_number INTEGER NOT NULL DEFAULT 65535,cell_number INTEGER NOT NULL DEFAULT 65535);");
            if (this.mAppWidgetHost != null) {
                this.mAppWidgetHost.deleteHost();
                sendAppWidgetResetNotify();
            }
            SharedPreferences prefs = this.mContext.getSharedPreferences("launcher", 0);
            SharedPreferences.Editor ed = prefs.edit();
            ed.clear();
            ed.commit();
            if (!convertDatabase(db)) {
                if (!loadCustomerFavorites(db)) {
                    loadFavorites(db);
                }
                loadTopApps(db);
                loadMainApps(db);
            }
        }

        private boolean convertDatabase(SQLiteDatabase db) {
            Log.d(LauncherProvider.LOG_TAG, "converting database from an older format, but not onUpgrade");
            boolean converted = false;
            Uri uri = Uri.parse("content://settings/old_favorites?notify=true");
            ContentResolver resolver = this.mContext.getContentResolver();
            Cursor cursor = null;
            try {
                cursor = resolver.query(uri, null, null, null, null);
            } catch (Exception e) {
            }
            if (cursor != null && cursor.getCount() > 0) {
                try {
                    converted = copyFromCursor(db, cursor) > 0;
                    cursor.close();
                    if (converted) {
                        resolver.delete(uri, null, null);
                    }
                } catch (Throwable th) {
                    cursor.close();
                    throw th;
                }
            }
            if (converted) {
                Log.d(LauncherProvider.LOG_TAG, "converted and now triggering widget upgrade");
                convertWidgets(db);
            }
            return converted;
        }

        private int copyFromCursor(SQLiteDatabase db, Cursor c) {
            int idIndex = c.getColumnIndexOrThrow("_id");
            int intentIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.INTENT);
            int titleIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.TITLE);
            int iconTypeIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.ICON_TYPE);
            int iconIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.ICON);
            int iconPackageIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.ICON_PACKAGE);
            int iconResourceIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.ICON_RESOURCE);
            int containerIndex = c.getColumnIndexOrThrow("container");
            int itemTypeIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.ITEM_TYPE);
            int screenIndex = c.getColumnIndexOrThrow("screen");
            int cellXIndex = c.getColumnIndexOrThrow("cellX");
            int cellYIndex = c.getColumnIndexOrThrow("cellY");
            int uriIndex = c.getColumnIndexOrThrow("uri");
            int displayModeIndex = c.getColumnIndexOrThrow("displayMode");
            ContentValues[] rows = new ContentValues[c.getCount()];
            int i = 0;
            while (c.moveToNext()) {
                ContentValues values = new ContentValues(c.getColumnCount());
                values.put("_id", Long.valueOf(c.getLong(idIndex)));
                values.put(LauncherSettings.BaseLauncherColumns.INTENT, c.getString(intentIndex));
                values.put(LauncherSettings.BaseLauncherColumns.TITLE, c.getString(titleIndex));
                values.put(LauncherSettings.BaseLauncherColumns.ICON_TYPE, Integer.valueOf(c.getInt(iconTypeIndex)));
                values.put(LauncherSettings.BaseLauncherColumns.ICON, c.getBlob(iconIndex));
                values.put(LauncherSettings.BaseLauncherColumns.ICON_PACKAGE, c.getString(iconPackageIndex));
                values.put(LauncherSettings.BaseLauncherColumns.ICON_RESOURCE, c.getString(iconResourceIndex));
                values.put("container", Integer.valueOf(c.getInt(containerIndex)));
                values.put(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, Integer.valueOf(c.getInt(itemTypeIndex)));
                values.put("appWidgetId", (Integer) (-1));
                values.put("screen", Integer.valueOf(c.getInt(screenIndex)));
                values.put("cellX", Integer.valueOf(c.getInt(cellXIndex)));
                values.put("cellY", Integer.valueOf(c.getInt(cellYIndex)));
                values.put("uri", c.getString(uriIndex));
                values.put("displayMode", Integer.valueOf(c.getInt(displayModeIndex)));
                rows[i] = values;
                i++;
            }
            db.beginTransaction();
            int total = 0;
            try {
                for (ContentValues contentValues : rows) {
                    if (db.insert(TAG_FAVORITES, null, contentValues) >= 0) {
                        total++;
                    } else {
                        return 0;
                    }
                }
                db.setTransactionSuccessful();
                return total;
            } finally {
                db.endTransaction();
            }
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            Log.d(LauncherProvider.LOG_TAG, "onUpgrade triggered");
            int version = oldVersion;
            if (version < 3) {
                db.beginTransaction();
                try {
                    db.execSQL("ALTER TABLE favorites ADD COLUMN appWidgetId INTEGER NOT NULL DEFAULT -1;");
                    db.setTransactionSuccessful();
                    version = 3;
                } catch (SQLException ex) {
                    Log.e(LauncherProvider.LOG_TAG, ex.getMessage(), ex);
                } finally {
                    db.endTransaction();
                }
                if (version == 3) {
                    convertWidgets(db);
                }
            }
            if (version < 4) {
                db.beginTransaction();
                try {
                    try {
                        db.execSQL("CREATE TABLE gestures (_id INTEGER PRIMARY KEY,title TEXT,intent TEXT,itemType INTEGER,iconType INTEGER,iconPackage TEXT,iconResource TEXT,icon BLOB);");
                        db.setTransactionSuccessful();
                        version = 4;
                        db.endTransaction();
                    } catch (SQLException ex2) {
                        Log.e(LauncherProvider.LOG_TAG, ex2.getMessage(), ex2);
                        db.endTransaction();
                    }
                } catch (Throwable th) {
                    db.endTransaction();
                    throw th;
                }
            }
            if (version != 8) {
                Log.w(LauncherProvider.LOG_TAG, "Destroying all old data.");
                db.execSQL("DROP TABLE IF EXISTS favorites");
                db.execSQL("DROP TABLE IF EXISTS gestures");
                db.execSQL("DROP TABLE IF EXISTS apps");
                onCreate(db);
            }
        }

        private void convertWidgets(SQLiteDatabase db) {
            int[] bindSources = {1000, 1002};
            ArrayList<ComponentName> bindTargets = new ArrayList<>();
            bindTargets.add(new ComponentName("com.android.alarmclock", "com.android.alarmclock.AnalogAppWidgetProvider"));
            bindTargets.add(new ComponentName("com.android.camera", "com.android.camera.PhotoAppWidgetProvider"));
            String selectWhere = LauncherProvider.buildOrWhereString(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, bindSources);
            Cursor c = null;
            boolean allocatedAppWidgets = false;
            db.beginTransaction();
            try {
                try {
                    c = db.query(TAG_FAVORITES, new String[]{"_id"}, selectWhere, null, null, null, null);
                    ContentValues values = new ContentValues();
                    while (c != null && c.moveToNext()) {
                        long favoriteId = c.getLong(0);
                        try {
                            int appWidgetId = this.mAppWidgetHost.allocateAppWidgetId();
                            Log.d(LauncherProvider.LOG_TAG, "allocated appWidgetId=" + appWidgetId + " for favoriteId=" + favoriteId);
                            values.clear();
                            values.put("appWidgetId", Integer.valueOf(appWidgetId));
                            values.put("spanX", (Integer) 2);
                            values.put("spanY", (Integer) 2);
                            String updateWhere = "_id=" + favoriteId;
                            db.update(TAG_FAVORITES, values, updateWhere, null);
                            allocatedAppWidgets = LauncherProvider.LOGD;
                        } catch (RuntimeException ex) {
                            Log.e(LauncherProvider.LOG_TAG, "Problem allocating appWidgetId", ex);
                        }
                    }
                    db.setTransactionSuccessful();
                    db.endTransaction();
                    if (c != null) {
                        c.close();
                    }
                } catch (SQLException ex2) {
                    Log.w(LauncherProvider.LOG_TAG, "Problem while allocating appWidgetIds for existing widgets", ex2);
                    db.endTransaction();
                    if (c != null) {
                        c.close();
                    }
                }
                if (allocatedAppWidgets) {
                    launchAppWidgetBinder(bindSources, bindTargets);
                }
            } catch (Throwable th) {
                db.endTransaction();
                if (c != null) {
                    c.close();
                }
                throw th;
            }
        }

        private void launchAppWidgetBinder(int[] bindSources, ArrayList<ComponentName> bindTargets) {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName("com.android.settings", "com.android.settings.LauncherAppWidgetBinder"));
            intent.setFlags(268435456);
            Bundle extras = new Bundle();
            extras.putIntArray(LauncherProvider.EXTRA_BIND_SOURCES, bindSources);
            extras.putParcelableArrayList(LauncherProvider.EXTRA_BIND_TARGETS, bindTargets);
            intent.putExtras(extras);
            this.mContext.startActivity(intent);
        }

        private int loadFavorites(SQLiteDatabase db) {
            Intent intent = new Intent("android.intent.action.MAIN", (Uri) null);
            intent.addCategory("android.intent.category.LAUNCHER");
            ContentValues values = new ContentValues();
            PackageManager packageManager = this.mContext.getPackageManager();
            int i = 0;
            try {
                XmlResourceParser parser = this.mContext.getResources().getXml(R.xml.default_workspace);
                AttributeSet attrs = Xml.asAttributeSet(parser);
                beginDocument(parser, TAG_FAVORITES);
                int depth = parser.getDepth();
                while (true) {
                    int type = parser.next();
                    if ((type == 3 && parser.getDepth() <= depth) || type == 1) {
                        break;
                    }
                    if (type == 2) {
                        boolean added = false;
                        String name = parser.getName();
                        TypedArray a = this.mContext.obtainStyledAttributes(attrs, R.styleable.Favorite);
                        values.clear();
                        values.put("container", (Integer) (-100));
                        values.put("screen", a.getString(R.styleable.Favorite_screen));
                        values.put("cellX", a.getString(R.styleable.Favorite_x));
                        values.put("cellY", a.getString(R.styleable.Favorite_y));
                        if (TAG_FAVORITE.equals(name)) {
                            added = addAppShortcut(db, values, a, packageManager, intent);
                        } else if (TAG_SEARCH.equals(name)) {
                            added = addSearchWidget(db, values);
                        } else if (TAG_CLOCK.equals(name)) {
                            added = addClockWidget(db, values);
                        } else if (TAG_SHORTCUT.equals(name)) {
                            added = addShortcut(db, values, a);
                        } else if (TAG_APPWIDGET.equals(name)) {
                            added = addAppWidget(db, values, a);
                        } else if (TAG_SAMSUNGAPPWIDGET.equals(name)) {
                            added = addSamsungAppWidget(db, values, a, packageManager);
                        }
                        if (added) {
                            i++;
                        }
                        a.recycle();
                    }
                }
            } catch (IOException e) {
                Log.w(LauncherProvider.LOG_TAG, "Got exception parsing favorites.", e);
            } catch (XmlPullParserException e2) {
                Log.w(LauncherProvider.LOG_TAG, "Got exception parsing favorites.", e2);
            }
            return i;
        }

        private int loadTopApps(SQLiteDatabase db) {
            ContentValues values = new ContentValues();
            PackageManager packageManager = this.mContext.getPackageManager();
            int i = 0;
            try {
                XmlResourceParser parser = this.mContext.getResources().getXml(R.xml.default_topapplication);
                AttributeSet attrs = Xml.asAttributeSet(parser);
                beginDocument(parser, TAG_TOPAPPS);
                int depth = parser.getDepth();
                while (true) {
                    int type = parser.next();
                    if ((type == 3 && parser.getDepth() <= depth) || type == 1) {
                        break;
                    }
                    if (type == 2) {
                        boolean added = false;
                        String name = parser.getName();
                        TypedArray a = this.mContext.obtainStyledAttributes(attrs, R.styleable.TopApp);
                        values.clear();
                        if (TAG_TOPAPP.equals(name)) {
                            added = addTopApp(db, values, a, packageManager, i);
                        }
                        if (added) {
                            i++;
                        }
                        a.recycle();
                        if (i >= 3) {
                            break;
                        }
                    }
                }
            } catch (IOException e) {
                Log.w(LauncherProvider.LOG_TAG, "Got exception parsing topapps.", e);
            } catch (XmlPullParserException e2) {
                Log.w(LauncherProvider.LOG_TAG, "Got exception parsing topapps.", e2);
            }
            return i;
        }

        private boolean addTopApp(SQLiteDatabase db, ContentValues values, TypedArray a, PackageManager packageManager, int index) {
            String packageName = a.getString(R.styleable.TopApp_packageName);
            String className = a.getString(R.styleable.TopApp_className);
            try {
                ComponentName cn = new ComponentName(packageName, className);
                packageManager.getActivityInfo(cn, 0);
                values.put("componentname", cn.flattenToString());
                values.put("top_number", Integer.valueOf(index));
                db.insert("apps", null, values);
                return LauncherProvider.LOGD;
            } catch (PackageManager.NameNotFoundException e) {
                Log.w(LauncherProvider.LOG_TAG, "Unable to add topapp: " + packageName + "/" + className, e);
                return false;
            }
        }

        private int loadMainApps(SQLiteDatabase db) {
            ContentValues values = new ContentValues();
            PackageManager packageManager = this.mContext.getPackageManager();
            int i = 0;
            try {
                XmlResourceParser parser = this.mContext.getResources().getXml(R.xml.default_mainapplication_order);
                AttributeSet attrs = Xml.asAttributeSet(parser);
                beginDocument(parser, TAG_MAINAPPS);
                int depth = parser.getDepth();
                while (true) {
                    int type = parser.next();
                    if ((type == 3 && parser.getDepth() <= depth) || type == 1) {
                        break;
                    }
                    if (type == 2) {
                        boolean added = false;
                        String name = parser.getName();
                        TypedArray a = this.mContext.obtainStyledAttributes(attrs, R.styleable.MainApp);
                        values.clear();
                        if (TAG_MAINAPP.equals(name)) {
                            added = addMainApp(db, values, a, packageManager, i);
                        }
                        if (added) {
                            i++;
                        }
                        a.recycle();
                    }
                }
            } catch (IOException e) {
                Log.w(LauncherProvider.LOG_TAG, "Got exception parsing mainapps.", e);
            } catch (XmlPullParserException e2) {
                Log.w(LauncherProvider.LOG_TAG, "Got exception parsing mainapps.", e2);
            }
            return i;
        }

        private boolean addMainApp(SQLiteDatabase db, ContentValues values, TypedArray a, PackageManager packageManager, int index) {
            String packageName = a.getString(R.styleable.MainApp_packageName);
            String className = a.getString(R.styleable.MainApp_className);
            int page = index / 16;
            int cell = index % 16;
            try {
                ComponentName cn = new ComponentName(packageName, className);
                packageManager.getActivityInfo(cn, 0);
                values.put("componentname", cn.flattenToString());
                values.put("page_number", Integer.valueOf(page));
                values.put("cell_number", Integer.valueOf(cell));
                db.insert("apps", null, values);
                return LauncherProvider.LOGD;
            } catch (PackageManager.NameNotFoundException e) {
                Log.w(LauncherProvider.LOG_TAG, "Unable to add mainapp: " + packageName + "/" + className, e);
                return false;
            }
        }

        private boolean addSamsungAppWidget(SQLiteDatabase db, ContentValues values, TypedArray a, PackageManager packageManager) {
            String packageName = a.getString(R.styleable.Favorite_packageName);
            String className = a.getString(R.styleable.Favorite_className);
            Intent intent = new Intent();
            try {
                ComponentName cn = new ComponentName(packageName, className);
                packageManager.getActivityInfo(cn, 0);
                intent.setComponent(cn);
                values.put(LauncherSettings.BaseLauncherColumns.INTENT, intent.toUri(0));
                values.put(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, (Integer) 5);
                Context c = this.mContext.createPackageContext(packageName, 3);
                int resWidth = c.getResources().getIdentifier("min_width", "string", packageName);
                int resHeight = c.getResources().getIdentifier("min_height", "string", packageName);
                DisplayMetrics metrics = new DisplayMetrics();
                WindowManager wm = (WindowManager) this.mContext.getSystemService("window");
                wm.getDefaultDisplay().getMetrics(metrics);
                int width = resWidth != 0 ? (int) (Integer.valueOf(c.getResources().getString(resWidth)).intValue() * metrics.density) : 0;
                int height = resHeight != 0 ? (int) (Integer.valueOf(c.getResources().getString(resHeight)).intValue() * metrics.density) : 0;
                Resources resources = this.mContext.getResources();
                int actualWidth = resources.getDimensionPixelSize(R.dimen.cell_width);
                int actualHeight = resources.getDimensionPixelSize(R.dimen.cell_height);
                int spanX = width % actualWidth != 0 ? (width / actualWidth) + 1 : width / actualWidth;
                int spanY = height % actualHeight != 0 ? (height / actualHeight) + 1 : height / actualHeight;
                if (spanX > 4) {
                    spanX = 4;
                }
                if (spanY > 4) {
                    spanY = 4;
                }
                values.put("spanX", Integer.valueOf(spanX));
                values.put("spanY", Integer.valueOf(spanY));
                db.insert(TAG_FAVORITES, null, values);
                return LauncherProvider.LOGD;
            } catch (PackageManager.NameNotFoundException e) {
                Log.w(LauncherProvider.LOG_TAG, "Unable to add samsungappwidget: " + packageName + "/" + className, e);
                return false;
            }
        }

        private boolean addAppWidget(SQLiteDatabase db, ContentValues values, TypedArray a) {
            String packageName = a.getString(R.styleable.Favorite_packageName);
            String className = a.getString(R.styleable.Favorite_className);
            if (packageName == null || className == null) {
                return false;
            }
            ComponentName cn = new ComponentName(packageName, className);
            boolean allocatedAppWidgets = false;
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this.mContext);
            try {
                int appWidgetId = this.mAppWidgetHost.allocateAppWidgetId();
                values.put(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, (Integer) 4);
                values.put("spanX", a.getString(R.styleable.Favorite_spanX));
                values.put("spanY", a.getString(R.styleable.Favorite_spanY));
                values.put("appWidgetId", Integer.valueOf(appWidgetId));
                db.insert(TAG_FAVORITES, null, values);
                allocatedAppWidgets = LauncherProvider.LOGD;
                LauncherProvider.bindAppWidgetId(appWidgetManager, appWidgetId, cn);
            } catch (RuntimeException ex) {
                Log.e(LauncherProvider.LOG_TAG, "Problem allocating appWidgetId", ex);
            }
            return allocatedAppWidgets;
        }

        private boolean addAppShortcut(SQLiteDatabase db, ContentValues values, TypedArray a, PackageManager packageManager, Intent intent) {
            String packageName = a.getString(R.styleable.Favorite_packageName);
            String className = a.getString(R.styleable.Favorite_className);
            try {
                ComponentName cn = new ComponentName(packageName, className);
                ActivityInfo info = packageManager.getActivityInfo(cn, 0);
                intent.setComponent(cn);
                intent.setFlags(270532608);
                values.put(LauncherSettings.BaseLauncherColumns.INTENT, intent.toUri(0));
                values.put(LauncherSettings.BaseLauncherColumns.TITLE, info.loadLabel(packageManager).toString());
                values.put(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, (Integer) 0);
                values.put("spanX", (Integer) 1);
                values.put("spanY", (Integer) 1);
                db.insert(TAG_FAVORITES, null, values);
                return LauncherProvider.LOGD;
            } catch (PackageManager.NameNotFoundException e) {
                SharedPreferences prefs = this.mContext.getSharedPreferences(OpenWizardSettings.PREF_NAME, Context.MODE_PRIVATE);
                boolean showDeadApps = prefs.getBoolean(OpenWizardSettings.KEY_FLAG_SHOW_DEAD_APPS, false);
                if (showDeadApps && packageName != null) {
                    ComponentName cn = new ComponentName(packageName, className != null ? className : "");
                    intent.setComponent(cn);
                    intent.setFlags(270532608);
                    values.put(LauncherSettings.BaseLauncherColumns.INTENT, intent.toUri(0));
                    values.put(LauncherSettings.BaseLauncherColumns.TITLE, packageName);
                    values.put(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, (Integer) 0);
                    values.put("spanX", (Integer) 1);
                    values.put("spanY", (Integer) 1);
                    db.insert(TAG_FAVORITES, null, values);
                    return true;
                }
                Log.w(LauncherProvider.LOG_TAG, "Unable to add favorite: " + packageName + "/" + className, e);
                return false;
            }
        }

        private boolean addShortcut(SQLiteDatabase db, ContentValues values, TypedArray a) {
            Resources r = this.mContext.getResources();
            int iconResId = a.getResourceId(R.styleable.Favorite_icon, 0);
            int titleResId = a.getResourceId(R.styleable.Favorite_title, 0);
            String uri = null;
            try {
                uri = a.getString(R.styleable.Favorite_uri);
                Intent intent = Intent.parseUri(uri, 0);
                if (iconResId == 0 || titleResId == 0) {
                    Log.w("TwLauncherLoaders", "Shortcut is missing title or icon resource ID");
                    return false;
                }
                intent.setFlags(268435456);
                values.put(LauncherSettings.BaseLauncherColumns.INTENT, intent.toUri(0));
                values.put(LauncherSettings.BaseLauncherColumns.TITLE, r.getString(titleResId));
                values.put(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, (Integer) 1);
                values.put("spanX", (Integer) 1);
                values.put("spanY", (Integer) 1);
                values.put(LauncherSettings.BaseLauncherColumns.ICON_TYPE, (Integer) 0);
                values.put(LauncherSettings.BaseLauncherColumns.ICON_PACKAGE, this.mContext.getPackageName());
                values.put(LauncherSettings.BaseLauncherColumns.ICON_RESOURCE, this.mContext.getResources().getResourceName(iconResId));
                db.insert(TAG_FAVORITES, null, values);
                return LauncherProvider.LOGD;
            } catch (URISyntaxException e) {
                Log.w("TwLauncherLoaders", "Shortcut has malformed uri: " + uri);
                return false;
            }
        }

        private boolean addSearchWidget(SQLiteDatabase db, ContentValues values) {
            values.put(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, (Integer) 1001);
            values.put("spanX", (Integer) 4);
            values.put("spanY", (Integer) 1);
            db.insert(TAG_FAVORITES, null, values);
            return LauncherProvider.LOGD;
        }

        private boolean addClockWidget(SQLiteDatabase db, ContentValues values) {
            int[] bindSources = {1000};
            ArrayList<ComponentName> bindTargets = new ArrayList<>();
            bindTargets.add(new ComponentName("com.android.alarmclock", "com.android.alarmclock.AnalogAppWidgetProvider"));
            boolean allocatedAppWidgets = false;
            try {
                int appWidgetId = this.mAppWidgetHost.allocateAppWidgetId();
                values.put(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, (Integer) 1000);
                values.put("spanX", (Integer) 2);
                values.put("spanY", (Integer) 2);
                values.put("appWidgetId", Integer.valueOf(appWidgetId));
                db.insert(TAG_FAVORITES, null, values);
                allocatedAppWidgets = LauncherProvider.LOGD;
            } catch (RuntimeException ex) {
                Log.e(LauncherProvider.LOG_TAG, "Problem allocating appWidgetId", ex);
            }
            if (allocatedAppWidgets) {
                launchAppWidgetBinder(bindSources, bindTargets);
            }
            return allocatedAppWidgets;
        }

        private boolean loadCustomerFavorites(SQLiteDatabase db) {
            this.mCustomer = LauncherCustomer.getInstance("others.xml", 1);
            int count = this.mCustomer.getCustomerCount();
            if (count <= 0) {
                return false;
            }
            Intent intent = new Intent("android.intent.action.MAIN", (Uri) null);
            intent.addCategory("android.intent.category.LAUNCHER");
            ContentValues values = new ContentValues();
            PackageManager packageManager = this.mContext.getPackageManager();
            for (int i = 0; i < count; i++) {
                String[] favoritesInfo = new String[8];
                this.mCustomer.getCustomerFavoriteInfo(i, favoritesInfo);
                values.clear();
                values.put("container", (Integer) (-100));
                values.put("screen", favoritesInfo[3]);
                values.put("cellX", favoritesInfo[4]);
                values.put("cellY", favoritesInfo[5]);
                if (TAG_FAVORITE.equals(favoritesInfo[0])) {
                    addCSCShortcut(db, values, favoritesInfo[1], favoritesInfo[2], packageManager, intent);
                } else if (TAG_SEARCH.equals(favoritesInfo[0])) {
                    addSearchWidget(db, values);
                } else if (TAG_CLOCK.equals(favoritesInfo[0])) {
                    addClockWidget(db, values);
                } else if (TAG_APPWIDGET.equals(favoritesInfo[0])) {
                    addCSCAppWidget(db, values, favoritesInfo);
                } else if (TAG_SAMSUNGAPPWIDGET.equals(favoritesInfo[0])) {
                    addCSCSamsungAppWidget(db, values, favoritesInfo, packageManager);
                }
            }
            return LauncherProvider.LOGD;
        }

        private boolean addCSCSamsungAppWidget(SQLiteDatabase db, ContentValues values, String[] favoritesInfo, PackageManager packageManager) {
            String packageName = favoritesInfo[1];
            String className = favoritesInfo[2];
            Intent intent = new Intent();
            try {
                ComponentName cn = new ComponentName(packageName, className);
                packageManager.getActivityInfo(cn, 0);
                intent.setComponent(cn);
                values.put(LauncherSettings.BaseLauncherColumns.INTENT, intent.toUri(0));
                values.put(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, (Integer) 5);
                Context c = this.mContext.createPackageContext(packageName, 3);
                int resWidth = c.getResources().getIdentifier("min_width", "string", packageName);
                int resHeight = c.getResources().getIdentifier("min_height", "string", packageName);
                DisplayMetrics metrics = new DisplayMetrics();
                WindowManager wm = (WindowManager) this.mContext.getSystemService("window");
                wm.getDefaultDisplay().getMetrics(metrics);
                int width = resWidth != 0 ? (int) (Integer.valueOf(c.getResources().getString(resWidth)).intValue() * metrics.density) : 0;
                int height = resHeight != 0 ? (int) (Integer.valueOf(c.getResources().getString(resHeight)).intValue() * metrics.density) : 0;
                Resources resources = this.mContext.getResources();
                int actualWidth = resources.getDimensionPixelSize(R.dimen.cell_width);
                int actualHeight = resources.getDimensionPixelSize(R.dimen.cell_height);
                int spanX = width % actualWidth != 0 ? (width / actualWidth) + 1 : width / actualWidth;
                int spanY = height % actualHeight != 0 ? (height / actualHeight) + 1 : height / actualHeight;
                if (spanX > 4) {
                    spanX = 4;
                }
                if (spanY > 4) {
                    spanY = 4;
                }
                values.put("spanX", Integer.valueOf(spanX));
                values.put("spanY", Integer.valueOf(spanY));
                db.insert(TAG_FAVORITES, null, values);
                return LauncherProvider.LOGD;
            } catch (PackageManager.NameNotFoundException e) {
                Log.w(LauncherProvider.LOG_TAG, "(CSC)Unable to add samsungappwidget: " + packageName + "/" + className, e);
                return false;
            }
        }

        private boolean addCSCAppWidget(SQLiteDatabase db, ContentValues values, String[] favoritesInfo) {
            String packageName = favoritesInfo[1];
            String className = favoritesInfo[2];
            if (packageName == null || className == null) {
                return false;
            }
            ComponentName cn = new ComponentName(packageName, className);
            boolean allocatedAppWidgets = false;
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this.mContext);
            try {
                int appWidgetId = this.mAppWidgetHost.allocateAppWidgetId();
                values.put(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, (Integer) 4);
                values.put("spanX", favoritesInfo[6]);
                values.put("spanY", favoritesInfo[7]);
                values.put("appWidgetId", Integer.valueOf(appWidgetId));
                db.insert(TAG_FAVORITES, null, values);
                allocatedAppWidgets = LauncherProvider.LOGD;
                LauncherProvider.bindAppWidgetId(appWidgetManager, appWidgetId, cn);
            } catch (RuntimeException ex) {
                Log.e(LauncherProvider.LOG_TAG, "(CSC)Problem allocating appWidgetId", ex);
            }
            return allocatedAppWidgets;
        }

        private boolean addCSCShortcut(SQLiteDatabase db, ContentValues values, String pname, String cname, PackageManager packageManager, Intent intent) {
            try {
                ComponentName cn = new ComponentName(pname, cname);
                ActivityInfo info = packageManager.getActivityInfo(cn, 0);
                intent.setComponent(cn);
                intent.setFlags(270532608);
                values.put(LauncherSettings.BaseLauncherColumns.INTENT, intent.toURI());
                values.put(LauncherSettings.BaseLauncherColumns.TITLE, info.loadLabel(packageManager).toString());
                values.put(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, (Integer) 0);
                values.put("spanX", (Integer) 1);
                values.put("spanY", (Integer) 1);
                db.insert(TAG_FAVORITES, null, values);
                return LauncherProvider.LOGD;
            } catch (PackageManager.NameNotFoundException e) {
                SharedPreferences prefs = this.mContext.getSharedPreferences(OpenWizardSettings.PREF_NAME, Context.MODE_PRIVATE);
                boolean showDeadApps = prefs.getBoolean(OpenWizardSettings.KEY_FLAG_SHOW_DEAD_APPS, false);
                if (showDeadApps && pname != null) {
                    ComponentName cn = new ComponentName(pname, cname != null ? cname : "");
                    intent.setComponent(cn);
                    intent.setFlags(270532608);
                    values.put(LauncherSettings.BaseLauncherColumns.INTENT, intent.toURI());
                    values.put(LauncherSettings.BaseLauncherColumns.TITLE, pname);
                    values.put(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, (Integer) 0);
                    values.put("spanX", (Integer) 1);
                    values.put("spanY", (Integer) 1);
                    db.insert(TAG_FAVORITES, null, values);
                    return true;
                }
                Log.w(LauncherProvider.LOG_TAG, "(CSC)Unable to add favorite: " + pname + "/" + cname, e);
                return false;
            }
        }
    }

    static String buildOrWhereString(String column, int[] values) {
        StringBuilder selectWhere = new StringBuilder();
        for (int i = values.length - 1; i >= 0; i--) {
            selectWhere.append(column).append("=").append(values[i]);
            if (i > 0) {
                selectWhere.append(" OR ");
            }
        }
        return selectWhere.toString();
    }

    static class SqlArguments {
        public final String[] args;
        public final String table;
        public final String where;

        SqlArguments(Uri url, String where, String[] args) {
            if (url.getPathSegments().size() == 1) {
                this.table = url.getPathSegments().get(0);
                this.where = where;
                this.args = args;
            } else {
                if (url.getPathSegments().size() != 2) {
                    throw new IllegalArgumentException("Invalid URI: " + url);
                }
                if (!TextUtils.isEmpty(where)) {
                    throw new UnsupportedOperationException("WHERE clause not supported: " + url);
                }
                this.table = url.getPathSegments().get(0);
                this.where = "_id=" + ContentUris.parseId(url);
                this.args = null;
            }
        }

        SqlArguments(Uri url) {
            if (url.getPathSegments().size() == 1) {
                this.table = url.getPathSegments().get(0);
                this.where = null;
                this.args = null;
                return;
            }
            throw new IllegalArgumentException("Invalid URI: " + url);
        }
    }
}
