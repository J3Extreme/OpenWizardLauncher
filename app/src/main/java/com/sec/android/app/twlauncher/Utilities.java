package com.sec.android.app.twlauncher;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PaintFlagsDrawFilter;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.PaintDrawable;
import android.os.SystemClock;

/* JADX INFO: loaded from: classes.dex */
final class Utilities {
    static final BgMap[] sBgMap;
    static final int[] sRandom3rdIconBg;
    static final int[] sRandomIconBg;
    private static int sIconWidth = -1;
    private static int sIconHeight = -1;
    private static final Paint sPaint = new Paint();
    private static final Rect sBounds = new Rect();
    private static final Rect sOldBounds = new Rect();
    private static Canvas sCanvas = new Canvas();

    Utilities() {
    }

    static {
        sCanvas.setDrawFilter(new PaintFlagsDrawFilter(4, 2));
        sBgMap = new BgMap[]{new BgMap("com.sec.android.app.imageeditor", null, R.drawable.mainmenu_icon_imageeditor_bg), new BgMap("com.sec.android.app.alarm", null, R.drawable.mainmenu_icon_alarm_bg), new BgMap("com.sec.android.app.calculator", null, R.drawable.mainmenu_icon_calculator_bg), new BgMap("com.sec.android.app.camera", null, R.drawable.mainmenu_icon_camera_bg), new BgMap("com.android.contacts", null, R.drawable.mainmenu_icon_contact_bg), new BgMap("com.sec.android.app.dialertab", null, R.drawable.mainmenu_icon_dial_bg), new BgMap("com.sec.android.app.myfiles", null, R.drawable.mainmenu_icon_myfiles_bg), new BgMap("com.google.android.gm", null, R.drawable.mainmenu_icon_gmail_bg), new BgMap("com.android.browser", null, R.drawable.mainmenu_icon_browser_bg), new BgMap("com.google.android.apps.maps", null, R.drawable.mainmenu_icon_googlemap_bg), new BgMap("com.google.android.talk", null, R.drawable.mainmenu_icon_googletalk_bg), new BgMap("com.android.vending", null, R.drawable.mainmenu_icon_market_bg), new BgMap("com.sec.android.app.memo", null, R.drawable.mainmenu_icon_memo_bg), new BgMap("com.android.mms", null, R.drawable.mainmenu_icon_message_bg), new BgMap("com.sec.android.app.videoplayer", null, R.drawable.mainmenu_icon_movieplayer_bg), new BgMap("com.sec.android.app.music", null, R.drawable.mainmenu_icon_music_bg), new BgMap("com.android.settings", null, R.drawable.mainmenu_icon_setting_bg), new BgMap("com.sec.android.app.task", null, R.drawable.mainmenu_icon_task_bg), new BgMap("com.samsung.app.video.editor", null, R.drawable.mainmenu_icon_videostudio_bg), new BgMap("com.sec.android.app.voicerecorder", null, R.drawable.mainmenu_icon_voicerecorder_bg), new BgMap("com.google.android.youtube", null, R.drawable.mainmenu_icon_youtube_bg), new BgMap("com.android.email", null, R.drawable.mainmenu_icon_email_bg), new BgMap("com.sec.android.app.fm", null, R.drawable.mainmenu_icon_fmradio_bg), new BgMap("com.cooliris.media", null, R.drawable.mainmenu_icon_gallery_bg), new BgMap("com.sec.android.app.minidiary", null, R.drawable.mainmenu_icon_minidiary_bg), new BgMap("com.sec.android.app.writeandgo", null, R.drawable.mainmenu_icon_writeandgo_bg), new BgMap("com.google.android.voicesearch", null, R.drawable.mainmenu_icon_voicesearch_bg), new BgMap("com.aldiko.android.samsung", null, R.drawable.mainmenu_icon_e_book_bg), new BgMap("com.sec.android.widgetapp.infoalarm", null, R.drawable.mainmenu_icon_daily_birefing_bg), new BgMap("com.sec.android.app.clockpackage", null, R.drawable.mainmenu_icon_clock_bg), new BgMap("com.sec.android.app.dlna", null, R.drawable.mainmenu_icon_allshare_bg), new BgMap("com.sec.android.app.unifiedinbox", null, R.drawable.mainmenu_icon_social_hub_bg), new BgMap("com.seven.Z7", "com.seven.Z7.app.email.EmailFront", R.drawable.mainmenu_icon_samsungemail_bg), new BgMap("com.seven.Z7", "com.seven.Z7.app.im.ImFront", R.drawable.mainmenu_icon_samsungim_bg), new BgMap("com.layar", null, R.drawable.mainmenu_icon_layar_bg), new BgMap("com.tf.thinkdroid.samsung", null, R.drawable.mainmenu_icon_thinkfree_bg), new BgMap("com.android.stk", null, R.drawable.mainmenu_icon_simtoolkit_bg), new BgMap("com.sec.android.app.samsungapps", null, R.drawable.mainmenu_icon_samsungapps_bg), new BgMap("com.android.calendar", null, R.drawable.mainmenu_icon_task_bg), new BgMap("com.android.voicedialer", null, R.drawable.mainmenu_icon_voicedialer_bg)};
        sRandomIconBg = new int[]{R.drawable.homescreen_menu_morketbg};
        sRandom3rdIconBg = new int[]{R.drawable.homescreen_menu_marketbg_0, R.drawable.homescreen_menu_marketbg_1, R.drawable.homescreen_menu_marketbg_2, R.drawable.homescreen_menu_marketbg_3, R.drawable.homescreen_menu_marketbg_4};
    }

