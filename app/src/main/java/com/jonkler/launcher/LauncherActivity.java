package com.jonkler.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.text.Editable;
import android.text.TextWatcher;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class LauncherActivity extends Activity {
    private GridView homeGrid;
    private GridView drawerGrid;
    private LinearLayout drawerPanel;
    private LinearLayout dock;
    private EditText searchBar;
    private AppAdapter homeAdapter;
    private AppAdapter drawerAdapter;
    private final List<AppInfo> allApps = new ArrayList<>();
    private final List<AppInfo> homeApps = new ArrayList<>();
    private boolean drawerOpen;
    private GestureDetector gestureDetector;
    private float downX;
    private float downY;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        setContentView(R.layout.activity_launcher);

        homeGrid = findViewById(R.id.home_grid);
        drawerGrid = findViewById(R.id.drawer_grid);
        drawerPanel = findViewById(R.id.drawer_panel);
        dock = findViewById(R.id.dock);
        searchBar = findViewById(R.id.search_bar);

        loadApps();
        setupHome();
        setupDrawer();
        setupDock();
        setupGestures();

        findViewById(R.id.app_drawer_handle).setOnClickListener(v -> openDrawer());
        findViewById(R.id.drawer_close).setOnClickListener(v -> closeDrawer());
        findViewById(R.id.sort_button).setOnClickListener(v -> {
            Collections.sort(allApps, appComparator());
            filterDrawer(searchBar.getText().toString());
        });
    }

    private Comparator<AppInfo> appComparator() {
        return (a, b) -> a.getAppName().compareToIgnoreCase(b.getAppName());
    }

    private void loadApps() {
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> matches = pm.queryIntentActivities(query, 0);
        allApps.clear();
        if (matches != null) {
            for (ResolveInfo ri : matches) {
                if (ri.activityInfo == null || ri.activityInfo.packageName.equals(getPackageName())) continue;
                allApps.add(new AppInfo(this, ri));
            }
        }
        Collections.sort(allApps, appComparator());
        homeApps.clear();
        int count = Math.min(20, allApps.size());
        for (int i = 0; i < count; i++) homeApps.add(allApps.get(i));
    }

    private void setupHome() {
        homeGrid.setNumColumns(4);
        homeAdapter = new AppAdapter(this, false);
        homeAdapter.setApps(homeApps);
        homeGrid.setAdapter(homeAdapter);
        homeGrid.setOnItemClickListener((parent, view, position, id) ->
                launchApp((AppInfo) parent.getItemAtPosition(position)));
    }

    private void setupDrawer() {
        drawerGrid.setNumColumns(4);
        drawerAdapter = new AppAdapter(this, true);
        drawerAdapter.setApps(allApps);
        drawerGrid.setAdapter(drawerAdapter);
        drawerGrid.setOnItemClickListener((parent, view, position, id) ->
                launchApp((AppInfo) parent.getItemAtPosition(position)));

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterDrawer(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void filterDrawer(String query) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<AppInfo> filtered = new ArrayList<>();
        for (AppInfo app : allApps) {
            if (app.getAppName().toLowerCase(Locale.ROOT).contains(needle)) filtered.add(app);
        }
        drawerAdapter.setApps(filtered);
        drawerAdapter.notifyDataSetChanged();
    }

    private void setupDock() {
        String[] preferred = {
                "com.sec.android.app.camera",
                "com.android.contacts",
                "com.android.mms",
                "com.android.chrome",
                "com.android.settings"
        };
        List<AppInfo> selected = new ArrayList<>();
        for (String pkg : preferred) {
            for (AppInfo app : allApps) {
                if (pkg.equals(app.getPackageName())) {
                    selected.add(app);
                    break;
                }
            }
        }
        for (AppInfo app : allApps) {
            if (selected.size() >= 5) break;
            if (!selected.contains(app)) selected.add(app);
        }

        for (int i = 0; i < dock.getChildCount(); i++) {
            View slot = dock.getChildAt(i);
            if (i < selected.size()) {
                AppInfo app = selected.get(i);
                ImageView icon = slot.findViewById(R.id.dock_app_icon);
                TextView label = slot.findViewById(R.id.dock_app_label);
                icon.setImageDrawable(app.getIcon());
                label.setText(app.getAppName());
                slot.setContentDescription(app.getAppName());
                slot.setOnClickListener(v -> launchApp(app));
                slot.setVisibility(View.VISIBLE);
            } else {
                slot.setVisibility(View.INVISIBLE);
            }
        }
    }

    private void setupGestures() {
        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDown(MotionEvent e) {
                downX = e.getX();
                downY = e.getY();
                return true;
            }

            @Override public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                float dx = e2.getX() - e1.getX();
                float dy = e2.getY() - e1.getY();
                if (Math.abs(dy) > 65 && Math.abs(dy) > Math.abs(dx) * 1.15f) {
                    if (dy < 0 && !drawerOpen) openDrawer();
                    else if (dy > 0 && drawerOpen) closeDrawer();
                    return true;
                }
                return false;
            }
        });
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        if (gestureDetector != null) gestureDetector.onTouchEvent(event);
        return super.dispatchTouchEvent(event);
    }

    private void openDrawer() {
        if (drawerOpen) return;
        drawerOpen = true;
        drawerPanel.setVisibility(View.VISIBLE);
        drawerPanel.setTranslationY(getResources().getDisplayMetrics().heightPixels);
        drawerPanel.animate().translationY(0).setDuration(240).start();
    }

    private void closeDrawer() {
        if (!drawerOpen) return;
        drawerOpen = false;
        ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(searchBar.getWindowToken(), 0);
        drawerPanel.animate().translationY(getResources().getDisplayMetrics().heightPixels)
                .setDuration(200).withEndAction(() -> {
                    drawerPanel.setVisibility(View.GONE);
                    drawerPanel.setTranslationY(0);
                }).start();
    }

    @Override public void onBackPressed() {
        if (drawerOpen) closeDrawer();
        else super.onBackPressed();
    }

    private void launchApp(AppInfo app) {
        if (app == null) return;
        Intent intent = getPackageManager().getLaunchIntentForPackage(app.getPackageName());
        if (intent != null) {
            try {
                startActivity(intent);
            } catch (Exception ignored) {}
        }
    }
}
