package ru.mirea.postamat.android.net;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import ru.mirea.postamat.android.BuildConfig;
import ru.mirea.postamat.android.security.SessionManager;

public final class ApiClient {
    private static final ParcelLockerApi API = createApi();

    private ApiClient() {}

    public static ParcelLockerApi api() {
        return API;
    }

    private static ParcelLockerApi createApi() {
        Interceptor headers = chain -> {
            Request.Builder request = chain.request().newBuilder()
                    .header("X-Correlation-ID", UUID.randomUUID().toString());
            String token = SessionManager.accessToken();
            if (token != null && !token.trim().isEmpty()) {
                request.header("Authorization", "Bearer " + token);
            }
            return chain.proceed(request.build());
        };
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(headers)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build();
        return new Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ParcelLockerApi.class);
    }
}
