
import javax.swing.SwingUtilities;

public class Main
{
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() ->
        {
            CompareTransactionsForm form =
                    new CompareTransactionsForm();

            form.setVisible(true);
        });
    }
}
