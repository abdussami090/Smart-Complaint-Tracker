package com.tracker;

import com.tracker.service.ComplaintService;
import com.tracker.service.AccountProvisioningService;
import com.tracker.ui.ComplaintTrackerGUI;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import javax.swing.*;

public class SmartComplaintTracker {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // 1. Initialize Spring IoC Container & Hibernate SessionFactory
        ApplicationContext context = new ClassPathXmlApplicationContext("applicationContext.xml");

        // 2. Retrieve the Service bean
        ComplaintService complaintService = context.getBean(ComplaintService.class);

        if (args.length > 0) {
            if (args.length != 3 || !"--create-user".equals(args[0]) || System.console() == null) {
                System.err.println("Usage: --create-user <username> <ADMIN|CITIZEN> (requires a console)");
                System.exit(1);
            }
            char[] password = System.console().readPassword("Password (at least 12 characters): ");
            if (password == null) throw new IllegalStateException("Password input unavailable");
            try {
                context.getBean(AccountProvisioningService.class).createUser(args[1], new String(password), args[2]);
                System.out.println("User created.");
            } finally {
                java.util.Arrays.fill(password, '\0');
                ((ClassPathXmlApplicationContext) context).close();
            }
            return;
        }

        // 4. Launch the Swing GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new ComplaintTrackerGUI(complaintService).setVisible(true);
        });
    }
}