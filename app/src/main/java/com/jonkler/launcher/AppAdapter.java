package com.jonkler.launcher;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

public class AppAdapter extends BaseAdapter {
    private final Context context;
    private final boolean drawerMode;
    private List<AppInfo> apps = new ArrayList<>();

    public AppAdapter(Context context, boolean drawerMode) {
        this.context = context;
        this.drawerMode = drawerMode;
    }

    public void setApps(List<AppInfo> apps) {
        this.apps = apps == null ? new ArrayList<>() : new ArrayList<>(apps);
    }

    @Override public int getCount() { return apps.size(); }
    @Override public AppInfo getItem(int position) { return apps.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override public View getView(int position, View convertView, ViewGroup parent) {
        int layout = drawerMode ? R.layout.item_drawer_app : R.layout.item_app;
        View row = convertView;
        if (row == null) row = LayoutInflater.from(context).inflate(layout, parent, false);

        AppInfo app = getItem(position);
        ImageView icon = row.findViewById(drawerMode ? R.id.drawer_app_icon : R.id.app_icon);
        icon.setImageDrawable(app.getIcon());
        if (drawerMode) {
            TextView label = row.findViewById(R.id.drawer_app_label);
            label.setText(app.getAppName());
        } else {
            TextView label = row.findViewById(R.id.app_label);
            label.setText(app.getAppName());
        }
        return row;
    }
}
