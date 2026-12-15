package ru.mirea.postamat.android.util;

import android.app.Activity;
import android.content.Intent;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import retrofit2.Call;
import retrofit2.Response;
import ru.mirea.postamat.android.security.SessionManager;
import ru.mirea.postamat.android.ui.LoginActivity;

public final class ApiRunner {
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(3);

    private ApiRunner() {}

    public static <T> void run(Activity activity, Call<T> call,
                               Consumer<T> onSuccess, Consumer<String> onError) {
        EXECUTOR.execute(() -> {
            try {
                Response<T> response = call.execute();
                if (!response.isSuccessful()) {
                    String message = errorMessage(response);
                    activity.runOnUiThread(() -> {
                        if (response.code() == 401 && !(activity instanceof LoginActivity)) {
                            SessionManager.clear();
                            Intent intent = new Intent(activity, LoginActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK
                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            activity.startActivity(intent);
                        } else {
                            onError.accept(message);
                        }
                    });
                    return;
                }
                T body = response.body();
                activity.runOnUiThread(() -> onSuccess.accept(body));
            } catch (IOException | JsonParseException exception) {
                String message = exception instanceof IOException
                        ? "Не удалось связаться с сервером. Проверьте подключение и адрес API."
                        : "Не удалось обработать ответ сервера.";
                activity.runOnUiThread(() -> onError.accept(message));
            }
        });
    }

    private static <T> String errorMessage(Response<T> response) {
        String body;
        try {
            if (response.errorBody() != null) {
                body = response.errorBody().string();
            } else {
                body = "";
            }
        } catch (IOException ignored) {
            return "Ошибка сервера (HTTP " + response.code() + ").";
        }
        if (body.trim().isEmpty()) {
            return "Ошибка сервера (HTTP " + response.code() + ").";
        }
        try {
            JsonElement parsed = JsonParser.parseString(body);
            if (parsed.isJsonObject() && parsed.getAsJsonObject().has("error")) {
                JsonElement error = parsed.getAsJsonObject().get("error");
                if (error.isJsonPrimitive()) {
                    return error.getAsString();
                }
            }
        } catch (JsonParseException ignored) {
            return body;
        }
        return body;
    }
}
