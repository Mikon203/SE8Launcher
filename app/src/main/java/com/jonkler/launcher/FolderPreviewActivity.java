package com.jonkler.launcher;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.GridView;
import android.widget.TextView;

/**
 * Folder preview activity shown when tapping a folder
 * Placeholder for folder functionality
 */
public class FolderPreviewActivity extends Activity {
    
    public static final String EXTRA_FOLDER_NAME = "folder_name";
    public static final String EXTRA_FOLDER_COLOR = "folder_color";
    
    private TextView folderName;
    private GridView folderApps;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Simple folder preview
        getWindow().setBackgroundDrawableResource(R.drawable.folder_preview_bg);
        
        folderName = new TextView(this);
        folderName.setText("Folder");
        folderName.setTextSize(18);
        folderName.setTextColor(Color.BLACK);
        
        setContentView(folderName);
        
        findViewById(android.R.id.empty).setOnClickListener(v -> finish());
    }
}