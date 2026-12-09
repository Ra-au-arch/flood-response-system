package com.floodresponse.citizen.network;

import com.floodresponse.citizen.network.dto.ApiResponseDto;
import com.floodresponse.citizen.network.dto.CreateReportRequestDto;
import com.floodresponse.citizen.network.dto.FloodReportResponseDto;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

public interface ReportApiService {

    @POST("reports")
    Call<ApiResponseDto<FloodReportResponseDto>> createReportJson(@Body CreateReportRequestDto request);

    @Multipart
    @POST("reports/submit")
    Call<ApiResponseDto<FloodReportResponseDto>> createReportMultipart(
            @Part("report") RequestBody reportJson,
            @Part MultipartBody.Part image
    );

    @GET("reports/my-reports")
    Call<ApiResponseDto<List<FloodReportResponseDto>>> getMyReports(@Query("email") String email);

    @GET("reports/{id}")
    Call<ApiResponseDto<FloodReportResponseDto>> getReportById(@Path("id") Long id);

    @GET("reports/public")
    Call<ApiResponseDto<List<FloodReportResponseDto>>> getPublicReports();

    @POST("reports/sms-fallback")
    Call<ApiResponseDto<FloodReportResponseDto>> sendSmsFallback(@Body com.floodresponse.citizen.network.dto.SmsFallbackRequestDto request);
}
