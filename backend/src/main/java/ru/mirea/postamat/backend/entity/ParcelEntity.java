package ru.mirea.postamat.backend.entity;

import jakarta.persistence.*;
import ru.mirea.postamat.backend.entity.enums.ParcelStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "parcels")
public class ParcelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 5)
    private String code;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "cell_id")
    private Integer cellId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private ParcelStatus status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // getters/setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getCellId() { return cellId; }
    public void setCellId(Integer cellId) { this.cellId = cellId; }
    public ParcelStatus getStatus() { return status; }
    public void setStatus(ParcelStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}