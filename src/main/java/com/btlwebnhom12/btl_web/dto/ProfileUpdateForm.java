package com.btlwebnhom12.btl_web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProfileUpdateForm {

    @NotBlank(message = "Full Name is required")
    @Size(max = 100, message = "Full Name must be <= 100 characters")
    private String fullName;

    @Size(max = 20, message = "Phone Number must be <= 20 characters")
    private String phone;

    @Size(max = 255, message = "Password must be <= 255 characters")
    private String password;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
