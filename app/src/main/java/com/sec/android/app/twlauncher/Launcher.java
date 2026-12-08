package com.sec.android.app.twlauncher;

import android.app.ActivityGroup;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.SearchManager;
import android.app.WallpaperInfo;
import android.app.WallpaperManager;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.IPackageDeleteObserver;
import android.content.pm.LabeledIntent;
import android.content.pm.PackageItemInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.database.Cursor;
import android.database.sqlite.SQLiteException;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.MessageQueue;
import android.os.Parcelable;
import android.os.Power;
import android.os.PowerManager;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.Selection;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.method.TextKeyListener;
import android.util.Log;
import android.util.SparseArray;
import android.view.Display;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.android.internal.telephony.ITelephony;
import com.android.internal.telephony.gsm.stk.StkEventDownload;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes.dex */
public final class Launcher extends ActivityGroup implements View.OnClickListener, View.OnLongClickListener {
    private static final String ADB_ENABLED = "adb_enabled";
    private static final int ADDWIDGET_APPWIDGET = 2;
    private static final int ADDWIDGET_NONE = 0;
    private static final int ADDWIDGET_SAMSUNGWIDGET = 3;
    private static final int ADDWIDGET_SEARCH = 1;
    static final int APPWIDGET_HOST_ID = 1024;
    public static final String BADGE_APPS_CLASS = "class";
    public static final String BADGE_APPS_COUNT = "badgecount";
    public static final String BADGE_APPS_PACKAGE = "package";
    public static final String BADGE_AUTHORITY = "com.sec.badge";
    public static final String BADGE_TABLE_APPS = "apps";
    private static final boolean DEBUG_USER_INTERFACE = false;
    static final int DEFAULT_SCREEN = 0;
    private static final int DIALOG_CREATE_SHORTCUT = 1;
    static final int DIALOG_DELETE_APPLICATION = 4;
    static final int DIALOG_DELETE_HOMESCREENEDIT = 7;
    static final int DIALOG_DISCARD_HOMESCREENEDIT = 6;
    static final int DIALOG_DISCARD_MENUEDIT = 5;
    static final int DIALOG_RENAME_FOLDER = 2;
    static final int DIALOG_SAMSUNG_WIDGET = 3;
    static final String EXTRA_CUSTOM_WIDGET = "custom_widget";
    static final String EXTRA_SHORTCUT_DUPLICATE = "duplicate";
    public static final String EXTRA_WIDGET_ADD = "widgetInstall";
    public static final String EXTRA_WIDGET_CLASS = "className";
    public static final String EXTRA_WIDGET_PACKAGE = "packageName";
    public static final int FAILED = 0;
    private static final String INTENT_ACTION_MULTI_CSC_CLEAR = "android.intent.action.MULTI_CSC_CLEAR";
    static final boolean LOGD = false;
    static final String LOG_TAG = "Launcher";
    private static final int MENU_ADD = 2;
    private static final int MENU_DISCARD = 12;
    private static final int MENU_EDIT = 6;
    private static final int MENU_GRIDVIEW = 10;
    private static final int MENU_GROUP_ADD = 1;
    private static final int MENU_GROUP_DEFAULT = 0;
    private static final int MENU_GROUP_DEFAULT_MENU = 2;
    private static final int MENU_GROUP_EDIT_MENU = 4;
    private static final int MENU_GROUP_HOMESCREEN_EDIT_MENU = 5;
    private static final int MENU_GROUP_LIST_MENU = 3;
    private static final int MENU_HE_DISCARD = 14;
    private static final int MENU_HE_SAVE = 13;
    private static final int MENU_LISTVIEW = 9;
    private static final int MENU_MENUEDIT = 8;
    private static final int MENU_NOTIFICATIONS = 5;
    private static final int MENU_SAVE = 11;
    private static final int MENU_SEARCH = 4;
    private static final int MENU_SETTINGS = 7;
    private static final int MENU_WALLPAPER_SETTINGS = 3;
    private static final String MTP_USB_CONDITIONS_MET = "mtp_usb_conditions_met";
    private static final String MTP_USB_CONNECTION_STATUS = "mtp_usb_connection_status";
    static final int NUMBER_CELLS_X = 4;
    static final int NUMBER_CELLS_Y = 4;
    private static final String PREFERENCES = "launcher.preferences";
    private static final String PREFERENCES_CURRENTSCREEN = "currentscreen";
    private static final String PREFERENCES_LAUNCHER = "launcher";
    private static final String PREFERENCES_MENUMODE = "menu";
    private static final String PREFERENCES_SCREENCOUNT = "screencount";
    private static final boolean PROFILE_ROTATE = false;
    private static final boolean PROFILE_STARTUP = false;
    private static final int REQUEST_CREATE_APPWIDGET = 5;
    private static final int REQUEST_CREATE_LIVE_FOLDER = 4;
    private static final int REQUEST_CREATE_SHORTCUT = 1;
    private static final int REQUEST_PICK_APPLICATION = 6;
    private static final int REQUEST_PICK_APPWIDGET = 9;
    private static final int REQUEST_PICK_LIVE_FOLDER = 8;
    private static final int REQUEST_PICK_SHORTCUT = 7;
    public static final int REQUEST_PICK_CSC_FILE = 2001;
    private static final String RUNTIME_STATE_ALL_APPS_FOLDER = "launcher.all_apps_folder";
    private static final String RUNTIME_STATE_CURRENT_SCREEN = "launcher.current_screen";
    private static final String RUNTIME_STATE_PENDING_ADD_CELL_X = "launcher.add_cellX";
    private static final String RUNTIME_STATE_PENDING_ADD_CELL_Y = "launcher.add_cellY";
    private static final String RUNTIME_STATE_PENDING_ADD_COUNT_X = "launcher.add_countX";
    private static final String RUNTIME_STATE_PENDING_ADD_COUNT_Y = "launcher.add_countY";
    private static final String RUNTIME_STATE_PENDING_ADD_OCCUPIED_CELLS = "launcher.add_occupied_cells";
    private static final String RUNTIME_STATE_PENDING_ADD_SCREEN = "launcher.add_screen";
    private static final String RUNTIME_STATE_PENDING_ADD_SPAN_X = "launcher.add_spanX";
    private static final String RUNTIME_STATE_PENDING_ADD_SPAN_Y = "launcher.add_spanY";
    private static final String RUNTIME_STATE_PENDING_FOLDER_RENAME = "launcher.rename_folder";
    private static final String RUNTIME_STATE_PENDING_FOLDER_RENAME_ID = "launcher.rename_folder_id";
    private static final String RUNTIME_STATE_USER_FOLDERS = "launcher.user_folder";
    static final int SCREEN_COUNT = 7;
    static final String SEARCH_WIDGET = "search_widget";
    public static final int SUCCEEDED = 1;
    static final String SamsungAppWidgetPackageName = "com.sec.android.widgetapp";
    private static final String USB_SETTING_MODE = "usb_setting_mode";
    static final int WALLPAPER_SCREENS_SPAN = 2;
    static final String apollo_model_name = "GT-I5800";
    static final String aries_model_name = "GT-I9000";
    private final String ACTION_APP_MORECONTENTS;
    private final int APP_CALLER_HOME;
    private final String EXT_KEY_APP_CALLER;
    private boolean MenuManagerBackKeyDownInfo;
    private final int UNINSTALL_COMPLETE;
    private CellLayout.CellInfo mAddItemCellInfo;
    private int mAddWidgetType;
    private AppShortcutZone mAppShortcutZone;
    private LauncherAppWidgetHost mAppWidgetHost;
    private AppWidgetProviderInfo mAppWidgetInfo;
    private AppWidgetManager mAppWidgetManager;
    private final BroadcastReceiver mApplicationsReceiver;
    private final ContentObserver mBadgeObserver;
    private Runnable mBindSamsungAppWidgetExternal;
    private DesktopBinder mBinder;
    int[] mBlankScreen;
    private final int[] mCellCoordinates;
    private final BroadcastReceiver mCloseSystemDialogsReceiver;
    private SpannableStringBuilder mDefaultKeySsb;
    private boolean mDesktopLocked;
    private boolean mDestroyed;
    private DragLayer mDragLayer;
    private ExecutorService mExec;
    private FolderInfo mFolderInfo;
    private Handler mHandler;
    HomeScreenEdit mHomeScreenEdit;
    private LayoutInflater mInflater;
    private boolean mIsActive;
    private boolean mIsChangedBadge;
    private boolean mIsNewIntent;
    private boolean mIsScreenOff;
    private LauncherAppWidgetInfo mLauncherAppWidgetInfo;
    private boolean mLocaleChanged;
    private final BroadcastReceiver mMediaScannerReceiver;
    private CellLayout.CellInfo mMenuAddInfo;
    private MenuDrawer mMenuDrawer;
    private MenuManager mMenuManager;
    private final ContentObserver mObserver;
    private int mParam;
    private SharedPreferences mPrefs;
    private final BroadcastReceiver mReceiver;
    private int mResOrientation;
    private boolean mRestoring;
    private Runnable mRunBadgeChanged;
    private SamsungAppWidgetInfo mSamsungWidgetInfo;
    private SamsungWidgetPackageManager mSamsungWidgetPackageManager;
    private Bundle mSavedInstanceState;
    private Bundle mSavedState;
    private int[] mSpans;
    private Toast mToast;
    private String mUninstallPackageName;
    private boolean mWaitingForResult;
    private Widget mWidget;
    private int mWidgetId;
    private final ContentObserver mWidgetObserver;
    private WidgetPreview mWidgetPreview;
    private Workspace mWorkspace;
    static int DEFAULT_SCREEN_COUNT = 7;
    private static final LauncherModel sModel = new LauncherModel();
    private static final Object sLock = new Object();
    private static int sScreen = 0;

