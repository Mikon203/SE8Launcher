package com.jonkler.launcher;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple adapter for GridView (no external dependencies)
 */
public class AppAdapter extends BaseAdapter {
    
    private List<AppInfo> apps;
    private Context context;
    
    public AppAdapter(Context context) {
        this.context = context;
        this.apps = new ArrayList<>();
    }
    
    public void setApps(List<AppInfo> apps) {
        this.apps = apps != null ? apps : new ArrayList<>();
    }
    
    @Override
    public int getCount() {
        return apps.size();
    }
    
    @Override
    public Object getItem(int position) {
        return apps.get(position);
    }
    
    @Override
    public long getItemId(int position) {
        return position;
    }
    
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        AppInfo app = apps.get(position);
        
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                .inflate(R.layout.item_app, parent, false);
        }
        
        ImageView iconView = convertView.findViewById(R.id.app_icon);
        TextView labelView = convertView.findViewById(R.id.app_label);
        
        iconView.setImageDrawable(app.getIcon());
        labelView.setText(app.getAppName());
        
        convertView.setOnClickListener(v -> launchApp(app));
        
        return convertView;
    }
    
    private void launchApp(AppInfo app) {
        Intent intent = context.getPackageManager()
            .getLaunchIntentForPackage(app.getPackageName());
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }
    }
}