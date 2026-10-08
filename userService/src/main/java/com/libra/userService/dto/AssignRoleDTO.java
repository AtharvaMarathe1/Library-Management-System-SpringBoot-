package com.libra.userService.dto;

import jakarta.validation.constraints.NotNull;

public class AssignRoleDTO {

    @NotNull
    private Long userId;

    @NotNull
    private String role;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
