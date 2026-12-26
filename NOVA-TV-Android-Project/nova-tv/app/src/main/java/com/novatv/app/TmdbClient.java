
package com.novatv.app;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TmdbClient {

    private static final String BASE =
            "https://api.themoviedb.org/3";

    private static final String IMAGE =
            "https://image.tmdb.org/t/p/w500";

    private static final String REGION = "PH";

    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public interface Callback {
        void onSuccess(JSONArray results);
        void onError(String message);
    }

    public static String posterUrl(String posterPath) {
        if (posterPath == null || posterPath.isEmpty()
                || posterPath.equals("null")) {
            return "";
        }
        return IMAGE + posterPath;
    }

    public static void popularMovies(Callback callback) {
        request("/movie/popular?region=" + REGION, callback);
    }

    public static void popularSeries(Callback callback) {
        request("/tv/popular", callback);
    }

    public static void anime(Callback callback) {
        request(
                "/discover/tv?with_genres=16" +
                "&with_original_language=ja" +
                "&sort_by=popularity.desc",
                callback
        );
    }

    public static void search(String query, Callback callback) {
        try {
            String encoded = URLEncoder.encode(query, "UTF-8");
            request("/search/multi?query=" + encoded, callback);
        } catch (Exception e) {
            callback.onError("Unable to prepare search.");
        }
    }

    public static void movieProviders(
            int movieId, Callback callback) {
        request("/movie/" + movieId +
                "/watch/providers", callback);
    }

    public static void seriesProviders(
            int seriesId, Callback callback) {
        request("/tv/" + seriesId +
                "/watch/providers", callback);
    }

    private static void request(
            String endpoint, Callback callback) {

        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                String key = BuildConfig.TMDB_API_KEY;

                if (key == null || key.trim().isEmpty()) {
                    throw new Exception(
                            "TMDB API key is missing. Check your GitHub Actions secret."
                    );
                }

                String separator =
                        endpoint.contains("?") ? "&" : "?";

                URL url = new URL(
                        BASE + endpoint + separator +
                        "api_key=" + URLEncoder.encode(key, "UTF-8")
                );

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setRequestProperty(
                        "Accept", "application/json");

                int responseCode = connection.getResponseCode();

                InputStream stream =
                        responseCode >= 200 && responseCode < 300
                        ? connection.getInputStream()
                        : connection.getErrorStream();

                if (stream == null) {
                    throw new Exception(
                            "TMDB returned HTTP " + responseCode);
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(stream, "UTF-8"));

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                if (responseCode < 200 || responseCode >= 300) {
                    throw new Exception(
                            "TMDB request failed (HTTP " +
                            responseCode + ").");
                }

                JSONObject json =
                        new JSONObject(response.toString());

                JSONArray results =
                        json.optJSONArray("results");

                if (results == null) {
                    results = new JSONArray();
                }

                JSONArray finalResults = results;

                mainHandler.post(() ->
                        callback.onSuccess(finalResults));

            } catch (Exception e) {
                String message = e.getMessage();

                if (message == null) {
                    message = "Unable to connect to TMDB.";
                }

                String finalMessage = message;

                mainHandler.post(() ->
                        callback.onError(finalMessage));

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }
}
