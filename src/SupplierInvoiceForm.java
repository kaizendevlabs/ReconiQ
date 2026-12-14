
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class SupplierInvoiceForm extends JFrame
{
    private JTextField invoiceNumberField;
    private JTextField poNumberField;
    private JTextField supplierNameField;
    private JTextField itemNameField;
    private JTextField quantityField;
    private JTextField unitPriceField;
    private JTextField invoiceDateField;
    private JLabel totalAmountLabel;

    public SupplierInvoiceForm()
    {
        setTitle("ReconiQ - Add Supplier Invoice");
        setSize(520, 480);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        invoiceNumberField = new JTextField();
        poNumberField = new JTextField();
        supplierNameField = new JTextField();
        itemNameField = new JTextField();
        quantityField = new JTextField();
        unitPriceField = new JTextField();
        invoiceDateField = new JTextField(LocalDate.now().toString());

        totalAmountLabel = new JLabel("0.00");

        JButton calculateButton = new JButton("Calculate Total");
        JButton saveButton = new JButton("Save Supplier Invoice");

        panel.add(new JLabel("Invoice Number:"));
        panel.add(invoiceNumberField);

        panel.add(new JLabel("PO Number:"));
        panel.add(poNumberField);

        panel.add(new JLabel("Supplier Name:"));
        panel.add(supplierNameField);

        panel.add(new JLabel("Item Name:"));
        panel.add(itemNameField);

        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);

        panel.add(new JLabel("Unit Price:"));
        panel.add(unitPriceField);

        panel.add(new JLabel("Invoice Date (YYYY-MM-DD):"));
        panel.add(invoiceDateField);

        panel.add(new JLabel("Total Amount:"));
        panel.add(totalAmountLabel);

        panel.add(calculateButton);
        panel.add(saveButton);

        add(panel);

        calculateButton.addActionListener(e -> calculateTotal());
        saveButton.addActionListener(e -> saveInvoice());
    }

    private BigDecimal getTotalAmount()
    {
        int quantity = Integer.parseInt(quantityField.getText().trim());
        BigDecimal unitPrice =
                new BigDecimal(unitPriceField.getText().trim());

        if (quantity <= 0 ||
                unitPrice.compareTo(BigDecimal.ZERO) <= 0)
        {
            throw new IllegalArgumentException(
                    "Quantity and Unit Price must be greater than zero."
            );
        }

        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    private void calculateTotal()
    {
        try
        {
            BigDecimal total = getTotalAmount();
            totalAmountLabel.setText(total.toPlainString());
        }
        catch (IllegalArgumentException e)
        {
            JOptionPane.showMessageDialog(this,
                    "Enter valid Quantity and Unit Price.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveInvoice()
    {
        String invoiceNumber = invoiceNumberField.getText().trim();
        String poNumber = poNumberField.getText().trim();
        String supplierName = supplierNameField.getText().trim();
        String itemName = itemNameField.getText().trim();
        String invoiceDate = invoiceDateField.getText().trim();

        if (invoiceNumber.isEmpty() || poNumber.isEmpty()
                || supplierName.isEmpty() || itemName.isEmpty()
                || quantityField.getText().trim().isEmpty()
                || unitPriceField.getText().trim().isEmpty()
                || invoiceDate.isEmpty())
        {
            JOptionPane.showMessageDialog(this,
                    "Please fill all fields.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try
        {
            int quantity =
                    Integer.parseInt(quantityField.getText().trim());

            BigDecimal unitPrice =
                    new BigDecimal(unitPriceField.getText().trim());

            BigDecimal totalAmount = getTotalAmount();

            if (quantity <= 0 ||
                    unitPrice.compareTo(BigDecimal.ZERO) <= 0)
            {
                throw new IllegalArgumentException(
                        "Quantity and Unit Price must be greater than zero."
                );
            }

            LocalDate.parse(invoiceDate);

            try (Connection connection = DBConnection.getConnection())
            {
                if (connection == null)
                {
                    JOptionPane.showMessageDialog(this,
                            "Database connection failed.");
                    return;
                }

                String checkSql =
                        "SELECT supplier_name, item_name, quantity, unit_price " +
                                "FROM purchase_orders WHERE po_number = ?";

                try (PreparedStatement checkStatement =
                             connection.prepareStatement(checkSql))
                {
                    checkStatement.setString(1, poNumber);

                    try (ResultSet result =
                                 checkStatement.executeQuery())
                    {
                        if (!result.next())
                        {
                            JOptionPane.showMessageDialog(this,
                                    "Purchase Order not found.");
                            return;
                        }

                        String poSupplier = result.getString("supplier_name");
                        String poItem = result.getString("item_name");

                        if (!poSupplier.equalsIgnoreCase(supplierName)
                                || !poItem.equalsIgnoreCase(itemName))
                        {
                            JOptionPane.showMessageDialog(this,
                                    "Supplier Name or Item Name does not match the Purchase Order.");
                            return;
                        }
                    }
                }

                String insertSql =
                        "INSERT INTO supplier_invoices " +
                                "(invoice_number, po_number, supplier_name, item_name, " +
                                "quantity, unit_price, total_amount, invoice_date) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

                try (PreparedStatement statement =
                             connection.prepareStatement(insertSql))
                {
                    statement.setString(1, invoiceNumber);
                    statement.setString(2, poNumber);
                    statement.setString(3, supplierName);
                    statement.setString(4, itemName);
                    statement.setInt(5, quantity);
                    statement.setBigDecimal(6, unitPrice);
                    statement.setBigDecimal(7, totalAmount);
                    statement.setDate(8,
                            java.sql.Date.valueOf(invoiceDate));

                    statement.executeUpdate();

                    JOptionPane.showMessageDialog(this,
                            "Supplier Invoice saved successfully!");

                    clearFields();
                }
            }
        }
        catch (NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this,
                    "Quantity and Unit Price must be valid numbers.");
        }
        catch (DateTimeParseException e)
        {
            JOptionPane.showMessageDialog(this,
                    "Enter date in YYYY-MM-DD format.");
        }
        catch (IllegalArgumentException e)
        {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
        catch (SQLException e)
        {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + e.getMessage());
        }
    }

    private void clearFields()
    {
        invoiceNumberField.setText("");
        poNumberField.setText("");
        supplierNameField.setText("");
        itemNameField.setText("");
        quantityField.setText("");
        unitPriceField.setText("");
        invoiceDateField.setText(LocalDate.now().toString());
        totalAmountLabel.setText("0.00");
    }
}
