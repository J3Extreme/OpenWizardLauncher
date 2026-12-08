package com.sec.android.app.twlauncher;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.Log;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

public class IconPackManager {
    private static final String TAG = "IconPackManager";
    public static final String KEY_ICON_PACK_PACKAGE = "pref_icon_pack_package";

    private static final Map<String, String> sAppFilterMap = new HashMap<>();
    private static final List<String> sIconBackList = new ArrayList<>();
    private static String sIconMaskName = null;
    private static String sIconUponName = null;
    private static float sScaleFactor = 1.0f;
    private static String sLoadedIconPackPackage = null;

    public static class IconPackInfo {
        public final String packageName;
        public final String label;
        public final Drawable icon;

        public IconPackInfo(String packageName, String label, Drawable icon) {
            this.packageName = packageName;
            this.label = label;
            this.icon = icon;
        }
    }

    public static List<IconPackInfo> getInstalledIconPacks(Context context) {
        List<IconPackInfo> iconPacks = new ArrayList<>();
        PackageManager pm = context.getPackageManager();

        String[] categories = new String[] {
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.dlto.atom.launcher.THEME",
            "com.gau.go.launcherex.theme",
            "com.teslacoilsw.launcher.THEME",
            "com.fede.launcher.THEME_ICONPACK",
            "com.anddoes.launcher.THEME",
            "com.actionlauncher.theme.ICON_PACK",
            "com.solo.launcher.THEME",
            "com.smartlauncher.THEME"
        };

        Set<String> packageNames = new HashSet<>();

        for (String category : categories) {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(category);
            List<ResolveInfo> list = pm.queryIntentActivities(intent, 0);
            for (ResolveInfo ri : list) {
                String pkg = ri.activityInfo.packageName;
                if (!packageNames.contains(pkg)) {
                    packageNames.add(pkg);
                    CharSequence label = ri.loadLabel(pm);
                    Drawable icon = ri.loadIcon(pm);
                    iconPacks.add(new IconPackInfo(pkg, label.toString(), icon));
                }
            }
        }

        String[] actions = new String[] {
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.gau.go.launcherex.theme",
            "com.dlto.atom.launcher.THEME",
            "com.anddoes.launcher.THEME"
        };

        for (String action : actions) {
            Intent intent = new Intent(action);
            List<ResolveInfo> list = pm.queryIntentActivities(intent, 0);
            for (ResolveInfo ri : list) {
                String pkg = ri.activityInfo.packageName;
                if (!packageNames.contains(pkg)) {
                    packageNames.add(pkg);
                    CharSequence label = ri.loadLabel(pm);
                    Drawable icon = ri.loadIcon(pm);
                    iconPacks.add(new IconPackInfo(pkg, label.toString(), icon));
                }
            }
        }

        try {
            List<ApplicationInfo> installedApps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
            for (ApplicationInfo app : installedApps) {
                if (!packageNames.contains(app.packageName)) {
                    if (app.metaData != null && (app.metaData.containsKey("org.adw.launcher.theme.iconpack") ||
                                                 app.metaData.containsKey("com.novalauncher.theme") ||
                                                 app.metaData.containsKey("com.gau.go.launcherex.theme") ||
                                                 app.metaData.containsKey("com.anddoes.launcher.theme"))) {
                        packageNames.add(app.packageName);
                        CharSequence label = pm.getApplicationLabel(app);
                        Drawable icon = pm.getApplicationIcon(app);
                        iconPacks.add(new IconPackInfo(app.packageName, label.toString(), icon));
                    }
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Error checking installed applications for icon pack metadata: " + e);
        }

        return iconPacks;
    }

    public static synchronized void clearCache() {
        sAppFilterMap.clear();
        sIconBackList.clear();
        sIconMaskName = null;
        sIconUponName = null;
        sScaleFactor = 1.0f;
        sLoadedIconPackPackage = null;
    }

    private static String parseComponentString(String input) {
        if (input == null) return null;
        String str = input.trim();
        if (str.startsWith("ComponentInfo{")) {
            str = str.substring("ComponentInfo{".length());
        }
        if (str.startsWith("{")) {
            str = str.substring(1);
        }
        if (str.endsWith("}")) {
            str = str.substring(0, str.length() - 1);
        }
        return str.trim().toLowerCase();
    }

    public static synchronized void loadAppFilter(Context context, String iconPackPackage) {
        if (iconPackPackage == null || iconPackPackage.length() == 0 || "none".equals(iconPackPackage)) {
            clearCache();
            return;
        }
        if (iconPackPackage.equals(sLoadedIconPackPackage)) {
            return;
        }

        clearCache();
        sLoadedIconPackPackage = iconPackPackage;

        try {
            Context iconPackContext = context.createPackageContext(iconPackPackage, Context.CONTEXT_IGNORE_SECURITY);
            Resources res = iconPackContext.getResources();

            XmlPullParser parser = null;
            int resId = res.getIdentifier("appfilter", "xml", iconPackPackage);
            if (resId != 0) {
                parser = res.getXml(resId);
            } else {
                try {
                    InputStream is = iconPackContext.getAssets().open("appfilter.xml");
                    XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
                    parser = factory.newPullParser();
                    parser.setInput(is, "UTF-8");
                } catch (Exception e) {
                }
            }

            if (parser != null) {
                int eventType = parser.getEventType();
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    if (eventType == XmlPullParser.START_TAG) {
                        String tagName = parser.getName();
                        if ("item".equals(tagName)) {
                            String comp = parser.getAttributeValue(null, "component");
                            String drawable = parser.getAttributeValue(null, "drawable");
                            if (comp != null && drawable != null) {
                                String cleanComp = parseComponentString(comp);
                                if (cleanComp != null) {
                                    sAppFilterMap.put(cleanComp, drawable);
                                }
                            }
                        } else if ("iconback".equals(tagName)) {
                            for (int i = 1; i <= 10; i++) {
                                String back = parser.getAttributeValue(null, "img" + i);
                                if (back != null) {
                                    sIconBackList.add(back);
                                }
                            }
                        } else if ("iconmask".equals(tagName)) {
                            sIconMaskName = parser.getAttributeValue(null, "img1");
                        } else if ("iconupon".equals(tagName)) {
                            sIconUponName = parser.getAttributeValue(null, "img1");
                        } else if ("scale".equals(tagName)) {
                            String factorStr = parser.getAttributeValue(null, "factor");
                            if (factorStr != null) {
                                try {
                                    sScaleFactor = Float.parseFloat(factorStr);
                                } catch (Exception e) {
                                }
                            }
                        }
                    }
                    eventType = parser.next();
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Error loading appfilter for " + iconPackPackage + ": " + e);
        }
    }

    public static Drawable getIconDrawable(Context context, ComponentName component) {
        if (component == null) {
            return null;
        }

        SharedPreferences prefs = context.getSharedPreferences(OpenWizardSettings.PREF_NAME, Context.MODE_PRIVATE);
        String iconPackPackage = prefs.getString(KEY_ICON_PACK_PACKAGE, "none");

        if (iconPackPackage == null || iconPackPackage.length() == 0 || "none".equals(iconPackPackage)) {
            return null;
        }

        loadAppFilter(context, iconPackPackage);

        try {
            Context iconPackContext = context.createPackageContext(iconPackPackage, Context.CONTEXT_IGNORE_SECURITY);
            Resources res = iconPackContext.getResources();

            String pkg = component.getPackageName();
            String cls = component.getClassName();
            String compKey = (pkg + "/" + cls).toLowerCase();
            String pkgKey = pkg.toLowerCase();

            String drawableName = sAppFilterMap.get(compKey);
            if (drawableName == null) {
                drawableName = sAppFilterMap.get(pkgKey);
            }

            if (drawableName != null) {
                int resId = res.getIdentifier(drawableName, "drawable", iconPackPackage);
                if (resId != 0) {
                    return res.getDrawable(resId);
                }
            }

            // Fallback: sanitized component name formats
            String sanitizedComp = (pkg + "_" + cls).toLowerCase().replace('.', '_').replace('$', '_');
            int resId = res.getIdentifier(sanitizedComp, "drawable", iconPackPackage);
            if (resId != 0) {
                return res.getDrawable(resId);
            }

            String sanitizedPkg = pkg.toLowerCase().replace('.', '_');
            resId = res.getIdentifier(sanitizedPkg, "drawable", iconPackPackage);
            if (resId != 0) {
                return res.getDrawable(resId);
            }
        } catch (Exception e) {
        }

        return null;
    }
}
