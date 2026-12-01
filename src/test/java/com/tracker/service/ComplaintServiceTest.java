package com.tracker.service;

import com.tracker.dao.ComplaintDao;
import com.tracker.dao.UserDao;
import com.tracker.model.Complaint;
import com.tracker.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComplaintServiceTest {
    private ComplaintService service;
    private UserDao users;
    private ComplaintDao complaints;
    private ComplaintService.Session citizen, admin;
    private static final String PASSWORD = "synthetic-test-password";

    @BeforeEach void setup() throws Exception {
        service = new ComplaintService();
        users = mock(UserDao.class);
        complaints = mock(ComplaintDao.class);
        inject("userDao", users);
        inject("complaintDao", complaints);
        String hash = new BCryptPasswordEncoder().encode(PASSWORD);
        when(users.findByUsername("alice")).thenReturn(new User("alice", hash, "CITIZEN"));
        when(users.findByUsername("admin")).thenReturn(new User("admin", hash, "ADMIN"));
        citizen = service.authenticate("alice", PASSWORD);
        admin = service.authenticate("admin", PASSWORD);
    }
    private void inject(String name, Object value) throws Exception {
        Field f = ComplaintService.class.getDeclaredField(name); f.setAccessible(true); f.set(service, value);
    }
    @Test void loginRejectsWrongAndPlaintextPasswords() {
        assertNull(service.authenticate("alice", "incorrect"));
        when(users.findByUsername("legacy")).thenReturn(new User("legacy", PASSWORD, "CITIZEN"));
        assertNull(service.authenticate("legacy", PASSWORD));
        assertNull(service.authenticate(null, PASSWORD));
    }
    @Test void provisioningStoresHashAndRejectsInvalidInput() {
        AccountProvisioningService provisioning = new AccountProvisioningService();
        try { Field f = AccountProvisioningService.class.getDeclaredField("userDao"); f.setAccessible(true); f.set(provisioning, users); } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
        provisioning.createUser("bob", PASSWORD, "CITIZEN");
        var captor = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(users).save(captor.capture());
        assertNotEquals(PASSWORD, captor.getValue().getPassword());
        assertTrue(new BCryptPasswordEncoder().matches(PASSWORD, captor.getValue().getPassword()));
        assertThrows(IllegalArgumentException.class, () -> provisioning.createUser("bob", "short", "ADMIN"));
    }
    @Test void citizenCanOnlyRetrieveOwnComplaints() {
        service.getComplaints(citizen);
        verify(complaints).getComplaintsByUser("alice");
        verify(complaints, never()).getAllComplaints();
    }
    @Test void citizenCannotPerformAdminOperations() {
        assertThrows(SecurityException.class, () -> service.updateStatus(citizen, 1, "Resolved", "Fixed"));
        assertThrows(SecurityException.class, () -> service.deleteComplaint(citizen, 1));
        verifyNoInteractions(complaints);
    }
    @Test void citizenRegistrationUsesAuthenticatedIdentity() {
        service.registerComplaint(citizen, "Street light", "Electricity", "Light is out", "High");
        var captor = org.mockito.ArgumentCaptor.forClass(Complaint.class);
        verify(complaints).save(captor.capture());
        assertEquals("alice", captor.getValue().getLodgedBy());
        assertEquals("Pending", captor.getValue().getStatus());
    }
    @Test void registrationValidatesInputsAndRole() {
        assertThrows(IllegalArgumentException.class, () -> service.registerComplaint(citizen, " ", "General", "Details", "Low"));
        assertThrows(IllegalArgumentException.class, () -> service.registerComplaint(citizen, "Title", "General", "Details", "Urgent"));
        assertThrows(SecurityException.class, () -> service.registerComplaint(admin, "Title", "General", "Details", "Low"));
        verifyNoInteractions(complaints);
    }
    @Test void adminCanViewAndUpdate() {
        Complaint complaint = new Complaint("Title", "General", "Details", "Low", "alice");
        when(complaints.getById(1)).thenReturn(complaint);
        service.getComplaints(admin);
        service.updateStatus(admin, 1, "Resolved", "Fixed");
        verify(complaints).getAllComplaints();
        verify(complaints).update(complaint);
        assertEquals("Resolved", complaint.getStatus());
        assertEquals("Fixed", complaint.getResolutionRemarks());
    }
    @Test void nonexistentUpdateAndAdminDeleteAreHandled() {
        service.updateStatus(admin, 999, "Resolved", "Fixed");
        verify(complaints, never()).update(any());
        service.deleteComplaint(admin, 999);
        verify(complaints).delete(999);
    }
    @Test void invalidStatusAndLoggedOutSessionAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.updateStatus(admin, 1, "Unknown", "Fixed"));
        service.logout(citizen);
        assertThrows(SecurityException.class, () -> service.getComplaints(citizen));
        assertThrows(SecurityException.class, () -> service.getComplaints(null));
    }
}