    /* JADX WARN: Code duplicated, block: B:41:0x00f4  */
    static Drawable createIconThumbnail(Drawable icon, Context context) {
        int iconHeight;
        int width;
        synchronized (sCanvas) {
            if (sIconWidth == -1) {
                Resources resources = context.getResources();
                int dimension = (int) resources.getDimension(android.R.dimen.app_icon_size);
                sIconHeight = dimension;
                sIconWidth = dimension;
            }
            int width2 = sIconWidth;
            int height = sIconHeight;
            if (icon instanceof PaintDrawable) {
                PaintDrawable painter = (PaintDrawable) icon;
                painter.setIntrinsicWidth(width2);
                painter.setIntrinsicHeight(height);
            } else if (icon instanceof BitmapDrawable) {
                BitmapDrawable bitmapDrawable = (BitmapDrawable) icon;
                Bitmap bitmap = bitmapDrawable.getBitmap();
                if (bitmap.getDensity() == 0) {
                    bitmapDrawable.setTargetDensity(context.getResources().getDisplayMetrics());
                }
            }
            int iconWidth = icon.getIntrinsicWidth();
            int iconHeight2 = icon.getIntrinsicHeight();
            if (width2 > 0 && height > 0) {
                if (width2 < iconWidth || height < iconHeight2 || 1.0f != 1.0f) {
                    float scale = iconHeight2;
                    float ratio = iconWidth / scale;
                    if (iconWidth > iconHeight2) {
                        iconHeight = (int) (width2 / ratio);
                        width = width2;
                    } else if (iconHeight2 > iconWidth) {
                        iconHeight = height;
                        width = (int) (ratio * height);
                    } else {
                        iconHeight = height;
                        width = width2;
                    }
                    Bitmap.Config c = icon.getOpacity() != -1 ? Bitmap.Config.ARGB_8888 : Bitmap.Config.RGB_565;
                    Bitmap thumb = Bitmap.createBitmap(sIconWidth, sIconHeight, c);
                    Canvas canvas = sCanvas;
                    canvas.setBitmap(thumb);
                    sOldBounds.set(icon.getBounds());
                    int x = (sIconWidth - width) / 2;
                    int y = (sIconHeight - iconHeight) / 2;
                    icon.setBounds(x, y, x + width, y + iconHeight);
                    icon.draw(canvas);
                    icon.setBounds(sOldBounds);
                    icon = new FastBitmapDrawable(thumb);
                } else if (iconWidth < width2 && iconHeight2 < height) {
                    Bitmap.Config c2 = Bitmap.Config.ARGB_8888;
                    Bitmap thumb2 = Bitmap.createBitmap(sIconWidth, sIconHeight, c2);
                    Canvas canvas2 = sCanvas;
                    canvas2.setBitmap(thumb2);
                    sOldBounds.set(icon.getBounds());
                    int x2 = (width2 - iconWidth) / 2;
                    int y2 = (height - iconHeight2) / 2;
                    icon.setBounds(x2, y2, iconWidth + x2, iconHeight2 + y2);
                    icon.draw(canvas2);
                    icon.setBounds(sOldBounds);
                    icon = new FastBitmapDrawable(thumb2);
                }
            }
        }
        return icon;
    }

