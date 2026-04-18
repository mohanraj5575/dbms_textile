import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class TextileGUI {

    static final String DB_URL = "jdbc:mysql://localhost:3306/textile_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    static final String USER = "root";
    static final String PASS = "dbms";

    JFrame frame;

    public TextileGUI() {
        frame = new JFrame("🧵 Textile Management System");
        frame.setSize(1100, 650);
        frame.setLayout(new BorderLayout());

        JLabel header = new JLabel("TEXTILE MANAGEMENT SYSTEM", JLabel.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 26));
        header.setOpaque(true);
        header.setBackground(Color.decode("#2c3e50"));
        header.setForeground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        frame.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        tabs.add("🏠 Dashboard", dashboardPanel(tabs));
        tabs.add("👕 Products", productPanel());
        tabs.add("🧑 Customers", customerPanel());
        tabs.add("🛒 Orders", orderPanel());

        frame.add(tabs);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ================= DASHBOARD =================
    JPanel dashboardPanel(JTabbedPane tabs) {
        JPanel panel = new JPanel(new GridLayout(1, 3, 30, 30));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        panel.add(createCard("👕 PRODUCTS", "#3498db", () -> tabs.setSelectedIndex(1)));
        panel.add(createCard("🧑 CUSTOMERS", "#2ecc71", () -> tabs.setSelectedIndex(2)));
        panel.add(createCard("🛒 ORDERS", "#e67e22", () -> tabs.setSelectedIndex(3)));

        return panel;
    }

    JPanel createCard(String title, String color, Runnable action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.decode(color));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel label = new JLabel(title, JLabel.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 22));

        card.add(label);
        card.setBorder(BorderFactory.createEmptyBorder(40, 20, 40, 20));

        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
            public void mouseEntered(MouseEvent e) {
                card.setBackground(Color.decode("#1abc9c"));
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.decode(color));
            }
        });

        return card;
    }

    // ================= PRODUCTS =================
    JPanel productPanel() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID","Name","Category","Price","Stock"},0);

        JTable table = new JTable(model) {
            public boolean isCellEditable(int r, int c) { return c != 0; }
        };
        styleTable(table);

        JTextField search = new JTextField(20);
        addSearch(search, table, model);

        JButton load = btn("Load", "#3498db");
        JButton add = btn("Add", "#2ecc71");
        JButton update = btn("Update", "#f39c12");
        JButton delete = btn("Delete", "#e74c3c");

        load.addActionListener(e -> loadData(model, "SELECT * FROM products"));

        add.addActionListener(e -> {
            try (Connection c = getConn()) {
                PreparedStatement ps = c.prepareStatement("INSERT INTO products VALUES (?,?,?,?,?)");
                ps.setString(1, JOptionPane.showInputDialog("ID"));
                ps.setString(2, JOptionPane.showInputDialog("Name"));
                ps.setString(3, JOptionPane.showInputDialog("Category"));
                ps.setInt(4, Integer.parseInt(JOptionPane.showInputDialog("Price")));
                ps.setInt(5, Integer.parseInt(JOptionPane.showInputDialog("Stock")));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(frame, "✅ Product Added!");
                load.doClick();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Error!");
            }
        });

        update.addActionListener(e -> updateRow(table, model,
                "UPDATE products SET name=?,category=?,price=?,stock=? WHERE product_id=?"));

        delete.addActionListener(e -> deleteRow(table, model,
                "DELETE FROM products WHERE product_id=?"));

        return createPanel(search, table, load, add, update, delete);
    }

    // ================= CUSTOMERS =================
    JPanel customerPanel() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID","Name","Phone"},0);

        JTable table = new JTable(model) {
            public boolean isCellEditable(int r, int c) { return c != 0; }
        };
        styleTable(table);

        JTextField search = new JTextField(20);
        addSearch(search, table, model);

        JButton load = btn("Load", "#3498db");
        JButton add = btn("Add", "#2ecc71");
        JButton update = btn("Update", "#f39c12");
        JButton delete = btn("Delete", "#e74c3c");

        load.addActionListener(e -> loadData(model, "SELECT * FROM customers"));

        add.addActionListener(e -> {
            try (Connection c = getConn()) {
                PreparedStatement ps = c.prepareStatement("INSERT INTO customers VALUES (?,?,?)");
                ps.setString(1, JOptionPane.showInputDialog("ID"));
                ps.setString(2, JOptionPane.showInputDialog("Name"));
                ps.setString(3, JOptionPane.showInputDialog("Phone"));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(frame, "✅ Customer Added!");
                load.doClick();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Error!");
            }
        });

        update.addActionListener(e -> updateRow(table, model,
                "UPDATE customers SET name=?,phone=? WHERE customer_id=?"));

        delete.addActionListener(e -> deleteRow(table, model,
                "DELETE FROM customers WHERE customer_id=?"));

        return createPanel(search, table, load, add, update, delete);
    }

    // ================= ORDERS =================
    JPanel orderPanel() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID","Customer","Product","Qty","Total"},0);

        JTable table = new JTable(model) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        styleTable(table);

        JTextField search = new JTextField(20);
        addSearch(search, table, model);

        JButton load = btn("Load", "#3498db");
        JButton add = btn("Add", "#2ecc71");
        JButton delete = btn("Delete", "#e74c3c");

        load.addActionListener(e -> loadData(model, "SELECT * FROM orders"));

        add.addActionListener(e -> {
            try (Connection c = getConn()) {
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO orders (customer_id,product_id,quantity,total_price,order_date) VALUES (?,?,?,?,CURDATE())");

                ps.setString(1, JOptionPane.showInputDialog("Customer ID"));
                ps.setString(2, JOptionPane.showInputDialog("Product ID"));
                ps.setInt(3, Integer.parseInt(JOptionPane.showInputDialog("Quantity")));
                ps.setInt(4, Integer.parseInt(JOptionPane.showInputDialog("Total Price")));

                ps.executeUpdate();
                JOptionPane.showMessageDialog(frame, "✅ Order Placed!");
                load.doClick();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Error!");
            }
        });

        delete.addActionListener(e -> deleteRow(table, model,
                "DELETE FROM orders WHERE order_id=?"));

        return createPanel(search, table, load, add, null, delete);
    }

    // ================= COMMON =================
    Connection getConn() throws Exception {
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    void loadData(DefaultTableModel model, String query) {
        model.setRowCount(0);
        try (Connection c = getConn(); Statement s = c.createStatement()) {
            ResultSet rs = s.executeQuery(query);
            int cols = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                Object[] row = new Object[cols];
                for (int i = 0; i < cols; i++)
                    row[i] = rs.getObject(i + 1);
                model.addRow(row);
            }
        } catch (Exception ex) {}
    }

    void updateRow(JTable table, DefaultTableModel model, String query) {
        int r = table.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(frame, "⚠️ Select row!");
            return;
        }

        int m = table.convertRowIndexToModel(r);

        try (Connection c = getConn()) {
            PreparedStatement ps = c.prepareStatement(query);

            for (int i = 1; i < model.getColumnCount(); i++)
                ps.setObject(i, model.getValueAt(m, i));

            ps.setObject(model.getColumnCount(), model.getValueAt(m, 0));
            ps.executeUpdate();

            JOptionPane.showMessageDialog(frame, "✅ Updated Successfully!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "❌ Update Failed!");
        }
    }

    void deleteRow(JTable table, DefaultTableModel model, String query) {
        int r = table.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(frame, "⚠️ Select row!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(frame, "Delete this record?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection c = getConn()) {
            PreparedStatement ps = c.prepareStatement(query);
            ps.setObject(1, model.getValueAt(table.convertRowIndexToModel(r), 0));
            ps.executeUpdate();

            JOptionPane.showMessageDialog(frame, "🗑️ Deleted Successfully!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "❌ Delete Failed!");
        }
    }

    JPanel createPanel(JTextField search, JTable table, JButton... btns) {
        JPanel top = new JPanel();
        top.add(new JLabel("Search: "));
        top.add(search);

        JPanel buttons = new JPanel();
        for (JButton b : btns) if (b != null) buttons.add(b);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    void addSearch(JTextField txt, JTable table, DefaultTableModel model) {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        txt.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) {}

            void filter() {
                sorter.setRowFilter(txt.getText().isEmpty() ? null :
                        RowFilter.regexFilter("(?i)" + txt.getText()));
            }
        });
    }

    JButton btn(String t, String c) {
        JButton b = new JButton(t);
        b.setBackground(Color.decode(c));
        b.setForeground(Color.WHITE);
        return b;
    }

    void styleTable(JTable t) {
        t.setRowHeight(30);
        t.getTableHeader().setBackground(Color.decode("#2c3e50"));
        t.getTableHeader().setForeground(Color.WHITE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TextileGUI::new);
    }
}