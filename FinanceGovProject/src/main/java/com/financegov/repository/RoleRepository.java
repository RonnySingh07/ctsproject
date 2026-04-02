package com.financegov.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.financegov.enums.RoleType;
import com.financegov.model.Role;


@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    // This is the most important method here.
    // It lets us say: "Hey DB, give me the actual Role object for ROLE_ADMIN"
    Optional<Role> findByRoleName(RoleType roleName);
}