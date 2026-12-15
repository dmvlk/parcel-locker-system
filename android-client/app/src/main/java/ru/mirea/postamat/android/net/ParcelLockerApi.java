package ru.mirea.postamat.android.net;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;
import ru.mirea.postamat.android.model.CellDto;
import ru.mirea.postamat.android.model.CellRequest;
import ru.mirea.postamat.android.model.LoginRequest;
import ru.mirea.postamat.android.model.LoginResponse;
import ru.mirea.postamat.android.model.ParcelDto;
import ru.mirea.postamat.android.model.PutParcelRequest;
import ru.mirea.postamat.android.model.PutParcelResponse;
import ru.mirea.postamat.android.model.UserCreateRequest;
import ru.mirea.postamat.android.model.UserDto;
import ru.mirea.postamat.android.model.UserUpdateRequest;

public interface ParcelLockerApi {
    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @GET("parcels")
    Call<List<ParcelDto>> getParcels();

    @POST("parcels/put")
    Call<PutParcelResponse> putParcel(@Body PutParcelRequest request);

    @POST("parcels/take")
    Call<ParcelDto> takeParcel(@Query("code") String code);

    @GET("cells")
    Call<List<CellDto>> getCells();

    @GET("cells/addresses")
    Call<List<String>> getAddresses();

    @POST("cells")
    Call<CellDto> createCell(@Body CellRequest request);

    @PUT("cells/{id}")
    Call<CellDto> updateCell(@Path("id") int id, @Body CellRequest request);

    @DELETE("cells/{id}")
    Call<Void> deleteCell(@Path("id") int id);

    @GET("stats")
    Call<Map<String, Object>> getStats();

    @GET("users")
    Call<List<UserDto>> getUsers(@Query("search") String search);

    @POST("users")
    Call<UserDto> createUser(@Body UserCreateRequest request);

    @PUT("users/{id}")
    Call<UserDto> updateUser(@Path("id") int id, @Body UserUpdateRequest request);

    @DELETE("users/{id}")
    Call<Void> deleteUser(@Path("id") int id);
}
