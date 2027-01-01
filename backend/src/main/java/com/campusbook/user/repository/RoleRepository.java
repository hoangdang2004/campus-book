package com.campusbook.user.repository;

import java.util.Optional;

import com.campusbook.user.entity.Role;
import org.springframework.data.repository.Repository;

public interface RoleRepository extends Repository<Role, Long> {

	Optional<Role> findByCode(String code);
}
