package com.omi.ecom.Model;


// it can be access like that
// AppRole role = AppRole.ROLE_ADMIN; // safe ✅
//name() ---> returns the exact enum constant name as declared.
//role.name()  ---> ROLE_ADMIN;

public enum AppRole {
    ROLE_USER,
    ROLE_SELLER,
    ROLE_ADMIN
}