    public Launcher() {
        super(false);
        this.mApplicationsReceiver = new ApplicationsIntentReceiver();
        this.mCloseSystemDialogsReceiver = new CloseSystemDialogsIntentReceiver();
        this.mObserver = new FavoritesChangeObserver();
        this.mWidgetObserver = new AppWidgetResetObserver();
        this.mBadgeObserver = new BadgeChangeObserver();
        this.mCellCoordinates = new int[2];
        this.mDesktopLocked = true;
        this.MenuManagerBackKeyDownInfo = false;
        this.mDefaultKeySsb = null;
        this.ACTION_APP_MORECONTENTS = "com.sec.android.app.morewidget.action.APP_MORECONTENTS";
        this.EXT_KEY_APP_CALLER = "KEY_APP_CALLER";
        this.APP_CALLER_HOME = 1;
        this.mReceiver = new BroadcastReceiver() { // from class: com.sec.android.app.twlauncher.Launcher.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if ("android.intent.action.SCREEN_OFF".equals(action)) {
                    Log.i(Launcher.LOG_TAG, "ACTION_SCREEN_OFF");
                    Launcher.this.mIsScreenOff = true;
                    return;
                }
                if ("android.intent.action.USER_PRESENT".equals(action)) {
                    Log.i(Launcher.LOG_TAG, "ACTION_USER_PRESENT");
                    Launcher.this.updateWallpaperVisiblity();
                    if (!Launcher.this.mIsActive) {
                        Launcher.this.mIsScreenOff = false;
                        return;
                    }
                    return;
                }
                if (Launcher.INTENT_ACTION_MULTI_CSC_CLEAR.equals(action)) {
                    boolean ret = Launcher.this.deleteDatabase("launcher.db");
                    Log.i(Launcher.LOG_TAG, "deleted a database file = " + ret);
                }
            }
        };
        this.mMediaScannerReceiver = new BroadcastReceiver() { // from class: com.sec.android.app.twlauncher.Launcher.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if ("android.intent.action.MEDIA_SCANNER_FINISHED".equals(action)) {
                    Log.e("MTP-LAUNCHER", "media scanning finished");
                    Settings.System.putInt(context.getContentResolver(), "media_scanning_finished", 1);
                    Launcher.this.launchMtpApp(context);
                }
            }
        };
        this.UNINSTALL_COMPLETE = 1;
        this.mHandler = new Handler() { // from class: com.sec.android.app.twlauncher.Launcher.8
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case 1:
                        if (msg.arg1 == 1) {
                            Log.w(Launcher.LOG_TAG, "uninstall succeeded");
                        } else {
                            Log.w(Launcher.LOG_TAG, "uninstall failed");
                        }
                        Launcher.this.mMenuManager.unlock();
                        break;
                }
            }
        };
        this.mBindSamsungAppWidgetExternal = new Runnable() { // from class: com.sec.android.app.twlauncher.Launcher.9
            @Override // java.lang.Runnable
            public void run() {
                if (Launcher.this.checkSamsungAppWidgetExternal()) {
                    if (Launcher.this.mDesktopLocked) {
                        Launcher.this.mHandler.postDelayed(this, 300L);
                    } else {
                        Launcher.this.bindSamsungAppWidgetExternal();
                    }
                }
            }
        };
        this.mAddWidgetType = 0;
        this.mWidgetId = -1;
        this.mLauncherAppWidgetInfo = null;
        this.mAppWidgetInfo = null;
        this.mSpans = new int[2];
        this.mSamsungWidgetInfo = null;
        this.mWidget = null;
        this.mBlankScreen = new int[2];
        this.mRunBadgeChanged = new Runnable() { // from class: com.sec.android.app.twlauncher.Launcher.10
            @Override // java.lang.Runnable
            public void run() {
                Launcher.this.onBadgeChanged();
            }
        };
    }

    @Override // android.app.ActivityGroup, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (SystemProperties.get("ro.hardware").equals(apollo_model_name)) {
            DEFAULT_SCREEN_COUNT = 3;
        }
        this.mInflater = getLayoutInflater();
        this.mPrefs = getSharedPreferences(PREFERENCES_LAUNCHER, 0);
        this.mAppWidgetManager = AppWidgetManager.getInstance(this);
        this.mAppWidgetHost = new LauncherAppWidgetHost(this, APPWIDGET_HOST_ID);
        this.mAppWidgetHost.startListening();
        this.mResOrientation = getResources().getConfiguration().orientation;
        checkForLocaleChange();
        this.mSamsungWidgetPackageManager = SamsungWidgetPackageManager.getInstance(this);
        this.mSamsungWidgetPackageManager.start(this, this.mLocaleChanged);
        setWallpaperDimension();
        setContentView(R.layout.launcher);
        setupViews();
        registerIntentReceivers();
        registerContentObservers();
        this.mSavedState = savedInstanceState;
        restoreState(this.mSavedState);
        if (!this.mRestoring) {
            startLoaders();
        }
        this.mDefaultKeySsb = new SpannableStringBuilder();
        Selection.setSelection(this.mDefaultKeySsb, 0);
        saveScreenInfo();
    }



    private void checkForLocaleChange() {
        LocaleConfiguration localeConfiguration = new LocaleConfiguration();
        readConfiguration(this, localeConfiguration);
        Configuration configuration = getResources().getConfiguration();
        String previousLocale = localeConfiguration.locale;
        String locale = configuration.locale.toString();
        int previousMcc = localeConfiguration.mcc;
        int mcc = configuration.mcc;
        int previousMnc = localeConfiguration.mnc;
        int mnc = configuration.mnc;
        this.mLocaleChanged = (locale.equals(previousLocale) && mcc == previousMcc && mnc == previousMnc) ? false : true;
        if (this.mLocaleChanged) {
            localeConfiguration.locale = locale;
            localeConfiguration.mcc = mcc;
            localeConfiguration.mnc = mnc;
            writeConfiguration(this, localeConfiguration);
        }
    }

    private static class LocaleConfiguration {
        public String locale;
        public int mcc;
        public int mnc;

        LocaleConfiguration() {
            this.mcc = -1;
            this.mnc = -1;
        }
    }

    private static void readConfiguration(Context context, LocaleConfiguration configuration) {
        DataInputStream in = null;
        try {
            in = new DataInputStream(context.openFileInput(PREFERENCES));
            configuration.locale = in.readUTF();
            configuration.mcc = in.readInt();
            configuration.mnc = in.readInt();
        } catch (IOException e) {
            // Ignore
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    // Ignore
                }
            }
        }
    }

    private static void writeConfiguration(Context context, LocaleConfiguration configuration) {
        DataOutputStream out = null;
        try {
            out = new DataOutputStream(context.openFileOutput(PREFERENCES, 0));
            out.writeUTF(configuration.locale);
            out.writeInt(configuration.mcc);
            out.writeInt(configuration.mnc);
            out.flush();
        } catch (IOException e) {
            // Ignore
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    // Ignore
                }
            }
        }
    }

    static int getScreen() {
        int i;
        synchronized (sLock) {
            i = sScreen;
        }
        return i;
    }

    static void setScreen(int screen) {
        synchronized (sLock) {
            sScreen = screen;
        }
    }

    private void startLoaders() {
        this.mAppShortcutZone.loadApplications();
        boolean loadApplications = sModel.loadApplications(true, this, this.mLocaleChanged);
        sModel.loadUserItems(!this.mLocaleChanged, this, this.mLocaleChanged, loadApplications);
        this.mRestoring = false;
    }

    private void setWallpaperDimension() {
        WallpaperManager wpm = (WallpaperManager) getSystemService(Context.WALLPAPER_SERVICE);
        Display display = getWindowManager().getDefaultDisplay();
        boolean isPortrait = display.getWidth() < display.getHeight();
        int width = isPortrait ? display.getWidth() : display.getHeight();
        int height = isPortrait ? display.getHeight() : display.getWidth();
        wpm.suggestDesiredDimensions(width * 2, height);
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        int appWidgetId;
        this.mWaitingForResult = false;
        if (resultCode == -1 && this.mAddItemCellInfo != null) {
            if (this.mAddItemCellInfo.screen != this.mWorkspace.getCurrentScreen()) {
                this.mAddItemCellInfo = this.mWorkspace.findAllVacantCellsFromModel();
            }
            switch (requestCode) {
                case 1:
                    completeAddShortcut(data, this.mAddItemCellInfo, !this.mDesktopLocked);
                    break;
                case 4:
                    completeAddLiveFolder(data, this.mAddItemCellInfo, !this.mDesktopLocked);
                    break;
                case 5:
                    completeAddAppWidget(data, this.mAddItemCellInfo, !this.mDesktopLocked);
                    break;
                case 6:
                    completeAddApplication(this, data, this.mAddItemCellInfo, !this.mDesktopLocked);
                    break;
                case 7:
                    processShortcut(data, 6, 1);
                    break;
                case 8:
                    addLiveFolder(data);
                    break;
                case 9:
                    addAppWidget(data);
                    break;
            }
            return;
        }
        if ((requestCode == 9 || requestCode == 5) && resultCode == 0 && data != null && (appWidgetId = data.getIntExtra("appWidgetId", -1)) != -1) {
            this.mAppWidgetHost.deleteAppWidgetId(appWidgetId);
        }
        if (requestCode == REQUEST_PICK_CSC_FILE && resultCode == RESULT_OK && data != null) {
            android.net.Uri uri = data.getData();
            if (uri != null) {
                OpenWizardSettings.importCscFromUri(this, uri);
            }
        }
    }

    @Override // android.app.ActivityGroup, android.app.Activity
    protected void onResume() {
        super.onResume();
        Log.d(LOG_TAG, "launcher is resumed");
        stopSearch();
        updateWallpaperVisiblity();
        this.mIsActive = true;
        this.mExec = Executors.newSingleThreadExecutor();
        if (this.mRestoring) {
            startLoaders();
        } else if (this.mIsChangedBadge) {
            this.mHandler.removeCallbacks(this.mRunBadgeChanged);
            this.mHandler.post(this.mRunBadgeChanged);
        }
        if (SystemProperties.getBoolean("gsm.sim.screenEvent", false)) {
            StkEventDownload stkEventIdleScreen = new StkEventDownload(5);
            Intent intent = new Intent("android.intent.action.stk.event");
            intent.putExtra("STK EVENT", (Parcelable) stkEventIdleScreen);
            sendBroadcast(intent);
            Log.i(LOG_TAG, "onResume intent!!!!!!!!!!!!!!! = " + intent);
        }
        this.mMenuManager.resume();
        if (this.mIsNewIntent) {
            this.mWorkspace.resumeScreen(sScreen);
        } else {
            this.mWorkspace.resume(sScreen);
            this.mWorkspace.resumeScreen(sScreen);
        }
        this.mIsNewIntent = false;
        launchMtpApp(this);
        this.mHandler.post(this.mBindSamsungAppWidgetExternal);
        if (this.mIsScreenOff) {
            this.mIsScreenOff = false;
        } else {
            this.mHandler.postDelayed(new Runnable() { // from class: com.sec.android.app.twlauncher.Launcher.3
                @Override // java.lang.Runnable
                public void run() {
                    Launcher.this.updateWallpaperVisiblity();
                }
            }, 1000L);
        }
    }

    public void launchMtpApp(Context context) {
        ContentResolver cr = context.getContentResolver();
        if (Settings.System.getInt(cr, "media_scanning_finished", 0) == 0) {
            Log.e("MTP-LAUNCHER", "media scanning not yet finished. ");
            return;
        }
        boolean isMtpSelected = false;
        Intent batteryStatus = registerReceiverCompat(context, null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED), true);
        int plugType = batteryStatus != null ? batteryStatus.getIntExtra(android.os.BatteryManager.EXTRA_PLUGGED, -1) : 0;
        if (plugType == 2) {
            Settings.System.putInt(cr, MTP_USB_CONNECTION_STATUS, 1);
        } else {
            Settings.System.putInt(cr, MTP_USB_CONNECTION_STATUS, 0);
        }
        if (Settings.System.getInt(cr, MTP_USB_CONDITIONS_MET, 0) != 1) {
            boolean isUsbConncted = Settings.System.getInt(cr, MTP_USB_CONNECTION_STATUS, 0) == 1;
            boolean isAskOnConnectionMTPMode = Settings.System.getInt(cr, "media_player_mode", 0) == 1 || Settings.System.getInt(cr, "media_player_mode", 0) == 2;
            if ((Settings.Secure.getInt(cr, USB_SETTING_MODE, 0) == 1 || Settings.Secure.getInt(cr, USB_SETTING_MODE, 0) == 0) && Settings.Secure.getInt(cr, ADB_ENABLED, 0) == 0) {
                isMtpSelected = true;
            }
            if (isAskOnConnectionMTPMode || (isMtpSelected && isUsbConncted)) {
                Intent intent = new Intent();
                intent.setClassName("com.android.MtpApplication", "com.android.MtpApplication.MtpApplication");
                startActivity(intent);
            }
        }
    }

    @Override // android.app.ActivityGroup, android.app.Activity
    protected void onPause() {
        super.onPause();
        Log.d(LOG_TAG, "launcher is paused");
        this.mHandler.removeCallbacks(this.mBindSamsungAppWidgetExternal);
        if (isSearchManagerVisible()) {
            stopSearch();
        }
        this.mExec.shutdown();
        this.mExec = null;
        this.mWorkspace.pauseScreen(sScreen);
        saveScreenInfo();
        this.mIsActive = false;
        cancelAddWidget();
        setWallpaperVisiblity(true);
    }

    @Override // android.app.Activity
    public Object onRetainNonConfigurationInstance() {
        if (this.mBinder != null) {
            this.mBinder.mTerminate = true;
            return null;
        }
        return null;
    }

    private boolean acceptFilter() {
        InputMethodManager inputManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        return !inputManager.isFullscreenMode();
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        boolean handled = super.onKeyDown(keyCode, event);
        if (!handled && acceptFilter() && keyCode != 66) {
            boolean gotKey = TextKeyListener.getInstance().onKeyDown(this.mWorkspace, this.mDefaultKeySsb, keyCode, event);
            if (gotKey && this.mDefaultKeySsb != null && this.mDefaultKeySsb.length() > 0) {
                return onSearchRequested();
            }
        }
        return handled;
    }

    private String getTypedText() {
        return this.mDefaultKeySsb.toString();
    }

    private void clearTypedText() {
        this.mDefaultKeySsb.clear();
        this.mDefaultKeySsb.clearSpans();
        Selection.setSelection(this.mDefaultKeySsb, 0);
    }

    private void restoreState(Bundle savedState) {
        if (savedState != null) {
            int currentScreen = savedState.getInt(RUNTIME_STATE_CURRENT_SCREEN, -1);
            if (currentScreen > -1) {
                this.mWorkspace.setCurrentScreen(currentScreen);
            }
            int addScreen = savedState.getInt(RUNTIME_STATE_PENDING_ADD_SCREEN, -1);
            if (addScreen > -1) {
                this.mAddItemCellInfo = new CellLayout.CellInfo();
                CellLayout.CellInfo addItemCellInfo = this.mAddItemCellInfo;
                addItemCellInfo.valid = true;
                addItemCellInfo.screen = addScreen;
                addItemCellInfo.cellX = savedState.getInt(RUNTIME_STATE_PENDING_ADD_CELL_X);
                addItemCellInfo.cellY = savedState.getInt(RUNTIME_STATE_PENDING_ADD_CELL_Y);
                addItemCellInfo.spanX = savedState.getInt(RUNTIME_STATE_PENDING_ADD_SPAN_X);
                addItemCellInfo.spanY = savedState.getInt(RUNTIME_STATE_PENDING_ADD_SPAN_Y);
                addItemCellInfo.findVacantCellsFromOccupied(savedState.getBooleanArray(RUNTIME_STATE_PENDING_ADD_OCCUPIED_CELLS), savedState.getInt(RUNTIME_STATE_PENDING_ADD_COUNT_X), savedState.getInt(RUNTIME_STATE_PENDING_ADD_COUNT_Y));
                this.mRestoring = true;
            }
            boolean renameFolder = savedState.getBoolean(RUNTIME_STATE_PENDING_FOLDER_RENAME, false);
            if (renameFolder) {
                long id = savedState.getLong(RUNTIME_STATE_PENDING_FOLDER_RENAME_ID);
                this.mFolderInfo = sModel.getFolderById(this, id);
                this.mRestoring = true;
            }
            boolean allApps = savedState.getBoolean(RUNTIME_STATE_ALL_APPS_FOLDER, false);
            if (allApps) {
                this.mMenuManager.open();
            }
        }
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$UnknownArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void setupViews() {
        this.mDragLayer = (DragLayer) findViewById(R.id.drag_layer);
        DragLayer dragLayer = this.mDragLayer;
        this.mWorkspace = (Workspace) dragLayer.findViewById(R.id.workspace);
        Workspace workspace = this.mWorkspace;
        this.mMenuDrawer = (MenuDrawer) dragLayer.findViewById(R.id.menudrawer);
        View menudrawer = this.mMenuDrawer;
        this.mMenuManager = (MenuManager) dragLayer.findViewById(R.id.menumanager);
        MenuManager menuManager = this.mMenuManager;
        DeleteZone deleteZone = (DeleteZone) dragLayer.findViewById(R.id.delete_zone);
        this.mAppShortcutZone = (AppShortcutZone) dragLayer.findViewById(R.id.shortcut_zone);
        AppShortcutZone appShortcutZone = this.mAppShortcutZone;
        appShortcutZone.setLauncher(this);
        appShortcutZone.setDragger(dragLayer);
        menuManager.lock();
        menuManager.setDragger(dragLayer);
        menuManager.setLauncher(this);
        menuManager.setMode(loadMenuMode());
        int screenCount = this.mPrefs.getInt(PREFERENCES_SCREENCOUNT, DEFAULT_SCREEN_COUNT);
        for (int i = 0; i < screenCount; i++) {
            View cell = (CellLayout) LayoutInflater.from(this).inflate(R.layout.workspace_screen, (ViewGroup) workspace, false);
            cell.setId(getCellLayoutId(i));
            ViewGroup.LayoutParams lp = cell.getLayoutParams();
            if (lp == null) {
                lp = new ViewGroup.LayoutParams(-1, -1);
            }
            workspace.addView(cell, lp);
        }
        int currentScreen = this.mPrefs.getInt(PREFERENCES_CURRENTSCREEN, -1);
        if (currentScreen == -1 || currentScreen >= screenCount) {
            currentScreen = 0;
        }
        sScreen = currentScreen;
        workspace.setCurrentScreen(currentScreen);
        workspace.setOnLongClickListener(this);
        workspace.setDragger(dragLayer);
        workspace.setLauncher(this);
        deleteZone.setLauncher(this);
        deleteZone.setDragController(dragLayer);
        deleteZone.setHandle(this.mAppShortcutZone);
        dragLayer.setIgnoredDropTarget(menudrawer);
        dragLayer.setDragScoller(workspace);
        dragLayer.setDragListener(deleteZone);
        dragLayer.setDragMenuScoller(menuManager);
        this.mWidgetPreview = (WidgetPreview) dragLayer.findViewById(R.id.widget_preview);
        this.mHomeScreenEdit = (HomeScreenEdit) dragLayer.findViewById(R.id.homescreen_edit);
        this.mHomeScreenEdit.setLauncher(this);
    }

    View createShortcut(ApplicationInfo info) {
        return createShortcut(R.layout.application, (ViewGroup) this.mWorkspace.getChildAt(this.mWorkspace.getCurrentScreen()), info);
    }

    View createShortcut(int layoutResId, ViewGroup parent, ApplicationInfo info) {
        TextView favorite = (TextView) this.mInflater.inflate(layoutResId, parent, false);
        if (!info.filtered) {
            info.icon = Utilities.createIconThumbnail(info.icon, this);
            info.filtered = true;
        }
        favorite.setCompoundDrawablesWithIntrinsicBounds((Drawable) null, info.icon, (Drawable) null, (Drawable) null);
        favorite.setText(info.title);
        favorite.setTag(info);
        favorite.setOnClickListener(this);
        return favorite;
    }

    void completeAddApplication(Context context, Intent data, CellLayout.CellInfo cellInfo, boolean insertAtFirst) {
        ApplicationInfo info;
        cellInfo.screen = this.mWorkspace.getCurrentScreen();
        if (findSingleSlot(cellInfo) && (info = infoFromApplicationIntent(context, data)) != null) {
            this.mWorkspace.addApplicationShortcut(info, cellInfo, insertAtFirst);
        }
    }

    private static ApplicationInfo infoFromApplicationIntent(Context context, Intent data) {
        ComponentName component = data.getComponent();
        PackageManager packageManager = context.getPackageManager();
        ActivityInfo activityInfo = null;
        try {
            activityInfo = packageManager.getActivityInfo(component, 0);
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(LOG_TAG, "Couldn't find ActivityInfo for selected application", e);
        }
        if (activityInfo != null) {
            ApplicationInfo itemInfo = new ApplicationInfo();
            itemInfo.title = activityInfo.loadLabel(packageManager);
            if (itemInfo.title == null) {
                itemInfo.title = ((PackageItemInfo) activityInfo).name;
            }
            itemInfo.setActivity(component, Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            itemInfo.icon = activityInfo.loadIcon(packageManager);
            itemInfo.container = -1L;
            int flag = ((ComponentInfo) activityInfo).applicationInfo.flags;
            if ((flag & 1) != 0 || (flag & 128) != 0) {
                itemInfo.systemApp = true;
            } else {
                itemInfo.systemApp = false;
            }
            return itemInfo;
        }
        return null;
    }

    private void completeAddShortcut(Intent data, CellLayout.CellInfo cellInfo, boolean insertAtFirst) {
        cellInfo.screen = this.mWorkspace.getCurrentScreen();
        if (findSingleSlot(cellInfo)) {
            ApplicationInfo info = addShortcut(this, data, cellInfo, false);
            try {
                if (info.title.length() > 20) {
                    info.title = info.title.subSequence(0, 19);
                }
            } catch (NullPointerException e) {
                Log.e(LOG_TAG, "Shortcut String is Null");
            }
            if (!this.mRestoring) {
                this.mWorkspace.addApplicationShortcut(info, cellInfo, insertAtFirst);
            } else if (sModel.isDesktopLoaded()) {
                sModel.addDesktopItem(info);
            }
        }
    }

    private void completeAddAppWidget(Intent data, CellLayout.CellInfo cellInfo, boolean insertAtFirst) {
        Bundle extras = data.getExtras();
        int appWidgetId = extras.getInt("appWidgetId", -1);
        AppWidgetProviderInfo appWidgetInfo = this.mAppWidgetManager.getAppWidgetInfo(appWidgetId);
        CellLayout layout = (CellLayout) this.mWorkspace.getChildAt(cellInfo.screen);
        int[] spans = layout.rectToCell(appWidgetInfo.minWidth, appWidgetInfo.minHeight);
        int[] xy = this.mCellCoordinates;
        if (!findSlot(cellInfo, xy, spans[0], spans[1])) {
            this.mWidgetId = appWidgetId;
            this.mAppWidgetInfo = appWidgetInfo;
            this.mSpans[0] = spans[0];
            this.mSpans[1] = spans[1];
            this.mAddWidgetType = 2;
            if (isAllPageSlot(this.mWorkspace.getCurrentScreen())) {
                cancelAddWidget();
                return;
            }
            int screen = -1;
            int count = this.mWorkspace.getChildCount();
            if (count < 7) {
                createBlankPage();
                screen = count;
            }
            prepareWidgetPreview(2, screen);
            return;
        }
        LauncherAppWidgetInfo launcherInfo = new LauncherAppWidgetInfo(appWidgetId);
        launcherInfo.spanX = spans[0];
        launcherInfo.spanY = spans[1];
        LauncherModel.addItemToDatabase(this, launcherInfo, -100L, this.mWorkspace.getCurrentScreen(), xy[0], xy[1], false);
        if (!this.mRestoring) {
            sModel.addDesktopAppWidget(launcherInfo);
            launcherInfo.hostView = this.mAppWidgetHost.createView(this, appWidgetId, appWidgetInfo);
            launcherInfo.hostView.setAppWidget(appWidgetId, appWidgetInfo);
            launcherInfo.hostView.setTag(launcherInfo);
            this.mWorkspace.addInCurrentScreen(launcherInfo.hostView, xy[0], xy[1], launcherInfo.spanX, launcherInfo.spanY, insertAtFirst);
            return;
        }
        if (sModel.isDesktopLoaded()) {
            sModel.addDesktopAppWidget(launcherInfo);
        }
    }

    private void previewAppWidget() {
        if (this.mWidgetId == -1 || this.mAppWidgetInfo == null) {
            cancelAddWidget();
            return;
        }
        int appWidgetId = this.mWidgetId;
        int[] spans = this.mSpans;
        AppWidgetProviderInfo appWidgetInfo = this.mAppWidgetInfo;
        LauncherAppWidgetInfo launcherInfo = new LauncherAppWidgetInfo(appWidgetId);
        launcherInfo.spanX = spans[0];
        launcherInfo.spanY = spans[1];
        launcherInfo.hostView = this.mAppWidgetHost.createView(this, appWidgetId, appWidgetInfo);
        launcherInfo.hostView.setAppWidget(appWidgetId, appWidgetInfo);
        launcherInfo.hostView.setTag(launcherInfo);
        int cellWidth = getResources().getDimensionPixelSize(R.dimen.cell_width);
        int cellHeight = getResources().getDimensionPixelSize(R.dimen.cell_height);
        this.mWidgetPreview.addView(launcherInfo.hostView, new ViewGroup.LayoutParams(launcherInfo.spanX * cellWidth, launcherInfo.spanY * cellHeight));
        this.mWidgetPreview.setVisibility(View.VISIBLE);
        this.mLauncherAppWidgetInfo = launcherInfo;
    }

    private void completePreviewAppWidget() {
        if (this.mLauncherAppWidgetInfo == null) {
            cancelAddWidget();
            return;
        }
        int[] xy = this.mCellCoordinates;
        LauncherAppWidgetInfo launcherInfo = this.mLauncherAppWidgetInfo;
        sModel.addDesktopAppWidget(launcherInfo);
        LauncherModel.addItemToDatabase(this, launcherInfo, -100L, this.mWorkspace.getCurrentScreen(), xy[0], xy[1], false);
        this.mWorkspace.addInCurrentScreen(launcherInfo.hostView, xy[0], xy[1], launcherInfo.spanX, launcherInfo.spanY, !this.mDesktopLocked);
    }

    public LauncherAppWidgetHost getAppWidgetHost() {
        return this.mAppWidgetHost;
    }

    static ApplicationInfo addShortcut(Context context, Intent data, CellLayout.CellInfo cellInfo, boolean notify) {
        ApplicationInfo info = infoFromShortcutIntent(context, data);
        LauncherModel.addItemToDatabase(context, info, -100L, cellInfo.screen, cellInfo.cellX, cellInfo.cellY, notify);
        return info;
    }

    private static ApplicationInfo infoFromShortcutIntent(Context context, Intent data) {
        boolean customIcon = false;
        boolean filtered = false;
        Intent.ShortcutIconResource iconResource = null;
        Drawable icon = null;
        Intent intent = (Intent) data.getParcelableExtra("android.intent.extra.shortcut.INTENT");
        String name = data.getStringExtra("android.intent.extra.shortcut.NAME");
        Bitmap bitmap = (Bitmap) data.getParcelableExtra("android.intent.extra.shortcut.ICON");
        Intent.ShortcutIconResource iconResource2 = null;
        if (bitmap != null) {
            icon = new FastBitmapDrawable(Utilities.createBitmapThumbnail(bitmap, context));
            filtered = true;
            customIcon = true;
            iconResource = null;
        } else {
            Parcelable extra = data.getParcelableExtra("android.intent.extra.shortcut.ICON_RESOURCE");
            if (extra == null || !(extra instanceof Intent.ShortcutIconResource)) {
                customIcon = false;
                filtered = false;
                iconResource = iconResource2;
                icon = null;
            } else {
                try {
                    iconResource2 = (Intent.ShortcutIconResource) extra;
                    PackageManager packageManager = context.getPackageManager();
                    Resources resources = packageManager.getResourcesForApplication(iconResource2.packageName);
                    int id = resources.getIdentifier(iconResource2.resourceName, null, null);
                    Drawable icon2 = resources.getDrawable(id);
                    filtered = false;
                    iconResource = iconResource2;
                    icon = icon2;
                    customIcon = false;
                } catch (Exception e) {
                    Log.w(LOG_TAG, "Could not load shortcut icon: " + extra);
                    customIcon = false;
                    filtered = false;
                    iconResource = iconResource2;
                    icon = null;
                }
            }
        }
        Drawable icon3 = icon == null ? context.getPackageManager().getDefaultActivityIcon() : icon;
        ApplicationInfo info = new ApplicationInfo();
        info.icon = icon3;
        info.filtered = filtered;
        info.title = name;
        info.intent = intent;
        info.customIcon = customIcon;
        info.iconResource = iconResource;
        return info;
    }

    void closeSystemDialogs() {
        getWindow().closeAllPanels();
        try {
            dismissDialog(1);
            this.mWorkspace.unlock();
        } catch (Exception e) {
        }
        try {
            dismissDialog(2);
            this.mWorkspace.unlock();
        } catch (Exception e2) {
        }
        try {
            removeDialog(3);
            this.mWorkspace.unlock();
        } catch (Exception e3) {
        }
        try {
            dismissDialog(4);
        } catch (Exception e4) {
        }
        try {
            dismissDialog(5);
        } catch (Exception e5) {
        }
        try {
            dismissDialog(6);
        } catch (Exception e6) {
        }
        try {
            dismissDialog(7);
        } catch (Exception e7) {
        }
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if ("android.intent.action.MAIN".equals(intent.getAction())) {
            closeSystemDialogs();
            this.mIsNewIntent = true;
            boolean widgetInstall = false;
            if (intent.hasExtra(EXTRA_WIDGET_ADD)) {
                Intent i = getIntent();
                i.putExtra(EXTRA_WIDGET_ADD, intent.getBooleanExtra(EXTRA_WIDGET_ADD, false));
                i.putExtra(EXTRA_WIDGET_PACKAGE, intent.getStringExtra(EXTRA_WIDGET_PACKAGE));
                i.putExtra(EXTRA_WIDGET_CLASS, intent.getStringExtra(EXTRA_WIDGET_CLASS));
                widgetInstall = true;
            }
            if ((intent.getFlags() & 4194304) != 4194304) {
                MenuManager mm = this.mMenuManager;
                Workspace w = this.mWorkspace;
                if (mm.isOpened()) {
                    closeDrawer();
                } else if (isOpenedHomeScreenEdit()) {
                    closeHomeScreenEdit();
                } else if (!widgetInstall) {
                    w.moveToDefaultScreen();
                    sScreen = 0;
                }
                View v = getWindow().peekDecorView();
                if (v != null && v.getWindowToken() != null) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    return;
                }
                return;
            }
            closeDrawer(false);
            closeHomeScreenEdit();
        }
    }

    @Override // android.app.Activity
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        Bundle windowState = savedInstanceState.getBundle("android:viewHierarchyState");
        SparseArray<Parcelable> savedStates = null;
        int focusedViewId = -1;
        if (windowState != null) {
            savedStates = windowState.getSparseParcelableArray("android:views");
            windowState.remove("android:views");
            focusedViewId = windowState.getInt("android:focusedViewId", -1);
            windowState.remove("android:focusedViewId");
        }
        super.onRestoreInstanceState(savedInstanceState);
        if (windowState != null) {
            windowState.putSparseParcelableArray("android:views", savedStates);
            windowState.putInt("android:focusedViewId", focusedViewId);
            windowState.remove("android:Panels");
        }
        this.mSavedInstanceState = savedInstanceState;
    }

    @Override // android.app.ActivityGroup, android.app.Activity
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(RUNTIME_STATE_CURRENT_SCREEN, this.mWorkspace.getCurrentScreen());
        ArrayList<Folder> folders = this.mWorkspace.getOpenFolders();
        if (folders.size() > 0) {
            int count = folders.size();
            long[] ids = new long[count];
            for (int i = 0; i < count; i++) {
                FolderInfo info = folders.get(i).getInfo();
                ids[i] = info.id;
            }
            outState.putLongArray(RUNTIME_STATE_USER_FOLDERS, ids);
        }
        boolean isConfigurationChange = getChangingConfigurations() != 0;
        if (this.mMenuManager.isOpened() && isConfigurationChange) {
            outState.putBoolean(RUNTIME_STATE_ALL_APPS_FOLDER, true);
        }
        if (this.mAddItemCellInfo != null && this.mAddItemCellInfo.valid && this.mWaitingForResult) {
            CellLayout.CellInfo addItemCellInfo = this.mAddItemCellInfo;
            CellLayout layout = (CellLayout) this.mWorkspace.getChildAt(addItemCellInfo.screen);
            if (layout == null) {
                this.mAddItemCellInfo.valid = false;
            } else {
                outState.putInt(RUNTIME_STATE_PENDING_ADD_SCREEN, addItemCellInfo.screen);
                outState.putInt(RUNTIME_STATE_PENDING_ADD_CELL_X, addItemCellInfo.cellX);
                outState.putInt(RUNTIME_STATE_PENDING_ADD_CELL_Y, addItemCellInfo.cellY);
                outState.putInt(RUNTIME_STATE_PENDING_ADD_SPAN_X, addItemCellInfo.spanX);
                outState.putInt(RUNTIME_STATE_PENDING_ADD_SPAN_Y, addItemCellInfo.spanY);
                outState.putInt(RUNTIME_STATE_PENDING_ADD_COUNT_X, layout.getCountX());
                outState.putInt(RUNTIME_STATE_PENDING_ADD_COUNT_Y, layout.getCountY());
                outState.putBooleanArray(RUNTIME_STATE_PENDING_ADD_OCCUPIED_CELLS, layout.getOccupiedCells());
            }
        }
        if (this.mFolderInfo != null && this.mWaitingForResult) {
            outState.putBoolean(RUNTIME_STATE_PENDING_FOLDER_RENAME, true);
            outState.putLong(RUNTIME_STATE_PENDING_FOLDER_RENAME_ID, this.mFolderInfo.id);
        }
    }

    @Override // android.app.ActivityGroup, android.app.Activity
    public void onDestroy() {
        this.mDestroyed = true;
        super.onDestroy();
        cancelAddWidget();
        try {
            this.mAppWidgetHost.stopListening();
        } catch (NullPointerException ex) {
            Log.w(LOG_TAG, "problem while stopping AppWidgetHost during Launcher destruction", ex);
        }
        TextKeyListener.getInstance().release();
        this.mMenuManager.setAdapter(null);
        sModel.unbind();
        sModel.abortLoaders();
        this.mSamsungWidgetPackageManager.unbind();
        getContentResolver().unregisterContentObserver(this.mObserver);
        getContentResolver().unregisterContentObserver(this.mWidgetObserver);
        getContentResolver().unregisterContentObserver(this.mBadgeObserver);
        try { unregisterReceiver(this.mApplicationsReceiver); } catch (Exception e) {}
        try { unregisterReceiver(this.mCloseSystemDialogsReceiver); } catch (Exception e) {}
        try { unregisterReceiver(this.mReceiver); } catch (Exception e) {}
        try { unregisterReceiver(this.mMediaScannerReceiver); } catch (Exception e) {}
    }

    @Override // android.app.Activity
    public void startActivityForResult(Intent intent, int requestCode) {
        if (requestCode >= 0) {
            this.mWaitingForResult = true;
        }
        super.startActivityForResult(intent, requestCode);
    }

    @Override // android.app.Activity
    public void startSearch(String initialQuery, boolean selectInitialQuery, Bundle appSearchData, boolean globalSearch) {
        closeDrawer(false);
        Search searchWidget = this.mWorkspace.findSearchWidgetOnCurrentScreen();
        if (searchWidget == null || this.mWorkspace.getVisibility() != View.VISIBLE) {
            showSearchDialog(initialQuery, selectInitialQuery, appSearchData, globalSearch);
        } else {
            searchWidget.startSearch(initialQuery, selectInitialQuery, appSearchData, globalSearch);
            searchWidget.setQuery(getTypedText());
        }
    }

    void showSearchDialog(String initialQuery, boolean selectInitialQuery, Bundle appSearchData, boolean globalSearch) {
        if (initialQuery == null) {
            initialQuery = getTypedText();
            clearTypedText();
        }
        if (appSearchData == null) {
            appSearchData = new Bundle();
            appSearchData.putString("source", "launcher-search");
        }
        final SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        Search searchWidget = this.mWorkspace.findSearchWidgetOnCurrentScreen();
        if (searchWidget != null) {
            searchManager.setOnCancelListener(new SearchManager.OnCancelListener() { // from class: com.sec.android.app.twlauncher.Launcher.4
                @Override // android.app.SearchManager.OnCancelListener
                public void onCancel() {
                    searchManager.setOnCancelListener(null);
                    Launcher.this.stopSearch();
                }
            });
        }
        searchManager.startSearch(initialQuery, selectInitialQuery, getComponentName(), appSearchData, globalSearch);
    }

    void stopSearch() {
        SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        searchManager.stopSearch();
        Search searchWidget = this.mWorkspace.findSearchWidgetOnCurrentScreen();
        if (searchWidget != null) {
            searchWidget.stopSearch(false);
        }
    }

    boolean isSearchManagerVisible() {
        SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        try {
            java.lang.reflect.Method isVisibleMethod = searchManager.getClass().getMethod("isVisible");
            return (Boolean) isVisibleMethod.invoke(searchManager);
        } catch (Exception e) {
            return false;
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        if (this.mDesktopLocked && this.mSavedInstanceState == null) {
            return false;
        }
        super.onCreateOptionsMenu(menu);
        menu.add(1, 2, 0, R.string.menu_add).setIcon(android.R.drawable.ic_menu_add).setAlphabeticShortcut('A');
        menu.add(0, 3, 0, R.string.menu_wallpaper).setIcon(android.R.drawable.ic_menu_gallery).setAlphabeticShortcut('W');
        menu.add(0, 4, 0, R.string.menu_search).setIcon(android.R.drawable.ic_search_category_default).setAlphabeticShortcut('s');
        menu.add(0, 5, 0, R.string.menu_notifications).setIcon(android.R.drawable.ic_dialog_info).setAlphabeticShortcut('N');
        menu.add(0, 6, 0, R.string.menu_edit).setIcon(android.R.drawable.ic_menu_edit).setAlphabeticShortcut('E');
        menu.add(0, 100, 0, R.string.openwizard_settings_title).setIcon(android.R.drawable.ic_menu_preferences);
        Intent settings = new Intent("android.settings.SETTINGS");
        settings.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        menu.add(0, 7, 0, R.string.menu_settings).setIcon(android.R.drawable.ic_menu_preferences).setAlphabeticShortcut('P').setIntent(settings);
        menu.add(2, 8, 0, R.string.menu_edit).setIcon(android.R.drawable.ic_menu_edit);
        menu.add(2, 9, 0, R.string.menu_listview).setIcon(R.drawable.ic_menu_list_view);
        menu.add(3, MENU_GRIDVIEW, 0, R.string.menu_gridview).setIcon(R.drawable.ic_menu_grid_view);
        menu.add(4, MENU_SAVE, 0, R.string.menu_save).setIcon(android.R.drawable.ic_menu_save);
        menu.add(4, MENU_DISCARD, 0, R.string.menu_discard).setIcon(R.drawable.ic_menu_discard);
        menu.add(5, MENU_HE_SAVE, 0, R.string.menu_save).setIcon(android.R.drawable.ic_menu_save);
        menu.add(5, MENU_HE_DISCARD, 0, R.string.menu_discard).setIcon(R.drawable.ic_menu_discard);
        return true;
    }

    @Override // android.app.Activity
    public boolean onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        if (this.mWidgetPreview.getVisibility() == View.VISIBLE) {
            return false;
        }
        if (this.mMenuManager.isOpened()) {
            menu.setGroupVisible(0, false);
            menu.setGroupVisible(1, false);
            menu.setGroupVisible(5, false);
            MenuItem owItem = menu.findItem(100);
            if (owItem != null) owItem.setVisible(true);
            if (this.mMenuManager.getMode() == 0) {
                menu.setGroupVisible(2, true);
                menu.setGroupVisible(3, false);
                menu.setGroupVisible(4, false);
            } else if (this.mMenuManager.getMode() == 1) {
                menu.setGroupVisible(2, false);
                menu.setGroupVisible(3, true);
                menu.setGroupVisible(4, false);
            } else if (this.mMenuManager.getMode() == 2) {
                menu.setGroupVisible(2, false);
                menu.setGroupVisible(3, false);
                menu.setGroupVisible(4, true);
            }
            if (getModel().isApplicationsLoaded()) {
                menu.findItem(8).setEnabled(true);
            } else {
                menu.findItem(8).setEnabled(false);
            }
        } else if (isOpenedHomeScreenEdit()) {
            menu.setGroupVisible(0, false);
            menu.setGroupVisible(1, false);
            menu.setGroupVisible(2, false);
            menu.setGroupVisible(3, false);
            menu.setGroupVisible(4, false);
            menu.setGroupVisible(5, true);
        } else {
            this.mMenuAddInfo = this.mWorkspace.findAllVacantCellsFromModel();
            menu.setGroupEnabled(1, this.mMenuAddInfo != null && this.mMenuAddInfo.valid);
            menu.setGroupVisible(0, true);
            menu.setGroupVisible(1, true);
            menu.setGroupVisible(2, false);
            menu.setGroupVisible(3, false);
            menu.setGroupVisible(4, false);
            menu.setGroupVisible(5, false);
        }
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 2:
                addItems();
                return true;
            case 3:
                startWallpaper();
                return true;
            case 4:
                onSearchRequested();
                return true;
            case 5:
                showNotifications();
                return true;
            case 6:
                openHomeScreenEdit();
                return true;
            case 100:
                OpenWizardSettings.showMainDialog(this);
                return true;
            case 7:
            default:
                return super.onOptionsItemSelected(item);
            case 8:
                this.mMenuManager.setMode(2);
                return true;
            case 9:
                this.mMenuManager.setMode(1);
                return true;
            case MENU_GRIDVIEW /* 10 */:
                this.mMenuManager.setMode(0);
                return true;
            case MENU_SAVE /* 11 */:
                menusave();
                this.mMenuManager.setMode(0);
                return true;
            case MENU_DISCARD /* 12 */:
                showDiscardMenuEdit();
                return true;
            case MENU_HE_SAVE /* 13 */:
                closeHomeScreenEdit(true);
                return true;
            case MENU_HE_DISCARD /* 14 */:
                showHomeScreenEditDiscard();
                return true;
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean onSearchRequested() {
        startSearch(null, false, null, true);
        return true;
    }

    private void addItems() {
        showAddDialog(this.mMenuAddInfo);
    }

    public void removeShortcutsForPackage(String packageName) {
        if (packageName != null && packageName.length() > 0) {
            this.mWorkspace.removeShortcutsForPackage(packageName);
        }
    }

    public void updateShortcutsForPackage(String packageName) {
        if (packageName != null && packageName.length() > 0) {
            this.mWorkspace.updateShortcutsForPackage(packageName);
        }
    }

    void addAppWidget(Intent data) {
        int appWidgetId = data.getIntExtra("appWidgetId", -1);
        String customWidget = data.getStringExtra(EXTRA_CUSTOM_WIDGET);
        if (SEARCH_WIDGET.equals(customWidget)) {
            this.mAppWidgetHost.deleteAppWidgetId(appWidgetId);
            addSearch();
            return;
        }
        AppWidgetProviderInfo appWidget = this.mAppWidgetManager.getAppWidgetInfo(appWidgetId);
        if (appWidget.configure != null) {
            Intent intent = new Intent("android.appwidget.action.APPWIDGET_CONFIGURE");
            intent.setComponent(appWidget.configure);
            intent.putExtra("appWidgetId", appWidgetId);
            startActivityForResult(intent, 5);
            return;
        }
        onActivityResult(5, -1, data);
    }

    void addSearch() {
        Widget info = Widget.makeSearch();
        CellLayout.CellInfo cellInfo = this.mAddItemCellInfo;
        int[] xy = this.mCellCoordinates;
        int spanX = info.spanX;
        int spanY = info.spanY;
        if (!findSlot(cellInfo, xy, spanX, spanY)) {
            this.mSpans[0] = spanX;
            this.mSpans[1] = spanY;
            this.mAddWidgetType = 1;
            this.mWidget = info;
            if (isAllPageSlot(this.mWorkspace.getCurrentScreen())) {
                cancelAddWidget();
                return;
            }
            int screen = -1;
            int count = this.mWorkspace.getChildCount();
            if (count < 7) {
                createBlankPage();
                screen = count;
            }
            prepareWidgetPreview(1, screen);
            return;
        }
        sModel.addDesktopItem(info);
        LauncherModel.addItemToDatabase(this, info, -100L, this.mWorkspace.getCurrentScreen(), xy[0], xy[1], false);
        View view = this.mInflater.inflate(info.layoutResource, (ViewGroup) null);
        view.setTag(info);
        Search search = (Search) view.findViewById(R.id.widget_search);
        search.setLauncher(this);
        this.mWorkspace.addInCurrentScreen(view, xy[0], xy[1], spanX, spanY);
    }

    void previewAddSearch() {
        if (this.mWidget == null) {
            cancelAddWidget();
            return;
        }
        Widget w = this.mWidget;
        View view = this.mInflater.inflate(w.layoutResource, (ViewGroup) null);
        view.setTag(w);
        Search search = (Search) view.findViewById(R.id.widget_search);
        search.setLauncher(this);
        int cellWidth = getResources().getDimensionPixelSize(R.dimen.cell_width);
        int cellHeight = getResources().getDimensionPixelSize(R.dimen.cell_height);
        this.mWidgetPreview.addView(view, new ViewGroup.LayoutParams(w.spanX * cellWidth, w.spanY * cellHeight));
    }

    void addSearch(Widget w) {
        if (w != null) {
            int[] xy = this.mCellCoordinates;
            sModel.addDesktopItem(w);
            LauncherModel.addItemToDatabase(this, w, -100L, this.mWorkspace.getCurrentScreen(), xy[0], xy[1], false);
            View view = this.mInflater.inflate(w.layoutResource, (ViewGroup) null);
            view.setTag(w);
            Search search = (Search) view.findViewById(R.id.widget_search);
            search.setLauncher(this);
            this.mWorkspace.addInCurrentScreen(view, xy[0], xy[1], w.spanX, w.spanY);
        }
    }

    void addSamsungWidget(SamsungAppWidgetItem item) {
        if (item != null) {
            SamsungAppWidgetInfo info = this.mSamsungWidgetPackageManager.createWidget(this, item);
            if (info == null) {
                Log.w(LOG_TAG, "addSamsungWidget() : SamsungWidget is a null");
                return;
            }
            if (this.mAddItemCellInfo == null || this.mAddItemCellInfo.screen != this.mWorkspace.getCurrentScreen()) {
                this.mAddItemCellInfo = this.mWorkspace.findAllVacantCellsFromModel();
            }
            CellLayout.CellInfo cellInfo = this.mAddItemCellInfo;
            if (cellInfo == null) {
                Log.w(LOG_TAG, "addSamsungWidget() : cellInfo is a null");
                cancelAddWidget();
                if (this.mToast == null) {
                    this.mToast = Toast.makeText(this, getString(R.string.gadget_error_text), Toast.LENGTH_SHORT);
                } else {
                    this.mToast.setText(getString(R.string.gadget_error_text));
                }
                this.mToast.show();
                return;
            }
            CellLayout layout = (CellLayout) this.mWorkspace.getChildAt(cellInfo.screen);
            if (layout == null) {
                Log.w(LOG_TAG, "addSamsungWidget() : CellLayout is a null(" + cellInfo.screen + ")");
                cancelAddWidget();
                if (this.mToast == null) {
                    this.mToast = Toast.makeText(this, getString(R.string.gadget_error_text), Toast.LENGTH_SHORT);
                } else {
                    this.mToast.setText(getString(R.string.gadget_error_text));
                }
                this.mToast.show();
                return;
            }
            int[] spans = layout.rectToCell2(item.getWidth(this.mResOrientation), item.getHeight(this.mResOrientation));
            int[] xy = this.mCellCoordinates;
            info.spanX = spans[0];
            info.spanY = spans[1];
            if (!findSlot(cellInfo, xy, spans[0], spans[1])) {
                this.mSamsungWidgetInfo = info;
                this.mSpans[0] = spans[0];
                this.mSpans[1] = spans[1];
                this.mAddWidgetType = 3;
                if (isAllPageSlot(this.mWorkspace.getCurrentScreen())) {
                    cancelAddWidget();
                    return;
                }
                int screen = -1;
                int count = this.mWorkspace.getChildCount();
                if (count < 7) {
                    createBlankPage();
                    screen = count;
                }
                prepareWidgetPreview(3, screen);
                return;
            }
            sModel.addDesktopSamsungAppWidget(info);
            LauncherModel.addItemToDatabase(this, info, -100L, this.mWorkspace.getCurrentScreen(), xy[0], xy[1], false);
            View view = info.widgetView;
            view.setTag(info);
            this.mWorkspace.addInCurrentScreen(view, xy[0], xy[1], spans[0], spans[1]);
            this.mSamsungWidgetPackageManager.resumeWidget(this, info);
        }
    }

    void previewAddSamsungWidget() {
        if (this.mSamsungWidgetInfo == null) {
            cancelAddWidget();
            return;
        }
        SamsungAppWidgetInfo info = this.mSamsungWidgetInfo;
        int cellWidth = getResources().getDimensionPixelSize(R.dimen.cell_width);
        int cellHeight = getResources().getDimensionPixelSize(R.dimen.cell_height);
        this.mWidgetPreview.addView(info.widgetView, new ViewGroup.LayoutParams(info.spanX * cellWidth, info.spanY * cellHeight));
    }

    void processShortcut(Intent intent, int requestCodeApplication, int requestCodeShortcut) {
        String applicationName = getResources().getString(R.string.group_applications_shortcut);
        Object shortcutName = intent.getStringExtra("android.intent.extra.shortcut.NAME");
        if (applicationName != null && applicationName.equals(shortcutName)) {
            Intent mainIntent = new Intent("android.intent.action.MAIN", (Uri) null);
            mainIntent.addCategory("android.intent.category.LAUNCHER");
            Intent pickIntent = new Intent("android.intent.action.PICK_ACTIVITY");
            pickIntent.putExtra("android.intent.extra.INTENT", mainIntent);
            startActivityForResult(pickIntent, requestCodeApplication);
            return;
        }
        startActivityForResult(intent, requestCodeShortcut);
    }

    void addLiveFolder(Intent intent) {
        String folderName = getResources().getString(R.string.group_folder);
        String shortcutName = intent.getStringExtra("android.intent.extra.shortcut.NAME");
        if (folderName != null && folderName.equals(shortcutName)) {
            addFolder(!this.mDesktopLocked);
        } else {
            startActivityForResult(intent, 4);
        }
    }

    void addFolder(boolean insertAtFirst) {
        UserFolderInfo folderInfo = new UserFolderInfo();
        folderInfo.title = getText(R.string.folder_name);
        CellLayout.CellInfo cellInfo = this.mAddItemCellInfo;
        cellInfo.screen = this.mWorkspace.getCurrentScreen();
        if (findSingleSlot(cellInfo)) {
            LauncherModel.addItemToDatabase(this, folderInfo, -100L, this.mWorkspace.getCurrentScreen(), cellInfo.cellX, cellInfo.cellY, false);
            sModel.addDesktopItem(folderInfo);
            sModel.addFolder(folderInfo);
            FolderIcon newFolder = FolderIcon.fromXml(R.layout.folder_icon, this, (ViewGroup) this.mWorkspace.getChildAt(this.mWorkspace.getCurrentScreen()), folderInfo);
            this.mWorkspace.addInCurrentScreen(newFolder, cellInfo.cellX, cellInfo.cellY, 1, 1, insertAtFirst);
        }
    }

    private void completeAddLiveFolder(Intent data, CellLayout.CellInfo cellInfo, boolean insertAtFirst) {
        cellInfo.screen = this.mWorkspace.getCurrentScreen();
        if (findSingleSlot(cellInfo)) {
            LiveFolderInfo info = addLiveFolder(this, data, cellInfo, false);
            if (!this.mRestoring) {
                sModel.addDesktopItem(info);
                View view = LiveFolderIcon.fromXml(R.layout.live_folder_icon, this, (ViewGroup) this.mWorkspace.getChildAt(this.mWorkspace.getCurrentScreen()), info);
                this.mWorkspace.addInCurrentScreen(view, cellInfo.cellX, cellInfo.cellY, 1, 1, insertAtFirst);
            } else if (sModel.isDesktopLoaded()) {
                sModel.addDesktopItem(info);
            }
        }
    }

    static LiveFolderInfo addLiveFolder(Context context, Intent data, CellLayout.CellInfo cellInfo, boolean notify) {
        Drawable icon = null;
        Intent.ShortcutIconResource iconResource = null;
        Drawable icon2;
        Intent.ShortcutIconResource iconResource2 = null;
        Intent baseIntent = (Intent) data.getParcelableExtra("android.intent.extra.livefolder.BASE_INTENT");
        String name = data.getStringExtra("android.intent.extra.livefolder.NAME");
        Parcelable extra = data.getParcelableExtra("android.intent.extra.livefolder.ICON");
        if (extra == null || !(extra instanceof Intent.ShortcutIconResource)) {
            icon = null;
            iconResource = null;
        } else {
            try {
                iconResource2 = (Intent.ShortcutIconResource) extra;
                try {
                    PackageManager packageManager = context.getPackageManager();
                    Resources resources = packageManager.getResourcesForApplication(iconResource2.packageName);
                    int id = resources.getIdentifier(iconResource2.resourceName, null, null);
                    icon = resources.getDrawable(id);
                    iconResource = iconResource2;
                } catch (Exception e) {
                    Log.w(LOG_TAG, "Could not load live folder icon: " + extra);
                    icon = null;
                    iconResource = iconResource2;
                }
            } catch (Exception e2) {
                iconResource2 = null;
            }
        }
        if (icon == null) {
            Drawable icon3 = context.getResources().getDrawable(R.drawable.ic_launcher_folder);
            icon2 = icon3;
        } else {
            icon2 = icon;
        }
        LiveFolderInfo info = new LiveFolderInfo();
        info.icon = icon2;
        info.filtered = false;
        info.title = name;
        info.iconResource = iconResource;
        info.uri = data.getData();
        info.baseIntent = baseIntent;
        info.displayMode = data.getIntExtra("android.intent.extra.livefolder.DISPLAY_MODE", 1);
        LauncherModel.addItemToDatabase(context, info, -100L, cellInfo.screen, cellInfo.cellX, cellInfo.cellY, notify);
        sModel.addFolder(info);
        return info;
    }

    private boolean findSingleSlot(CellLayout.CellInfo cellInfo) {
        int[] xy = new int[2];
        if (!findSlot(cellInfo, xy, 1, 1)) {
            return false;
        }
        cellInfo.cellX = xy[0];
        cellInfo.cellY = xy[1];
        return true;
    }

    private boolean findSlot(CellLayout.CellInfo cellInfo, int[] xy, int spanX, int spanY) {
        return findSlot(cellInfo, xy, spanX, spanY, true);
    }

    private boolean findSlot(CellLayout.CellInfo cellInfo, int[] xy, int spanX, int spanY, boolean showMessage) {
        if (!cellInfo.findCellForSpan(xy, spanX, spanY)) {
            boolean[] occupied = this.mSavedState != null ? this.mSavedState.getBooleanArray(RUNTIME_STATE_PENDING_ADD_OCCUPIED_CELLS) : null;
            CellLayout.CellInfo cellInfo2 = this.mWorkspace.findAllVacantCells(occupied);
            if (cellInfo2 != null && !cellInfo2.findCellForSpan(xy, spanX, spanY)) {
                if (!showMessage) {
                    return false;
                }
                showWidgetMessage(true);
                return false;
            }
        }
        return true;
    }

    @SuppressWarnings("WrongConstant")
    private void showNotifications() {
        Object statusBar = getSystemService("statusbar");
        if (statusBar != null) {
            try {
                java.lang.reflect.Method expandMethod;
                try {
                    expandMethod = statusBar.getClass().getMethod("expandNotificationsPanel");
                } catch (NoSuchMethodException e) {
                    expandMethod = statusBar.getClass().getMethod("expand");
                }
                expandMethod.invoke(statusBar);
            } catch (Exception e) {
                Log.w(LOG_TAG, "Failed to expand notifications panel", e);
            }
        }
    }

    public void startWallpaper() {
        Intent pickWallpaper = new Intent("android.intent.action.SET_WALLPAPER");
        Intent chooser = Intent.createChooser(pickWallpaper, getText(R.string.chooser_wallpaper));
        WallpaperManager wm = (WallpaperManager) getSystemService("wallpaper");
        WallpaperInfo wi = wm.getWallpaperInfo();
        if (wi != null && wi.getSettingsActivity() != null) {
            LabeledIntent li = new LabeledIntent(getPackageName(), R.string.configure_wallpaper, 0);
            li.setClassName(wi.getPackageName(), wi.getSettingsActivity());
            chooser.putExtra("android.intent.extra.INITIAL_INTENTS", new Intent[]{li});
        }
        startActivity(chooser);
    }

    public static Intent registerReceiverCompat(Context context, BroadcastReceiver receiver, IntentFilter filter, boolean exported) {
        if (context == null) return null;
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            int primaryFlags = exported ? 2 : 4; // 2 = RECEIVER_EXPORTED, 4 = RECEIVER_NOT_EXPORTED
            int secondaryFlags = exported ? 4 : 2;
            try {
                java.lang.reflect.Method method = Context.class.getMethod("registerReceiver", BroadcastReceiver.class, IntentFilter.class, int.class);
                return (Intent) method.invoke(context, receiver, filter, primaryFlags);
            } catch (Throwable t1) {
                try {
                    java.lang.reflect.Method method = Context.class.getMethod("registerReceiver", BroadcastReceiver.class, IntentFilter.class, int.class);
                    return (Intent) method.invoke(context, receiver, filter, secondaryFlags);
                } catch (Throwable t2) {
                    try {
                        return context.registerReceiver(receiver, filter);
                    } catch (Throwable t3) {
                        Log.w(LOG_TAG, "registerReceiverCompat failed: " + t3);
                        return null;
                    }
                }
            }
        } else {
            try {
                return context.registerReceiver(receiver, filter);
            } catch (Throwable t) {
                Log.w(LOG_TAG, "registerReceiverCompat failed: " + t);
                return null;
            }
        }
    }

    private void registerIntentReceivers() {
        IntentFilter filter = new IntentFilter("android.intent.action.PACKAGE_ADDED");
        filter.addAction("android.intent.action.PACKAGE_REMOVED");
        filter.addAction("android.intent.action.PACKAGE_CHANGED");
        filter.addDataScheme(BADGE_APPS_PACKAGE);
        registerReceiverCompat(this, this.mApplicationsReceiver, filter, true);
        registerReceiverCompat(this, this.mCloseSystemDialogsReceiver, new IntentFilter("android.intent.action.CLOSE_SYSTEM_DIALOGS"), true);
        IntentFilter filter2 = new IntentFilter();
        filter2.addAction("android.intent.action.SCREEN_OFF");
        filter2.addAction("android.intent.action.USER_PRESENT");
        filter2.addAction(INTENT_ACTION_MULTI_CSC_CLEAR);
        registerReceiverCompat(this, this.mReceiver, filter2, true);
        IntentFilter filter3 = new IntentFilter();
        filter3.addAction("android.intent.action.MEDIA_SCANNER_FINISHED");
        filter3.addDataScheme("file");
        registerReceiverCompat(this, this.mMediaScannerReceiver, filter3, true);
    }

    private void registerContentObservers() {
        ContentResolver resolver = getContentResolver();
        resolver.registerContentObserver(LauncherSettings.Favorites.CONTENT_URI, true, this.mObserver);
        resolver.registerContentObserver(LauncherProvider.CONTENT_APPWIDGET_RESET_URI, true, this.mWidgetObserver);
        resolver.registerContentObserver(Uri.parse("content://com.sec.badge/apps"), true, this.mBadgeObserver);
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == 0) {
            switch (event.getKeyCode()) {
                case 3:
                    if (this.mMenuManager.getMode() == 2) {
                        menusave();
                        this.mMenuManager.setMode(0);
                        return true;
                    }
                    if (this.mMenuManager.isOpened()) {
                        closeDrawer();
                    }
                    return true;
                case 4:
                    if (this.mMenuManager.isOpened()) {
                        this.MenuManagerBackKeyDownInfo = true;
                        if (event.isLongPress()) {
                            this.MenuManagerBackKeyDownInfo = false;
                        }
                    }
                    return true;
            }
        }
        if (event.getAction() == 1) {
            if (isAddWidgetState()) {
                switch (event.getKeyCode()) {
                    case 4:
                        cancelAddWidget();
                        this.mDragLayer.invalidate();
                        return true;
                    default:
                        return true;
                }
            }
            switch (event.getKeyCode()) {
                case 3:
                    return true;
                case 4:
                    if (this.mMenuManager.getMode() == 2) {
                        menusave();
                        this.mMenuManager.setMode(0);
                        return true;
                    }
                    if (this.mMenuManager.isOpened() & this.MenuManagerBackKeyDownInfo) {
                        closeDrawer();
                        this.MenuManagerBackKeyDownInfo = false;
                    } else if (isOpenedHomeScreenEdit()) {
                        closeHomeScreenEdit(true);
                    } else {
                        closeFolder();
                    }
                    if (!event.isCanceled()) {
                        this.mWorkspace.dispatchKeyEvent(event);
                    }
                    return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    private void closeDrawer() {
        closeDrawer(true);
    }

    private void closeDrawer(boolean animated) {
        MenuManager mm = this.mMenuManager;
        if (mm.isOpened()) {
            if (animated) {
                mm.animateClose();
            } else {
                mm.close();
            }
            if (mm.hasFocus()) {
                this.mWorkspace.getChildAt(this.mWorkspace.getCurrentScreen()).requestFocus();
            }
        }
        if (mm.getMode() == 2) {
            menusave();
            mm.setMode(0);
        }
    }

    private void closeFolder() {
        Folder folder = this.mWorkspace.getOpenFolder();
        if (folder != null) {
            closeFolder(folder);
        }
    }

    void closeFolder(Folder folder) {
        folder.getInfo().opened = false;
        ViewGroup parent = (ViewGroup) folder.getParent();
        if (parent != null) {
            parent.removeView(folder);
        }
        folder.onClose();
    }

    public void onFavoritesChanged() {
        this.mDesktopLocked = true;
        this.mMenuManager.lock();
        sModel.loadUserItems(false, this, false, false);
    }

    public void onAppWidgetReset() {
        if (!this.mDestroyed) {
            this.mAppWidgetHost.startListening();
        } else {
            Log.i(LOG_TAG, "onAppWidgetReset() discard");
        }
    }

    public void onBadgeChanged() {
        if (!sModel.isApplicationsLoaded()) {
            sModel.loadApplications(false, this, false);
            return;
        }
        Cursor cursor = null;
        try {
            try {
                cursor = getContentResolver().query(Uri.parse("content://com.sec.badge/apps"), null, null, null, null);
            } catch (SQLiteException e) {
                Log.e(LOG_TAG, "onBadgeChanged() " + e);
            }
        } catch (IllegalStateException e2) {
            Log.e(LOG_TAG, "onBadgeChanged() " + e2);
        }
        if (cursor != null) {
            cursor.moveToFirst();
            do {
                String packageName = cursor.getString(1);
                String className = cursor.getString(2);
                int badgeCount = cursor.getInt(3);
                Intent intent = new Intent();
                intent.setClassName(packageName, className);
                ApplicationInfo info = sModel.getApplicationInfo(intent.getComponent());
                if (info != null) {
                    info.badgeCount = badgeCount;
                }
            } while (cursor.moveToNext());
            cursor.close();
            this.mIsChangedBadge = false;
            int count = this.mMenuManager.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = this.mMenuManager.getChildAt(i);
                child.requestLayout();
            }
            this.mAppShortcutZone.requestLayout();
            updateWorkspaceBadge();
        }
    }

    void updateWorkspaceBadge() {
        int wcount = this.mWorkspace.getChildCount();
        for (int i = 0; i < wcount; i++) {
            CellLayout child = (CellLayout) this.mWorkspace.getChildAt(i);
            int cellCount = child.getChildCount();
            for (int j = 0; j < cellCount; j++) {
                View cell = child.getChildAt(j);
                if (cell instanceof UserFolder) {
                    UserFolder uf = (UserFolder) cell;
                    uf.notifyDataSetChanged();
                } else {
                    Object tag = cell.getTag();
                    if (tag != null && (tag instanceof ApplicationInfo)) {
                        cell.requestLayout();
                    }
                }
            }
            child.invalidate();
        }
    }

    void onDesktopItemsLoaded(ArrayList<ItemInfo> shortcuts, ArrayList<LauncherAppWidgetInfo> appWidgets, ArrayList<SamsungAppWidgetInfo> sappWidgets) {
        if (!this.mDestroyed) {
            bindDesktopItems(shortcuts, appWidgets, sappWidgets);
        }
    }

    private void bindDesktopItems(ArrayList<ItemInfo> shortcuts, ArrayList<LauncherAppWidgetInfo> appWidgets, ArrayList<SamsungAppWidgetInfo> sappWidgets) {
        ApplicationsAdapter drawerAdapter = sModel.getApplicationsAdapter();
        if (shortcuts != null && appWidgets != null && drawerAdapter != null && sappWidgets != null) {
            Workspace workspace = this.mWorkspace;
            int count = workspace.getChildCount();
            for (int i = 0; i < count; i++) {
                ((ViewGroup) workspace.getChildAt(i)).removeAllViewsInLayout();
            }
            getLocalActivityManager().removeAllActivities();
            if (this.mBinder != null) {
                this.mBinder.mTerminate = true;
            }
            this.mBinder = new DesktopBinder(this, shortcuts, appWidgets, drawerAdapter, sappWidgets);
            this.mBinder.startBindingItems();
        }
    }

    public void bindItems(DesktopBinder binder, ArrayList<ItemInfo> shortcuts, int start, int count) {
        Workspace workspace = this.mWorkspace;
        boolean desktopLocked = this.mDesktopLocked;
        int end = Math.min(start + 6, count);
        int i = start;
        while (i < end) {
            ItemInfo item = shortcuts.get(i);
            Log.i(LOG_TAG, "added a item in workspace (type=" + item.itemType + ")");
            switch (item.itemType) {
                case 0:
                case 1:
                    View shortcut = createShortcut((ApplicationInfo) item);
                    workspace.addInScreen(shortcut, item.screen, item.cellX, item.cellY, 1, 1, !desktopLocked);
                    Log.i(LOG_TAG, "--> title=" + ((Object) ((ApplicationInfo) item).title));
                    break;
                case 2:
                    FolderIcon newFolder = FolderIcon.fromXml(R.layout.folder_icon, this, (ViewGroup) workspace.getChildAt(workspace.getCurrentScreen()), (UserFolderInfo) item);
                    workspace.addInScreen(newFolder, item.screen, item.cellX, item.cellY, 1, 1, !desktopLocked);
                    break;
                case 3:
                    FolderIcon newLiveFolder = LiveFolderIcon.fromXml(R.layout.live_folder_icon, this, (ViewGroup) workspace.getChildAt(workspace.getCurrentScreen()), (LiveFolderInfo) item);
                    workspace.addInScreen(newLiveFolder, item.screen, item.cellX, item.cellY, 1, 1, !desktopLocked);
                    break;
                case 1001:
                    int screen = workspace.getCurrentScreen();
                    View view = this.mInflater.inflate(R.layout.widget_search, (ViewGroup) workspace.getChildAt(screen), false);
                    Search search = (Search) view.findViewById(R.id.widget_search);
                    search.setLauncher(this);
                    Widget widget = (Widget) item;
                    view.setTag(widget);
                    workspace.addWidget(view, widget, !desktopLocked);
                    break;
            }
            i++;
        }
        workspace.requestLayout();
        if (end >= count) {
            finishBindDesktopItems();
            binder.startBindingDrawer();
        } else {
            binder.obtainMessage(1, i, count).sendToTarget();
        }
    }

    private void finishBindDesktopItems() {
        if (this.mSavedState != null) {
            if (!this.mWorkspace.hasFocus()) {
                this.mWorkspace.getChildAt(this.mWorkspace.getCurrentScreen()).requestFocus();
            }
            long[] userFolders = this.mSavedState.getLongArray(RUNTIME_STATE_USER_FOLDERS);
            if (userFolders != null) {
                for (long folderId : userFolders) {
                    FolderInfo info = sModel.findFolderById(folderId);
                    if (info != null) {
                        openFolder(info);
                    }
                }
                Folder openFolder = this.mWorkspace.getOpenFolder();
                if (openFolder != null) {
                    openFolder.requestFocus();
                }
            }
            this.mSavedState = null;
        }
        if (this.mSavedInstanceState != null) {
            super.onRestoreInstanceState(this.mSavedInstanceState);
        }
        if (this.mMenuManager.isOpened() && !this.mMenuManager.hasFocus()) {
            this.mMenuManager.requestFocus();
        }
        this.mMenuManager.unlock();
    }

    public void bindDrawer(DesktopBinder binder, ApplicationsAdapter drawerAdapter) {
        this.mMenuManager.setAdapter(drawerAdapter);
        binder.startBindingAppWidgetsWhenIdle();
    }

    public void bindAppWidgets(DesktopBinder binder, LinkedList<LauncherAppWidgetInfo> appWidgets) {
        Workspace workspace = this.mWorkspace;
        boolean desktopLocked = this.mDesktopLocked;
        if (!appWidgets.isEmpty()) {
            LauncherAppWidgetInfo item = appWidgets.removeFirst();
            int appWidgetId = item.appWidgetId;
            AppWidgetProviderInfo appWidgetInfo = this.mAppWidgetManager.getAppWidgetInfo(appWidgetId);
            item.hostView = this.mAppWidgetHost.createView(this, appWidgetId, appWidgetInfo);
            item.hostView.setAppWidget(appWidgetId, appWidgetInfo);
            item.hostView.setTag(item);
            workspace.addInScreen(item.hostView, item.screen, item.cellX, item.cellY, item.spanX, item.spanY, !desktopLocked);
            workspace.requestLayout();
            Log.i(LOG_TAG, "added a item in workspace (type=" + item.itemType + ")");
            Log.i(LOG_TAG, "--> id=" + appWidgetId);
        }
        if (appWidgets.isEmpty()) {
            binder.startBindingSamsungAppWidgets();
        } else {
            binder.obtainMessage(2).sendToTarget();
        }
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    public void bindSamsungAppWidgets(DesktopBinder binder, LinkedList<SamsungAppWidgetInfo> sappWidgets) {
        Workspace workspace = this.mWorkspace;
        boolean desktopLocked = this.mDesktopLocked;
        if (!sappWidgets.isEmpty()) {
            SamsungAppWidgetInfo info = sappWidgets.removeFirst();
            Intent intent = info.intent;
            ComponentName cn = intent.getComponent();
            SamsungAppWidgetItem item = this.mSamsungWidgetPackageManager.findWidget(cn.getPackageName(), cn.getClassName());
            if (item != null) {
                this.mSamsungWidgetPackageManager.createWidget(this, item, info);
                View view = info.widgetView;
                view.setTag(info);
                workspace.addInScreen(view, info.screen, info.cellX, info.cellY, info.spanX, info.spanY, !desktopLocked);
                workspace.requestLayout();
            } else {
                SamsungAppWidgetView view2 = new SamsungAppWidgetView(this);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2);
                lp.gravity = 17;
                view2.addView(view2.getErrorView(), lp);
                view2.setTag(info);
                info.widgetView = view2;
                workspace.addInScreen(view2, info.screen, info.cellX, info.cellY, info.spanX, info.spanY, !desktopLocked);
                workspace.requestLayout();
            }
            Log.i(LOG_TAG, "added a item in workspace (type=" + info.itemType + ")");
            Log.i(LOG_TAG, "--> intent=" + intent);
        }
        if (sappWidgets.isEmpty()) {
            workspace.resumeScreen(sScreen);
            this.mDesktopLocked = false;
            this.mSavedInstanceState = null;
            return;
        }
        binder.obtainMessage(4).sendToTarget();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        Object tag = v.getTag();
        if (tag instanceof ApplicationInfo) {
            Intent intent = ((ApplicationInfo) tag).intent;
            int[] pos = new int[2];
            v.getLocationOnScreen(pos);
            intent.setSourceBounds(new Rect(pos[0], pos[1], pos[0] + v.getWidth(), pos[1] + v.getHeight()));
            startActivitySafely(intent);
            return;
        }
        if (tag instanceof FolderInfo) {
            handleFolderClick((FolderInfo) tag);
        }
    }

    void startActivitySafely(Intent intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        this.MenuManagerBackKeyDownInfo = false;
        try {
            if (SystemProperties.get("ro.hardware").equals(aries_model_name)) {
                Power.acquireDVFSlock(0, 1000);
            }
            boolean phoneOffhook = false;
            try {
                TelephonyManager tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
                if (tm != null && tm.getCallState() == TelephonyManager.CALL_STATE_OFFHOOK) {
                    phoneOffhook = true;
                }
            } catch (Throwable e) {
                Log.w(LOG_TAG, "TelephonyManager getCallState failed", e);
            }
            if (!phoneOffhook) {
                try {
                    ITelephony phone = ITelephony.Stub.asInterface(ServiceManager.checkService("phone"));
                    if (phone != null) {
                        try {
                            Method isOffhookMethod = phone.getClass().getMethod("isOffhook");
                            Object res = isOffhookMethod.invoke(phone);
                            phoneOffhook = Boolean.TRUE.equals(res);
                        } catch (NoSuchMethodException e) {
                            phoneOffhook = phone.isOffhook();
                        }
                    }
                } catch (Throwable e) {
                    Log.w(LOG_TAG, "phone.isOffhook() failed", e);
                }
            }
            if (intent.getComponent() != null) {
                if (intent.getComponent().getPackageName().equals("com.sec.android.app.dialertab") && phoneOffhook) {
                    try {
                        ITelephony phone = ITelephony.Stub.asInterface(ServiceManager.checkService("phone"));
                        if (phone != null) {
                            try {
                                Method showCallScreenMethod = phone.getClass().getMethod("showCallScreen");
                                showCallScreenMethod.invoke(phone);
                            } catch (NoSuchMethodException e) {
                                phone.showCallScreen();
                            }
                            return;
                        }
                    } catch (Throwable e2) {
                        Log.w(LOG_TAG, "phone.showCallScreen() failed", e2);
                        return;
                    }
                }
                startActivity(intent);
                return;
            }
            startActivity(intent);
        } catch (ActivityNotFoundException e3) {
            Toast.makeText(this, R.string.activity_not_found, Toast.LENGTH_SHORT).show();
        } catch (SecurityException e4) {
            Toast.makeText(this, R.string.activity_not_found, Toast.LENGTH_SHORT).show();
            Log.e(LOG_TAG, "Launcher does not have the permission to launch " + intent + ". Make sure to create a MAIN intent-filter for the corresponding activity or use the exported attribute for this activity.", e4);
        }
    }

    private void handleFolderClick(FolderInfo folderInfo) {
        if (!folderInfo.opened) {
            closeFolder();
            openFolder(folderInfo);
            return;
        }
        Folder openFolder = this.mWorkspace.getFolderForTag(folderInfo);
        if (openFolder != null) {
            int folderScreen = this.mWorkspace.getScreenForView(openFolder);
            closeFolder(openFolder);
            if (folderScreen != this.mWorkspace.getCurrentScreen()) {
                closeFolder();
                openFolder(folderInfo);
            }
        }
    }

    private void openFolder(FolderInfo folderInfo) {
        Folder openFolder;
        if (folderInfo instanceof UserFolderInfo) {
            openFolder = UserFolder.fromXml(this);
        } else if (folderInfo instanceof LiveFolderInfo) {
            openFolder = LiveFolder.fromXml(this, folderInfo);
        } else {
            return;
        }
        openFolder.setDragger(this.mDragLayer);
        openFolder.setLauncher(this);
        openFolder.bind(folderInfo);
        folderInfo.opened = true;
        this.mWorkspace.addInScreen(openFolder, folderInfo.screen, 0, 0, 4, 4);
        openFolder.onOpen();
    }

    boolean isWorkspaceLocked() {
        return this.mDesktopLocked;
    }

    @Override // android.view.View.OnLongClickListener
    public boolean onLongClick(View v) {
        if (this.mDesktopLocked) {
            return false;
        }
        if (!(v instanceof CellLayout)) {
            v = (View) v.getParent();
        }
        CellLayout.CellInfo cellInfo = (CellLayout.CellInfo) v.getTag();
        if (cellInfo == null) {
            return true;
        }
        if (this.mWorkspace.allowLongPress()) {
            if (cellInfo.cell == null) {
                if (cellInfo.valid) {
                    this.mWorkspace.setAllowLongPress(false);
                    showAddDialog(cellInfo);
                }
            } else if (!(cellInfo.cell instanceof Folder)) {
                this.mWorkspace.startDrag(cellInfo);
            }
        }
        return true;
    }

    static LauncherModel getModel() {
        return sModel;
    }

    void closeAllApplications() {
        this.mMenuManager.close();
    }

    View getDrawerHandle() {
        return this.mAppShortcutZone;
    }

    Workspace getWorkspace() {
        return this.mWorkspace;
    }

    SamsungWidgetPackageManager getSamsungWidgetPackageManager() {
        return this.mSamsungWidgetPackageManager;
    }

    AppShortcutZone getAppShortcutZone() {
        return this.mAppShortcutZone;
    }

    MenuManager getMenuManager() {
        return this.mMenuManager;
    }

    MenuDrawer getMenuDrawer() {
        return this.mMenuDrawer;
    }

    DragLayer getDragLayer() {
        return this.mDragLayer;
    }

    boolean isAddWidgetState() {
        return this.mAddWidgetType != 0;
    }

    @Override // android.app.Activity
    protected Dialog onCreateDialog(int id) {
        switch (id) {
            case 1:
                return new CreateShortcut().createDialog();
            case 2:
                return new RenameFolder().createDialog();
            case 3:
                return new CreateSamsungWidget().createDialog();
            case 4:
                return new TextDialog().createDialog(id);
            case 5:
                return new TextDialog().createDialog(id);
            case 6:
                return new TextDialog().createDialog(id);
            case 7:
                return new TextDialog().createDialog(id);
            default:
                return super.onCreateDialog(id);
        }
    }

    @Override // android.app.Activity
    protected void onPrepareDialog(int id, Dialog dialog) {
        switch (id) {
            case 2:
                if (this.mFolderInfo != null) {
                    EditText input = (EditText) dialog.findViewById(R.id.folder_name);
                    CharSequence text = this.mFolderInfo.title;
                    input.setText(text);
                    input.selectAll();
                }
                break;
        }
    }

    void showRenameDialog(FolderInfo info) {
        this.mFolderInfo = info;
        this.mWaitingForResult = true;
        showDialog(2);
    }

    private void showAddDialog(CellLayout.CellInfo cellInfo) {
        this.mAddItemCellInfo = cellInfo;
        this.mWaitingForResult = true;
        showDialog(1);
    }

    public void pickShortcut(int requestCode, int title) {
        Bundle bundle = new Bundle();
        ArrayList<String> shortcutNames = new ArrayList<>();
        shortcutNames.add(getString(R.string.group_applications_shortcut));
        bundle.putStringArrayList("android.intent.extra.shortcut.NAME", shortcutNames);
        ArrayList<Intent.ShortcutIconResource> shortcutIcons = new ArrayList<>();
        shortcutIcons.add(Intent.ShortcutIconResource.fromContext(this, R.drawable.ic_launcher_application));
        bundle.putParcelableArrayList("android.intent.extra.shortcut.ICON_RESOURCE", shortcutIcons);
        Intent pickIntent = new Intent("android.intent.action.PICK_ACTIVITY");
        pickIntent.putExtra("android.intent.extra.INTENT", new Intent("android.intent.action.CREATE_SHORTCUT"));
        pickIntent.putExtra("android.intent.extra.TITLE", getText(title));
        pickIntent.putExtras(bundle);
        startActivityForResult(pickIntent, requestCode);
    }

    private class RenameFolder {
        private EditText mInput;

        RenameFolder() {
        }

        Dialog createDialog() {
            Launcher.this.mWaitingForResult = true;
            View layout = View.inflate(Launcher.this, R.layout.rename_folder, null);
            this.mInput = (EditText) layout.findViewById(R.id.folder_name);
            AlertDialog.Builder builder = new AlertDialog.Builder(Launcher.this);
            builder.setIcon(0);
            builder.setTitle(Launcher.this.getString(R.string.rename_folder_title));
            builder.setCancelable(true);
            builder.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.sec.android.app.twlauncher.Launcher.RenameFolder.1
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    RenameFolder.this.cleanup();
                }
            });
            builder.setNegativeButton(Launcher.this.getString(R.string.cancel_action), new DialogInterface.OnClickListener() { // from class: com.sec.android.app.twlauncher.Launcher.RenameFolder.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    RenameFolder.this.cleanup();
                }
            });
            builder.setPositiveButton(Launcher.this.getString(R.string.rename_action), new DialogInterface.OnClickListener() { // from class: com.sec.android.app.twlauncher.Launcher.RenameFolder.3
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    RenameFolder.this.changeFolderName();
                }
            });
            builder.setView(layout);
            AlertDialog dialog = builder.create();
            Launcher.this.mWorkspace.lock();
            return dialog;
        }

        public void changeFolderName() {
            String name = this.mInput.getText().toString();
            if (!TextUtils.isEmpty(name)) {
                Launcher.this.mFolderInfo = Launcher.sModel.findFolderById(Launcher.this.mFolderInfo.id);
                Launcher.this.mFolderInfo.title = name;
                LauncherModel.updateItemInDatabase(Launcher.this, Launcher.this.mFolderInfo);
                if (Launcher.this.mDesktopLocked) {
                    Launcher.this.mMenuManager.lock();
                    Launcher.sModel.loadUserItems(false, Launcher.this, false, false);
                } else {
                    FolderIcon folderIcon = (FolderIcon) Launcher.this.mWorkspace.getViewForTag(Launcher.this.mFolderInfo);
                    if (folderIcon == null) {
                        Launcher.this.mDesktopLocked = true;
                        Launcher.this.mMenuManager.lock();
                        Launcher.sModel.loadUserItems(false, Launcher.this, false, false);
                    } else {
                        folderIcon.setText(name);
                        Launcher.this.getWorkspace().requestLayout();
                    }
                }
            }
            cleanup();
        }

        public void cleanup() {
            Launcher.this.mWorkspace.unlock();
            Launcher.this.dismissDialog(2);
            Launcher.this.mWaitingForResult = false;
            Launcher.this.mFolderInfo = null;
        }
    }

    private class CreateShortcut implements DialogInterface.OnCancelListener, DialogInterface.OnClickListener, DialogInterface.OnDismissListener {
        private AddAdapter mAdapter;

        CreateShortcut() {
        }

        Dialog createDialog() {
            Launcher.this.mWaitingForResult = true;
            this.mAdapter = new AddAdapter(Launcher.this);
            AlertDialog.Builder builder = new AlertDialog.Builder(Launcher.this);
            builder.setTitle(Launcher.this.getString(R.string.openwizard_settings_title));
            builder.setAdapter(this.mAdapter, this);
            builder.setInverseBackgroundForced(true);
            AlertDialog dialog = builder.create();
            dialog.setOnCancelListener(this);
            dialog.setOnDismissListener(this);
            Launcher.this.mWorkspace.lock();
            return dialog;
        }

        @Override // android.content.DialogInterface.OnCancelListener
        public void onCancel(DialogInterface dialog) {
            Launcher.this.mWaitingForResult = false;
            cleanup();
        }

        @Override // android.content.DialogInterface.OnDismissListener
        public void onDismiss(DialogInterface dialog) {
            Launcher.this.mWorkspace.unlock();
        }

        private void cleanup() {
            Launcher.this.mWorkspace.unlock();
            Launcher.this.dismissDialog(1);
        }

        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialog, int which) {
            Resources res = Launcher.this.getResources();
            cleanup();
            AddAdapter.ListItem item = (AddAdapter.ListItem) this.mAdapter.getItem(which);
            int actionTag = item != null ? item.actionTag : which;
            switch (actionTag) {
                case AddAdapter.ITEM_OPENWIZARD_SETTINGS:
                    OpenWizardSettings.showMainDialog(Launcher.this);
                    break;
                case AddAdapter.ITEM_SAMSUNG_WIDGET:
                    if (!Launcher.this.checkMoreContents()) {
                        Launcher.this.mWaitingForResult = true;
                        Launcher.this.showDialog(3);
                    } else {
                        Launcher.this.runMoreContents();
                    }
                    break;
                case AddAdapter.ITEM_APPWIDGET:
                    int appWidgetId = Launcher.this.mAppWidgetHost.allocateAppWidgetId();
                    Intent pickIntent = new Intent("android.appwidget.action.APPWIDGET_PICK");
                    pickIntent.putExtra("appWidgetId", appWidgetId);
                    ArrayList<AppWidgetProviderInfo> customInfo = new ArrayList<>();
                    AppWidgetProviderInfo info = new AppWidgetProviderInfo();
                    info.provider = new ComponentName(Launcher.this.getPackageName(), "XXX.YYY");
                    info.label = Launcher.this.getString(R.string.group_search);
                    info.icon = R.drawable.ic_search_widget;
                    customInfo.add(info);
                    pickIntent.putParcelableArrayListExtra("customInfo", customInfo);
                    ArrayList<Bundle> customExtras = new ArrayList<>();
                    Bundle b = new Bundle();
                    b.putString(Launcher.EXTRA_CUSTOM_WIDGET, Launcher.SEARCH_WIDGET);
                    customExtras.add(b);
                    pickIntent.putParcelableArrayListExtra("customExtras", customExtras);
                    Launcher.this.startActivityForResult(pickIntent, 9);
                    break;
                case AddAdapter.ITEM_SHORTCUT:
                    Launcher.this.pickShortcut(7, R.string.title_select_shortcut);
                    break;
                case AddAdapter.ITEM_LIVE_FOLDER:
                    Bundle bundle = new Bundle();
                    ArrayList<String> shortcutNames = new ArrayList<>();
                    shortcutNames.add(res.getString(R.string.group_folder));
                    bundle.putStringArrayList("android.intent.extra.shortcut.NAME", shortcutNames);
                    ArrayList<Intent.ShortcutIconResource> shortcutIcons = new ArrayList<>();
                    shortcutIcons.add(Intent.ShortcutIconResource.fromContext(Launcher.this, R.drawable.ic_launcher_folder));
                    bundle.putParcelableArrayList("android.intent.extra.shortcut.ICON_RESOURCE", shortcutIcons);
                    Intent pickIntent2 = new Intent("android.intent.action.PICK_ACTIVITY");
                    pickIntent2.putExtra("android.intent.extra.INTENT", new Intent("android.intent.action.CREATE_LIVE_FOLDER"));
                    pickIntent2.putExtra("android.intent.extra.TITLE", Launcher.this.getText(R.string.title_select_live_folder));
                    pickIntent2.putExtras(bundle);
                    Launcher.this.startActivityForResult(pickIntent2, 8);
                    break;
                case AddAdapter.ITEM_WALLPAPER:
                    Launcher.this.startWallpaper();
                    break;
            }
        }
    }

    private class CreateSamsungWidget implements DialogInterface.OnCancelListener, DialogInterface.OnClickListener, DialogInterface.OnDismissListener {
        SamsungWidgetAdapter mAdapter;

        CreateSamsungWidget() {
        }

        Dialog createDialog() {
            Launcher.this.mWaitingForResult = true;
            AlertDialog.Builder builder = new AlertDialog.Builder(Launcher.this);
            builder.setTitle(Launcher.this.getString(R.string.choose_widget));
            ArrayList<SamsungAppWidgetItem> items = (ArrayList) Launcher.this.mSamsungWidgetPackageManager.getWidgetItems().clone();
            this.mAdapter = new SamsungWidgetAdapter(Launcher.this, items);
            Launcher.this.putInstalledAppWidgets(this.mAdapter);
            Launcher.this.putSamsungApps(this.mAdapter);
            builder.setAdapter(this.mAdapter, this);
            this.mAdapter.sort(new LauncherModel.SamsungAppWidgetItemComparator());
            builder.setInverseBackgroundForced(true);
            AlertDialog dialog = builder.create();
            dialog.setOnCancelListener(this);
            dialog.setOnDismissListener(this);
            Launcher.this.mWorkspace.lock();
            return dialog;
        }

        @Override // android.content.DialogInterface.OnCancelListener
        public void onCancel(DialogInterface dialog) {
            Launcher.this.mWaitingForResult = false;
            cleanup();
        }

        @Override // android.content.DialogInterface.OnDismissListener
        public void onDismiss(DialogInterface dialog) {
            Launcher.this.mWorkspace.unlock();
            this.mAdapter = null;
        }

        private void cleanup() {
            Launcher.this.mWorkspace.unlock();
            Launcher.this.removeDialog(3);
        }

        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialog, int which) {
            cleanup();
            SamsungAppWidgetItem item = this.mAdapter.getItem(which);
            if (item.defaultAppWidget) {
                int appWidgetId = Launcher.this.mAppWidgetHost.allocateAppWidgetId();
                Intent intent = new Intent();
                intent.setClassName(item.mPackageName, item.mClassName);
                intent.putExtra("appWidgetId", appWidgetId);
                try {
                    LauncherProvider.bindAppWidgetId(Launcher.this.mAppWidgetManager, appWidgetId, intent.getComponent());
                    Launcher.this.onActivityResult(5, -1, intent);
                    return;
                } catch (IllegalArgumentException e) {
                    return;
                }
            }
            if (item.mIntent != null) {
                Launcher.this.startActivitySafely(item.mIntent);
            } else {
                Launcher.this.addSamsungWidget(item);
            }
        }
    }

    private class TextDialog implements DialogInterface.OnDismissListener {
        int mId;

        TextDialog() {
        }

        Dialog createDialog(int id) {
            this.mId = id;
            Launcher.this.mWaitingForResult = true;
            AlertDialog.Builder builder = new AlertDialog.Builder(Launcher.this);
            if (id == 4) {
                builder.setIcon(android.R.drawable.ic_dialog_alert);
                builder.setTitle(Launcher.this.getString(R.string.Delete_homescreen_application));
                builder.setMessage(R.string.application_delete);
            } else if (id == 5) {
                builder.setMessage(R.string.menuedit_discard);
            } else if (id == 6) {
                builder.setMessage(Launcher.this.getString(R.string.homescreenedit_discard));
            } else if (id == 7) {
                builder.setIcon(android.R.drawable.ic_dialog_alert);
                builder.setTitle(Launcher.this.getString(R.string.Delete_homescreen_application));
                builder.setMessage(Launcher.this.getString(R.string.homescreenedit_delete));
            }
            builder.setCancelable(true);
            builder.setNegativeButton(Launcher.this.getString(R.string.cancel_action), new DialogInterface.OnClickListener() { // from class: com.sec.android.app.twlauncher.Launcher.TextDialog.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    TextDialog.this.cleanup();
                }
            });
            builder.setPositiveButton(Launcher.this.getString(R.string.rename_action), new DialogInterface.OnClickListener() { // from class: com.sec.android.app.twlauncher.Launcher.TextDialog.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    int id2 = TextDialog.this.mId;
                    if (id2 == 4) {
                        Launcher.this.uninstallPackage();
                        return;
                    }
                    if (id2 == 5) {
                        Launcher.this.menudiscard();
                        TextDialog.this.cleanup();
                    } else if (id2 == 6) {
                        Launcher.this.closeHomeScreenEdit();
                        TextDialog.this.cleanup();
                    } else if (id2 == 7) {
                        Launcher.this.mHomeScreenEdit.removeScreen(Launcher.this.mParam);
                        TextDialog.this.cleanup();
                    }
                }
            });
            AlertDialog dialog = builder.create();
            dialog.setOnDismissListener(this);
            return dialog;
        }

        @Override // android.content.DialogInterface.OnDismissListener
        public void onDismiss(DialogInterface dialog) {
        }

        public void cleanup() {
            Launcher.this.mUninstallPackageName = null;
            Launcher.this.mWaitingForResult = false;
            Launcher.this.mParam = -1;
        }
    }

    private class ApplicationsIntentReceiver extends BroadcastReceiver {
        ApplicationsIntentReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            String packageName = intent.getData().getSchemeSpecificPart();
            boolean replacing = intent.getBooleanExtra("android.intent.extra.REPLACING", false);
            if (!"android.intent.action.PACKAGE_CHANGED".equals(action)) {
                if ("android.intent.action.PACKAGE_REMOVED".equals(action)) {
                    if (!replacing) {
                        Launcher.this.removeShortcutsForPackage(packageName);
                        if (Launcher.this.mSamsungWidgetPackageManager != null) {
                            Launcher.this.mSamsungWidgetPackageManager.removePackage(Launcher.this, packageName);
                        }
                        if (Launcher.this.mExec == null) {
                            Launcher.sModel.removePackage(Launcher.this, packageName);
                        } else {
                            final LauncherModel.PackageInfo packageInfo = Launcher.sModel.removePackageUi(Launcher.this, packageName);
                            if (packageInfo != null) {
                                Launcher.this.mExec.submit(new Runnable() { // from class: com.sec.android.app.twlauncher.Launcher.ApplicationsIntentReceiver.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        LauncherModel.removePackageBackground(Launcher.this, packageInfo);
                                    }
                                });
                            }
                        }
                    }
                } else if (!replacing) {
                    if (Launcher.this.mExec == null) {
                        if (Launcher.this.mSamsungWidgetPackageManager != null) {
                            Launcher.this.mSamsungWidgetPackageManager.addPackage(Launcher.this, packageName);
                        }
                        Launcher.sModel.addPackage(Launcher.this, packageName);
                    } else {
                        Launcher.this.mExec.submit(new Runnable() { // from class: com.sec.android.app.twlauncher.Launcher.ApplicationsIntentReceiver.2
                            @Override // java.lang.Runnable
                            public void run() {
                                Launcher.this.triggerModelAdd(packageName);
                            }
                        });
                    }
                } else if (Launcher.this.mExec == null) {
                    if (Launcher.this.mSamsungWidgetPackageManager != null) {
                        Launcher.this.mSamsungWidgetPackageManager.updatePackage(Launcher.this, packageName);
                    }
                    Launcher.sModel.updatePackage(Launcher.this, packageName);
                    Launcher.this.updateShortcutsForPackage(packageName);
                } else {
                    Launcher.this.mExec.submit(new Runnable() { // from class: com.sec.android.app.twlauncher.Launcher.ApplicationsIntentReceiver.3
                        @Override // java.lang.Runnable
                        public void run() {
                            Launcher.this.triggerModelUpdate(packageName);
                        }
                    });
                }
                Launcher.this.removeDialog(1);
                Launcher.this.removeDialog(3);
                return;
            }
            if (packageName.equals("com.android.stk")) {
                Launcher.sModel.removePackage(Launcher.this, packageName);
            }
            Launcher.sModel.syncPackage(Launcher.this, packageName);
        }
    }

    public void triggerModelAdd(String packageName) {
        if (this.mSamsungWidgetPackageManager != null) {
            this.mSamsungWidgetPackageManager.addPackage(this, packageName);
        }
        final LauncherModel.PackageInfo packageInfo = sModel.getPackageInfo(getPackageManager(), packageName);
        sModel.addPackageBackground(this, packageInfo);
        runOnUiThread(new Runnable() { // from class: com.sec.android.app.twlauncher.Launcher.6
            @Override // java.lang.Runnable
            public void run() {
                Launcher.sModel.addPackageUi(Launcher.this, packageInfo);
            }
        });
    }

    public void triggerModelUpdate(String packageName) {
        if (this.mSamsungWidgetPackageManager != null) {
            this.mSamsungWidgetPackageManager.updatePackage(this, packageName);
        }
        final LauncherModel.PackageInfo packageInfo = sModel.getPackageInfo(getPackageManager(), packageName);
        sModel.updatePackageBackground(this, packageInfo);
        runOnUiThread(new Runnable() { // from class: com.sec.android.app.twlauncher.Launcher.7
            @Override // java.lang.Runnable
            public void run() {
                Launcher.sModel.updatePackageUi(Launcher.this, packageInfo);
                Launcher.this.updateShortcutsForPackage(packageInfo.getName());
            }
        });
    }

    private class CloseSystemDialogsIntentReceiver extends BroadcastReceiver {
        CloseSystemDialogsIntentReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            Launcher.this.closeSystemDialogs();
        }
    }

    private class FavoritesChangeObserver extends ContentObserver {
        public FavoritesChangeObserver() {
            super(new Handler());
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            Launcher.this.onFavoritesChanged();
        }
    }

    private class AppWidgetResetObserver extends ContentObserver {
        public AppWidgetResetObserver() {
            super(new Handler());
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            Launcher.this.onAppWidgetReset();
        }
    }

    private class BadgeChangeObserver extends ContentObserver {
        public BadgeChangeObserver() {
            super(new Handler());
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            if (Launcher.this.mIsActive) {
                Launcher.this.mHandler.removeCallbacks(Launcher.this.mRunBadgeChanged);
                Launcher.this.mHandler.post(Launcher.this.mRunBadgeChanged);
            } else {
                Launcher.this.mIsChangedBadge = true;
            }
        }
    }

    private static class DesktopBinder extends Handler implements MessageQueue.IdleHandler {
        static final int ITEMS_COUNT = 6;
        static final int MESSAGE_BIND_APPWIDGETS = 2;
        static final int MESSAGE_BIND_DRAWER = 3;
        static final int MESSAGE_BIND_ITEMS = 1;
        static final int MESSAGE_BIND_SAMSUNG_APPWIDGETS = 4;
        private final LinkedList<LauncherAppWidgetInfo> mAppWidgets;
        private final ApplicationsAdapter mDrawerAdapter;
        private final WeakReference<Launcher> mLauncher;
        private final LinkedList<SamsungAppWidgetInfo> mSAppWidgets;
        private final ArrayList<ItemInfo> mShortcuts;
        public boolean mTerminate = false;

        DesktopBinder(Launcher launcher, ArrayList<ItemInfo> shortcuts, ArrayList<LauncherAppWidgetInfo> appWidgets, ApplicationsAdapter drawerAdapter, ArrayList<SamsungAppWidgetInfo> sappWidgets) {
            this.mLauncher = new WeakReference<>(launcher);
            this.mShortcuts = shortcuts;
            this.mDrawerAdapter = drawerAdapter;
            int currentScreen = launcher.mWorkspace.getCurrentScreen();
            int size = appWidgets.size();
            this.mAppWidgets = new LinkedList<>();
            int ssize = sappWidgets.size();
            this.mSAppWidgets = new LinkedList<>();
            for (int i = 0; i < size; i++) {
                LauncherAppWidgetInfo appWidgetInfo = appWidgets.get(i);
                if (appWidgetInfo.screen == currentScreen) {
                    this.mAppWidgets.addFirst(appWidgetInfo);
                } else {
                    this.mAppWidgets.addLast(appWidgetInfo);
                }
            }
            for (int i2 = 0; i2 < ssize; i2++) {
                SamsungAppWidgetInfo sappWidgetInfo = sappWidgets.get(i2);
                if (sappWidgetInfo.screen == currentScreen) {
                    this.mSAppWidgets.addFirst(sappWidgetInfo);
                } else {
                    this.mSAppWidgets.addLast(sappWidgetInfo);
                }
            }
        }

        public void startBindingItems() {
            obtainMessage(1, 0, this.mShortcuts.size()).sendToTarget();
        }

        public void startBindingDrawer() {
            obtainMessage(3).sendToTarget();
        }

        public void startBindingAppWidgetsWhenIdle() {
            MessageQueue messageQueue = Looper.myQueue();
            messageQueue.addIdleHandler(this);
        }

        @Override // android.os.MessageQueue.IdleHandler
        public boolean queueIdle() {
            startBindingAppWidgets();
            return false;
        }

        public void startBindingAppWidgets() {
            obtainMessage(2).sendToTarget();
        }

        public void startBindingSamsungAppWidgets() {
            obtainMessage(4).sendToTarget();
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            Launcher launcher = this.mLauncher.get();
            if (launcher != null && !this.mTerminate) {
                switch (msg.what) {
                    case 1:
                        launcher.bindItems(this, this.mShortcuts, msg.arg1, msg.arg2);
                        break;
                    case 2:
                        launcher.bindAppWidgets(this, this.mAppWidgets);
                        break;
                    case 3:
                        launcher.bindDrawer(this, this.mDrawerAdapter);
                        break;
                    case 4:
                        if (launcher.getSamsungWidgetPackageManager().isWidgetLoaded()) {
                            launcher.bindSamsungAppWidgets(this, this.mSAppWidgets);
                        } else {
                            startBindingSamsungAppWidgets();
                        }
                        break;
                }
            }
        }
    }

    void menusave() {
        AppShortcutZone handle = this.mAppShortcutZone;
        MenuManager menumanager = this.mMenuManager;
        this.mMenuManager.stopUpdateDB();
        int topAppCount = handle.getChildCount();
        for (int i = 0; i < topAppCount; i++) {
            View appView = handle.getChildAt(i);
            Object tag = appView.getTag();
            if (tag instanceof ApplicationInfo) {
                ApplicationInfo appInfo = (ApplicationInfo) tag;
                if (appInfo.topNum != i || appInfo.pageNum != 65535 || appInfo.cellNum != 65535) {
                    appInfo.topNum = i;
                    appInfo.pageNum = LauncherModel.DEFAULT_NUMBER;
                    appInfo.cellNum = LauncherModel.DEFAULT_NUMBER;
                    appInfo.isUpdated = false;
                    appInfo.editTopNum = i;
                    appInfo.editPageNum = LauncherModel.DEFAULT_NUMBER;
                    appInfo.editCellNum = LauncherModel.DEFAULT_NUMBER;
                    LauncherModel.updateAppToDatabase(this, appInfo);
                }
            }
        }
        int menuPageCount = menumanager.getChildCount();
        int pageNum = 0;
        for (int i2 = 0; i2 < menuPageCount; i2++) {
            AppMenu menu = (AppMenu) menumanager.getChildAt(i2);
            int menuAppCount = menu.getChildCount();
            for (int j = 0; j < menuAppCount; j++) {
                View appView2 = menu.getChildAt(j);
                Object tag2 = appView2.getTag();
                if (tag2 instanceof ApplicationInfo) {
                    ApplicationInfo appInfo2 = (ApplicationInfo) tag2;
                    if (appInfo2.topNum != 65535 || appInfo2.pageNum != pageNum || appInfo2.cellNum != j) {
                        boolean preSave = false;
                        if (appInfo2.topNum != 65535) {
                            preSave = true;
                        }
                        appInfo2.topNum = LauncherModel.DEFAULT_NUMBER;
                        appInfo2.pageNum = pageNum;
                        appInfo2.cellNum = j;
                        appInfo2.isUpdated = false;
                        appInfo2.editTopNum = LauncherModel.DEFAULT_NUMBER;
                        appInfo2.editPageNum = pageNum;
                        appInfo2.editCellNum = j;
                        if (preSave) {
                            LauncherModel.updateAppToDatabase(this, appInfo2);
                        }
                    } else {
                        appInfo2.editTopNum = appInfo2.topNum;
                        appInfo2.editPageNum = appInfo2.pageNum;
                        appInfo2.editCellNum = appInfo2.cellNum;
                    }
                }
            }
            if (menuAppCount > 0) {
                pageNum++;
            }
        }
    }

    void menudiscard() {
        ApplicationsAdapter menuAdapter = sModel.getApplicationsAdapter();
        if (menuAdapter != null) {
            int count = menuAdapter.getCount();
            for (int i = 0; i < count; i++) {
                ApplicationInfo info = menuAdapter.getItem(i);
                info.editTopNum = info.topNum;
                info.editPageNum = info.pageNum;
                info.editCellNum = info.cellNum;
            }
        }
        this.mMenuManager.setMode(0);
        this.mAppShortcutZone.updateApplications();
    }

    void showDiscardMenuEdit() {
        showDialog(5);
    }

    void showDeleteApplication(String packageName) {
        this.mUninstallPackageName = packageName;
        showDialog(4);
    }

    void uninstallPackage() {
        this.mMenuManager.lock();
        PackageDeleteObserver observer = new PackageDeleteObserver();
        try {
            java.lang.reflect.Method deletePackageMethod = getPackageManager().getClass().getMethod("deletePackage", String.class, IPackageDeleteObserver.class, int.class);
            deletePackageMethod.invoke(getPackageManager(), this.mUninstallPackageName, observer, 0);
        } catch (Exception e) {
            Log.e(LOG_TAG, "uninstallPackage() " + e);
            this.mMenuManager.unlock();
        }
        this.mUninstallPackageName = null;
    }

    class PackageDeleteObserver extends IPackageDeleteObserver.Stub {
        PackageDeleteObserver() {
        }

        public void packageDeleted(boolean succeeded) {
            Message msg = Launcher.this.mHandler.obtainMessage(1);
            msg.arg1 = succeeded ? 1 : 0;
            Launcher.this.mHandler.sendMessage(msg);
        }
    }



    void showHomeScreenEditDiscard() {
        showDialog(6);
    }

    void showHomeScreenEditDelete(int index) {
        this.mParam = index;
        showDialog(7);
    }

    void completeHomeScreenEdit(ArrayList<Integer> editedList, int currentScreen) {
        ViewGroup vg;
        int itemCount;
        if (editedList != null) {
            int count = editedList.size();
            Workspace workspace = this.mWorkspace;
            int oldCount = workspace.getChildCount();
            boolean changed = false;
            if (oldCount == count) {
                for (int i = 0; i < count; i++) {
                    if (i != editedList.get(i).intValue()) {
                        changed = true;
                        break;
                    }
                }
            } else {
                changed = true;
            }
            if (changed) {
                View[] tmpView = new View[count];
                for (int i2 = 0; i2 < count; i2++) {
                    int screenNum = editedList.get(i2).intValue();
                    if (screenNum != -1) {
                        tmpView[i2] = workspace.getChildAt(screenNum);
                        if (i2 != screenNum && (itemCount = (vg = (ViewGroup) tmpView[i2]).getChildCount()) > 0) {
                            for (int j = 0; j < itemCount; j++) {
                                Object tag = vg.getChildAt(j).getTag();
                                if (tag != null && (tag instanceof ItemInfo)) {
                                    ItemInfo item = (ItemInfo) tag;
                                    if (item.screen != i2) {
                                        item.screen = i2;
                                        LauncherModel.updateItemInDatabase(this, item);
                                    }
                                }
                            }
                        }
                    } else {
                        CellLayout cell = (CellLayout) LayoutInflater.from(this).inflate(R.layout.workspace_screen, (ViewGroup) workspace, false);
                        cell.setOnLongClickListener(this);
                        tmpView[i2] = cell;
                    }
                    tmpView[i2].setId(getCellLayoutId(i2));
                }
                ArrayList<View> deleteItems = new ArrayList<>();
                for (int i3 = 0; i3 < oldCount; i3++) {
                    boolean removed = true;
                    ViewGroup child = (ViewGroup) workspace.getChildAt(i3);
                    for (int k = 0; k < count; k++) {
                        if (child == tmpView[k]) {
                            removed = false;
                            break;
                        }
                    }
                    if (removed) {
                        int childCount = child.getChildCount();
                        for (int j2 = 0; j2 < childCount; j2++) {
                            View itemView = child.getChildAt(j2);
                            if (itemView != null) {
                                deleteItems.add(itemView);
                            }
                        }
                    }
                }
                if (deleteItems.size() > 0) {
                    removeItems(deleteItems);
                }
                workspace.removeAllViews();
                for (int i4 = 0; i4 < count; i4++) {
                    ViewGroup.LayoutParams lp = tmpView[i4].getLayoutParams();
                    if (lp == null) {
                        lp = new ViewGroup.LayoutParams(-1, -1);
                    }
                    workspace.addView(tmpView[i4], lp);
                }
                workspace.ignoreRestore(true);
                workspace.setCurrentScreen(currentScreen);
                setScreen(currentScreen);
                workspace.resumeScreen(currentScreen);
                SharedPreferences.Editor ed = this.mPrefs.edit();
                ed.putInt(PREFERENCES_SCREENCOUNT, count);
                ed.putInt(PREFERENCES_CURRENTSCREEN, currentScreen);
                ed.commit();
            }
        }
    }

    private int getCellLayoutId(int index) {
        switch (index) {
            case 0:
                return R.id.cell1;
            case 1:
                return R.id.cell2;
            case 2:
                return R.id.cell3;
            case 3:
                return R.id.cell4;
            case 4:
                return R.id.cell5;
            case 5:
                return R.id.cell6;
            case 6:
                return R.id.cell7;
            default:
                return -1;
        }
    }

    public void saveScreenInfo() {
        SharedPreferences.Editor ed = this.mPrefs.edit();
        ed.putInt(PREFERENCES_SCREENCOUNT, this.mWorkspace.getChildCount());
        ed.putInt(PREFERENCES_CURRENTSCREEN, sScreen);
        ed.commit();
    }

    private boolean sendFakeCall(KeyEvent event) {
        if ((event.getFlags() & 128) != 0 || event.getKeyCode() != 25) {
            return false;
        }
        boolean isFakeCallEnabled = Settings.System.getInt(getBaseContext().getContentResolver(), "fakecall_mode", 0) == 1;
        if (!isFakeCallEnabled) {
            return false;
        }
        Intent intent = new Intent("com.android.phone.FakeCall");
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        getBaseContext().startActivity(intent);
        return true;
    }

    void putInstalledAppWidgets(SamsungWidgetAdapter adapter) {
        List<AppWidgetProviderInfo> appWidgets = this.mAppWidgetManager.getInstalledProviders();
        PackageManager packagerManager = getPackageManager();
        int size = appWidgets.size();
        for (int i = 0; i < size; i++) {
            AppWidgetProviderInfo info = appWidgets.get(i);
            if (info.provider.getPackageName().contains(SamsungAppWidgetPackageName)) {
                SamsungAppWidgetItem item = new SamsungAppWidgetItem(info.provider.getPackageName());
                item.mClassName = info.provider.getClassName();
                item.mWidgetTitle = info.label;
                if (info.icon != 0) {
                    item.mWidgetIcon = Utilities.createIconThumbnail(packagerManager.getDrawable(info.provider.getPackageName(), info.icon, null), this);
                    if (item.mWidgetIcon == null) {
                        Log.w(LOG_TAG, "Can't load icon drawable 0x" + Integer.toHexString(info.icon) + " for provider: " + info.provider);
                    }
                }
                item.defaultAppWidget = true;
                adapter.add(item);
            }
        }
    }

    private void removeItems(ArrayList<View> items) {
        int count = items.size();
        for (int i = 0; i < count; i++) {
            View view = items.get(i);
            Object tag = view.getTag();
            if (tag != null) {
                ItemInfo item = (ItemInfo) tag;
                if (item.container == -100) {
                    if (item instanceof SamsungAppWidgetInfo) {
                        getModel().removeDesktopSamsungAppWidget((SamsungAppWidgetInfo) item);
                    } else if (item instanceof LauncherAppWidgetInfo) {
                        getModel().removeDesktopAppWidget((LauncherAppWidgetInfo) item);
                    } else {
                        getModel().removeDesktopItem(item);
                    }
                } else if (view instanceof UserFolder) {
                    UserFolder userFolder = (UserFolder) view;
                    getModel().removeUserFolderItem((UserFolderInfo) userFolder.getInfo(), item);
                }
                if (item instanceof UserFolderInfo) {
                    UserFolderInfo userFolderInfo = (UserFolderInfo) item;
                    LauncherModel.deleteUserFolderContentsFromDatabase(this, userFolderInfo);
                    sModel.removeUserFolder(userFolderInfo);
                } else if (item instanceof LauncherAppWidgetInfo) {
                    LauncherAppWidgetInfo launcherAppWidgetInfo = (LauncherAppWidgetInfo) item;
                    LauncherAppWidgetHost appWidgetHost = getAppWidgetHost();
                    if (appWidgetHost != null) {
                        appWidgetHost.deleteAppWidgetId(launcherAppWidgetInfo.appWidgetId);
                    }
                } else if (item instanceof SamsungAppWidgetInfo) {
                    SamsungAppWidgetInfo info = (SamsungAppWidgetInfo) item;
                    SamsungWidgetPackageManager manager = SamsungWidgetPackageManager.getInstance(this);
                    manager.destroyWidget(this, info);
                }
                LauncherModel.deleteItemFromDatabase(this, item);
            }
        }
    }



    public boolean checkSamsungAppWidgetExternal() {
        Intent intent = getIntent();
        if (intent == null) {
            return false;
        }
        boolean widgetAdd = intent.getBooleanExtra(EXTRA_WIDGET_ADD, false);
        if (!widgetAdd) {
            return false;
        }
        String packageName = intent.getStringExtra(EXTRA_WIDGET_PACKAGE);
        String className = intent.getStringExtra(EXTRA_WIDGET_CLASS);
        return (packageName == null || className == null) ? false : true;
    }

    public void bindSamsungAppWidgetExternal() {
        Intent intent = getIntent();
        if (intent != null) {
            boolean widgetAdd = intent.getBooleanExtra(EXTRA_WIDGET_ADD, false);
            intent.removeExtra(EXTRA_WIDGET_ADD);
            if (widgetAdd) {
                String packageName = intent.getStringExtra(EXTRA_WIDGET_PACKAGE);
                String className = intent.getStringExtra(EXTRA_WIDGET_CLASS);
                if (packageName != null && className != null) {
                    intent.removeExtra(EXTRA_WIDGET_PACKAGE);
                    intent.removeExtra(EXTRA_WIDGET_CLASS);
                    this.mAddItemCellInfo = this.mWorkspace.findAllVacantCellsFromModel();
                    SamsungAppWidgetItem item = this.mSamsungWidgetPackageManager.findWidget(packageName, className);
                    if (item != null) {
                        addSamsungWidget(item);
                        return;
                    }
                    List<AppWidgetProviderInfo> appWidgets = this.mAppWidgetManager.getInstalledProviders();
                    int size = appWidgets.size();
                    for (int i = 0; i < size; i++) {
                        AppWidgetProviderInfo info = appWidgets.get(i);
                        if (info.provider.getPackageName().contains(SamsungAppWidgetPackageName)) {
                            String pName = info.provider.getPackageName();
                            String cName = info.provider.getClassName();
                            if (pName.equals(packageName) && cName.equals(className)) {
                                int appWidgetId = this.mAppWidgetHost.allocateAppWidgetId();
                                Intent appIntent = new Intent();
                                appIntent.setClassName(pName, cName);
                                appIntent.putExtra("appWidgetId", appWidgetId);
                                try {
                                    LauncherProvider.bindAppWidgetId(this.mAppWidgetManager, appWidgetId, appIntent.getComponent());
                                    onActivityResult(5, -1, appIntent);
                                    return;
                                } catch (IllegalArgumentException e) {
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    int findSlotAndScreen(int[] xy, int[] spans, int width, int height) {
        return findSlotAndScreen(xy, spans, width, height, false);
    }

    int findSlotAndScreen(int[] xy, int[] spans, int width, int height, boolean isDefault) {
        int[] span;
        int[] span2;
        Workspace w = this.mWorkspace;
        int count = w.getChildCount();
        int currentScreen = w.getCurrentScreen();
        for (int i = currentScreen; i < count; i++) {
            CellLayout layout = (CellLayout) w.getChildAt(i);
            if (isDefault) {
                span2 = layout.rectToCell(width, height);
            } else {
                span2 = layout.rectToCell2(width, height);
            }
            CellLayout.CellInfo cellInfo = layout.findAllVacantCells(null, null);
            if (cellInfo == null || cellInfo.findCellForSpan(xy, span2[0], span2[1])) {
                spans[0] = span2[0];
                spans[1] = span2[1];
                return i;
            }
        }
        if (currentScreen == 0) {
            return -1;
        }
        for (int i2 = currentScreen - 1; i2 >= 0; i2--) {
            CellLayout layout2 = (CellLayout) w.getChildAt(i2);
            if (isDefault) {
                span = layout2.rectToCell(width, height);
            } else {
                span = layout2.rectToCell2(width, height);
            }
            CellLayout.CellInfo cellInfo2 = layout2.findAllVacantCells(null, null);
            if (cellInfo2 == null || cellInfo2.findCellForSpan(xy, span[0], span[1])) {
                spans[0] = span[0];
                spans[1] = span[1];
                return i2;
            }
        }
        return -1;
    }

    void addSamsungWidget(SamsungAppWidgetInfo info, int screen) {
        if (info == null) {
            Log.w(LOG_TAG, "addSamsungWidget(..) : SamsungWidget is a null");
            cancelAddWidget();
            return;
        }
        int[] xy = this.mCellCoordinates;
        int spanX = info.spanX;
        int spanY = info.spanY;
        sModel.addDesktopSamsungAppWidget(info);
        LauncherModel.addItemToDatabase(this, info, -100L, screen, xy[0], xy[1], false);
        View view = info.widgetView;
        view.setTag(info);
        this.mWorkspace.addInScreen(view, screen, xy[0], xy[1], spanX, spanY);
        if (this.mWorkspace.getCurrentScreen() == screen) {
            this.mWorkspace.resumeScreen(screen);
        }
    }

    void runMoreContents() {
        Intent intent = new Intent("com.sec.android.app.morewidget.action.APP_MORECONTENTS");
        intent.putExtra("KEY_APP_CALLER", 1);
        startActivity(intent);
    }

    boolean checkMoreContents() {
        Intent intent = new Intent("com.sec.android.app.morewidget.action.APP_MORECONTENTS");
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(intent, 0);
        return apps != null && apps.size() > 0;
    }

    void saveMenuMode(int mode) {
        SharedPreferences.Editor ed = this.mPrefs.edit();
        ed.putInt(PREFERENCES_MENUMODE, mode);
        ed.commit();
    }

    int loadMenuMode() {
        return this.mPrefs.getInt(PREFERENCES_MENUMODE, 0);
    }

    void showWidgetMessage(boolean nospace) {
        if (nospace) {
            if (this.mToast == null) {
                this.mToast = Toast.makeText(this, getString(R.string.out_of_space), Toast.LENGTH_SHORT);
            } else {
                this.mToast.setText(getString(R.string.out_of_space));
            }
        } else if (this.mToast == null) {
            this.mToast = Toast.makeText(this, R.string.in_of_space, Toast.LENGTH_SHORT);
        } else {
            this.mToast.setText(R.string.in_of_space);
        }
        this.mToast.show();
    }

    private void prepareWidgetPreview(int type, int screen) {
        this.mMenuManager.lock();
        if (type == 1) {
            previewAddSearch();
        } else if (type == 2) {
            previewAppWidget();
        } else if (type == 3) {
            previewAddSamsungWidget();
        } else {
            cancelAddWidget();
            return;
        }
        this.mWorkspace.initAddWidget();
        this.mWidgetPreview.setVisibility(View.VISIBLE);
        this.mDragLayer.invalidate();
        int blankscreen = -1;
        if (this.mBlankScreen[0] != -1) {
            blankscreen = this.mBlankScreen[0];
        } else if (this.mBlankScreen[1] != -1) {
            blankscreen = this.mBlankScreen[1];
        }
        this.mWorkspace.setAtuoScrollScreen(blankscreen);
    }

    boolean checkWidgetSpace(int screen) {
        int type = this.mAddWidgetType;
        if (type != 1 && type != 2 && type != 3) {
            return false;
        }
        CellLayout layout = (CellLayout) this.mWorkspace.getChildAt(screen);
        int[] spans = this.mSpans;
        CellLayout.CellInfo cellInfo = layout.findAllVacantCells(null, null);
        int[] xy = this.mCellCoordinates;
        if (cellInfo != null && !findSlot(cellInfo, xy, spans[0], spans[1])) {
            return false;
        }
        showWidgetMessage(false);
        return true;
    }

    void completeAddWidget(int screen) {
        int type = this.mAddWidgetType;
        if (this.mCellCoordinates[0] == -1 || this.mCellCoordinates[1] == -1) {
            this.mCellCoordinates[0] = 0;
            this.mCellCoordinates[1] = 0;
        }
        this.mWidgetPreview.removeAllViews();
        if (type == 1) {
            addSearch(this.mWidget);
        } else if (type == 2) {
            completePreviewAppWidget();
        } else if (type == 3) {
            addSamsungWidget(this.mSamsungWidgetInfo, screen);
        }
        this.mWidgetPreview.setVisibility(View.INVISIBLE);
        clearAddWidget();
        this.mDragLayer.invalidate();
    }

    void cancelAddWidget() {
        int type = this.mAddWidgetType;
        if (type == 1) {
            this.mWidget = null;
        } else if (type == 2) {
            if (this.mWidgetId != -1) {
                this.mAppWidgetHost.deleteAppWidgetId(this.mWidgetId);
            }
            this.mWidgetId = -1;
            this.mAppWidgetInfo = null;
            this.mLauncherAppWidgetInfo = null;
        } else if (type == 3) {
            if (this.mSamsungWidgetInfo != null) {
                getLocalActivityManager().destroyActivity("" + this.mSamsungWidgetInfo.widgetId, true);
            }
            this.mSamsungWidgetInfo = null;
        }
        this.mWidgetPreview.removeAllViews();
        this.mWidgetPreview.setVisibility(View.INVISIBLE);
        this.mWorkspace.stopAutoScrollRunnable();
        if (this.mToast != null) {
            this.mToast.cancel();
        }
        clearAddWidget();
    }

    void clearAddWidget() {
        this.mAddWidgetType = 0;
        this.mWidgetId = -1;
        this.mBlankScreen[0] = -1;
        this.mBlankScreen[1] = -1;
        this.mMenuManager.unlock();
    }

    private Bitmap makeNoPreviewImage(int[] spans, int type) {
        int width = getResources().getDimensionPixelSize(R.dimen.cell_width) * spans[0];
        int height = getResources().getDimensionPixelSize(R.dimen.cell_height) * spans[1];
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Paint paint = new Paint();
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setAntiAlias(true);
        paint.setTextSize(getResources().getDimension(R.dimen.widgetpreview_textsize));
        Canvas canvas = new Canvas(bmp);
        Drawable d = getResources().getDrawable(R.drawable.bg_appwidget_error);
        d.setBounds(0, 0, width, height);
        d.draw(canvas);
        paint.setColor(-1);
        if (type == 1) {
            canvas.drawText(getResources().getString(R.string.add_search), width / 2, (height / 2) - ((paint.ascent() + paint.descent()) / 2.0f), paint);
        } else {
            canvas.drawText(this.mAppWidgetInfo.label, width / 2, (height / 2) - ((paint.ascent() + paint.descent()) / 2.0f), paint);
        }
        return bmp;
    }

    boolean isAllPageSlot(int screen) {
        this.mBlankScreen[0] = -1;
        this.mBlankScreen[1] = -1;
        getAdjacentBlankScreen(screen);
        return false;
    }

    int getAdjacentBlankScreen(int screen) {
        int type = this.mAddWidgetType;
        int ret = -1;
        if (type == 1 || type == 2 || type == 3) {
            int[] xy = this.mCellCoordinates;
            int[] spans = this.mSpans;
            Workspace w = this.mWorkspace;
            int count = w.getChildCount();
            for (int i = screen; i < count; i++) {
                CellLayout layout = (CellLayout) this.mWorkspace.getChildAt(i);
                CellLayout.CellInfo cellInfo = layout.findAllVacantCells(null, null);
                if (cellInfo != null && cellInfo.findCellForSpan(xy, spans[0], spans[1])) {
                    this.mBlankScreen[0] = i;
                    ret = i;
                    break;
                }
            }
            if (screen == 0) {
                return ret;
            }
            for (int i2 = screen - 1; i2 >= 0; i2--) {
                CellLayout layout2 = (CellLayout) this.mWorkspace.getChildAt(i2);
                CellLayout.CellInfo cellInfo2 = layout2.findAllVacantCells(null, null);
                if (cellInfo2 != null && cellInfo2.findCellForSpan(xy, spans[0], spans[1])) {
                    this.mBlankScreen[1] = i2;
                    if (ret == -1) {
                        ret = i2;
                    }
                    return ret;
                }
            }
        }
        return ret;
    }

    private int createBlankPage() {
        if (this.mBlankScreen[0] != -1 || this.mBlankScreen[1] != -1) {
            return -1;
        }
        Workspace workspace = this.mWorkspace;
        int count = workspace.getChildCount();
        if (count >= 7) {
            return -1;
        }
        CellLayout cell = (CellLayout) LayoutInflater.from(this).inflate(R.layout.workspace_screen, (ViewGroup) workspace, false);
        cell.setOnLongClickListener(this);
        cell.setId(getCellLayoutId(count));
        workspace.addView(cell);
        this.mBlankScreen[0] = count;
        saveScreenInfo();
        return count;
    }



    void openHomeScreenEdit() {
        HomeScreenEdit edit = this.mHomeScreenEdit;
        if (!edit.isOpened()) {
            edit.initScreen(this.mWorkspace.getChildCount());
            edit.setCurrentIndex(this.mWorkspace.getCurrentScreen());
            edit.open();
            this.mWorkspace.setVisibility(View.INVISIBLE);
            this.mAppShortcutZone.setVisibility(View.INVISIBLE);
        }
    }

    void closeHomeScreenEdit(boolean save) {
        HomeScreenEdit edit = this.mHomeScreenEdit;
        if (save) {
            edit.save();
        }
        edit.close();
        this.mWorkspace.setVisibility(View.VISIBLE);
        this.mAppShortcutZone.setVisibility(View.VISIBLE);
    }

    void closeHomeScreenEdit() {
        closeHomeScreenEdit(false);
    }

    boolean isOpenedHomeScreenEdit() {
        return this.mHomeScreenEdit.isOpened();
    }

    private void setWallpaperVisibility(WallpaperManager wpm, boolean visible) {
        if (wpm == null) return;
        try {
            java.lang.reflect.Method setVisibilityMethod = wpm.getClass().getMethod("setVisibility", boolean.class);
            setVisibilityMethod.invoke(wpm, visible);
        } catch (Exception e) {
            // Ignore if hidden API not present
        }
    }

    void setWallpaperVisiblity(boolean visiblity) {
        WallpaperManager wpm = (WallpaperManager) getSystemService(Context.WALLPAPER_SERVICE);
        setWallpaperVisibility(wpm, visiblity);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    int color = visiblity ? android.graphics.Color.TRANSPARENT : android.graphics.Color.BLACK;
                    getWindow().getDecorView().setBackgroundColor(color);
                    Object window = getWindow();
                    java.lang.reflect.Method setStatusBarColor = window.getClass().getMethod("setStatusBarColor", int.class);
                    setStatusBarColor.invoke(window, color);
                    java.lang.reflect.Method setNavigationBarColor = window.getClass().getMethod("setNavigationBarColor", int.class);
                    setNavigationBarColor.invoke(window, color);
                } catch (Exception e) {
                }
            }
        });
    }

    void updateWallpaperVisiblity() {
        if (this.mMenuManager != null && this.mMenuManager.isOpened()) {
            setWallpaperVisiblity(false);
        } else {
            setWallpaperVisiblity(true);
        }
    }

    public void putSamsungApps(SamsungWidgetAdapter adapter) {
        Intent intent = new Intent("android.intent.action.MAIN", (Uri) null);
        intent.addCategory("android.intent.category.LAUNCHER");
        intent.setClassName("com.sec.android.app.samsungapps", "com.sec.android.app.samsungapps.Main");
        PackageManager manager = getPackageManager();
        List<ResolveInfo> apps = manager.queryIntentActivities(intent, 0);
        if (apps.size() > 0) {
            ResolveInfo info = apps.get(0);
            CharSequence title = info.loadLabel(manager);
            if (title == null) {
                title = "Samsung Apps";
            }
            Drawable icon = Utilities.createIconThumbnail(info.activityInfo.loadIcon(manager), this);
            SamsungAppWidgetItem item = new SamsungAppWidgetItem(title.toString(), icon, -1);
            item.mIntent = intent;
            adapter.add(item);
        }
    }

    void startSamsungApps(Intent intent) {
        startActivitySafely(intent);
        removeDialog(3);
    }

    int getResOrientation() {
        return this.mResOrientation;
    }
}
