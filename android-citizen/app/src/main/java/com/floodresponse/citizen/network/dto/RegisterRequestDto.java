package com.floodresponse.citizen.network.dto;

public class RegisterRequestDto {
    private String name;
    private String email;
    private String password;
    private String phone;
    private String role;

    public RegisterRequestDto(String name, String email, String password, String phone, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getPhone() {
        return phone;
    }

    public String getRole() {
        return role;
    }
}
