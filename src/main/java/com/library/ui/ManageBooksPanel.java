package com.library.ui;

import com.library.dao.BookDAO;
import com.library.model.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ManageBooksPanel extends JPanel implements Refreshable {

    private JTable table;
    private DefaultTableModel tableModel;
    private BookDAO bookDAO;

    private JTextField txtTitle, txtAuthor, txtIsbn, txtCopies;

    public ManageBooksPanel() {
        bookDAO = new BookDAO();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top Form Area
        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Book Details"));

        formPanel.add(new JLabel("Title:"));
        txtTitle = new JTextField();
        formPanel.add(txtTitle);

        formPanel.add(new JLabel("Author:"));
        txtAuthor = new JTextField();
        formPanel.add(txtAuthor);

        formPanel.add(new JLabel("ISBN:"));
        txtIsbn = new JTextField();
        formPanel.add(txtIsbn);

        formPanel.add(new JLabel("Available Copies:"));
        txtCopies = new JTextField();
        formPanel.add(txtCopies);

        add(formPanel, BorderLayout.NORTH);

        // Center Table Area
        tableModel = new DefaultTableModel(new String[]{"ID", "Title", "Author", "ISBN", "Copies"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom Action Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnAdd = new JButton("Add Book");
        JButton btnUpdate = new JButton("Update Book");
        JButton btnDelete = new JButton("Delete Book");
        JButton btnClear = new JButton("Clear Form");

        actionPanel.add(btnAdd);
        actionPanel.add(btnUpdate);
        actionPanel.add(btnDelete);
        actionPanel.add(btnClear);

        add(actionPanel, BorderLayout.SOUTH);

        // Listeners
        btnAdd.addActionListener(e -> addBook());
        btnUpdate.addActionListener(e -> updateBook());
        btnDelete.addActionListener(e -> deleteBook());
        btnClear.addActionListener(e -> clearForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                txtTitle.setText(tableModel.getValueAt(selectedRow, 1).toString());
                txtAuthor.setText(tableModel.getValueAt(selectedRow, 2).toString());
                txtIsbn.setText(tableModel.getValueAt(selectedRow, 3).toString());
                txtCopies.setText(tableModel.getValueAt(selectedRow, 4).toString());
            }
        });

        refreshData();
    }

    private void addBook() {
        try {
            Book book = new Book(
                    0,
                    txtTitle.getText(),
                    txtAuthor.getText(),
                    txtIsbn.getText(),
                    Integer.parseInt(txtCopies.getText())
            );
            bookDAO.addBook(book);
            JOptionPane.showMessageDialog(this, "Book added successfully.");
            clearForm();
            refreshData();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number for copies.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void updateBook() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to update.");
            return;
        }

        try {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            Book book = new Book(
                    id,
                    txtTitle.getText(),
                    txtAuthor.getText(),
                    txtIsbn.getText(),
                    Integer.parseInt(txtCopies.getText())
            );
            bookDAO.updateBook(book);
            JOptionPane.showMessageDialog(this, "Book updated successfully.");
            clearForm();
            refreshData();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number for copies.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void deleteBook() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to delete.");
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this book?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                bookDAO.deleteBook(id);
                JOptionPane.showMessageDialog(this, "Book deleted successfully.");
                clearForm();
                refreshData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        }
    }

    private void clearForm() {
        txtTitle.setText("");
        txtAuthor.setText("");
        txtIsbn.setText("");
        txtCopies.setText("");
        table.clearSelection();
    }

    @Override
    public void refreshData() {
        try {
            tableModel.setRowCount(0); // Clear existing
            List<Book> books = bookDAO.getAllBooks();
            for (Book book : books) {
                tableModel.addRow(new Object[]{
                        book.getId(),
                        book.getTitle(),
                        book.getAuthor(),
                        book.getIsbn(),
                        book.getAvailableCopies()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading books: " + e.getMessage());
        }
    }
}
