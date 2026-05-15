package com.library.ui;

import com.library.dao.MemberDAO;
import com.library.model.Member;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ManageMembersPanel extends JPanel implements Refreshable {

    private JTable table;
    private DefaultTableModel tableModel;
    private MemberDAO memberDAO;

    private JTextField txtName, txtEmail, txtPhone;

    public ManageMembersPanel() {
        memberDAO = new MemberDAO();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top Form Area
        JPanel formPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Member Details"));

        formPanel.add(new JLabel("Name:"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);

        formPanel.add(new JLabel("Phone:"));
        txtPhone = new JTextField();
        formPanel.add(txtPhone);

        add(formPanel, BorderLayout.NORTH);

        // Center Table Area
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Email", "Phone"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom Action Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnAdd = new JButton("Add Member");
        JButton btnUpdate = new JButton("Update Member");
        JButton btnDelete = new JButton("Delete Member");
        JButton btnClear = new JButton("Clear Form");

        actionPanel.add(btnAdd);
        actionPanel.add(btnUpdate);
        actionPanel.add(btnDelete);
        actionPanel.add(btnClear);

        add(actionPanel, BorderLayout.SOUTH);

        // Listeners
        btnAdd.addActionListener(e -> addMember());
        btnUpdate.addActionListener(e -> updateMember());
        btnDelete.addActionListener(e -> deleteMember());
        btnClear.addActionListener(e -> clearForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
                txtEmail.setText(tableModel.getValueAt(selectedRow, 2).toString());
                txtPhone.setText(tableModel.getValueAt(selectedRow, 3).toString());
            }
        });

        refreshData();
    }

    private void addMember() {
        try {
            Member member = new Member(
                    0,
                    txtName.getText(),
                    txtEmail.getText(),
                    txtPhone.getText()
            );
            memberDAO.addMember(member);
            JOptionPane.showMessageDialog(this, "Member added successfully.");
            clearForm();
            refreshData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void updateMember() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member to update.");
            return;
        }

        try {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            Member member = new Member(
                    id,
                    txtName.getText(),
                    txtEmail.getText(),
                    txtPhone.getText()
            );
            memberDAO.updateMember(member);
            JOptionPane.showMessageDialog(this, "Member updated successfully.");
            clearForm();
            refreshData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void deleteMember() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member to delete.");
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this member?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                memberDAO.deleteMember(id);
                JOptionPane.showMessageDialog(this, "Member deleted successfully.");
                clearForm();
                refreshData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        }
    }

    private void clearForm() {
        txtName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        table.clearSelection();
    }

    @Override
    public void refreshData() {
        try {
            tableModel.setRowCount(0); // Clear existing
            List<Member> members = memberDAO.getAllMembers();
            for (Member member : members) {
                tableModel.addRow(new Object[]{
                        member.getId(),
                        member.getName(),
                        member.getEmail(),
                        member.getPhone()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading members: " + e.getMessage());
        }
    }
}
