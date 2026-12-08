package com.sec.android.app.twlauncher;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class SamsungWidgetAdapter extends ArrayAdapter<SamsungAppWidgetItem> {
    private final LayoutInflater mInflater;

    public SamsungWidgetAdapter(Context context, ArrayList<SamsungAppWidgetItem> widgets) {
        super(context, 0, widgets);
        this.mInflater = LayoutInflater.from(context);
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        final SamsungAppWidgetItem item = getItem(position);
        if (convertView == null) {
            convertView = this.mInflater.inflate(R.layout.samsung_add_list_item, parent, false);
        }
        TextView textView = (TextView) convertView.findViewById(R.id.text);
        textView.setTag(item);
        textView.setText(item.mWidgetTitle);
        textView.setCompoundDrawablesWithIntrinsicBounds(item.mWidgetIcon, (Drawable) null, (Drawable) null, (Drawable) null);
        Button btn = (Button) convertView.findViewById(R.id.btn);
        btn.setText(item.mWidgetTitle);
        if (item.mIntent == null) {
            textView.setVisibility(0);
            btn.setVisibility(8);
            btn.setOnClickListener(null);
        } else {
            textView.setVisibility(8);
            btn.setVisibility(0);
            btn.setOnClickListener(new View.OnClickListener() { // from class: com.sec.android.app.twlauncher.SamsungWidgetAdapter.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if (item.mIntent != null && (SamsungWidgetAdapter.this.getContext() instanceof Launcher)) {
                        ((Launcher) SamsungWidgetAdapter.this.getContext()).startSamsungApps(item.mIntent);
                    }
                }
            });
        }
        return convertView;
    }
}
