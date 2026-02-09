package com.omi.ecom.Repository;

import com.omi.ecom.Model.AppRole;
import com.omi.ecom.Model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository <Role ,Long>{
    Optional<Role> findByRoleName(AppRole appRole);
}
