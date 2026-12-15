package ru.mirea.postamat.android.model;

public class UserCreateRequest {
    public String fullName;
    public String phone;
    public String email;
    public String password;
    public String role;

    public UserCreateRequest(String fullName, String phone, String email,
                             String password, String role) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.password = password;
        this.role = role;
    }
}
