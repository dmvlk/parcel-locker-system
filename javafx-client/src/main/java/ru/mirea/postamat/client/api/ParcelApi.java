package ru.mirea.postamat.client.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import ru.mirea.postamat.client.model.Parcel;
import ru.mirea.postamat.client.model.SizeType;

import java.util.List;

public final class ParcelApi {

    public static List<Parcel> getAll() {
        try {
            String json = ApiClient.getRaw("/api/parcels");
            return ApiClient.mapper().readValue(json, new TypeReference<List<Parcel>>() {});
        } catch (Exception e) { throw new ApiException(0, e.getMessage()); }
    }

    public static String put(String phone, SizeType size, String lockerAddress) {
        JsonNode node = ApiClient.post("/api/parcels/put",
                new PutReq(phone, size, lockerAddress), JsonNode.class);
        return node.get("code").asText();
    }

    public static Parcel take(String code) {
        return ApiClient.post("/api/parcels/take?code=" +
                        java.net.URLEncoder.encode(code, java.nio.charset.StandardCharsets.UTF_8),
                null, Parcel.class);
    }

    public record PutReq(String phone, SizeType size, String lockerAddress) {}

    private ParcelApi() {}
}