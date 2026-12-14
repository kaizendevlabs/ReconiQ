
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;

public class CompareTransactionsForm extends JFrame
{
    private JTextField poNumberField;
    private JTable comparisonTable;

    public CompareTransactionsForm()
    {
        setTitle("ReconiQ - Compare Transactions");
        setSize(850, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel();

        poNumberField = new JTextField(15);

        JButton compareButton = new JButton("Compare Transactions");

        topPanel.add(new JLabel("Enter PO Number:"));
        topPanel.add(poNumberField);
        topPanel.add(compareButton);

        comparisonTable = new JTable();

        String[] columns =
                {
                        "Field",
                        "Purchase Order",
                        "Supplier Invoice",
                        "Result"
                };

        DefaultTableModel model =
                new DefaultTableModel(columns, 0);

        comparisonTable.setModel(model);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(comparisonTable), BorderLayout.CENTER);

        compareButton.addActionListener(e -> compareTransactions());
    }

    private void compareTransactions()
    {
        String poNumber = poNumberField.getText().trim();

        if (poNumber.isEmpty())
        {
            JOptionPane.showMessageDialog(this,
                    "Please enter PO Number.");
            return;
        }

        String sql =
                "SELECT " +
                        "p.supplier_name AS po_supplier, " +
                        "i.supplier_name AS inv_supplier, " +
                        "p.item_name AS po_item, " +
                        "i.item_name AS inv_item, " +
                        "p.quantity AS po_quantity, " +
                        "i.quantity AS inv_quantity, " +
                        "p.unit_price AS po_price, " +
                        "i.unit_price AS inv_price, " +
                        "p.total_amount AS po_total, " +
                        "i.total_amount AS inv_total " +
                        "FROM purchase_orders p " +
                        "INNER JOIN supplier_invoices i " +
                        "ON p.po_number = i.po_number " +
                        "WHERE p.po_number = ?";

        try (Connection connection = DBConnection.getConnection())
        {
            if (connection == null)
            {
                JOptionPane.showMessageDialog(this,
                        "Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql))
            {
                statement.setString(1, poNumber);

                try (ResultSet result = statement.executeQuery())
                {
                    if (!result.next())
                    {
                        JOptionPane.showMessageDialog(this,
                                "No matching Purchase Order and Invoice found.");

                        return;
                    }

                    DefaultTableModel model =
                            (DefaultTableModel) comparisonTable.getModel();

                    model.setRowCount(0);

                    int mismatchCount = 0;

                    mismatchCount += addComparison(model,
                            "Supplier Name",
                            result.getString("po_supplier"),
                            result.getString("inv_supplier"));

                    mismatchCount += addComparison(model,
                            "Item Name",
                            result.getString("po_item"),
                            result.getString("inv_item"));

                    mismatchCount += addComparison(model,
                            "Quantity",
                            result.getInt("po_quantity"),
                            result.getInt("inv_quantity"));

                    mismatchCount += addComparison(model,
                            "Unit Price",
                            result.getBigDecimal("po_price"),
                            result.getBigDecimal("inv_price"));

                    mismatchCount += addComparison(model,
                            "Total Amount",
                            result.getBigDecimal("po_total"),
                            result.getBigDecimal("inv_total"));

                    if (mismatchCount == 0)
                    {
                        JOptionPane.showMessageDialog(this,
                                "All transactions match successfully!");
                    }
                    else
                    {
                        JOptionPane.showMessageDialog(this,
                                mismatchCount + " mismatch(es) found.");
                    }
                }
            }
        }
        catch (SQLException e)
        {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + e.getMessage());
        }
    }

    private int addComparison(
            DefaultTableModel model,
            String field,
            Object poValue,
            Object invoiceValue)
    {
        boolean match;

        if (poValue instanceof String &&
                invoiceValue instanceof String)
        {
            match = ((String) poValue).equalsIgnoreCase(
                    (String) invoiceValue);
        }
        else if (poValue instanceof BigDecimal &&
                invoiceValue instanceof BigDecimal)
        {
            match = ((BigDecimal) poValue).compareTo(
                    (BigDecimal) invoiceValue) == 0;
        }
        else
        {
            match = poValue.equals(invoiceValue);
        }

        String status = match ? "MATCH" : "MISMATCH";

        model.addRow(new Object[]
                {
                        field,
                        poValue,
                        invoiceValue,
                        status
                });

        return match ? 0 : 1;
    }
}
