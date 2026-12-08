package com.sec.android.app.twlauncher;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class ApplicationsListAdapter extends ArrayAdapter<ApplicationInfo> {
    private final LayoutInflater mInflater;

    public ApplicationsListAdapter(Context context, ArrayList<ApplicationInfo> apps) {
        super(context, 0, apps);
        this.mInflater = LayoutInflater.from(context);
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        ApplicationInfo info = getItem(position);
        if (convertView == null) {
            convertView = this.mInflater.inflate(R.layout.application_listboxed, parent, false);
        }
        if (!info.filtered) {
            info.icon = Utilities.createIconThumbnail(info.icon, getContext());
            info.filtered = true;
        }
        LinearLayout item = (LinearLayout) convertView;
        TextView textView = (TextView) item.findViewById(R.id.name);
        textView.setText(info.title);
        ImageView imageView = (ImageView) item.findViewById(R.id.icon);
        imageView.setImageDrawable(info.icon);
        if (info.bg == null) {
            String packageName = null;
            String className = null;
            if (info.intent != null && info.intent.getComponent() != null) {
                packageName = info.intent.getComponent().getPackageName();
                className = info.intent.getComponent().getClassName();
            }
            info.bg = Utilities.getDrawableIconBg(packageName, className, getContext(), info.systemApp);
        }
        imageView.setBackgroundDrawable(info.bg);
        return convertView;
    }
}
