import javax.swing.SwingUtilities;

public class Main
{
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() ->
        {
            SupplierInvoiceForm form = new SupplierInvoiceForm();
            form.setVisible(true);
        });
    }
}