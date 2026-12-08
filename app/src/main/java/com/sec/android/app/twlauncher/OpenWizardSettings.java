package com.sec.android.app.twlauncher;

import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;
import java.io.InputStream;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

public class OpenWizardSettings {
    public static final String PREF_NAME = "openwizard_prefs";
    public static final String KEY_GRID_COLUMNS = "pref_grid_columns";
    public static final String KEY_GRID_ROWS = "pref_grid_rows";
    public static final String KEY_CSC_FILE = "pref_csc_file";
    public static final String KEY_FLAG_INFINITE_LOOP = "pref_flag_infinite_loop";
    public static final String KEY_FLAG_WALLPAPER_PANNING = "pref_flag_wallpaper_panning";
    public static final String KEY_FLAG_HIDE_LABELS = "pref_flag_hide_labels";
    public static final String KEY_FLAG_HAPTIC = "pref_flag_haptic";
    public static final String KEY_FLAG_HW_ACCEL = "pref_flag_hw_accel";
    public static final String KEY_FLAG_SHOW_DEAD_APPS = "pref_flag_show_dead_apps";
    public static final String KEY_FLAG_DEBUG_LOGS = "pref_flag_debug_logs";

    public static void showMainDialog(final Launcher launcher) {
        AlertDialog.Builder builder = new AlertDialog.Builder(launcher);
        builder.setTitle(R.string.openwizard_settings_title);

        CharSequence[] options = new CharSequence[] {
            "Manual Grid Setting",
            launcher.getString(R.string.openwizard_csc_import),
            launcher.getString(R.string.openwizard_hidden_flags)
        };

        builder.setItems(options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        showGridDialog(launcher);
                        break;
                    case 1:
                        showCscImportDialog(launcher);
                        break;
                    case 2:
                        showHiddenFlagsDialog(launcher);
                        break;
                }
            }
        });

        builder.setNegativeButton(R.string.cancel_action, null);
        builder.create().show();
    }

    public static void showGridDialog(final Launcher launcher) {
        final String[] gridChoices = new String[] {
            "4 x 4 (Default)",
            "4 x 5",
            "5 x 5",
            "5 x 6"
        };
        final int[][] gridValues = new int[][] {
            {4, 4},
            {4, 5},
            {5, 5},
            {5, 6}
        };

        SharedPreferences prefs = launcher.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int currentCols = prefs.getInt(KEY_GRID_COLUMNS, 4);
        int currentRows = prefs.getInt(KEY_GRID_ROWS, 4);

        int selectedIndex = 0;
        for (int i = 0; i < gridValues.length; i++) {
            if (gridValues[i][0] == currentCols && gridValues[i][1] == currentRows) {
                selectedIndex = i;
                break;
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(launcher);
        builder.setTitle("Manual Grid Setting");
        builder.setSingleChoiceItems(gridChoices, selectedIndex, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                int cols = gridValues[which][0];
                int rows = gridValues[which][1];

                SharedPreferences prefs = launcher.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                prefs.edit()
                     .putInt(KEY_GRID_COLUMNS, cols)
                     .putInt(KEY_GRID_ROWS, rows)
                     .commit();

                Toast.makeText(launcher, "Grid set to " + cols + "x" + rows + ". Restarting Launcher...", Toast.LENGTH_SHORT).show();
                dialog.dismiss();

                Intent intent = launcher.getIntent();
                launcher.finish();
                launcher.startActivity(intent);
            }
        });
        builder.setNegativeButton(R.string.cancel_action, null);
        builder.create().show();
    }

    public static void showCscImportDialog(final Launcher launcher) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("text/xml");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            launcher.startActivityForResult(Intent.createChooser(intent, "Select CSC XML Config File"), Launcher.REQUEST_PICK_CSC_FILE);
        } catch (Exception e) {
            Intent fallbackIntent = new Intent(Intent.ACTION_GET_CONTENT);
            fallbackIntent.setType("*/*");
            fallbackIntent.addCategory(Intent.CATEGORY_OPENABLE);
            try {
                launcher.startActivityForResult(Intent.createChooser(fallbackIntent, "Select CSC XML Config File"), Launcher.REQUEST_PICK_CSC_FILE);
            } catch (Exception ex) {
                Toast.makeText(launcher, "Unable to launch file explorer", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public static void importCscFromUri(Launcher launcher, Uri uri) {
        try {
            InputStream is = launcher.getContentResolver().openInputStream(uri);
            if (is == null) {
                Toast.makeText(launcher, "Unable to open selected CSC XML file", Toast.LENGTH_SHORT).show();
                return;
            }

            int count = importCscFromStream(launcher, is);
            is.close();

            if (Launcher.getModel() != null) {
                Launcher.getModel().loadUserItems(false, launcher, false, false);
            }

            String path = uri.getPath();
            String fileName = path != null ? path.substring(path.lastIndexOf('/') + 1) : "CSC XML";
            Toast.makeText(launcher, "Successfully imported " + count + " items from " + fileName, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.e("OpenWizardSettings", "Error importing CSC from Uri: " + e, e);
            Toast.makeText(launcher, "Error parsing CSC file: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static int importCscFromStream(Context context, InputStream is) {
        int importedCount = 0;
        try {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(is, "UTF-8");

            ContentResolver cr = context.getContentResolver();

            int eventType = parser.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    String tagName = parser.getName();
                    if ("favorite".equals(tagName) || "item".equals(tagName)) {
                        String pkg = parser.getAttributeValue(null, "packageName");
                        if (pkg == null) pkg = parser.getAttributeValue(null, "package");
                        String cls = parser.getAttributeValue(null, "className");
                        if (cls == null) cls = parser.getAttributeValue(null, "class");

                        String screenStr = parser.getAttributeValue(null, "screen");
                        String xStr = parser.getAttributeValue(null, "launcher_x");
                        if (xStr == null) xStr = parser.getAttributeValue(null, "cellX");
                        String yStr = parser.getAttributeValue(null, "launcher_y");
                        if (yStr == null) yStr = parser.getAttributeValue(null, "cellY");

                        int screen = screenStr != null ? Integer.parseInt(screenStr) : 0;
                        int cellX = xStr != null ? Integer.parseInt(xStr) : 0;
                        int cellY = yStr != null ? Integer.parseInt(yStr) : 0;

                        if (pkg != null && pkg.length() > 0) {
                            Intent intent = new Intent(Intent.ACTION_MAIN);
                            intent.addCategory(Intent.CATEGORY_LAUNCHER);
                            if (cls != null && cls.length() > 0) {
                                intent.setComponent(new ComponentName(pkg, cls));
                            } else {
                                intent.setPackage(pkg);
                            }
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);

                            ContentValues values = new ContentValues();
                            values.put(LauncherSettings.BaseLauncherColumns.INTENT, intent.toUri(0));
                            values.put(LauncherSettings.BaseLauncherColumns.TITLE, pkg);
                            values.put(LauncherSettings.BaseLauncherColumns.ITEM_TYPE, 0);
                            values.put("container", -100);
                            values.put("screen", screen);
                            values.put("cellX", cellX);
                            values.put("cellY", cellY);
                            values.put("spanX", 1);
                            values.put("spanY", 1);

                            cr.insert(LauncherSettings.Favorites.CONTENT_URI, values);
                            importedCount++;
                        }
                    }
                }
                eventType = parser.next();
            }
        } catch (Exception e) {
            Log.e("OpenWizardSettings", "Error parsing CSC stream: " + e, e);
        }
        return importedCount;
    }

    public static void showHiddenFlagsDialog(final Launcher launcher) {
        AlertDialog.Builder builder = new AlertDialog.Builder(launcher);
        builder.setTitle(R.string.openwizard_hidden_flags);

        final String[] flagNames = new String[] {
            "Infinite Workspace Page Loop",
            "Wallpaper Motion Panning",
            "Hide Workspace Icon Text Labels",
            "Haptic Feedback on Drag & Drop",
            "High-Perf GPU Hardware Acceleration",
            "Show dead apps no matter what (Debug)",
            "Loader Debugging & Verbose Logs"
        };

        final SharedPreferences prefs = launcher.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        final boolean[] checkedItems = new boolean[] {
            prefs.getBoolean(KEY_FLAG_INFINITE_LOOP, true),
            prefs.getBoolean(KEY_FLAG_WALLPAPER_PANNING, true),
            prefs.getBoolean(KEY_FLAG_HIDE_LABELS, false),
            prefs.getBoolean(KEY_FLAG_HAPTIC, true),
            prefs.getBoolean(KEY_FLAG_HW_ACCEL, true),
            prefs.getBoolean(KEY_FLAG_SHOW_DEAD_APPS, false),
            prefs.getBoolean(KEY_FLAG_DEBUG_LOGS, false)
        };

        builder.setMultiChoiceItems(flagNames, checkedItems, new DialogInterface.OnMultiChoiceClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                checkedItems[which] = isChecked;
            }
        });

        builder.setPositiveButton(R.string.rename_action, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                prefs.edit()
                     .putBoolean(KEY_FLAG_INFINITE_LOOP, checkedItems[0])
                     .putBoolean(KEY_FLAG_WALLPAPER_PANNING, checkedItems[1])
                     .putBoolean(KEY_FLAG_HIDE_LABELS, checkedItems[2])
                     .putBoolean(KEY_FLAG_HAPTIC, checkedItems[3])
                     .putBoolean(KEY_FLAG_HW_ACCEL, checkedItems[4])
                     .putBoolean(KEY_FLAG_SHOW_DEAD_APPS, checkedItems[5])
                     .putBoolean(KEY_FLAG_DEBUG_LOGS, checkedItems[6])
                     .commit();

                if (launcher.getWorkspace() != null) {
                    launcher.getWorkspace().setInfiniteLoop(checkedItems[0]);
                    launcher.getWorkspace().setWallpaperPanning(checkedItems[1]);
                    launcher.getWorkspace().setHideLabels(checkedItems[2]);
                    launcher.getWorkspace().invalidate();
                }

                if (Launcher.getModel() != null) {
                    Launcher.getModel().dropApplicationCache();
                }

                Toast.makeText(launcher, "OpenWizard hidden flags updated!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton(R.string.cancel_action, null);
        builder.create().show();
    }
}
