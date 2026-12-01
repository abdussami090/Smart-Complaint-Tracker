package com.tracker.service;

import com.tracker.dao.UserDao;
import com.tracker.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Local operator command support; database access must be restricted to trusted operators. */
@Service
@Transactional
public class AccountProvisioningService {
    @Autowired
    private UserDao userDao;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public void createUser(String username, String password, String role) {
        if (username == null || username.isBlank() || password == null || password.length() < 12 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
                || !("ADMIN".equals(role) || "CITIZEN".equals(role))) {
            throw new IllegalArgumentException("Username, a password of at least 12 characters and at most 72 UTF-8 bytes, and a valid role are required.");
        }
        if (userDao.findByUsername(username) != null) {
            throw new IllegalArgumentException("Username already exists.");
        }
        userDao.save(new User(username, passwordEncoder.encode(password), role));
    }

}
