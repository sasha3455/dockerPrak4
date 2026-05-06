import javax.swing.*;
import java.awt.*;

public class SwingCalc extends JFrame {
    private final JTextField a = new JTextField();
    private final JTextField b = new JTextField();
    private final JLabel result = new JLabel("Результат: ");

    public SwingCalc() {
        setTitle("calc.jar - Simple Swing Calculator");
        setSize(380, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(5, 2, 8, 8));

        add(new JLabel("Число A:"));
        add(a);
        add(new JLabel("Число B:"));
        add(b);

        JButton addBtn = new JButton("A + B");
        JButton subBtn = new JButton("A - B");
        JButton mulBtn = new JButton("A * B");
        JButton divBtn = new JButton("A / B");

        addBtn.addActionListener(e -> calc('+'));
        subBtn.addActionListener(e -> calc('-'));
        mulBtn.addActionListener(e -> calc('*'));
        divBtn.addActionListener(e -> calc('/'));

        add(addBtn);
        add(subBtn);
        add(mulBtn);
        add(divBtn);
        add(result);

        setLocationRelativeTo(null);
    }

    private void calc(char op) {
        try {
            double x = Double.parseDouble(a.getText().trim());
            double y = Double.parseDouble(b.getText().trim());
            double r;
            switch (op) {
                case '+': r = x + y; break;
                case '-': r = x - y; break;
                case '*': r = x * y; break;
                case '/':
                    if (y == 0) {
                        result.setText("Результат: деление на 0");
                        return;
                    }
                    r = x / y;
                    break;
                default:
                    return;
            }
            result.setText("Результат: " + r);
        } catch (NumberFormatException ex) {
            result.setText("Результат: введите числа");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SwingCalc().setVisible(true));
    }
}
