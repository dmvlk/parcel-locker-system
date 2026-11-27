package ru.mirea.postamat.client.api;

import com.fasterxml.jackson.core.type.TypeReference;
import ru.mirea.postamat.client.model.Role;
import ru.mirea.postamat.client.model.User;

import java.util.List;

public final class UserApi {

    public static List<User> getAll() {
        try {
            String json = ApiClient.getRaw("/api/users");
            return ApiClient.mapper().readValue(json, new TypeReference<List<User>>() {});
        } catch (Exception e) { throw new ApiException(0, e.getMessage()); }
    }

    public static List<User> search(String q) {
        try {
            String path = q == null || q.isBlank() ? "/api/users"
                    : "/api/users?search=" + java.net.URLEncoder.encode(q, java.nio.charset.StandardCharsets.UTF_8);
            String json = ApiClient.getRaw(path);
            return ApiClient.mapper().readValue(json, new TypeReference<List<User>>() {});
        } catch (Exception e) { throw new ApiException(0, e.getMessage()); }
    }

    public static User create(String fullName, String phone, String email, String password, Role role) {
        return ApiClient.post("/api/users",
                new CreateReq(fullName, phone, email, password, role), User.class);
    }

    public static User update(int id, String fullName, String phone, String email, String password, Role role) {
        return ApiClient.put("/api/users/" + id,
                new UpdateReq(fullName, phone, email, password, role), User.class);
    }

    public static void delete(int id) { ApiClient.delete("/api/users/" + id); }

    public record CreateReq(String fullName, String phone, String email, String password, Role role) {}
    public record UpdateReq(String fullName, String phone, String email, String password, Role role) {}

    private UserApi() {}
}