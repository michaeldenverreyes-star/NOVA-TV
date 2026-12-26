package com.novatv.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;
import android.net.Uri;
import android.graphics.Color;
import android.widget.LinearLayout;

public class PlayerActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        String title=getIntent().getStringExtra("title"); String url=getIntent().getStringExtra("url");
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(Color.BLACK);
        TextView label=new TextView(this); label.setText(title==null?"NOVA TV":title); label.setTextColor(Color.WHITE); label.setTextSize(16); label.setPadding(24,12,24,12); label.setGravity(Gravity.CENTER_VERTICAL); root.addView(label,new LinearLayout.LayoutParams(-1,-2));
        VideoView video=new VideoView(this); root.addView(video,new LinearLayout.LayoutParams(-1,0,1)); setContentView(root);
        MediaController controls=new MediaController(this); controls.setAnchorView(video); video.setMediaController(controls);
        if(url!=null && url.startsWith("https://")) { video.setVideoURI(Uri.parse(url)); video.setOnPreparedListener(mp->{mp.setLooping(false); video.start();}); }
        else { label.setText("No valid HTTPS stream URL. Update catalog.json with a licensed video URL."); }
    }
    @Override public void onBackPressed() { finish(); }
}
