package com.tracker.service;

import com.tracker.dao.ComplaintDao;
import com.tracker.dao.UserDao;
import com.tracker.model.Complaint;
import com.tracker.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
@Transactional
public class ComplaintService {

    @Autowired
    private ComplaintDao complaintDao;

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

    public User authenticate(String username, String password) {
        User user = userDao.findByUsername(username);
        if (password != null && password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72
                && user != null && user.getPassword() != null
                && user.getPassword().matches("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$")
                && passwordEncoder.matches(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    public void registerComplaint(String title, String category, String description, String priority, String username) {
        Complaint complaint = new Complaint(title, category, description, priority, username);
        complaintDao.save(complaint);
    }

    public List<Complaint> getAllComplaints() {
        return complaintDao.getAllComplaints();
    }

    public List<Complaint> getComplaintsByUser(String username) {
        return complaintDao.getComplaintsByUser(username);
    }

    public void updateStatus(int id, String status, String remarks) {
        Complaint c = complaintDao.getById(id);
        if (c != null) {
            c.setStatus(status);
            c.setResolutionRemarks(remarks);
            complaintDao.update(c);
        }
    }

    public void deleteComplaint(int id) {
        complaintDao.delete(id);
    }
}