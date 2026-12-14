
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class PurchaseOrderForm extends JFrame
{
    private JTextField poNumberField;
    private JTextField supplierNameField;
    private JTextField itemNameField;
    private JTextField quantityField;
    private JTextField unitPriceField;
    private JTextField orderDateField;
    private JLabel totalAmountLabel;

    public PurchaseOrderForm()
    {
        setTitle("ReconiQ - Add Purchase Order");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        poNumberField = new JTextField();
        supplierNameField = new JTextField();
        itemNameField = new JTextField();
        quantityField = new JTextField();
        unitPriceField = new JTextField();
        orderDateField = new JTextField(LocalDate.now().toString());

        totalAmountLabel = new JLabel("0.00");

        JButton calculateButton = new JButton("Calculate Total");
        JButton saveButton = new JButton("Save Purchase Order");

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

        panel.add(new JLabel("Order Date (YYYY-MM-DD):"));
        panel.add(orderDateField);

        panel.add(new JLabel("Total Amount:"));
        panel.add(totalAmountLabel);

        panel.add(calculateButton);
        panel.add(saveButton);

        add(panel);

        calculateButton.addActionListener(e -> calculateTotal());
        saveButton.addActionListener(e -> savePurchaseOrder());
    }

    private BigDecimal getTotalAmount()
    {
        int quantity = Integer.parseInt(quantityField.getText().trim());
        BigDecimal unitPrice = new BigDecimal(unitPriceField.getText().trim());

        if (quantity <= 0 || unitPrice.compareTo(BigDecimal.ZERO) <= 0)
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

    private void savePurchaseOrder()
    {
        String poNumber = poNumberField.getText().trim();
        String supplierName = supplierNameField.getText().trim();
        String itemName = itemNameField.getText().trim();
        String orderDate = orderDateField.getText().trim();

        if (poNumber.isEmpty() || supplierName.isEmpty()
                || itemName.isEmpty() || orderDate.isEmpty()
                || quantityField.getText().trim().isEmpty()
                || unitPriceField.getText().trim().isEmpty())
        {
            JOptionPane.showMessageDialog(this,
                    "Please fill all fields.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try
        {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            BigDecimal unitPrice = new BigDecimal(unitPriceField.getText().trim());
            BigDecimal totalAmount = getTotalAmount();

            if (quantity <= 0 || unitPrice.compareTo(BigDecimal.ZERO) <= 0)
            {
                throw new IllegalArgumentException(
                        "Quantity and Unit Price must be greater than zero."
                );
            }

            LocalDate.parse(orderDate);

            String sql = "INSERT INTO purchase_orders " +
                    "(po_number, supplier_name, item_name, quantity, " +
                    "unit_price, total_amount, order_date) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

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
                    statement.setString(2, supplierName);
                    statement.setString(3, itemName);
                    statement.setInt(4, quantity);
                    statement.setBigDecimal(5, unitPrice);
                    statement.setBigDecimal(6, totalAmount);
                    statement.setDate(7,
                            java.sql.Date.valueOf(orderDate));

                    statement.executeUpdate();

                    JOptionPane.showMessageDialog(this,
                            "Purchase Order saved successfully!");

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
        poNumberField.setText("");
        supplierNameField.setText("");
        itemNameField.setText("");
        quantityField.setText("");
        unitPriceField.setText("");
        orderDateField.setText(LocalDate.now().toString());
        totalAmountLabel.setText("0.00");
    }
}
