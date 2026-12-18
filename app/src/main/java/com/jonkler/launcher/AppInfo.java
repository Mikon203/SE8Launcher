package com.jonkler.launcher;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;

/**
 * Represents an installed application
 */
public class AppInfo {
    private String packageName;
    private String appName;
    private Drawable icon;
    private PackageManager pm;
    
    public AppInfo(Context context, ResolveInfo resolveInfo) {
        this.pm = context.getPackageManager();
        this.packageName = resolveInfo.activityInfo.packageName;
        this.appName = resolveInfo.loadLabel(pm).toString();
        this.icon = resolveInfo.loadIcon(pm);
    }
    
    public AppInfo(String packageName, String appName, Drawable icon) {
        this.packageName = packageName;
        this.appName = appName;
        this.icon = icon;
    }
    
    public String getPackageName() {
        return packageName;
    }
    
    public String getAppName() {
        return appName;
    }
    
    public Drawable getIcon() {
        return icon;
    }
    
    public void setIcon(Drawable icon) {
        this.icon = icon;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        AppInfo appInfo = (AppInfo) obj;
        return packageName.equals(appInfo.packageName);
    }
}