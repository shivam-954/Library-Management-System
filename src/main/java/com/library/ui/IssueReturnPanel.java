package com.library.ui;

import com.library.dao.BookDAO;
import com.library.dao.MemberDAO;
import com.library.dao.TransactionDAO;
import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class IssueReturnPanel extends JPanel implements Refreshable {

    private JTable table;
    private DefaultTableModel tableModel;
    private TransactionDAO transactionDAO;
    private BookDAO bookDAO;
    private MemberDAO memberDAO;

    private JComboBox<String> comboBooks;
    private JComboBox<String> comboMembers;

    public IssueReturnPanel() {
        transactionDAO = new TransactionDAO();
        bookDAO = new BookDAO();
        memberDAO = new MemberDAO();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top Form Area for Issuing
        JPanel issuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        issuePanel.setBorder(BorderFactory.createTitledBorder("Issue Book"));

        comboBooks = new JComboBox<>();
        comboMembers = new JComboBox<>();
        
        issuePanel.add(new JLabel("Select Book:"));
        issuePanel.add(comboBooks);
        issuePanel.add(new JLabel("Select Member:"));
        issuePanel.add(comboMembers);

        JButton btnIssue = new JButton("Issue Book");
        issuePanel.add(btnIssue);

        add(issuePanel, BorderLayout.NORTH);

        // Center Table Area
        tableModel = new DefaultTableModel(new String[]{"Transaction ID", "Book ID", "Book Title", "Member ID", "Member Name", "Issue Date", "Return Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom Action for Returning
        JPanel returnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnReturn = new JButton("Return Selected Book");
        returnPanel.add(btnReturn);
        add(returnPanel, BorderLayout.SOUTH);

        // Listeners
        btnIssue.addActionListener(e -> issueBook());
        btnReturn.addActionListener(e -> returnBook());

        refreshData();
    }

    private void issueBook() {
        String selectedBook = (String) comboBooks.getSelectedItem();
        String selectedMember = (String) comboMembers.getSelectedItem();

        if (selectedBook == null || selectedMember == null) {
            JOptionPane.showMessageDialog(this, "Please select both a book and a member.");
            return;
        }

        int bookId = Integer.parseInt(selectedBook.split(" - ")[0]);
        int memberId = Integer.parseInt(selectedMember.split(" - ")[0]);

        try {
            // Check availability again just in case
            Book book = bookDAO.getBookById(bookId);
            if (book.getAvailableCopies() <= 0) {
                JOptionPane.showMessageDialog(this, "This book is currently out of stock.");
                return;
            }

            transactionDAO.issueBook(bookId, memberId);
            JOptionPane.showMessageDialog(this, "Book issued successfully.");
            refreshData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void returnBook() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a transaction to return.");
            return;
        }

        String status = (String) tableModel.getValueAt(selectedRow, 7);
        if ("RETURNED".equals(status)) {
            JOptionPane.showMessageDialog(this, "This book has already been returned.");
            return;
        }

        int transactionId = (int) tableModel.getValueAt(selectedRow, 0);
        int bookId = (int) tableModel.getValueAt(selectedRow, 1);

        try {
            transactionDAO.returnBook(transactionId, bookId);
            JOptionPane.showMessageDialog(this, "Book returned successfully.");
            refreshData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    @Override
    public void refreshData() {
        try {
            // Populate combos
            comboBooks.removeAllItems();
            List<Book> books = bookDAO.getAllBooks();
            for (Book b : books) {
                if (b.getAvailableCopies() > 0) {
                    comboBooks.addItem(b.getId() + " - " + b.getTitle());
                }
            }

            comboMembers.removeAllItems();
            List<Member> members = memberDAO.getAllMembers();
            for (Member m : members) {
                comboMembers.addItem(m.getId() + " - " + m.getName());
            }

            // Populate table
            tableModel.setRowCount(0);
            List<Transaction> transactions = transactionDAO.getAllTransactions();
            for (Transaction t : transactions) {
                Book b = bookDAO.getBookById(t.getBookId());
                Member m = memberDAO.getMemberById(t.getMemberId());
                
                String bookTitle = (b != null) ? b.getTitle() : "Unknown";
                String memberName = (m != null) ? m.getName() : "Unknown";

                tableModel.addRow(new Object[]{
                        t.getId(),
                        t.getBookId(),
                        bookTitle,
                        t.getMemberId(),
                        memberName,
                        t.getIssueDate(),
                        t.getReturnDate(),
                        t.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }
}
