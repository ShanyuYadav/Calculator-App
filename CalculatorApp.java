import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// We make our main class implement ActionListener
// This means it MUST have the "actionPerformed" method
public class CalculatorApp implements ActionListener {

    // --- Class-Level Variables ---
    // These need to be accessible by all methods
    JFrame frame;
    JTextField displayField;
    JPanel buttonPanel;

    // Buttons for numbers 0-9
    JButton[] numberButtons = new JButton[10];
    
    // Buttons for functions (+, -, *, /, C, =)
    JButton[] functionButtons = new JButton[6];
    JButton addButton, subButton, mulButton, divButton;
    JButton clrButton, equButton;

    Font buttonFont = new Font("Arial", Font.BOLD, 30);

    // Variables to hold calculator's state
    double num1 = 0;
    double num2 = 0;
    double result = 0;
    String operator = ""; // To store "+", "-", "*", "/"
    
    // This flag helps us know when to clear the display for a new number
    boolean startNewNumber = true; 

    // --- Constructor ---
    public CalculatorApp() {
        
        // 1. Setup the main window (Frame)
        frame = new JFrame("Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(420, 550);
        frame.setLayout(new BorderLayout());

        // 2. Setup the Display Field (TextField)
        displayField = new JTextField();
        displayField.setEditable(false);
        displayField.setFont(new Font("Arial", Font.BOLD, 40));
        displayField.setHorizontalAlignment(JTextField.RIGHT);
        displayField.setText("0");
        
        // 3. Setup the Function Buttons
        addButton = new JButton("+");
        subButton = new JButton("-");
        mulButton = new JButton("*");
        divButton = new JButton("/");
        clrButton = new JButton("C");
        equButton = new JButton("=");

        functionButtons[0] = addButton;
        functionButtons[1] = subButton;
        functionButtons[2] = mulButton;
        functionButtons[3] = divButton;
        functionButtons[4] = clrButton;
        functionButtons[5] = equButton;

        for (int i = 0; i < 6; i++) {
            functionButtons[i].setFont(buttonFont);
            functionButtons[i].setFocusable(false);
            functionButtons[i].addActionListener(this); // Add listener
        }

        // 4. Setup the Number Buttons
        for (int i = 0; i < 10; i++) {
            numberButtons[i] = new JButton(String.valueOf(i));
            numberButtons[i].setFont(buttonFont);
            numberButtons[i].setFocusable(false);
            numberButtons[i].addActionListener(this); // Add listener
        }

        // 5. Setup the Button Panel (Panel)
        buttonPanel = new JPanel();
        // 4x4 Grid for 1-9, C, 0, =
        // We'll add the operators in a separate panel later for a better look
        // For simplicity, let's use a 4x5 grid
        buttonPanel.setLayout(new GridLayout(5, 4, 10, 10)); // 5 rows, 4 cols, 10px h-gap, 10px v-gap
        buttonPanel.setBackground(Color.LIGHT_GRAY);

        // --- Add buttons to the panel in order ---
        // Row 1
        buttonPanel.add(numberButtons[1]);
        buttonPanel.add(numberButtons[2]);
        buttonPanel.add(numberButtons[3]);
        buttonPanel.add(addButton);
        // Row 2
        buttonPanel.add(numberButtons[4]);
        buttonPanel.add(numberButtons[5]);
        buttonPanel.add(numberButtons[6]);
        buttonPanel.add(subButton);
        // Row 3
        buttonPanel.add(numberButtons[7]);
        buttonPanel.add(numberButtons[8]);
        buttonPanel.add(numberButtons[9]);
        buttonPanel.add(mulButton);
        // Row 4
        buttonPanel.add(clrButton);
        buttonPanel.add(numberButtons[0]);
        buttonPanel.add(equButton);
        buttonPanel.add(divButton);
        
        // Note: This layout is simple. A real calculator has a different layout.
        // We are missing the decimal point "." - you can add it as a challenge!

        // 6. Add components to the frame
        frame.add(displayField, BorderLayout.NORTH);
        frame.add(buttonPanel, BorderLayout.CENTER);
        
        // 7. Make the frame visible
        frame.setVisible(true);
    }

    // --- Main Method ---
    public static void main(String[] args) {
        // Run the GUI code on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new CalculatorApp();
            }
        });
    }

    // --- Action Performed Method ---
    // This is the "brain" of the calculator.
    // It's called EVERY time any button is clicked.
    @Override
    public void actionPerformed(ActionEvent e) {
        
        // Get the text from the button that was clicked
        String command = e.getActionCommand();

        // --- Check if it's a Number Button ---
        for (int i = 0; i < 10; i++) {
            if (command.equals(String.valueOf(i))) {
                if (startNewNumber) {
                    displayField.setText(command);
                    startNewNumber = false;
                } else {
                    displayField.setText(displayField.getText() + command);
                }
                return; // Exit the method
            }
        }

        // --- Check if it's the "C" (Clear) Button ---
        if (command.equals("C")) {
            displayField.setText("0");
            num1 = 0;
            operator = "";
            startNewNumber = true;
            return; // Exit the method
        }

        // --- Check if it's an Operator Button (+, -, *, /) ---
        if (command.equals("+") || command.equals("-") || command.equals("*") || command.equals("/")) {
            // Perform the previous calculation if one is pending
            performCalculation();
            
            // Store the current display value as num1
            num1 = Double.parseDouble(displayField.getText());
            // Store the operator
            operator = command;
            // Set flag to start a new number
            startNewNumber = true;
            return; // Exit the method
        }

        // --- Check if it's the "=" (Equals) Button ---
        if (command.equals("=")) {
            // Perform the final calculation
            performCalculation();
            // Reset the operator
            operator = "";
            // Set flag to start a new number
            startNewNumber = true;
            return; // Exit the method
        }
    }

    // --- Helper Method for Calculations ---
    private void performCalculation() {
        // If there's no operator, there's nothing to calculate
        if (operator.isEmpty()) {
            return;
        }

        // Get the second number from the display
        num2 = Double.parseDouble(displayField.getText());

        // Perform calculation based on the stored operator
        switch (operator) {
            case "+":
                result = num1 + num2;
                break;
            case "-":
                result = num1 - num2;
                break;
            case "*":
                result = num1 * num2;
                break;
            case "/":
                if (num2 == 0) {
                    displayField.setText("Error: Div by 0");
                    num1 = 0;
                    operator = "";
                    startNewNumber = true;
                    return;
                }
                result = num1 / num2;
                break;
        }

        // Display the result
        // We check if it's a whole number or a decimal
        if (result == (long) result) {
            displayField.setText(String.format("%d", (long) result));
        } else {
            displayField.setText(String.format("%s", result));
        }
        
        // Store the result as num1 for chained operations (e.g., 5 + 2 = 7, then + 3)
        num1 = result;
    }
}
