package com.example.expensewise.network;

import android.os.Build;
import java.util.concurrent.TimeUnit;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

public class RetrofitClient {
    // Node.js backend on port 3000
    // 10.0.2.2 routes to the host machine's localhost from the Android Emulator
    private static final String EMULATOR_URL = "http://10.0.2.2:3000/";
    // Replace with your current local IP for physical device testing
    private static final String PHYSICAL_DEVICE_URL = "http://10.132.24.35:3000/";

    public static final String BASE_URL = (Build.MODEL.contains("sdk") || Build.MODEL.contains("Emulator") || Build.PRODUCT.contains("sdk"))
            ? EMULATOR_URL
            : PHYSICAL_DEVICE_URL;

    private static Retrofit retrofit = null;

    public static ApiService getApiService() {
        if (retrofit == null) {
            System.out.println("ExpenseWise: Using Base URL: " + BASE_URL);
            HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
            interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(interceptor)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}

