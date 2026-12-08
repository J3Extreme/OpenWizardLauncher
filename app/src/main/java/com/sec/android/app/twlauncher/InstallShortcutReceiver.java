package com.sec.android.app.twlauncher;

import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.widget.Toast;
import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes.dex */
public class InstallShortcutReceiver extends BroadcastReceiver {
    private static final String ACTION_INSTALL_SHORTCUT = "com.android.launcher.action.INSTALL_SHORTCUT";
    private final int[] mCoordinates = new int[2];

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent data) {
        if (ACTION_INSTALL_SHORTCUT.equals(data.getAction())) {
            int screen = Launcher.getScreen();
            if (!installShortcut(context, data, screen)) {
                for (int i = 0; i < 7; i++) {
                    if (i != screen && installShortcut(context, data, i)) {
                        return;
                    }
                }
            }
        }
    }

    private boolean installShortcut(Context context, Intent data, int screen) {
        String name = data.getStringExtra("android.intent.extra.shortcut.NAME");
        if (findEmptyCell(context, this.mCoordinates, screen)) {
            CellLayout.CellInfo cell = new CellLayout.CellInfo();
            cell.cellX = this.mCoordinates[0];
            cell.cellY = this.mCoordinates[1];
            cell.screen = screen;
            Intent intent = (Intent) data.getParcelableExtra("android.intent.extra.shortcut.INTENT");
            if (intent.getAction() == null) {
                intent.setAction("android.intent.action.VIEW");
            }
            boolean duplicate = data.getBooleanExtra("duplicate", true);
            if (duplicate || !LauncherModel.shortcutExists(context, name, intent)) {
                Launcher.addShortcut(context, data, cell, true);
                Toast.makeText(context, context.getString(R.string.shortcut_installed, name), 0).show();
            } else {
                Toast.makeText(context, context.getString(R.string.shortcut_duplicate, name), 0).show();
            }
            return true;
        }
        Toast.makeText(context, context.getString(R.string.out_of_space), 0).show();
        return false;
    }

    private static boolean findEmptyCell(Context context, int[] xy, int screen) {
        boolean[][] occupied = new boolean[4][4];
        ContentResolver cr = context.getContentResolver();
        Cursor c = cr.query(LauncherSettings.Favorites.CONTENT_URI, new String[]{"cellX", "cellY", "spanX", "spanY"}, "screen=?", new String[]{String.valueOf(screen)}, null);
        int cellXIndex = c.getColumnIndexOrThrow("cellX");
        int cellYIndex = c.getColumnIndexOrThrow("cellY");
        int spanXIndex = c.getColumnIndexOrThrow("spanX");
        int spanYIndex = c.getColumnIndexOrThrow("spanY");
        while (c.moveToNext()) {
            try {
                int cellX = c.getInt(cellXIndex);
                int cellY = c.getInt(cellYIndex);
                int spanX = c.getInt(spanXIndex);
                int spanY = c.getInt(spanYIndex);
                for (int x = cellX; x < cellX + spanX && x < 4; x++) {
                    for (int y = cellY; y < cellY + spanY && y < 4; y++) {
                        occupied[x][y] = true;
                    }
                }
            } catch (Exception e) {
                c.close();
                return false;
            } catch (Throwable th) {
                c.close();
                throw th;
            }
        }
        c.close();
        return CellLayout.findVacantCell(xy, 1, 1, 4, 4, occupied);
    }
}
