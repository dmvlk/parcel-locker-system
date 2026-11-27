package ru.mirea.postamat.client.api;

import com.fasterxml.jackson.core.type.TypeReference;
import ru.mirea.postamat.client.model.Cell;
import ru.mirea.postamat.client.model.CellStatus;
import ru.mirea.postamat.client.model.SizeType;

import java.util.List;

public final class CellApi {

    public static List<Cell> getAll() {
        try {
            String json = ApiClient.getRaw("/api/cells");
            return ApiClient.mapper().readValue(json, new TypeReference<List<Cell>>() {});
        } catch (ApiException e) { throw e; }
        catch (Exception e) { throw new ApiException(0, e.getMessage()); }
    }

    public static Cell create(String address, int number, SizeType size, CellStatus status) {
        var req = new CellReq(address, number, size, status);
        return ApiClient.post("/api/cells", req, Cell.class);
    }

    public static Cell update(int id, String address, int number, SizeType size, CellStatus status) {
        var req = new CellReq(address, number, size, status);
        return ApiClient.put("/api/cells/" + id, req, Cell.class);
    }

    public static void delete(int id) { ApiClient.delete("/api/cells/" + id); }

    public static List<String> addresses() {
        try {
            String json = ApiClient.getRaw("/api/cells/addresses");
            return ApiClient.mapper().readValue(json, new TypeReference<List<String>>() {});
        } catch (ApiException e) { throw e; }
        catch (Exception e) { throw new ApiException(0, e.getMessage()); }
    }

    public record CellReq(String lockerAddress, Integer cellNumber,
                          SizeType sizeType, CellStatus status) {}

    private CellApi() {}
}