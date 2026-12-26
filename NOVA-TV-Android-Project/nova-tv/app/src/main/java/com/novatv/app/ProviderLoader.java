
package com.novatv.app;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProviderLoader {

    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final Handler main =
            new Handler(Looper.getMainLooper());

    public interface Callback {
        void onSuccess(JSONObject response);
        void onError(String message);
    }

    public static void load(
            int id, String type, Callback callback) {

        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                String key = BuildConfig.TMDB_API_KEY;

                if (key == null || key.trim().isEmpty()) {
                    throw new Exception("TMDB API key is missing.");
                }

                String endpoint = type.equals("tv")
                        ? "tv/" + id + "/watch/providers"
                        : "movie/" + id + "/watch/providers";

                URL url = new URL(
                        "https://api.themoviedb.org/3/" +
                        endpoint + "?api_key=" +
                        URLEncoder.encode(key, "UTF-8")
                );

                connection = (HttpURLConnection)
                        url.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                int code = connection.getResponseCode();

                InputStream stream =
                        code >= 200 && code < 300
                        ? connection.getInputStream()
                        : connection.getErrorStream();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(stream, "UTF-8"));

                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }

                reader.close();

                if (code < 200 || code >= 300) {
                    throw new Exception(
                            "Provider request failed: HTTP " + code);
                }

                JSONObject json =
                        new JSONObject(result.toString());

                JSONObject countries =
                        json.optJSONObject("results");

                if (countries == null) {
                    countries = new JSONObject();
                }

                JSONObject finalCountries = countries;

                main.post(() ->
                        callback.onSuccess(finalCountries));

            } catch (Exception e) {
                String message = e.getMessage();

                if (message == null) {
                    message = "Unable to load providers.";
                }

                String finalMessage = message;

                main.post(() ->
                        callback.onError(finalMessage));

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }
}
