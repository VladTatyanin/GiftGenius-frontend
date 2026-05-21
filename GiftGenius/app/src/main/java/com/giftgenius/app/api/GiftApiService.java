package com.giftgenius.app.api;

import com.giftgenius.app.models.GenerateRequest;
import com.giftgenius.app.models.GenerateResponse;
import com.giftgenius.app.models.Gift;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface GiftApiService {
    @POST("/generate")
    Call<GenerateResponse> generateGifts(@Body GenerateRequest request);
    @GET("api/gifts")
    Call<List<Gift>> getAllGifts();
}
