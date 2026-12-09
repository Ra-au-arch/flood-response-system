package com.floodresponse.citizen.network;

import com.floodresponse.citizen.network.dto.ApiResponseDto;
import com.floodresponse.citizen.network.dto.AuthResponseDto;
import com.floodresponse.citizen.network.dto.ChangePasswordRequestDto;
import com.floodresponse.citizen.network.dto.LoginRequestDto;
import com.floodresponse.citizen.network.dto.RegisterRequestDto;
import com.floodresponse.citizen.network.dto.UpdateProfileRequestDto;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;

public interface AuthApiService {

    @POST("auth/register")
    Call<ApiResponseDto<AuthResponseDto>> register(@Body RegisterRequestDto request);

    @POST("auth/login")
    Call<ApiResponseDto<AuthResponseDto>> login(@Body LoginRequestDto request);

    @GET("auth/me")
    Call<ApiResponseDto<AuthResponseDto.UserResponseDto>> getCurrentUser(@retrofit2.http.Query("email") String email);

    @PUT("auth/profile")
    Call<ApiResponseDto<AuthResponseDto.UserResponseDto>> updateProfile(@retrofit2.http.Query("email") String email, @Body UpdateProfileRequestDto request);

    @PUT("auth/password")
    Call<ApiResponseDto<String>> changePassword(@retrofit2.http.Query("email") String email, @Body ChangePasswordRequestDto request);

    @DELETE("auth/account")
    Call<ApiResponseDto<String>> deleteAccount(@retrofit2.http.Query("email") String email);

    @GET("health")
    Call<ApiResponseDto<Object>> checkHealth();
}
