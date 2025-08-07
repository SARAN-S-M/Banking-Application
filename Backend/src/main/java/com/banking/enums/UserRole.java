package com.banking.enums;

import lombok.Getter;

@Getter
public enum UserRole {
    CUSTOMER(1),
    ADMIN(2);

    private final int roleId;

    UserRole(int roleId){
        this.roleId = roleId;
    }

    public static UserRole getUserRole(int roleId) {
        for (UserRole role: UserRole.values()) {
            if (role.getRoleId() == roleId) {
                return role;
            }
        }
        throw new IllegalArgumentException("Invalid User roleId: " + roleId);
    }
}
