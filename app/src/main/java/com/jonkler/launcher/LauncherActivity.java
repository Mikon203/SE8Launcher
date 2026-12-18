package com.jonkler.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;
import java.util.ArrayList;
import java.util.List;

/**
 * Samsung Experience 8 Style Launcher
 * Target: Galaxy XCover 3 VE (480x800, Android 6)
 * Rootless, no external libraries
 */
public class LauncherActivity extends Activity {

    private static final String TAG = "SE8Launcher";

    private GridView homeGrid;
    private AppAdapter adapter;
    private GestureDetector gestureDetector;
    private View dock, appDrawerHandle, settingsPanel, drawerGrid;
    
    // Configuration matching S8 defaults
    private static final int HOME_GRID_ROWS = 5;
    private static final int HOME_GRID_COLS = 5;
    private static final int DOCK_COUNT = 5;
    private static final int DRAWER_GRID_COLS = 4;
    private static final int DRAWER_GRID_ROWS = 6;
    
    // State
    private boolean appDrawerOpen = false;
    private List<AppInfo> allApps = new ArrayList<>();
    private List<AppInfo> homeScreenApps = new ArrayList<>();
    private List<AppInfo> dockApps = new ArrayList<>();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        Log.d(TAG, "onCreate called");
        
        // Hide system UI (immersive mode)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT) {
            View decor = getWindow().getDecorView();
            decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
        
        setContentView(R.layout.activity_launcher);
        Log.d(TAG, "Layout set, findViewById started");
        
        homeGrid = findViewById(R.id.home_grid);
        dock = findViewById(R.id.dock);
        appDrawerHandle = findViewById(R.id.app_drawer_handle);
        settingsPanel = findViewById(R.id.drawer_panel);
        drawerGrid = findViewById(R.id.drawer_grid);
        
        Log.d(TAG, "Views found, setup grid");
        
        // Setup grid
        homeGrid.setNumColumns(HOME_GRID_COLS);
        homeGrid.setStretchMode(GridView.STRETCH_SPACING_UNIFORM);
        homeGrid.setGravity(android.view.Gravity.CENTER);
        
        adapter = new AppAdapter(this);
        homeGrid.setAdapter(adapter);
        Log.d(TAG, "Adapter created and set");
        
        // Load apps
        loadInstalledApps();
        Log.d(TAG, "Apps loaded: " + allApps.size());
        
        // Initialize dock with default Samsung apps
        initDockApps();
        
        // Setup click listeners
        setupListeners();
        
        // Display apps on grid
        updateHomeGrid();
        Log.d(TAG, "Home grid updated, apps shown: " + homeScreenApps.size());
    }
    
    private void loadInstalledApps() {
        PackageManager pm = getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolveInfos = pm.queryIntentActivities(mainIntent, 0);
        
        allApps.clear();
        Log.d(TAG, "queryIntentActivities returned: " + (resolveInfos != null ? resolveInfos.size() : "null"));
        
        if (resolveInfos != null) {
            for (ResolveInfo ri : resolveInfos) {
                AppInfo info = new AppInfo(this, ri);
                allApps.add(info);
            }
        }
        
        // Initially show first 16 apps on home screen (4 rows x 4 cols)
        homeScreenApps.clear();
        int count = Math.min(16, allApps.size());
        Log.d(TAG, "Adding to home screen: " + count + " apps");
        for (int i = 0; i < count; i++) {
            homeScreenApps.add(allApps.get(i));
        }
    }
    
    private void initDockApps() {
        dockApps.clear();
        // Add common Samsung app package names first
        String[] dockPackages = {
            "com.samsung.android.messaging",
            "com.sec.android.app.camera",
            "com.samsung.android.music",
            "com.android.settings",
            "com.samsung.android.email.provider"
        };
        
        for (String pkg : dockPackages) {
            for (AppInfo app : allApps) {
                if (app.getPackageName().equals(pkg)) {
                    dockApps.add(app);
                    break;
                }
            }
        }
        
        // Fill remaining dock slots with frequently used apps
        if (dockApps.size() < DOCK_COUNT) {
            for (AppInfo app : allApps) {
                if (!dockApps.contains(app) && dockApps.size() < DOCK_COUNT) {
                    dockApps.add(app);
                }
            }
        }
    }
    
    private void setupListeners() {
        homeGrid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                AppInfo app = (AppInfo) parent.getItemAtPosition(position);
                launchApp(app);
            }
        });
        
        homeGrid.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return true;
        });
        
        appDrawerHandle.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                toggleAppDrawer();
            }
            return true;
        });
    }
    
    private void launchApp(AppInfo app) {
        Intent intent = getPackageManager()
            .getLaunchIntentForPackage(app.getPackageName());
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        }
    }
    
    private void updateHomeGrid() {
        adapter.setApps(homeScreenApps);
        adapter.notifyDataSetChanged();
    }
    
    private void toggleAppDrawer() {
        appDrawerOpen = !appDrawerOpen;
        if (appDrawerOpen) {
            openAppDrawer();
        } else {
            closeAppDrawer();
        }
    }
    
    private void openAppDrawer() {
        settingsPanel.setVisibility(View.VISIBLE);
        settingsPanel.setTranslationY(getScreenHeight());
        settingsPanel.animate()
            .translationY(0)
            .setDuration(300)
            .start();
    }
    
    private void closeAppDrawer() {
        settingsPanel.animate()
            .translationY(getScreenHeight())
            .setDuration(300)
            .withEndAction(() -> settingsPanel.setVisibility(View.GONE))
            .start();
    }
    
    private int getScreenHeight() {
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        return metrics.heightPixels;
    }
    
    // Gesture listener for swipe up/down
    private class GestureListener extends GestureDetector.SimpleOnGestureListener {
        private static final int SWIPE_THRESHOLD = 100;
        
        @Override
        public boolean onDown(MotionEvent e) {
            return true;
        }
        
        @Override
        public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
            // Swipe up = open drawer, Swipe down = close drawer
            if (distanceY < -SWIPE_THRESHOLD) {
                if (!appDrawerOpen) {
                    toggleAppDrawer();
                }
            } else if (distanceY > SWIPE_THRESHOLD && appDrawerOpen) {
                toggleAppDrawer();
            }
            return true;
        }
    }
}