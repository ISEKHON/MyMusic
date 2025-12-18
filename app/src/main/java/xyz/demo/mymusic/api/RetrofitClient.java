package xyz.demo.mymusic.api;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import xyz.demo.mymusic.constants.AppConstants;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Retrofit client builder for YouTube Music API
 */
public class RetrofitClient {
    
    private static Retrofit retrofit;
    private static YouTubeApiService apiService;
    
    /**
     * Get Retrofit instance
     */
    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            // Logging interceptor
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            
            // Custom interceptor for headers
            Interceptor headerInterceptor = new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request original = chain.request();
                    Request request = original.newBuilder()
                        .header("Content-Type", "application/json")
                        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                        .header("Accept-Language", "en-US,en;q=0.9")
                        .header("Origin", "https://music.youtube.com")
                        .header("Referer", "https://music.youtube.com/")
                        .method(original.method(), original.body())
                        .build();
                    return chain.proceed(request);
                }
            };
            
            // OkHttp client
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(headerInterceptor)
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
            
            // Retrofit instance
            retrofit = new Retrofit.Builder()
                .baseUrl(AppConstants.YOUTUBE_MUSIC_BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        }
        return retrofit;
    }
    
    /**
     * Get API service instance
     */
    public static YouTubeApiService getApiService() {
        if (apiService == null) {
            apiService = getRetrofitInstance().create(YouTubeApiService.class);
        }
        return apiService;
    }
}
