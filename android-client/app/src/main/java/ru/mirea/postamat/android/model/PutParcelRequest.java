package ru.mirea.postamat.android.model;

public class PutParcelRequest {
    public String phone;
    public String size;
    public String lockerAddress;

    public PutParcelRequest(String phone, String size, String lockerAddress) {
        this.phone = phone;
        this.size = size;
        this.lockerAddress = lockerAddress;
    }
}
