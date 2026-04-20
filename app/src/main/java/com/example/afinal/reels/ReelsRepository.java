package com.example.afinal.reels;

import android.os.Handler;
import android.os.Looper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// INPUT CONVEYOR BELT
// Fetches the reels from the database (Supabase) and passes them to the ViewModel
public class ReelsRepository {

    public interface ReelsCallback {
        void onSuccess(List<ReelItem> reels);
        void onError(String message);
    }

    private final String projectUrl = "https://odeydftjbncbobcxhxoz.supabase.co";
    private final String anonKey    = "sb_publishable_gb91rLwq5jXzvg8-v_CeEA_RJcnHruI";

    //Gets the reels from the database
    public void getReels(ReelsCallback callback) {
        // Run on background thread
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler mainThread = new Handler(Looper.getMainLooper());

        // Fetch data from Supabase
        executor.execute(() -> {
            try {
                //Initializes the query
                String query = projectUrl +
                        "/rest/v1/videos" +
                        "?select=*,restaurants(name),video_dish_details(dish_name,price)" +
                        "&order=created_at.desc";

                // Passes the query to the database
                URL url = new URL(query);

                //Initializes the connection
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("apikey", anonKey);
                conn.setRequestProperty("Authorization", "Bearer " + anonKey);
                conn.setRequestProperty("Content-Type", "application/json");

                int responseCode = conn.getResponseCode();
                android.util.Log.e("REELS_ERROR", "Response code: " + responseCode);

                // Checks if the response is successful
                if (responseCode != 200) {
                    BufferedReader errReader = new BufferedReader(
                            new InputStreamReader(conn.getErrorStream()));
                    StringBuilder errResponse = new StringBuilder();
                    String line;
                    while ((line = errReader.readLine()) != null) errResponse.append(line);
                    errReader.close();
                    android.util.Log.e("REELS_ERROR", "Error body: " + errResponse);
                    mainThread.post(() -> callback.onError("HTTP " + responseCode + ": " + errResponse));
                    return;
                }

                // Reads the response
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) response.append(line);
                reader.close();

                // Parses the response
                JSONArray array = new JSONArray(response.toString());
                android.util.Log.e("REELS_ERROR", "Raw response: " + response.toString());
                List<ReelItem> reels = new ArrayList<>();

                // Adds the reels to the list
                for (int i = 0; i < array.length(); i++) {
                    try {
                        JSONObject obj = array.getJSONObject(i);

                        String restaurantName = "";
                        if (!obj.isNull("restaurants")) {
                            restaurantName = obj.getJSONObject("restaurants")
                                    .optString("name", "");
                        }

                        String dishName = null;
                        String price    = null;
                        JSONArray dishDetails = obj.optJSONArray("video_dish_details");
                        if (dishDetails != null && dishDetails.length() > 0) {
                            JSONObject dish = dishDetails.getJSONObject(0);
                            dishName = dish.optString("dish_name", null);
                            price    = dish.optString("price", null);
                        }

                        // Inside the loop, add the reel to the list
                        reels.add(new ReelItem(
                                obj.optString("video_url", ""),
                                obj.optString("thumbnail_url", ""),
                                restaurantName,
                                obj.optString("category", ""),
                                obj.optString("reel_type", ""),
                                obj.optString("caption", ""),
                                dishName,
                                price
                        ));

                    } catch (Exception e) {
                        android.util.Log.e("REELS_ERROR", "Failed on item " + i + ": " + e.getMessage(), e);
                    }
                }

                mainThread.post(() -> callback.onSuccess(reels));

            } catch (Exception e) {
                android.util.Log.e("REELS_ERROR", "Exception: " + e.getMessage(), e);
                mainThread.post(() -> callback.onError(e.getMessage()));
            }
        });


    }
}
