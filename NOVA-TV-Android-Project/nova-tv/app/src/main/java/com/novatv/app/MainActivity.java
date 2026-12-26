
package com.novatv.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final int BG = Color.rgb(12, 16, 28);
    private static final int PANEL = Color.rgb(25, 32, 49);
    private static final int ACCENT = Color.rgb(95, 115, 255);
    private static final int WHITE = Color.WHITE;
    private static final int MUTED = Color.rgb(170, 180, 200);

    private LinearLayout root;
    private LinearLayout content;
    private TextView status;
    private SharedPreferences prefs;

    private final ExecutorService imageExecutor =
            Executors.newFixedThreadPool(3);

    private JSONArray demoCatalog = new JSONArray();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("nova_tv", MODE_PRIVATE);
        loadDemoCatalog();
        showHome();
    }

    private void showHome() {
        buildScreen("NOVA TV", "Home");

        addHeading("Welcome to NOVA TV");
        addText("Discover movies, series and anime.");

        addNavigation();

        addHeading("Popular Movies");
        loadMovies();

        addHeading("Popular Series");
        loadSeries();

        addHeading("Anime");
        loadAnime();

        addHeading("Your Demo Videos");
        addDemoRow("Movies");
        addDemoRow("Series");
        addDemoRow("Anime");

        addFooter();
    }

    private void buildScreen(String title, String selected) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(24, 18, 24, 12);

        setContentView(root);

        TextView header = new TextView(this);
        header.setText(title);
        header.setTextColor(WHITE);
        header.setTextSize(29);
        header.setTypeface(null, Typeface.BOLD);
        header.setPadding(4, 4, 4, 12);
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, 4, 0, 30);

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        status = new TextView(this);
        status.setText("NOVA TV  •  Movies  •  Series  •  Anime");
        status.setTextColor(MUTED);
        status.setTextSize(12);
        status.setPadding(4, 10, 4, 2);
        root.addView(status);
    }

    private void addNavigation() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);

        addNavButton(nav, "Home", this::showHome);
        addNavButton(nav, "Movies", this::showMovies);
        addNavButton(nav, "Series", this::showSeries);
        addNavButton(nav, "Anime", this::showAnime);
        addNavButton(nav, "Services", this::showServices);
        addNavButton(nav, "My List", this::showMyList);
        addNavButton(nav, "Search", this::showSearch);

        HorizontalScrollView horizontal = new HorizontalScrollView(this);
        horizontal.setHorizontalScrollBarEnabled(false);
        horizontal.addView(nav);

        content.addView(horizontal);
        addDivider();
    }

    private void addNavButton(
            LinearLayout parent, String label, Runnable action) {

        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12);
        button.setAllCaps(false);
        button.setTextColor(WHITE);
        button.setBackground(makeBackground(ACCENT, 14));
        button.setFocusable(true);
        button.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, 48);

        params.setMargins(3, 3, 7, 8);
        parent.addView(button, params);
    }

    private void addHeading(String text) {
        TextView heading = new TextView(this);
        heading.setText(text);
        heading.setTextColor(WHITE);
        heading.setTextSize(20);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setPadding(4, 18, 4, 8);
        content.addView(heading);
    }

    private void addText(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(MUTED);
        view.setTextSize(14);
        view.setPadding(4, 4, 4, 10);
        content.addView(view);
    }

    private void addDivider() {
        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(50, 60, 80));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 1);

        params.setMargins(0, 10, 0, 8);
        content.addView(divider, params);
    }

    private GradientDrawable makeBackground(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private Button makeButton(String text, Runnable action) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(WHITE);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setBackground(makeBackground(ACCENT, 12));
        button.setFocusable(true);
        button.setOnClickListener(v -> action.run());
        return button;
    }

    private void loadMovies() {
        TmdbClient.popularMovies(new TmdbClient.Callback() {
            @Override
            public void onSuccess(JSONArray results) {
                addTmdbRow("Popular Movies", results, "movie");
            }

            @Override
            public void onError(String message) {
                showStatus("Movies: " + message);
            }
        });
    }

    private void loadSeries() {
        TmdbClient.popularSeries(new TmdbClient.Callback() {
            @Override
            public void onSuccess(JSONArray results) {
                addTmdbRow("Popular Series", results, "tv");
            }

            @Override
            public void onError(String message) {
                showStatus("Series: " + message);
            }
        });
    }

    private void loadAnime() {
        TmdbClient.anime(new TmdbClient.Callback() {
            @Override
            public void onSuccess(JSONArray results) {
                addTmdbRow("Japanese Animation", results, "tv");
            }

            @Override
            public void onError(String message) {
                showStatus("Anime: " + message);
            }
        });
    }

    private void addTmdbRow(
            String heading, JSONArray results, String fallbackType) {

        if (content == null || results == null) return;

        addHeading(heading);

        if (results.length() == 0) {
            addText("No titles found.");
            return;
        }

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        HorizontalScrollView horizontal = new HorizontalScrollView(this);
        horizontal.setHorizontalScrollBarEnabled(false);
        horizontal.addView(row);

        content.addView(horizontal);

        for (int i = 0; i < results.length(); i++) {
            JSONObject item = results.optJSONObject(i);
            if (item == null) continue;

            String type = item.optString("media_type", fallbackType);

            if (type.equals("person")) continue;
            if (!type.equals("movie") && !type.equals("tv")) {
                type = fallbackType;
            }

            addTmdbCard(row, item, type);
        }
    }

    private void addTmdbCard(
            LinearLayout parent, JSONObject item, String type) {

        String title = item.optString(
                "title",
                item.optString("name", "Untitled"));

        int id = item.optInt("id", 0);
        String poster = TmdbClient.posterUrl(
                item.optString("poster_path", ""));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(8, 8, 8, 8);
        card.setBackground(makeBackground(PANEL, 12));
        card.setFocusable(true);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(155, 260);

        cardParams.setMargins(4, 4, 10, 8);
        parent.addView(card, cardParams);

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackgroundColor(Color.rgb(45, 52, 70));

        card.addView(image, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 175));

        loadPoster(poster, image);

        TextView name = new TextView(this);
        name.setText(title);
        name.setTextColor(WHITE);
        name.setTextSize(13);
        name.setTypeface(null, Typeface.BOLD);
        name.setMaxLines(2);
        name.setPadding(2, 8, 2, 2);
        card.addView(name);

        TextView year = new TextView(this);
        year.setText(item.optString(
                "release_date",
                item.optString("first_air_date", "")));
        year.setTextColor(MUTED);
        year.setTextSize(11);
        card.addView(year);

        card.setOnClickListener(v -> showTmdbDetails(item, type));
        card.setOnFocusChangeListener((v, focused) -> {
            card.setBackground(makeBackground(
                    focused ? ACCENT : PANEL, 12));
        });
    }

    private void loadPoster(String url, ImageView image) {
        if (url == null || url.isEmpty()) return;

        imageExecutor.execute(() -> {
            try {
                java.net.URL imageUrl = new java.net.URL(url);
                java.net.HttpURLConnection connection =
                        (java.net.HttpURLConnection)
                                imageUrl.openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                InputStream stream = connection.getInputStream();
                android.graphics.Bitmap bitmap =
                        android.graphics.BitmapFactory.decodeStream(stream);

                stream.close();
                connection.disconnect();

                if (bitmap != null) {
                    runOnUiThread(() -> {
                        if (!isFinishing()) {
                            image.setImageBitmap(bitmap);
                        }
                    });
                }
            } catch (Exception ignored) {
            }
        });
    }

    private void showTmdbDetails(JSONObject item, String type) {
        String title = item.optString(
                "title",
                item.optString("name", "Untitled"));

        String description =
                item.optString("overview", "No description available.");

        String date = item.optString(
                "release_date",
                item.optString("first_air_date", "Unknown"));

        int id = item.optInt("id", 0);

        String message = title +
                "\n\nRelease: " + date +
                "\n\n" + description +
                "\n\nViewing availability in the Philippines will be checked.";

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Check Free Providers",
                        (d, w) -> loadProviders(id, type, title))
                .setNeutralButton("My List", null)
                .setNegativeButton("Close", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
                    .setOnClickListener(v -> {
                        saveTitle(item, type);
                        Toast.makeText(this,
                                "Saved to My List",
                                Toast.LENGTH_SHORT).show();
                    });
        });

        dialog.show();
    }

    private void saveTitle(JSONObject item, String type) {
        int id = item.optInt("id", 0);
        if (id == 0) return;

        prefs.edit()
                .putString("saved_" + type + "_" + id,
                        item.toString())
                .apply();
    }

    private void loadProviders(int id, String type, String title) {
        ProviderLoader.load(id, type, new ProviderLoader.Callback() {
            @Override
            public void onSuccess(JSONObject countries) {
                JSONObject philippines = countries.optJSONObject("PH");

                if (philippines == null) {
                    showNoProviders(title);
                    return;
                }

                StringBuilder message = new StringBuilder();

                appendProviders(message, philippines, "free",
                        "FREE");
                appendProviders(message, philippines, "ads",
                        "FREE WITH ADS");
                appendProviders(message, philippines, "flatrate",
                        "SUBSCRIPTION");
                appendProviders(message, philippines, "rent",
                        "RENT");
                appendProviders(message, philippines, "buy",
                        "BUY");

                if (message.length() == 0) {
                    message.append(
                            "TMDB has no viewing-provider listings for this title in the Philippines.");
                }

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle(title + " — Philippines")
                        .setMessage(message.toString())
                        .setPositiveButton("Open Provider Information",
                                (d, w) -> openUrl(
                                        "https://www.themoviedb.org/" +
                                        (type.equals("tv") ? "tv/" : "movie/") +
                                        id + "/watch"))
                        .setNegativeButton("Close", null)
                        .show();
            }

            @Override
            public void onError(String message) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Provider Information")
                        .setMessage(message)
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }

    private void appendProviders(
            StringBuilder output,
            JSONObject philippines,
            String category,
            String label) {

        JSONArray providers = philippines.optJSONArray(category);
        if (providers == null || providers.length() == 0) return;

        output.append(label).append(":\n");

        for (int i = 0; i < providers.length(); i++) {
            JSONObject provider = providers.optJSONObject(i);
            if (provider != null) {
                output.append("• ")
                        .append(provider.optString(
                                "provider_name", "Provider"))
                        .append("\n");
            }
        }

        output.append("\n");
    }

    private void showNoProviders(String title) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(
                        "No Philippine viewing-provider information was returned for this title.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showMovies() {
        buildScreen("NOVA TV — Movies", "Movies");
        addNavigation();
        addHeading("Popular Movies");
        loadMovies();
        addDemoRow("Movies");
    }

    private void showSeries() {
        buildScreen("NOVA TV — Series", "Series");
        addNavigation();
        addHeading("Popular Series");
        loadSeries();
        addDemoRow("Series");
    }

    private void showAnime() {
        buildScreen("NOVA TV — Anime", "Anime");
        addNavigation();
        addText("Japanese animated TV discovery from TMDB.");
        addHeading("Popular Anime");
        loadAnime();

        addHeading("Anime Services");
        addServiceButton("Muse Asia",
                "https://www.youtube.com/@MuseAsia");
        addServiceButton("Ani-One Asia",
                "https://www.youtube.com/@AniOneAsia");
    }

    private void showServices() {
        buildScreen("NOVA TV — Services", "Services");
        addNavigation();

        addHeading("Streaming Services");
        addText("Availability and free viewing options vary by title and region.");

        addServiceButton("YouTube",
                "https://www.youtube.com/");
        addServiceButton("Muse Asia",
                "https://www.youtube.com/@MuseAsia");
        addServiceButton("Ani-One Asia",
                "https://www.youtube.com/@AniOneAsia");
        addServiceButton("iWant",
                "https://www.iwanttfc.com/");
        addServiceButton("GMA Play",
                "https://www.gmanetwork.com/");
        addServiceButton("WeTV",
                "https://wetv.vip/");
    }

    private void addServiceButton(String name, String url) {
        Button button = makeButton(name + "  —  Open Service",
                () -> openUrl(url));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 58);

        params.setMargins(4, 5, 4, 5);
        content.addView(button, params);
    }

    private void showMyList() {
        buildScreen("NOVA TV — My List", "My List");
        addNavigation();
        addHeading("Your Saved Titles");

        Map<String, ?> all = prefs.getAll();
        ArrayList<JSONObject> saved = new ArrayList<>();
        ArrayList<String> keys = new ArrayList<>();

        for (Map.Entry<String, ?> entry : all.entrySet()) {
            if (entry.getKey().startsWith("saved_")
                    && entry.getValue() instanceof String) {
                try {
                    JSONObject item = new JSONObject(
                            (String) entry.getValue());

                    saved.add(item);
                    keys.add(entry.getKey());
                } catch (Exception ignored) {
                }
            }
        }

        if (saved.isEmpty()) {
            addText("Your list is empty. Open a movie, series or anime and select My List.");
            return;
        }

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        HorizontalScrollView horizontal = new HorizontalScrollView(this);
        horizontal.setHorizontalScrollBarEnabled(false);
        horizontal.addView(row);
        content.addView(horizontal);

        for (int i = 0; i < saved.size(); i++) {
            JSONObject item = saved.get(i);
            String key = keys.get(i);

            String type = key.startsWith("saved_tv_")
                    ? "tv" : "movie";

            addTmdbCard(row, item, type);
        }

        addHeading("Manage My List");

        for (int i = 0; i < saved.size(); i++) {
            JSONObject item = saved.get(i);
            String key = keys.get(i);

            String title = item.optString(
                    "title", item.optString("name", "Untitled"));

            Button remove = makeButton(
                    "Remove " + title,
                    () -> {
                        prefs.edit().remove(key).apply();
                        showMyList();
                    });

            content.addView(remove);
        }
    }

    private void showSearch() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Search movies, series or anime");
        input.setTextColor(WHITE);
        input.setHintTextColor(MUTED);

        new AlertDialog.Builder(this)
                .setTitle("Search NOVA TV")
                .setView(input)
                .setPositiveButton("Search", (d, w) -> {
                    String query = input.getText().toString().trim();
                    if (!query.isEmpty()) {
                        searchTmdb(query);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void searchTmdb(String query) {
        buildScreen("Search Results", "Search");
        addNavigation();
        addHeading("Results for: " + query);

        TmdbClient.search(query, new TmdbClient.Callback() {
            @Override
            public void onSuccess(JSONArray results) {
                addTmdbRow("Search Results", results, "movie");
            }

            @Override
            public void onError(String message) {
                showStatus(message);
                addText(message);
            }
        });
    }

    private void loadDemoCatalog() {
        try {
            InputStream stream = getAssets().open("catalog.json");
            byte[] bytes = new byte[stream.available()];
            stream.read(bytes);
            stream.close();

            demoCatalog = new JSONArray(
                    new String(bytes, StandardCharsets.UTF_8));

        } catch (Exception e) {
            demoCatalog = new JSONArray();
        }
    }

    private void addDemoRow(String category) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        HorizontalScrollView horizontal = new HorizontalScrollView(this);
        horizontal.setHorizontalScrollBarEnabled(false);
        horizontal.addView(row);
        content.addView(horizontal);

        for (int i = 0; i < demoCatalog.length(); i++) {
            JSONObject item = demoCatalog.optJSONObject(i);
            if (item == null) continue;

            if (!category.equalsIgnoreCase(
                    item.optString("category", ""))) {
                continue;
            }

            String title = item.optString("title", "Demo");
            String genre = item.optString("genre", "Demo video");
            String url = item.optString("url", "");

            Button button = makeButton(
                    title + "\n" + genre,
                    () -> playVideo(title, url));

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(190, 90);

            params.setMargins(4, 4, 8, 8);
            row.addView(button, params);
        }
    }

    private void playVideo(String title, String url) {
        if (url == null || url.trim().isEmpty()) {
            Toast.makeText(this,
                    "No video URL available.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, PlayerActivity.class);
        intent.putExtra("title", title);
        intent.putExtra("url", url);
        startActivity(intent);
    }

    private void openUrl(String url) {
        try {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this,
                    "Unable to open this service.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void showStatus(String message) {
        if (status != null) {
            status.setText(message);
        }
    }

    private void addFooter() {
        addText("Movie and series information provided by TMDB. " +
                "NOVA TV is not endorsed or certified by TMDB.");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        imageExecutor.shutdownNow();
    }
}
