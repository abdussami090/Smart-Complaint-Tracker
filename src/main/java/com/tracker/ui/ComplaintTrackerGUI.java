package com.tracker.ui;

import com.tracker.model.Complaint;
import com.tracker.model.User;
import com.tracker.service.ComplaintService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ComplaintTrackerGUI extends JFrame {

    private final ComplaintService complaintService;
    private User currentUser;

    private CardLayout cardLayout;
    private JPanel mainCardContainer;

    // Login components
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    // Dashboard components
    private JLabel lblUserBadge;
    private JPanel formPanel;
    private JButton btnUpdateStatus;
    private JButton btnDelete;
    private JTextField txtTitle;
    private JComboBox<String> cbCategory;
    private JComboBox<String> cbPriority;
    private JTextArea txtDescription;
    private JTable complaintTable;
    private DefaultTableModel tableModel;

    public ComplaintTrackerGUI(ComplaintService complaintService) {
        this.complaintService = complaintService;

        setTitle("Smart Complaint Tracker - Spring & Hibernate");
        setSize(1080, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainCardContainer = new JPanel(cardLayout);

        mainCardContainer.add(createLoginPanel(), "LOGIN");
        mainCardContainer.add(createDashboardPanel(), "DASHBOARD");

        add(mainCardContainer);
        cardLayout.show(mainCardContainer, "LOGIN");
    }

    private JPanel createLoginPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(new Color(241, 245, 249));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                new EmptyBorder(30, 35, 30, 35)
        ));
        card.setBackground(Color.WHITE);

        JLabel title = new JLabel("Smart Complaint Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(30, 58, 138));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Login to Access Portal");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(100, 116, 139));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtUsername = new JTextField(15);
        txtPassword = new JPasswordField(15);

        JLabel lblU = new JLabel("Username:");
        lblU.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblP = new JLabel("Password:");
        lblP.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnLogin = new JButton("Sign In");
        btnLogin.setBackground(new Color(37, 99, 235));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnLogin.addActionListener(e -> handleLogin());

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));
        card.add(lblU);
        card.add(Box.createVerticalStrut(4));
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(10));
        card.add(lblP);
        card.add(Box.createVerticalStrut(4));
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(18));
        card.add(btnLogin);

        wrapper.add(card);
        return wrapper;
    }

    private JPanel createDashboardPanel() {
        JPanel dashboard = new JPanel(new BorderLayout());

        // Header Banner with User Info & Logout
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(30, 58, 138));
        headerPanel.setBorder(new EmptyBorder(14, 24, 14, 24));

        JPanel leftHeader = new JPanel(new GridLayout(2, 1));
        leftHeader.setOpaque(false);
        JLabel titleLabel = new JLabel("Smart Complaint Tracker");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        lblUserBadge = new JLabel("Logged in as: User");
        lblUserBadge.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUserBadge.setForeground(new Color(203, 213, 225));
        leftHeader.add(titleLabel);
        leftHeader.add(lblUserBadge);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(239, 68, 68));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> handleLogout());

        headerPanel.add(leftHeader, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);
        dashboard.add(headerPanel, BorderLayout.NORTH);

        // Form Panel (Left)
        formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(16, 16, 16, 10),
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)), " Lodge New Complaint ")
        ));
        formPanel.setPreferredSize(new Dimension(320, 0));

        txtTitle = new JTextField();
        cbCategory = new JComboBox<>(new String[]{"Electricity", "Water Supply", "Road & Traffic", "Sanitation", "General"});
        cbPriority = new JComboBox<>(new String[]{"Low", "Medium", "High"});
        txtDescription = new JTextArea(4, 20);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);

        addFormField(formPanel, "Title / Subject:", txtTitle);
        addFormField(formPanel, "Category:", cbCategory);
        addFormField(formPanel, "Priority Level:", cbPriority);

        JLabel lblDesc = new JLabel("Detailed Description:");
        lblDesc.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(lblDesc);
        formPanel.add(Box.createVerticalStrut(4));

        JScrollPane descScroll = new JScrollPane(txtDescription);
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(descScroll);
        formPanel.add(Box.createVerticalStrut(14));

        JButton btnSubmit = new JButton("Submit Complaint");
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSubmit.setBackground(new Color(37, 99, 235));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSubmit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnSubmit.addActionListener(e -> handleSubmit());
        formPanel.add(btnSubmit);

        dashboard.add(formPanel, BorderLayout.WEST);

        // Center Table Panel
        String[] columns = {"ID", "Title", "Category", "Priority", "Status", "Remarks", "Filed By"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        complaintTable = new JTable(tableModel);
        complaintTable.setRowHeight(28);
        complaintTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        complaintTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        complaintTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(new EmptyBorder(16, 6, 16, 16));
        tablePanel.add(new JScrollPane(complaintTable), BorderLayout.CENTER);

        // Bottom Action Controls
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnRefresh = new JButton("Refresh");
        btnUpdateStatus = new JButton("Update Status / Remarks");
        btnDelete = new JButton("Delete Complaint");

        btnRefresh.addActionListener(e -> loadComplaints());
        btnUpdateStatus.addActionListener(e -> handleUpdateStatus());
        btnDelete.addActionListener(e -> handleDelete());

        actionPanel.add(btnRefresh);
        actionPanel.add(btnUpdateStatus);
        actionPanel.add(btnDelete);
        tablePanel.add(actionPanel, BorderLayout.SOUTH);

        dashboard.add(tablePanel, BorderLayout.CENTER);
        return dashboard;
    }

    private void addFormField(JPanel panel, String label, JComponent comp) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(4));
        panel.add(comp);
        panel.add(Box.createVerticalStrut(10));
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        User user = complaintService.authenticate(username, password);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Invalid Username or Password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        currentUser = user;
        txtUsername.setText("");
        txtPassword.setText("");

        applyRolePermissions();
        loadComplaints();
        cardLayout.show(mainCardContainer, "DASHBOARD");
    }

    private void handleLogout() {
        currentUser = null;
        cardLayout.show(mainCardContainer, "LOGIN");
    }

    private void applyRolePermissions() {
        boolean isAdmin = currentUser.getRole().equalsIgnoreCase("ADMIN");

        lblUserBadge.setText("Logged in as: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");

        // Role permissions:
        btnUpdateStatus.setEnabled(isAdmin);
        btnDelete.setEnabled(isAdmin);
        formPanel.setVisible(!isAdmin);
    }

    private void handleSubmit() {
        String title = txtTitle.getText().trim();
        String desc = txtDescription.getText().trim();
        if (title.isEmpty() || desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Title and Description.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        complaintService.registerComplaint(
                title,
                (String) cbCategory.getSelectedItem(),
                desc,
                (String) cbPriority.getSelectedItem(),
                currentUser.getUsername()
        );

        txtTitle.setText("");
        txtDescription.setText("");
        JOptionPane.showMessageDialog(this, "Complaint Registered Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        loadComplaints();
    }

    private void handleUpdateStatus() {
        int selectedRow = complaintTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a complaint from the table first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 4);

        JComboBox<String> statusDropdown = new JComboBox<>(new String[]{"Pending", "In Progress", "Resolved"});
        statusDropdown.setSelectedItem(currentStatus);
        JTextField remarksField = new JTextField();

        Object[] message = {
                "Change Status:", statusDropdown,
                "Resolution Remarks:", remarksField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Update Status", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String newStatus = (String) statusDropdown.getSelectedItem();
            String remarks = remarksField.getText().trim();
            if (remarks.isEmpty()) {
                remarks = "Updated by Admin";
            }

            complaintService.updateStatus(id, newStatus, remarks);
            loadComplaints();
        }
    }

    private void handleDelete() {
        int selectedRow = complaintTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a complaint to delete.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete complaint #" + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            complaintService.deleteComplaint(id);
            loadComplaints();
        }
    }

    private void loadComplaints() {
        tableModel.setRowCount(0);
        List<Complaint> list;

        if (currentUser.getRole().equalsIgnoreCase("ADMIN")) {
            list = complaintService.getAllComplaints();
        } else {
            list = complaintService.getComplaintsByUser(currentUser.getUsername());
        }

        for (Complaint c : list) {
            tableModel.addRow(new Object[]{
                    c.getId(),
                    c.getTitle(),
                    c.getCategory(),
                    c.getPriority(),
                    c.getStatus(),
                    c.getResolutionRemarks(),
                    c.getLodgedBy()
            });
        }
    }
}