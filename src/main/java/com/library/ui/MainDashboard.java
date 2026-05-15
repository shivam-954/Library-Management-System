package com.library.ui;

import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {

    private JPanel mainContentPanel;
    private ManageBooksPanel manageBooksPanel;
    private ManageMembersPanel manageMembersPanel;
    private IssueReturnPanel issueReturnPanel;

    public MainDashboard() {
        setTitle("Library Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen

        // Initialize panels
        manageBooksPanel = new ManageBooksPanel();
        manageMembersPanel = new ManageMembersPanel();
        issueReturnPanel = new IssueReturnPanel();

        // Setup Main Layout
        setLayout(new BorderLayout());

        // Top Navigation Bar
        JPanel navBar = new JPanel();
        navBar.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        navBar.setBackground(new Color(44, 62, 80));

        JButton btnBooks = createNavButton("Manage Books");
        JButton btnMembers = createNavButton("Manage Members");
        JButton btnIssueReturn = createNavButton("Issue/Return Books");

        btnBooks.addActionListener(e -> showPanel(manageBooksPanel));
        btnMembers.addActionListener(e -> showPanel(manageMembersPanel));
        btnIssueReturn.addActionListener(e -> showPanel(issueReturnPanel));

        navBar.add(btnBooks);
        navBar.add(btnMembers);
        navBar.add(btnIssueReturn);

        add(navBar, BorderLayout.NORTH);

        // Main Content Area using CardLayout to switch panels
        mainContentPanel = new JPanel();
        mainContentPanel.setLayout(new CardLayout());
        mainContentPanel.add(manageBooksPanel, "BOOKS");
        mainContentPanel.add(manageMembersPanel, "MEMBERS");
        mainContentPanel.add(issueReturnPanel, "ISSUE_RETURN");

        add(mainContentPanel, BorderLayout.CENTER);

        // Show books panel by default
        showPanel(manageBooksPanel);
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(52, 152, 219));
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        return button;
    }

    private void showPanel(JPanel panel) {
        manageBooksPanel.setVisible(false);
        manageMembersPanel.setVisible(false);
        issueReturnPanel.setVisible(false);
        
        panel.setVisible(true);
        if(panel instanceof Refreshable) {
            ((Refreshable) panel).refreshData();
        }
    }
}