    static Bitmap createBitmapThumbnail(Bitmap bitmap, Context context) {
        synchronized (sCanvas) {
            if (sIconWidth == -1) {
                Resources resources = context.getResources();
                int dimension = (int) resources.getDimension(android.R.dimen.app_icon_size);
                sIconHeight = dimension;
                sIconWidth = dimension;
            }
            int width = sIconWidth;
            int height = sIconHeight;
            int bitmapWidth = bitmap.getWidth();
            int bitmapHeight = bitmap.getHeight();
            if (width > 0 && height > 0) {
                if (width < bitmapWidth || height < bitmapHeight) {
                    float ratio = bitmapWidth / bitmapHeight;
                    if (bitmapWidth > bitmapHeight) {
                        height = (int) (width / ratio);
                    } else if (bitmapHeight > bitmapWidth) {
                        width = (int) (height * ratio);
                    }
                    Bitmap.Config c = (width == sIconWidth && height == sIconHeight) ? bitmap.getConfig() : Bitmap.Config.ARGB_8888;
                    Bitmap thumb = Bitmap.createBitmap(sIconWidth, sIconHeight, c);
                    Canvas canvas = sCanvas;
                    Paint paint = sPaint;
                    canvas.setBitmap(thumb);
                    paint.setDither(false);
                    paint.setFilterBitmap(true);
                    sBounds.set((sIconWidth - width) / 2, (sIconHeight - height) / 2, width, height);
                    sOldBounds.set(0, 0, bitmapWidth, bitmapHeight);
                    canvas.drawBitmap(bitmap, sOldBounds, sBounds, paint);
                    return thumb;
                }
                if (bitmapWidth < width || bitmapHeight < height) {
                    Bitmap.Config c2 = Bitmap.Config.ARGB_8888;
                    Bitmap thumb2 = Bitmap.createBitmap(sIconWidth, sIconHeight, c2);
                    Canvas canvas2 = sCanvas;
                    Paint paint2 = sPaint;
                    canvas2.setBitmap(thumb2);
                    paint2.setDither(false);
                    paint2.setFilterBitmap(true);
                    canvas2.drawBitmap(bitmap, (sIconWidth - bitmapWidth) / 2, (sIconHeight - bitmapHeight) / 2, paint2);
                    return thumb2;
                }
            }
            return bitmap;
        }
    }

    static class BgMap {
        String mClassName;
        String mPackageName;
        int mResid;

        BgMap(String packageName, String className, int resid) {
            this.mPackageName = packageName;
            this.mClassName = className;
            this.mResid = resid;
        }
    }

    private static java.util.Map<String, Integer> sCustomIconResMap = null;
    private static java.util.Map<String, Integer> sCustomBgResMap = null;

    private static synchronized void ensureMapLoaded(Context context) {
        if (sCustomIconResMap != null) return;
        sCustomIconResMap = new java.util.HashMap<>();
        sCustomBgResMap = new java.util.HashMap<>();
        Resources res = context.getResources();
        try {
            android.content.res.XmlResourceParser parser = res.getXml(R.xml.theme_app_map);
            int eventType = parser.getEventType();
            while (eventType != android.content.res.XmlResourceParser.END_DOCUMENT) {
                if (eventType == android.content.res.XmlResourceParser.START_TAG && "app".equals(parser.getName())) {
                    String pkg = parser.getAttributeValue(null, "package");
                    String iconName = parser.getAttributeValue(null, "icon");
                    String bgName = parser.getAttributeValue(null, "bg");

                    if (pkg != null && pkg.length() > 0) {
                        if (iconName != null && iconName.length() > 0) {
                            int iconRes = res.getIdentifier(iconName, "drawable", context.getPackageName());
                            if (iconRes != 0) {
                                sCustomIconResMap.put(pkg, iconRes);
                            }
                        }
                        if (bgName != null && bgName.length() > 0) {
                            int bgRes = res.getIdentifier(bgName, "drawable", context.getPackageName());
                            if (bgRes != 0) {
                                sCustomBgResMap.put(pkg, bgRes);
                            }
                        }
                    }
                }
                eventType = parser.next();
            }
        } catch (Exception e) {
            android.util.Log.e("Utilities", "Error loading theme_app_map.xml", e);
        }
    }

    static Drawable getCustomIcon(Context context, String packageName) {
        if (packageName == null) return null;
        ensureMapLoaded(context);
        Integer iconRes = sCustomIconResMap.get(packageName);
        if (iconRes != null && iconRes != 0) {
            try {
                return context.getResources().getDrawable(iconRes);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    static Drawable getDrawableIconBg(String packageName, String className, Context context, boolean isSystemApp) {
        int res = -1;
        Resources resources = context.getResources();
        if (packageName != null) {
            ensureMapLoaded(context);
            Integer bgRes = sCustomBgResMap.get(packageName);
            if (bgRes != null && bgRes != 0) {
                res = bgRes;
            } else {
                res = findResFixedBg(packageName, className);
            }
        }
        if (res == -1) {
            if (packageName == null) {
                res = sRandom3rdIconBg[0];
            } else {
                int len = packageName.length();
                res = sRandom3rdIconBg[len % sRandom3rdIconBg.length];
            }
        }
        try {
            return resources.getDrawable(res);
        } catch (Exception e) {
            return resources.getDrawable(sRandom3rdIconBg[0]);
        }
    }

    static int findResFixedBg(String packageName, String className) {
        int size = sBgMap.length;
        for (int i = 0; i < size; i++) {
            BgMap bgmap = sBgMap[i];
            if (packageName.equals(bgmap.mPackageName)) {
                if (className == null || bgmap.mClassName == null) {
                    int res = bgmap.mResid;
                    return res;
                }
                if (className.equals(bgmap.mClassName)) {
                    int res2 = bgmap.mResid;
                    return res2;
                }
            }
        }
        return -1;
    }
}
