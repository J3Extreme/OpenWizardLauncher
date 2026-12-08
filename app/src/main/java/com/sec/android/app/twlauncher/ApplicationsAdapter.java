package com.sec.android.app.twlauncher;

import android.content.Context;
import android.graphics.Matrix;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class ApplicationsAdapter extends ArrayAdapter<ApplicationInfo> {
    private final LayoutInflater mInflater;

    public ApplicationsAdapter(Context context, ArrayList<ApplicationInfo> apps) {
        super(context, 0, apps);
        this.mInflater = LayoutInflater.from(context);
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        ApplicationInfo appInfo;
        ApplicationInfo info = getItem(position);
        if (convertView == null) {
            convertView = this.mInflater.inflate(R.layout.application_boxed, parent, false);
        }
        if (!info.filtered) {
            info.icon = Utilities.createIconThumbnail(info.icon, getContext());
            info.filtered = true;
        }
        MenuItemView itemview = (MenuItemView) convertView;
        itemview.setImageDrawable(info.icon);
        itemview.setText(info.title);
        if (info.bg == null) {
            String packageName = null;
            String className = null;
            if (info.intent != null && info.intent.getComponent() != null) {
                packageName = info.intent.getComponent().getPackageName();
                className = info.intent.getComponent().getClassName();
            }
            info.bg = Utilities.getDrawableIconBg(packageName, className, getContext(), info.systemApp);
        }
        itemview.setBackgroundDrawable(info.bg);
        ImageView iconView = (ImageView) itemview.findViewById(R.id.icon);
        if (iconView.getScaleType() == ImageView.ScaleType.MATRIX && info.icon != null) {
            float iconWidth = info.icon.getIntrinsicWidth();
            float iconHeight = info.icon.getIntrinsicHeight();
            float viewWidth = getContext().getResources().getDimensionPixelSize(R.dimen.menu_item_icon_width);
            float appIconSize = getContext().getResources().getDimensionPixelSize(R.dimen.menu_app_icon_size);
            Matrix m = iconView.getImageMatrix();
            if (m == null) {
                Matrix m2 = new Matrix();
                m2.preScale(appIconSize / iconWidth, appIconSize / iconHeight);
                m2.postTranslate((viewWidth - appIconSize) / 2.0f, (viewWidth - appIconSize) / 2.0f);
                iconView.setImageMatrix(m2);
            } else {
                m.preScale(appIconSize / iconWidth, appIconSize / iconHeight);
                m.postTranslate((viewWidth - appIconSize) / 2.0f, (viewWidth - appIconSize) / 2.0f);
            }
        }
        if (info != null && info.intent != null && info.intent.getComponent() != null && (appInfo = Launcher.getModel().getApplicationInfo(info.intent.getComponent())) != null) {
            info.badgeCount = appInfo.badgeCount;
        }
        convertView.setTag(info);
        return convertView;
    }
}
