package com.crud.app.crudapp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.crud.app.crudapp.model.User;

public interface Userrepo extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
