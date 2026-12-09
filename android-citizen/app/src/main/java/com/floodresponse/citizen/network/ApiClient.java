package com.floodresponse.citizen.network;

import android.content.Context;
import android.content.SharedPreferences;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class ApiClient {

    private static final String PREFS_NET = "floodguard_net_config";
    private static final String KEY_SERVER_HOST = "server_host_url";
    public static final String DEFAULT_HOST = "http://192.168.31.71:8080";

    public static String SERVER_IMAGE_BASE_URL = DEFAULT_HOST;
    public static String BASE_URL = DEFAULT_HOST + "/api/v1/";

    private static Context appContext = null;
    private static Retrofit retrofit = null;
    private static AuthApiService authApiService = null;
    private static ReportApiService reportApiService = null;

    public static synchronized void init(Context context) {
        appContext = context.getApplicationContext();
        loadConfiguredHost();
    }

    private static void loadConfiguredHost() {
        if (appContext != null) {
            SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NET, Context.MODE_PRIVATE);
            String customHost = prefs.getString(KEY_SERVER_HOST, DEFAULT_HOST);
            if (customHost == null || customHost.trim().isEmpty()
                    || "http://10.0.2.2:8080".equals(customHost.trim())) {
                customHost = DEFAULT_HOST;
                prefs.edit().putString(KEY_SERVER_HOST, DEFAULT_HOST).apply();
            }
            setHostInternal(customHost.trim());
        }
    }

    public static synchronized void setServerHost(Context context, String host) {
        if (context != null) {
            appContext = context.getApplicationContext();
            SharedPreferences.Editor editor = appContext.getSharedPreferences(PREFS_NET, Context.MODE_PRIVATE).edit();
            String cleanHost = host != null ? host.trim() : DEFAULT_HOST;
            if (!cleanHost.startsWith("http://") && !cleanHost.startsWith("https://")) {
                cleanHost = "http://" + cleanHost;
            }
            if (cleanHost.endsWith("/")) {
                cleanHost = cleanHost.substring(0, cleanHost.length() - 1);
            }
            editor.putString(KEY_SERVER_HOST, cleanHost).apply();
            setHostInternal(cleanHost);
            resetInstances();
        }
    }

    public static synchronized void setServerHost(String host) {
        setServerHost(appContext, host);
    }

    public static String getServerHost() {
        if (appContext != null) {
            SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NET, Context.MODE_PRIVATE);
            return prefs.getString(KEY_SERVER_HOST, DEFAULT_HOST);
        }
        return SERVER_IMAGE_BASE_URL;
    }

    private static void setHostInternal(String cleanHost) {
        SERVER_IMAGE_BASE_URL = cleanHost;
        BASE_URL = cleanHost + "/api/v1/";
    }

    private static synchronized void resetInstances() {
        retrofit = null;
        authApiService = null;
        reportApiService = null;
    }

    private static synchronized Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            loadConfiguredHost();

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            Interceptor authInterceptor = new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request original = chain.request();
                    Request.Builder requestBuilder = original.newBuilder();

                    try {
                        String token = SessionManager.getInstance().getAuthToken();
                        if (token != null && !token.trim().isEmpty()) {
                            requestBuilder.header("Authorization", "Bearer " + token);
                        }
                    } catch (Exception ignored) {}

                    requestBuilder.header("Accept", "application/json");
                    requestBuilder.header("bypass-tunnel-reminder", "true");
                    Request request = requestBuilder.build();
                    return chain.proceed(request);
                }
            };

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .addInterceptor(authInterceptor)
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(20, TimeUnit.SECONDS)
                    .writeTimeout(20, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static synchronized AuthApiService getAuthApi() {
        if (authApiService == null) {
            authApiService = getRetrofitInstance().create(AuthApiService.class);
        }
        return authApiService;
    }

    public static synchronized ReportApiService getReportApi() {
        if (reportApiService == null) {
            reportApiService = getRetrofitInstance().create(ReportApiService.class);
        }
        return reportApiService;
    }
}
