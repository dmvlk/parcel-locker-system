package ru.mirea.postamat.android.model;

public class CellRequest {
    public String lockerAddress;
    public Integer cellNumber;
    public String sizeType;
    public String status;

    public CellRequest(String lockerAddress, Integer cellNumber, String sizeType, String status) {
        this.lockerAddress = lockerAddress;
        this.cellNumber = cellNumber;
        this.sizeType = sizeType;
        this.status = status;
    }
}
