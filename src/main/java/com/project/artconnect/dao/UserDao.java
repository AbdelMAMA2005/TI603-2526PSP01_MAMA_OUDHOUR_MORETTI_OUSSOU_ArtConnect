package com.project.artconnect.dao;

import java.util.Optional;

import com.project.artconnect.model.User;

public interface UserDao {
    Optional<User> findByEmail(String email);
}
