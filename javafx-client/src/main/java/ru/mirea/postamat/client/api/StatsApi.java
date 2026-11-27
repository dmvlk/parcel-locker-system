package ru.mirea.postamat.client.api;

public final class StatsApi {
    public static String reportText() {
        try {
            String json = ApiClient.getRaw("/api/stats");
            var node = ApiClient.mapper().readTree(json);
            StringBuilder sb = new StringBuilder();
            sb.append("1. Всего пользователей: ").append(node.path("users").asLong()).append('\n');
            sb.append("2. Всего ячеек: ").append(node.path("cellsTotal").asLong()).append('\n');
            sb.append("3. Свободных / занятых / нерабочих: ")
                    .append(node.path("cellsFree").asLong()).append(" / ")
                    .append(node.path("cellsOccupied").asLong()).append(" / ")
                    .append(node.path("cellsBroken").asLong()).append('\n');
            sb.append("4. Процент занятости: ")
                    .append(String.format("%.1f", node.path("occupancyPercent").asDouble())).append("%\n");
            sb.append("5. Ячеек по адресам:\n");
            node.path("byAddress").fields().forEachRemaining(e ->
                    sb.append("   • ").append(e.getKey()).append(" - ").append(e.getValue().asLong()).append('\n'));
            sb.append("6. Ячеек по размеру: ").append(node.path("bySize")).append('\n');
            sb.append("7. Посылки: ожидают — ").append(node.path("parcelsWaiting").asLong())
                    .append(", получены — ").append(node.path("parcelsPickedUp").asLong()).append('\n');
            return sb.toString();
        } catch (Exception e) { throw new ApiException(0, e.getMessage()); }
    }
    private StatsApi() {}
}