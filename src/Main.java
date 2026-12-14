
import javax.swing.*;
import java.awt.*;

public class Main
{
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() ->
        {
            JFrame frame = new JFrame("ReconiQ - Transaction Reconciliation System");

            frame.setSize(500, 450);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);

            JLabel title = new JLabel("RECONIQ", SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 26));

            JLabel subtitle = new JLabel(
                    "Transaction Reconciliation & Verification System",
                    SwingConstants.CENTER
            );

            JPanel header = new JPanel(new GridLayout(2, 1, 5, 5));
            header.add(title);
            header.add(subtitle);

            JButton poButton = new JButton("Add Purchase Order");
            JButton invoiceButton = new JButton("Add Supplier Invoice");
            JButton recordsButton = new JButton("View Records");
            JButton compareButton = new JButton("Compare Transactions");
            JButton reportButton = new JButton("View Mismatch Report");

            Dimension buttonSize = new Dimension(260, 40);

            JButton[] buttons = {
                    poButton,
                    invoiceButton,
                    recordsButton,
                    compareButton,
                    reportButton
            };

            JPanel buttonPanel = new JPanel();
            buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
            buttonPanel.setBorder(
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
            );

            for (JButton button : buttons)
            {
                button.setPreferredSize(buttonSize);
                button.setMinimumSize(buttonSize);
                button.setMaximumSize(buttonSize);
                button.setAlignmentX(Component.CENTER_ALIGNMENT);

                buttonPanel.add(button);
                buttonPanel.add(Box.createVerticalStrut(12));
            }

            frame.setLayout(new BorderLayout(10, 10));
            frame.add(header, BorderLayout.NORTH);
            frame.add(buttonPanel, BorderLayout.CENTER);

            poButton.addActionListener(e ->
            {
                new PurchaseOrderForm().setVisible(true);
            });

            invoiceButton.addActionListener(e ->
            {
                new SupplierInvoiceForm().setVisible(true);
            });

            recordsButton.addActionListener(e ->
            {
                new ViewRecordsForm().setVisible(true);
            });

            compareButton.addActionListener(e ->
            {
                new CompareTransactionsForm().setVisible(true);
            });

            reportButton.addActionListener(e ->
            {
                JOptionPane.showMessageDialog(
                        frame,
                        "Run this command in VS Code Terminal:\n\npython mismatch_report.py",
                        "Python Mismatch Report",
                        JOptionPane.INFORMATION_MESSAGE
                );
            });

            frame.setVisible(true);
        });
    }
}
