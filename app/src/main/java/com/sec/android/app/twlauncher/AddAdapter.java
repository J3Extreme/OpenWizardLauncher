package com.sec.android.app.twlauncher;

import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class AddAdapter extends BaseAdapter {
    public static final int ITEM_APPWIDGET = 1;
    public static final int ITEM_LIVE_FOLDER = 3;
    public static final int ITEM_SAMSUNG_WIDGET = 0;
    public static final int ITEM_SHORTCUT = 2;
    public static final int ITEM_WALLPAPER = 4;
    public static final int ITEM_OPENWIZARD_SETTINGS = 5;
    private final LayoutInflater mInflater;
    private final ArrayList<ListItem> mItems = new ArrayList<>();

    public class ListItem {
        public final int actionTag;
        public final Drawable image;
        public final CharSequence text;

        public ListItem(Resources res, int textResourceId, int imageResourceId, int actionTag) {
            this.text = res.getString(textResourceId);
            if (imageResourceId != -1) {
                this.image = res.getDrawable(imageResourceId);
            } else {
                this.image = null;
            }
            this.actionTag = actionTag;
        }
    }

    public AddAdapter(Launcher launcher) {
        this.mInflater = (LayoutInflater) launcher.getSystemService("layout_inflater");
        Resources res = launcher.getResources();
        this.mItems.add(new ListItem(res, R.string.openwizard_settings_title, R.drawable.ic_launcher_shortcut, ITEM_OPENWIZARD_SETTINGS));
        this.mItems.add(new ListItem(res, R.string.group_samsung_widgets, R.drawable.ic_launcher_samsungappwidget, 0));
        this.mItems.add(new ListItem(res, R.string.group_widgets, R.drawable.ic_launcher_appwidget, 1));
        this.mItems.add(new ListItem(res, R.string.group_shortcuts, R.drawable.ic_launcher_shortcut, 2));
        this.mItems.add(new ListItem(res, R.string.group_live_folders, R.drawable.ic_launcher_add_folder, 3));
        this.mItems.add(new ListItem(res, R.string.group_wallpapers, R.drawable.ic_launcher_wallpaper, 4));
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        ListItem item = (ListItem) getItem(position);
        if (convertView == null) {
            convertView = this.mInflater.inflate(R.layout.add_list_item, parent, false);
        }
        TextView textView = (TextView) convertView;
        textView.setTag(item);
        textView.setText(item.text);
        textView.setCompoundDrawablesWithIntrinsicBounds(item.image, (Drawable) null, (Drawable) null, (Drawable) null);
        return convertView;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.mItems.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int position) {
        return this.mItems.get(position);
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }
}
