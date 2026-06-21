package com.bishe.banksystem.service;

import com.bishe.banksystem.entity.User;

import java.util.List;

public interface UserService {
    User save(User user);
    User findById(Long id);
    User findByUsername(String username);
    List<User> findAll();
    void deleteById(Long id);
}