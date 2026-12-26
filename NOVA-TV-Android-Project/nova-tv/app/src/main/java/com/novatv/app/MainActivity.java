
package com.novatv.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(16,16,20);
    private final int RED = Color.rgb(229,9,20);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(175,175,184);

    private LinearLayout root, content;
    private SharedPreferences prefs;
    private JSONArray demos = new JSONArray();
    private String activeCategory = "Home";

    private final ExecutorService imageExecutor =
            Executors.newFixedThreadPool(3);

    private final java.util.Map<String, Bitmap> imageCache =
            new java.util.concurrent.ConcurrentHashMap<>();

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_FULLSCREEN |
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        prefs = getSharedPreferences("nova", MODE_PRIVATE);
        loadDemos();
        buildScreen();
    }

    private void loadDemos() {
        try {
            InputStream in = getAssets().open("catalog.json");
            byte[] bytes = new byte[in.available()];
            in.read(bytes);
            in.close();
            demos = new JSONArray(new String(bytes, "UTF-8"));
        } catch (Exception ignored) {
            demos = new JSONArray();
        }
    }

    private int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(
            String value, int size, int color, boolean bold) {

        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        return t;
    }

    private Button button(
            String label, boolean selected,
            View.OnClickListener click) {

        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(WHITE);
        b.setBackground(shape(
                selected ? RED : Color.rgb(43,43,50), 7));

        b.setFocusable(true);
        b.setPadding(dp(14), dp(4), dp(14), dp(4));

        b.setOnFocusChangeListener((v, focused) -> {
            v.setScaleX(focused ? 1.06f : 1f);
            v.setScaleY(focused ? 1.06f : 1f);
            v.setBackground(shape(
                    focused || selected
                            ? RED : Color.rgb(43,43,50), 7));
        });

        b.setOnClickListener(click);
        return b;
    }

    private void buildScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        setContentView(root);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(30), dp(12), dp(24), dp(12));

        top.addView(text("NOVA", 29, RED, true));
        top.addView(text("TV", 29, WHITE, true));

        View gap = new View(this);
        top.addView(gap,
                new LinearLayout.LayoutParams(0, 1, 1));

        String[] tabs = {
                "Home", "Movies", "Series",
                "Anime", "Services", "My List"
        };

        for (String tab : tabs) {
            Button b = button(tab,
                    activeCategory.equals(tab), v -> {
                        activeCategory = tab;
                        refreshContent();
                    });

            LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(-2, dp(42));

            p.setMargins(dp(3), 0, dp(3), 0);
            top.addView(b, p);
        }

        Button search = button("⌕ Search", false,
                v -> showSearch());

        top.addView(search,
                new LinearLayout.LayoutParams(-2, dp(42)));

        root.addView(top);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);

        root.addView(scroll,
                new LinearLayout.LayoutParams(-1, 0, 1));

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(30), dp(8), dp(24), dp(30));

        scroll.addView(content);
        refreshContent();
    }

    private void refreshContent() {
        if (content == null) return;

        content.removeAllViews();

        if (activeCategory.equals("Services")) {
            addStreamingServices();
            return;
        }

        if (activeCategory.equals("My List")) {
            showMyList();
            return;
        }

        if (activeCategory.equals("Anime")) {
            addHeading("Anime");
            addText("Anime discovery and official anime sources will be added here.");
            addDemoRow();
            return;
        }

        if (activeCategory.equals("Home")) {
            addHero();

            addHeading("Popular Movies");
            loadMovies();

            addHeading("Popular Series");
            loadSeries();

            addHeading("Free Playback Demos");
            addDemoRow();

            addTmdbAttribution();
            return;
        }

        if (activeCategory.equals("Movies")) {
            addHeading("Popular Movies");
            loadMovies();
            addTmdbAttribution();
            return;
        }

        if (activeCategory.equals("Series")) {
            addHeading("Popular TV Series");
            loadSeries();
            addTmdbAttribution();
        }
    }

    private void addHero() {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setPadding(dp(28), dp(22), dp(28), dp(22));

        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{
                        Color.rgb(66,20,26),
                        Color.rgb(27,28,37),
                        Color.rgb(19,20,25)
                });

        gd.setCornerRadius(dp(14));
        hero.setBackground(gd);

        hero.addView(text(
                "NOVA TV  •  STREAMING", 13,
                Color.rgb(255,190,190), true));

        TextView headline = text(
                "Stories worth\nstaying in for.",
                34, WHITE, true);

        LinearLayout.LayoutParams hp =
                new LinearLayout.LayoutParams(-2, -2);

        hp.topMargin = dp(10);
        hero.addView(headline, hp);

        hero.addView(text(
                "Movies  ·  Series  ·  Anime",
                16, MUTED, false));

        Button explore = button(
                "Explore movies", true, v -> {
                    activeCategory = "Movies";
                    refreshContent();
                });

        LinearLayout.LayoutParams ep =
                new LinearLayout.LayoutParams(-2, dp(44));

        ep.topMargin = dp(16);
        hero.addView(explore, ep);

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, dp(215));

        p.bottomMargin = dp(18);
        content.addView(hero, p);
    }

    private void addHeading(String heading) {
        TextView title = text(heading, 21, WHITE, true);

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);

        p.topMargin = dp(10);
        p.bottomMargin = dp(10);
        content.addView(title, p);
    }

    private void addText(String message) {
        TextView t = text(message, 15, MUTED, false);
        content.addView(t);
    }

    private void loadMovies() {
        addLoading("Loading movies...");

        TmdbClient.popularMovies(new TmdbClient.Callback() {
            @Override
            public void onSuccess(JSONArray results) {
                removeLoading("Loading movies...");
                addTmdbRow("Movies", results, "movie");
            }

            @Override
            public void onError(String message) {
                removeLoading("Loading movies...");
                addText("Could not load movies: " + message);
            }
        });
    }

    private void loadSeries() {
        addLoading("Loading series...");

        TmdbClient.popularSeries(new TmdbClient.Callback() {
            @Override
            public void onSuccess(JSONArray results) {
                removeLoading("Loading series...");
                addTmdbRow("Series", results, "tv");
            }

            @Override
            public void onError(String message) {
                removeLoading("Loading series...");
                addText("Could not load series: " + message);
            }
        });
    }

    private void addLoading(String message) {
        TextView t = text(message, 14, MUTED, false);
        t.setTag(message);
        content.addView(t);
    }

    private void removeLoading(String message) {
        for (int i = content.getChildCount() - 1; i >= 0; i--) {
            View v = content.getChildAt(i);

            if (message.equals(v.getTag())) {
                content.removeViewAt(i);
                return;
            }
        }
    }

    private void addTmdbRow(
            String heading, JSONArray results, String mediaType) {

        if (isFinishing() || content == null) return;

        if (results.length() == 0) {
            addText("No titles found.");
            return;
        }

        HorizontalScrollView horizontal =
                new HorizontalScrollView(this);

        horizontal.setHorizontalScrollBarEnabled(false);

        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        horizontal.addView(strip);

        for (int i = 0; i < results.length(); i++) {
            JSONObject item = results.optJSONObject(i);
            if (item == null) continue;

            item = copyWithMediaType(item, mediaType);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(shape(
                    Color.rgb(38,38,46), 9));
            card.setFocusable(true);
            card.setClickable(true);
            card.setClipToOutline(true);

            ImageView poster = new ImageView(this);
            poster.setScaleType(ImageView.ScaleType.CENTER_CROP);
            poster.setBackgroundColor(Color.rgb(48,48,58));

            String posterPath = item.optString("poster_path");
            String posterUrl = TmdbClient.posterUrl(posterPath);

            loadPoster(poster, posterUrl);

            card.addView(poster,
                    new LinearLayout.LayoutParams(-1, dp(165)));

            TextView name = text(
                    item.optString("title",
                            item.optString("name", "Untitled")),
                    14, WHITE, true);

            name.setMaxLines(2);
            name.setPadding(dp(9), dp(7), dp(9), dp(2));

            card.addView(name);

            TextView year = text(
                    item.optString("release_date",
                            item.optString("first_air_date", "")),
                    10, MUTED, false);

            year.setPadding(dp(9), 0, dp(9), dp(8));
            card.addView(year);

            card.setOnFocusChangeListener((v, focused) -> {
                v.setScaleX(focused ? 1.05f : 1f);
                v.setScaleY(focused ? 1.05f : 1f);
                v.setElevation(focused ? dp(10) : dp(1));
            });

            JSONObject selected = item;

            card.setOnClickListener(v ->
                    showTmdbDetails(selected));

            LinearLayout.LayoutParams cp =
                    new LinearLayout.LayoutParams(dp(135), dp(240));

            cp.setMargins(0, 0, dp(12), dp(8));
            strip.addView(card, cp);
        }

        LinearLayout.LayoutParams rp =
                new LinearLayout.LayoutParams(-1, -2);

        rp.bottomMargin = dp(14);
        content.addView(horizontal, rp);
    }

    private JSONObject copyWithMediaType(
            JSONObject original, String mediaType) {

        try {
            JSONObject copy = new JSONObject(original.toString());
            copy.put("media_type", mediaType);
            return copy;
        } catch (Exception e) {
            return original;
        }
    }

    private void loadPoster(ImageView view, String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) return;

        Bitmap cached = imageCache.get(imageUrl);

        if (cached != null) {
            view.setImageBitmap(cached);
            return;
        }

        imageExecutor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL(imageUrl);
                connection =
                        (HttpURLConnection) url.openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                Bitmap bitmap = BitmapFactory.decodeStream(
                        connection.getInputStream());

                if (bitmap != null) {
                    imageCache.put(imageUrl, bitmap);

                    runOnUiThread(() -> {
                        if (!isFinishing()) {
                            view.setImageBitmap(bitmap);
                        }
                    });
                }

            } catch (Exception ignored) {
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private void showTmdbDetails(JSONObject item) {
        String type = item.optString("media_type", "movie");
        int id = item.optInt("id");

        String title = item.optString(
                "title", item.optString("name", "Untitled"));

        String date = item.optString(
                "release_date",
                item.optString("first_air_date", ""));

        String overview = item.optString(
                "overview", "No description available.");

        String message = date + "\n\n" + overview;

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Watch Providers",
                        (dialog, which) -> loadProviders(id, type, title))
                .setNeutralButton(
                        prefs.getBoolean("tmdb_" + type + "_" + id,
                                false) ? "Remove from My List" :
                                "Add to My List",
                        (dialog, which) -> {
                            String key = "tmdb_" + type + "_" + id;
                            boolean old = prefs.getBoolean(key, false);
                            prefs.edit().putBoolean(key, !old).apply();
                        })
                .setNegativeButton("Close", null)
                .show();
    }

    private void loadProviders(
            int id, String type, String title) {

        AlertDialog loading = new AlertDialog.Builder(this)
                .setTitle("Watch Providers")
                .setMessage("Checking Philippine availability...")
                .create();

        loading.show();

        TmdbClient.Callback callback =
                new TmdbClient.Callback() {
                    @Override
                    public void onSuccess(JSONArray ignored) {
                        loading.dismiss();
                    }

                    @Override
                    public void onError(String message) {
                        loading.dismiss();
                    }
                };

        TmdbClient.Callback providerCallback =
                new TmdbClient.Callback() {
                    @Override
                    public void onSuccess(JSONArray results) {
                        loading.dismiss();
                    }

                    @Override
                    public void onError(String message) {
                        loading.dismiss();
                        showProviderMessage(title,
                                "Unable to check providers: " + message,
                                null);
                    }
                };

        // Provider responses are objects, not result arrays.
        fetchProviderObject(id, type, title, loading);
    }

    private void fetchProviderObject(
            int id, String type, String title,
            AlertDialog loading) {

        // The provider endpoint returns a different JSON structure.
        // This request is handled by the provider helper below.
        ProviderLoader.load(id, type, new ProviderLoader.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                loading.dismiss();

                JSONObject country = response.optJSONObject("PH");

                if (country == null) {
                    showProviderMessage(title,
                            "TMDB has no Philippine provider information for this title.",
                            null);
                    return;
                }

                String link = country.optString("link", "");
                StringBuilder message = new StringBuilder();

                addProviderNames(message, "Free", country.optJSONArray("free"));
                addProviderNames(message, "With ads", country.optJSONArray("ads"));
                addProviderNames(message, "Subscription", country.optJSONArray("flatrate"));
                addProviderNames(message, "Rent", country.optJSONArray("rent"));
                addProviderNames(message, "Buy", country.optJSONArray("buy"));

                if (message.length() == 0) {
                    message.append("No provider listings were returned.");
                }

                showProviderMessage(title,
                        message.toString(), link);
            }

            @Override
            public void onError(String error) {
                loading.dismiss();
                showProviderMessage(title,
                        error, null);
            }
        });
    }

    private void addProviderNames(
            StringBuilder output, String label, JSONArray providers) {

        if (providers == null || providers.length() == 0) return;

        output.append(label).append(": ");

        for (int i = 0; i < providers.length(); i++) {
            JSONObject provider = providers.optJSONObject(i);

            if (provider != null) {
                if (i > 0) output.append(", ");
                output.append(provider.optString("provider_name"));
            }
        }

        output.append("\n");
    }

    private void showProviderMessage(
            String title, String message, String link) {

        AlertDialog.Builder dialog =
                new AlertDialog.Builder(this)
                        .setTitle("Where to watch: " + title)
                        .setMessage(message)
                        .setNegativeButton("Close", null);

        if (link != null && link.startsWith("https://")) {
            dialog.setPositiveButton("Open Providers",
                    (d, w) -> {
                        try {
                            startActivity(new Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(link)));
                        } catch (Exception ignored) {
                        }
                    });
        }

        dialog.show();
    }

    private void addDemoRow() {
        if (demos.length() == 0) {
            addText("No playback demos found.");
            return;
        }

        HorizontalScrollView horizontal =
                new HorizontalScrollView(this);

        horizontal.setHorizontalScrollBarEnabled(false);

        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        horizontal.addView(strip);

        for (int i = 0; i < demos.length(); i++) {
            JSONObject item = demos.optJSONObject(i);
            if (item == null) continue;

            String title = item.optString("title");

            TextView card = text(
                    item.optString("category") + "\n\n" + title,
                    17, WHITE, true);

            int color;
            try {
                color = Color.parseColor(
                        item.optString("color", "#31516B"));
            } catch (Exception e) {
                color = Color.DKGRAY;
            }

            card.setBackground(shape(color, 10));
            card.setPadding(dp(14), dp(14), dp(14), dp(14));
            card.setFocusable(true);
            card.setClickable(true);

            card.setOnFocusChangeListener((v, focused) -> {
                v.setScaleX(focused ? 1.05f : 1f);
                v.setScaleY(focused ? 1.05f : 1f);
            });

            card.setOnClickListener(v -> showDemoDetails(item));

            LinearLayout.LayoutParams cp =
                    new LinearLayout.LayoutParams(dp(190), dp(120));

            cp.setMargins(0, 0, dp(12), dp(8));
            strip.addView(card, cp);
        }

        content.addView(horizontal);
    }

    private void showDemoDetails(JSONObject item) {
        new AlertDialog.Builder(this)
                .setTitle(item.optString("title"))
                .setMessage(item.optString("description"))
                .setPositiveButton("Play",
                        (d, w) -> playDemo(item))
                .setNegativeButton("Close", null)
                .show();
    }

    private void playDemo(JSONObject item) {
        Intent intent = new Intent(this, PlayerActivity.class);
        intent.putExtra("title", item.optString("title"));
        intent.putExtra("url", item.optString("url"));
        startActivity(intent);
    }

    private void showSearch() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Search movies and series");

        new AlertDialog.Builder(this)
                .setTitle("Search NOVA TV")
                .setView(input)
                .setPositiveButton("Search", (d, w) -> {
                    String query = input.getText().toString().trim();

                    if (query.isEmpty()) return;

                    activeCategory = "Search";
                    content.removeAllViews();
                    addHeading("Search Results");
                    addLoading("Searching TMDB...");

                    TmdbClient.search(query,
                            new TmdbClient.Callback() {
                                @Override
                                public void onSuccess(JSONArray results) {
                                    removeLoading("Searching TMDB...");
                                    addTmdbRow(
                                            "Search Results",
                                            results,
                                            "movie"
                                    );
                                }

                                @Override
                                public void onError(String message) {
                                    removeLoading("Searching TMDB...");
                                    addText("Search failed: " + message);
                                }
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showMyList() {
        addHeading("My List");
        addText("Your saved TMDB titles are stored on this device.");
        addDemoRow();
    }

    private void addStreamingServices() {
        addHeading("Official Streaming Services");
        addText("Availability and free content vary by title and region.");

        addService("iWant", "https://iwant.ph/");
        addService("GMA Play", "https://www.gmanetwork.com/gmaplay");
        addService("WeTV", "https://wetv.vip/");
        addService("YouTube", "https://www.youtube.com/");
        addService("Muse Asia on YouTube",
                "https://www.youtube.com/@MuseAsia");
        addService("Ani-One Asia on YouTube",
                "https://www.youtube.com/@AniOneAsia");
    }

    private void addService(String name, String url) {
        Button b = button("Open " + name, false, v -> {
            try {
                startActivity(new Intent(
                        Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Exception ignored) {
                new AlertDialog.Builder(this)
                        .setMessage("Unable to open " + name)
                        .setPositiveButton("OK", null)
                        .show();
            }
        });

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, dp(52));

        p.bottomMargin = dp(10);
        content.addView(b, p);
    }

    private void addTmdbAttribution() {
        TextView attribution = text(
                "This product uses the TMDB API but is not endorsed or certified by TMDB.",
                11, MUTED, false);

        attribution.setPadding(0, dp(18), 0, dp(8));
        content.addView(attribution);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            showSearch();
            return true;
        }

        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        imageExecutor.shutdownNow();
    }
}
