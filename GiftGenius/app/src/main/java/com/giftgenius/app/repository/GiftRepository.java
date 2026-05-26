package com.giftgenius.app.repository;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.giftgenius.app.api.ApiClient;
import com.giftgenius.app.database.AppDatabase;
import com.giftgenius.app.database.GiftDao;
import com.giftgenius.app.models.GenerateRequest;
import com.giftgenius.app.models.GenerateResponse;
import com.giftgenius.app.models.Gift;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GiftRepository {
    private static final String TAG = "GiftRepository";
    private static GiftRepository instance;
    private GiftDao giftDao;
    private LiveData<List<Gift>> allGifts;
    private LiveData<List<Gift>> favorites;

    public interface GiftCallback {
        void onSuccess(List<Gift> gifts);
        void onError(String error);
    }

    private GiftRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        giftDao = database.giftDao();
        allGifts = giftDao.getAllGifts();
        favorites = giftDao.getFavorites();
    }

    public static synchronized GiftRepository getInstance(Application application) {
        if (instance == null) {
            instance = new GiftRepository(application);
        }
        return instance;
    }

    public void generateGifts(String sessionId, String recipient, String occasion,
                              String interests, String budget,
                              GiftCallback callback) {

        GenerateRequest request = new GenerateRequest(recipient, occasion, interests, budget);
        if (sessionId != null) {
            request.setSessionId(sessionId);
        }

        ApiClient.getClient().generateGifts(request).enqueue(new Callback<GenerateResponse>() {
            @Override
            public void onResponse(Call<GenerateResponse> call, Response<GenerateResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    String answer = response.body().getAnswer();
                    Log.d(TAG, "Server response: " + answer);

                    List<Gift> newGifts = parseGiftsFromAnswer(answer);

                    new Thread(() -> {
                        giftDao.deleteNonFavorites();

                        for (Gift gift : newGifts) {
                            Gift existing = giftDao.findByName(gift.getName());
                            if (existing == null) {
                                giftDao.insert(gift);
                            }
                        }
                    }).start();

                    callback.onSuccess(newGifts);
                } else {
                    callback.onError("Ошибка сервера: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<GenerateResponse> call, Throwable t) {
                Log.e(TAG, "Network error", t);
                callback.onError("Ошибка сети: " + t.getMessage());
            }
        });
    }

    private List<Gift> parseGiftsFromAnswer(String answer) {
        List<Gift> gifts = new ArrayList<>();
        int id = (int) System.currentTimeMillis() % 100000;

        try {
            answer = answer.trim();
            if (answer.startsWith("```json")) {
                answer = answer.substring(7);
            }
            if (answer.startsWith("```")) {
                answer = answer.substring(3);
            }
            if (answer.endsWith("```")) {
                answer = answer.substring(0, answer.length() - 3);
            }
            answer = answer.trim();

            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(answer, JsonObject.class);
            JsonArray giftsArray = jsonObject.getAsJsonArray("gifts");

            for (int i = 0; i < giftsArray.size() && i < 5; i++) {
                JsonObject giftObj = giftsArray.get(i).getAsJsonObject();

                String name = giftObj.get("name").getAsString();
                int price = giftObj.get("price").getAsInt();
                String description = giftObj.get("description").getAsString();

                Gift gift = new Gift(id++, name, description, price, false);
                gifts.add(gift);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Gift fallback = new Gift(id, "Идея подарка", answer.substring(0, Math.min(150, answer.length())), 1000, false);
            gifts.add(fallback);
        }

        return gifts;
    }

    public LiveData<List<Gift>> getAllGifts() {
        return allGifts;
    }

    public LiveData<List<Gift>> getFavorites() {
        return favorites;
    }

    public void toggleFavorite(Gift gift) {
        new Thread(() -> {
            gift.setFavorite(!gift.isFavorite());
            giftDao.update(gift);
        }).start();
    }

    public void insertGift(Gift gift) {
        new Thread(() -> giftDao.insert(gift)).start();
    }

    public void deleteGift(Gift gift) {
        new Thread(() -> giftDao.delete(gift)).start();
    }

    public void clearAllGifts() {
        new Thread(() -> giftDao.deleteAll()).start();
    }
}