package com.example.expensewise.network;

import com.example.expensewise.model.ApiResponse;
import com.example.expensewise.model.TransactionApi;
import com.example.expensewise.model.User;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.QueryMap;

public interface ApiService {

    @GET("api/health")
    Call<ApiResponse<Void>> checkConnection();

    @POST("api/auth/register")
    Call<ApiResponse<User>> register(@Body Map<String, String> userData);

    @POST("api/auth/login")
    Call<ApiResponse<User>> login(@Body Map<String, String> credentials);

    @GET("api/auth/profile")
    Call<ApiResponse<User>> getProfile(@Header("Authorization") String token);

    @GET("api/transactions")
    Call<ApiResponse<List<TransactionApi>>> getTransactions(
            @Header("Authorization") String token,
            @QueryMap Map<String, String> filters
    );

    @POST("api/transactions")
    Call<ApiResponse<Void>> addTransaction(
            @Header("Authorization") String token,
            @Body Map<String, Object> transactionData
    );

    @PUT("api/transactions/{id}")
    Call<ApiResponse<Void>> updateTransaction(
            @Header("Authorization") String token,
            @Path("id") int transactionId,
            @Body Map<String, Object> transactionData
    );

    @DELETE("api/transactions/{id}")
    Call<ApiResponse<Void>> deleteTransaction(
            @Header("Authorization") String token,
            @Path("id") int transactionId
    );

    @GET("api/categories")
    Call<ApiResponse<List<Map<String, Object>>>> getCategories(
            @Header("Authorization") String token
    );

    @POST("api/categories")
    Call<ApiResponse<Void>> addCategory(
            @Header("Authorization") String token,
            @Body Map<String, String> categoryData
    );

    @DELETE("api/categories/{id}")
    Call<ApiResponse<Void>> deleteCategory(
            @Header("Authorization") String token,
            @Path("id") int categoryId
    );

    @GET("api/dashboard/summary")
    Call<ApiResponse<Map<String, Object>>> getSummary(@Header("Authorization") String token);
}

