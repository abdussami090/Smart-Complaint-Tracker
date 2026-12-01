package com.tracker.service;

import com.tracker.dao.ComplaintDao;
import com.tracker.dao.UserDao;
import com.tracker.model.Complaint;
import com.tracker.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.IdentityHashMap;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
@Transactional
public class ComplaintService {

    @Autowired
    private ComplaintDao complaintDao;

    @Autowired
    private UserDao userDao;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /** Opaque session issued only after successful authentication. */
    public static final class Session {
        private final String username;
        private final String role;
        private Session(String username, String role) { this.username = username; this.role = role; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
    }

    private final Map<Session, Boolean> sessions = Collections.synchronizedMap(new IdentityHashMap<>());

    public Session authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) return null;
        User user = userDao.findByUsername(username);
        if (user != null && user.getPassword() != null
                && ("ADMIN".equals(user.getRole()) || "CITIZEN".equals(user.getRole()))
                && user.getPassword().matches("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$")
                && passwordEncoder.matches(password, user.getPassword())) {
            Session session = new Session(user.getUsername(), user.getRole());
            sessions.put(session, Boolean.TRUE);
            return session;
        }
        return null;
    }

    private void requireRole(Session session, String role) {
        if (session == null || !sessions.containsKey(session) || !role.equals(session.role)) {
            throw new SecurityException("Not authorized for this operation.");
        }
    }

    public void logout(Session session) { if (session != null) sessions.remove(session); }

    private void requireSession(Session session) {
        if (session == null || !sessions.containsKey(session)) throw new SecurityException("Sign in required.");
    }

    private void requireText(String value, String name, int max) {
        if (value == null || value.isBlank() || value.length() > max)
            throw new IllegalArgumentException(name + " is required and must be at most " + max + " characters.");
    }

    public void registerComplaint(Session session, String title, String category, String description, String priority) {
        requireRole(session, "CITIZEN");
        requireText(title, "Title", 255);
        requireText(description, "Description", 65535);
        requireText(category, "Category", 255);
        if (priority == null || !List.of("Low", "Medium", "High").contains(priority)) throw new IllegalArgumentException("Invalid priority.");
        complaintDao.save(new Complaint(title, category, description, priority, session.username));
    }

    public List<Complaint> getComplaints(Session session) {
        requireSession(session);
        return "ADMIN".equals(session.role) ? complaintDao.getAllComplaints() : complaintDao.getComplaintsByUser(session.username);
    }

    public void updateStatus(Session session, int id, String status, String remarks) {
        requireRole(session, "ADMIN");
        if (id <= 0 || status == null || !List.of("Pending", "In Progress", "Resolved").contains(status)) throw new IllegalArgumentException("Invalid complaint ID or status.");
        requireText(remarks, "Remarks", 255);
        Complaint complaint = complaintDao.getById(id);
        if (complaint != null) {
            complaint.setStatus(status);
            complaint.setResolutionRemarks(remarks);
            complaintDao.update(complaint);
        }
    }

    public void deleteComplaint(Session session, int id) {
        requireRole(session, "ADMIN");
        if (id <= 0) throw new IllegalArgumentException("Invalid complaint ID.");
        complaintDao.delete(id);
    }
}
