package com.giftgenius.app.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.giftgenius.app.api.ApiClient;
import com.giftgenius.app.database.AppDatabase;
import com.giftgenius.app.database.GiftDao;
import com.giftgenius.app.models.Gift;
import com.giftgenius.app.models.GenerateRequest;
import com.giftgenius.app.models.GenerateResponse;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GiftRepository {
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

    public void generateGifts(String recipient, String occasion,
                              String interests, String budget,
                              GiftCallback callback) {

        // Формируем вопрос из параметров
        String question = String.format("что подарить %s на %s с бюджетом %s рублей, интересы: %s",
                recipient, occasion, budget, interests);

        String sessionId = "android_" + System.currentTimeMillis();
        GenerateRequest request = new GenerateRequest(question, sessionId);

        ApiClient.getClient().generateGifts(request).enqueue(new Callback<GenerateResponse>() {
            @Override
            public void onResponse(Call<GenerateResponse> call, Response<GenerateResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    // Получаем ответ и парсим подарки из текста
                    String answer = response.body().getAnswer();
                    List<Gift> gifts = parseGiftsFromAnswer(answer);

                    // Сохраняем в базу
                    new Thread(() -> {
                        for (Gift gift : gifts) {
                            giftDao.insert(gift);
                        }
                    }).start();

                    callback.onSuccess(gifts);
                } else {
                    callback.onError("Ошибка сервера: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<GenerateResponse> call, Throwable t) {
                callback.onError("Ошибка сети: " + t.getMessage());
            }
        });
    }

    private List<Gift> parseGiftsFromAnswer(String answer) {
        List<Gift> gifts = new ArrayList<>();

        // Простой парсинг - создаем тестовые подарки
        // В реальном приложении нужно парсить JSON из ответа LLM
        String[] lines = answer.split("\n");
        int id = (int) System.currentTimeMillis();

        for (String line : lines) {
            if (line.contains("1.") || line.contains("2.") || line.contains("3.") ||
                    line.contains("-") || line.contains("*")) {

                String name = line.replaceAll("^[0-9\\-\\*\\s\\.]+", "");
                if (name.length() > 3 && name.length() < 100) {
                    Gift gift = new Gift(
                            id++,
                            name,
                            "Описание подарка",
                            1000,
                            "",
                            "Разное",
                            "",
                            "",
                            ""
                    );
                    gifts.add(gift);
                }
            }
        }

        // Если не удалось распарсить, создаем тестовые данные
        if (gifts.isEmpty()) {
            gifts.add(new Gift(1, "Тестовый подарок 1", "Описание", 1000, "", "", "", "", ""));
            gifts.add(new Gift(2, "Тестовый подарок 2", "Описание", 2000, "", "", "", "", ""));
            gifts.add(new Gift(3, "Тестовый подарок 3", "Описание", 3000, "", "", "", "", ""));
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
}