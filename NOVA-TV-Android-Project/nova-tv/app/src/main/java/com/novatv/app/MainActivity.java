package com.novatv.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(16,16,20), RED = Color.rgb(229,9,20), WHITE = Color.WHITE, MUTED = Color.rgb(175,175,184);
    private LinearLayout root, content;
    private final List<JSONObject> catalog = new ArrayList<>();
    private String activeCategory = "Home";
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility( View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        prefs = getSharedPreferences("nova", MODE_PRIVATE);
        loadCatalog(); buildScreen();
    }

    private void loadCatalog() {
        try {
            InputStream in = getAssets().open("catalog.json"); byte[] b = new byte[in.available()]; in.read(b); in.close();
            JSONArray arr = new JSONArray(new String(b, "UTF-8"));
            for (int i=0;i<arr.length();i++) catalog.add(arr.getJSONObject(i));
        } catch (Exception e) { }
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private Button button(String label, boolean selected, View.OnClickListener click) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false); b.setTextSize(15); b.setTextColor(WHITE);
        b.setBackground(selected ? shape(RED, 7) : shape(Color.rgb(43,43,50), 7));
        b.setFocusable(true); b.setPadding(dp(16), dp(4), dp(16), dp(4));
        b.setOnFocusChangeListener((v, has) -> { v.setScaleX(has?1.06f:1f); v.setScaleY(has?1.06f:1f); if(has) v.setBackground(shape(RED,7)); else v.setBackground(selected?shape(RED,7):shape(Color.rgb(43,43,50),7)); });
        b.setOnClickListener(click); return b;
    }

    private void buildScreen() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG);
        setContentView(root);
        LinearLayout top = new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL); top.setPadding(dp(34),dp(15),dp(34),dp(12));
        TextView logo = text("NOVA", 29, RED, true); top.addView(logo);
        TextView tv = text("TV", 29, WHITE, true); top.addView(tv);
        View gap = new View(this); top.addView(gap,new LinearLayout.LayoutParams(0,1,1));
        String[] tabs = {"Home","Movies","Series","Anime","Services","My List"};
        for (String tab:tabs) { Button b=button(tab,activeCategory.equals(tab),v->{activeCategory=tab;refreshContent();}); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,dp(42)); p.setMargins(dp(4),0,dp(4),0); top.addView(b,p); }
        Button search=button("⌕ Search",false,v->showSearch()); LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-2,dp(42)); sp.setMargins(dp(8),0,0,0); top.addView(search,sp);
        root.addView(top);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(false); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(dp(34),dp(8),dp(24),dp(30)); scroll.addView(content);
        refreshContent();
    }

    private void refreshContent() {
        if (content==null) return; content.removeAllViews();
        if (activeCategory.equals("Home")) {
            LinearLayout hero = new LinearLayout(this); hero.setOrientation(LinearLayout.VERTICAL); hero.setGravity(Gravity.CENTER_VERTICAL); hero.setPadding(dp(28),dp(22),dp(28),dp(22));
            GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{Color.rgb(66,20,26),Color.rgb(27,28,37),Color.rgb(19,20,25)}); gd.setCornerRadius(dp(14)); hero.setBackground(gd);
            TextView eyebrow=text("NOVA TV  •  STREAMING",13,Color.rgb(255,190,190),true); hero.addView(eyebrow);
            TextView headline=text("Stories worth\nstaying in for.",34,WHITE,true); LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-2,-2); hp.topMargin=dp(10); hero.addView(headline,hp);
            TextView sub=text("Movies  ·  Series  ·  Anime",16,MUTED,false); LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-2,-2); sp.topMargin=dp(8); hero.addView(sub,sp);
            Button explore=button("Explore titles",true,v->{activeCategory="Movies";refreshContent();}); LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-2,dp(44)); ep.topMargin=dp(16); hero.addView(explore,ep);
            LinearLayout.LayoutParams hpar=new LinearLayout.LayoutParams(-1,dp(230)); hpar.bottomMargin=dp(20); content.addView(hero,hpar);
            addRow("Continue Watching", getWatchlistOrFirst());
            addRow("Popular Movies", filter("Movies")); addRow("Series",filter("Series")); addRow("Anime",filter("Anime"));
        } else if (activeCategory.equals("Services")) {
            addStreamingServices();
        } else if (activeCategory.equals("My List")) {
            addRow("My List", getWatchlist());
            if (getWatchlist().isEmpty()) content.addView(text("Your saved titles will appear here.",18,MUTED,false));
        } else addRow(activeCategory,filter(activeCategory));
        if (catalog.isEmpty()) content.addView(text("No catalog items found. Check app/src/main/assets/catalog.json.",16,MUTED,false));
    }


    private void addStreamingServices() {
        TextView heading = text("Watch through official streaming services", 23, WHITE, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.bottomMargin = dp(8);
        content.addView(heading, hp);

        TextView note = text("Choose a service to open its official TV app, if installed. Otherwise NOVA TV opens its official website or app listing.", 14, MUTED, false);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
        np.bottomMargin = dp(18);
        content.addView(note, np);

        addServiceCard("iWant", "Filipino movies, teleseryes and selected full episodes",
                "FREE SELECTION • SOME CONTENT MAY REQUIRE A PLAN",
                "com.absi.tfctv", "https://iwant.ph/",
                "https://play.google.com/store/apps/details?id=com.absi.tfctv", "#542A42");

        addServiceCard("GMA Play", "GMA programs, Asian dramas and full-length movies",
                "AD-SUPPORTED • CATALOG AND ACCESS MAY VARY",
                "com.gmanmi.entertainment.tv", "https://www.gmanetwork.com/gmaplay",
                "https://play.google.com/store/apps/details?id=com.gmanmi.entertainment.tv", "#31516B");

        addServiceCard("WeTV", "Asian dramas, movies and variety shows",
                "FREE SELECTION • SOME TITLES REQUIRE VIP",
                "com.tencent.qqlivei18n", "https://wetv.vip/",
                "https://play.google.com/store/apps/details?id=com.tencent.qqlivei18n", "#315C49");

        addServiceCard("YouTube", "Official movie channels, full episodes and authorized videos",
                "FREE VIDEOS • SOME CONTENT IS PAID",
                "com.google.android.youtube.tv", "https://www.youtube.com/",
                "https://play.google.com/store/apps/details?id=com.google.android.youtube.tv", "#75443A");
    }

    private void addServiceCard(String name, String description, String accessNote,
                                String packageName, String website, String storeUrl, String colorHex) {
        int color;
        try { color = Color.parseColor(colorHex); } catch (Exception e) { color = Color.DKGRAY; }

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(16), dp(20), dp(16));
        card.setBackground(shape(color, 12));
        card.setFocusable(true);
        card.setClickable(true);

        TextView title = text(name, 22, WHITE, true);
        card.addView(title);

        TextView desc = text(description, 15, WHITE, false);
        LinearLayout.LayoutParams dp1 = new LinearLayout.LayoutParams(-1, -2);
        dp1.topMargin = dp(7);
        card.addView(desc, dp1);

        TextView access = text(accessNote, 11, Color.rgb(255, 215, 170), true);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, -2);
        ap.topMargin = dp(8);
        card.addView(access, ap);

        Button open = button("Open " + name, true, v -> openStreamingService(packageName, website, storeUrl));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, dp(44));
        bp.topMargin = dp(12);
        card.addView(open, bp);

        card.setOnFocusChangeListener((v, has) -> {
            v.setScaleX(has ? 1.025f : 1f);
            v.setScaleY(has ? 1.025f : 1f);
            v.setElevation(has ? dp(10) : dp(1));
        });
        card.setOnClickListener(v -> openStreamingService(packageName, website, storeUrl));

        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.bottomMargin = dp(14);
        content.addView(card, cp);
    }

    private void openStreamingService(String packageName, String website, String storeUrl) {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(launch);
                return;
            }
        } catch (Exception ignored) { }

        try {
            Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse(website));
            startActivity(web);
        } catch (Exception noBrowser) {
            try {
                Intent store = new Intent(Intent.ACTION_VIEW, Uri.parse(storeUrl));
                startActivity(store);
            } catch (Exception noStore) {
                new AlertDialog.Builder(this)
                    .setTitle("Service unavailable")
                    .setMessage("Install " + packageName + " from an official app store, or open its official website on another device.")
                    .setPositiveButton("OK", null)
                    .show();
            }
        }
    }

    private List<JSONObject> filter(String category) { List<JSONObject> out=new ArrayList<>(); for(JSONObject o:catalog) if(category.equals(o.optString("category"))) out.add(o); return out; }
    private List<JSONObject> getWatchlist() { List<JSONObject> out=new ArrayList<>(); for(JSONObject o:catalog) if(prefs.getBoolean(o.optString("title"),false)) out.add(o); return out; }
    private List<JSONObject> getWatchlistOrFirst() { List<JSONObject> out=getWatchlist(); if(out.isEmpty() && !catalog.isEmpty()) out.add(catalog.get(0)); return out; }

    private void addRow(String title, List<JSONObject> items) {
        TextView heading=text(title,21,WHITE,true); LinearLayout.LayoutParams th=new LinearLayout.LayoutParams(-1,-2); th.topMargin=dp(10); th.bottomMargin=dp(10); content.addView(heading,th);
        if(items.isEmpty()) { content.addView(text("Nothing here yet.",15,MUTED,false)); return; }
        HorizontalScrollView hs=new HorizontalScrollView(this); hs.setHorizontalScrollBarEnabled(false);
        LinearLayout strip=new LinearLayout(this); strip.setOrientation(LinearLayout.HORIZONTAL); hs.addView(strip);
        for(JSONObject item:items) {
            String titleText=item.optString("title"); int color; try { color=Color.parseColor(item.optString("color","#30303A")); } catch(Exception e){color=Color.DKGRAY;}
            LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(12),dp(12),dp(12),dp(10)); card.setGravity(Gravity.BOTTOM);
            card.setBackground(shape(color,10)); card.setFocusable(true); card.setClickable(true);
            TextView type=text(item.optString("category").toUpperCase(),10,Color.WHITE,true); card.addView(type);
            TextView name=text(titleText,17,WHITE,true); LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2); np.topMargin=dp(7); card.addView(name,np);
            TextView genre=text(item.optString("genre"),11,Color.rgb(225,225,225),false); LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,-2); gp.topMargin=dp(4); card.addView(genre,gp);
            card.setOnFocusChangeListener((v,has)->{v.setScaleX(has?1.06f:1f);v.setScaleY(has?1.06f:1f);v.setElevation(has?dp(12):dp(1));});
            card.setOnClickListener(v->showDetails(item));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(220),dp(142)); cp.setMargins(0,0,dp(12),dp(8)); strip.addView(card,cp);
        }
        LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2); rp.bottomMargin=dp(18); content.addView(hs,rp);
    }

    private void showDetails(JSONObject item) {
        String title=item.optString("title");
        String message=item.optString("year")+"  •  "+item.optString("genre")+"\n\n"+item.optString("description");
        new AlertDialog.Builder(this).setTitle(title).setMessage(message)
            .setPositiveButton("Play",(d,w)->play(item))
            .setNeutralButton(prefs.getBoolean(title,false)?"Remove from My List":"Add to My List",(d,w)->{prefs.edit().putBoolean(title,!prefs.getBoolean(title,false)).apply();})
            .setNegativeButton("Close",null).show();
    }
    private void play(JSONObject item) { Intent i=new Intent(this,PlayerActivity.class); i.putExtra("title",item.optString("title")); i.putExtra("url",item.optString("url")); startActivity(i); }

    private void showSearch() {
        EditText input=new EditText(this); input.setSingleLine(true); input.setHint("Search movies, series or anime");
        new AlertDialog.Builder(this).setTitle("Search NOVA TV").setView(input).setPositiveButton("Search",(d,w)->{
            String q=input.getText().toString().trim().toLowerCase(); List<JSONObject> found=new ArrayList<>();
            for(JSONObject o:catalog) if(o.optString("title").toLowerCase().contains(q)||o.optString("genre").toLowerCase().contains(q)) found.add(o);
            activeCategory="Search"; content.removeAllViews(); addRow("Search results",found);
        }).setNegativeButton("Cancel",null).show();
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if(keyCode==KeyEvent.KEYCODE_MENU) { showSearch(); return true; }
        return super.onKeyDown(keyCode,event);
    }
}
