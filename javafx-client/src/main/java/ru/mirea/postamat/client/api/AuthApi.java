package ru.mirea.postamat.client.api;

import com.fasterxml.jackson.databind.JsonNode;
import ru.mirea.postamat.client.model.Role;
import ru.mirea.postamat.client.model.User;

public final class AuthApi {

    public static User login(String phone, String password) {
        JsonNode node = ApiClient.post("/api/auth/login",
                new LoginReq(phone, password), JsonNode.class);
        ApiClient.setToken(node.get("token").asText());
        JsonNode u = node.get("user");
        User user = new User();
        user.setId(u.get("id").asInt());
        user.setFullName(u.get("fullName").asText());
        user.setPhone(u.get("phone").asText());
        user.setEmail(u.hasNonNull("email") ? u.get("email").asText() : null);
        user.setRole(Role.valueOf(u.get("role").asText()));
        return user;
    }

    public record LoginReq(String phone, String password) {}
    private AuthApi() {}
}