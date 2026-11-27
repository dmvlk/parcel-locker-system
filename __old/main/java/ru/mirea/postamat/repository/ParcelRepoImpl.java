package ru.mirea.postamat.repository;

import org.springframework.stereotype.Repository;
import ru.mirea.postamat.model.Parcel;
import ru.mirea.postamat.model.ParcelStatus;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ParcelRepoImpl implements ParcelRepo {

    private final DataSource dataSource;

    public ParcelRepoImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Parcel> getAll() {
        List<Parcel> parcels = new ArrayList<>();
        String sql = "SELECT id, code, user_id, cell_id, status, created_at FROM parcels ORDER BY id";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) parcels.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении посылок: " + e.getMessage(), e);
        }
        return parcels;
    }

    @Override
    public Parcel getById(int id) {
        String sql = "SELECT id, code, user_id, cell_id, status, created_at FROM parcels WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске посылки: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void save(Parcel parcel) {
        String sql = "INSERT INTO parcels (code, user_id, cell_id, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, parcel.getCode());
            ps.setInt(2, parcel.getUserId());
            if (parcel.getCellId() == null) ps.setNull(3, Types.INTEGER);
            else ps.setInt(3, parcel.getCellId());
            ps.setString(4, parcel.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) parcel.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при сохранении посылки: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Parcel parcel) {
        String sql = "UPDATE parcels SET code = ?, user_id = ?, cell_id = ?, status = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, parcel.getCode());
            ps.setInt(2, parcel.getUserId());
            if (parcel.getCellId() == null) ps.setNull(3, Types.INTEGER);
            else ps.setInt(3, parcel.getCellId());
            ps.setString(4, parcel.getStatus().name());
            ps.setInt(5, parcel.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при обновлении посылки: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM parcels WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при удалении посылки: " + e.getMessage(), e);
        }
    }

    @Override
    public Parcel getByCode(String code) {
        String sql = "SELECT id, code, user_id, cell_id, status, created_at FROM parcels WHERE code = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска по коду: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public boolean codeExists(String code) {
        String sql = "SELECT 1 FROM parcels WHERE code = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка проверки кода: " + e.getMessage(), e);
        }
    }

    private Parcel mapRow(ResultSet rs) throws SQLException {
        int raw = rs.getInt("cell_id");
        Integer cellId = rs.wasNull() ? null : raw;
        Timestamp ts = rs.getTimestamp("created_at");
        return new Parcel(
                rs.getInt("id"),
                rs.getString("code"),
                rs.getInt("user_id"),
                cellId,
                ParcelStatus.valueOf(rs.getString("status")),
                ts == null ? null : ts.toLocalDateTime()
        );
    }
}