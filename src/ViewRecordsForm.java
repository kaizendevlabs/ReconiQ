
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ViewRecordsForm extends JFrame
{
    private JTable purchaseOrderTable;
    private JTable supplierInvoiceTable;

    public ViewRecordsForm()
    {
        setTitle("ReconiQ - View Records");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        purchaseOrderTable = new JTable();
        supplierInvoiceTable = new JTable();

        tabbedPane.addTab("Purchase Orders",
                new JScrollPane(purchaseOrderTable));

        tabbedPane.addTab("Supplier Invoices",
                new JScrollPane(supplierInvoiceTable));

        JButton refreshButton = new JButton("Refresh Records");

        refreshButton.addActionListener(e -> loadRecords());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshButton);

        add(tabbedPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        loadRecords();
    }

    private void loadRecords()
    {
        loadPurchaseOrders();
        loadSupplierInvoices();
    }

    private void loadPurchaseOrders()
    {
        String sql = "SELECT * FROM purchase_orders";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery())
        {
            DefaultTableModel model = new DefaultTableModel();

            model.addColumn("PO ID");
            model.addColumn("PO Number");
            model.addColumn("Supplier");
            model.addColumn("Item");
            model.addColumn("Quantity");
            model.addColumn("Unit Price");
            model.addColumn("Total Amount");
            model.addColumn("Order Date");

            while (result.next())
            {
                model.addRow(new Object[]
                        {
                                result.getInt("po_id"),
                                result.getString("po_number"),
                                result.getString("supplier_name"),
                                result.getString("item_name"),
                                result.getInt("quantity"),
                                result.getBigDecimal("unit_price"),
                                result.getBigDecimal("total_amount"),
                                result.getDate("order_date")
                        });
            }

            purchaseOrderTable.setModel(model);
        }
        catch (SQLException | NullPointerException e)
        {
            JOptionPane.showMessageDialog(this,
                    "Unable to load Purchase Orders: " + e.getMessage());
        }
    }

    private void loadSupplierInvoices()
    {
        String sql = "SELECT * FROM supplier_invoices";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery())
        {
            DefaultTableModel model = new DefaultTableModel();

            model.addColumn("Invoice ID");
            model.addColumn("Invoice Number");
            model.addColumn("PO Number");
            model.addColumn("Supplier");
            model.addColumn("Item");
            model.addColumn("Quantity");
            model.addColumn("Unit Price");
            model.addColumn("Total Amount");
            model.addColumn("Invoice Date");

            while (result.next())
            {
                model.addRow(new Object[]
                        {
                                result.getInt("invoice_id"),
                                result.getString("invoice_number"),
                                result.getString("po_number"),
                                result.getString("supplier_name"),
                                result.getString("item_name"),
                                result.getInt("quantity"),
                                result.getBigDecimal("unit_price"),
                                result.getBigDecimal("total_amount"),
                                result.getDate("invoice_date")
                        });
            }

            supplierInvoiceTable.setModel(model);
        }
        catch (SQLException | NullPointerException e)
        {
            JOptionPane.showMessageDialog(this,
                    "Unable to load Supplier Invoices: " + e.getMessage());
        }
    }
}
