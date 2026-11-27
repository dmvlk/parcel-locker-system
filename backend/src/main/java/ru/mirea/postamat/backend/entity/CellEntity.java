package ru.mirea.postamat.backend.entity;

import jakarta.persistence.*;
import ru.mirea.postamat.backend.entity.enums.CellStatus;
import ru.mirea.postamat.backend.entity.enums.SizeType;

@Entity
@Table(name = "cells",
        uniqueConstraints = @UniqueConstraint(columnNames = {"locker_address", "cell_number"}))
public class CellEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "locker_address", nullable = false, length = 200)
    private String lockerAddress;

    @Column(name = "cell_number", nullable = false)
    private Integer cellNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "size_type", nullable = false, length = 10)
    private SizeType sizeType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private CellStatus status;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getLockerAddress() { return lockerAddress; }
    public void setLockerAddress(String lockerAddress) { this.lockerAddress = lockerAddress; }
    public Integer getCellNumber() { return cellNumber; }
    public void setCellNumber(Integer cellNumber) { this.cellNumber = cellNumber; }
    public SizeType getSizeType() { return sizeType; }
    public void setSizeType(SizeType sizeType) { this.sizeType = sizeType; }
    public CellStatus getStatus() { return status; }
    public void setStatus(CellStatus status) { this.status = status; }
}