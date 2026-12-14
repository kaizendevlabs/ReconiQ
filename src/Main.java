import javax.swing.SwingUtilities;

public class Main
{
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() ->
        {
            PurchaseOrderForm form = new PurchaseOrderForm();
            form.setVisible(true);
        });
    }
}