package view;

import javax.swing.JFrame;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;

public class Window extends JFrame {

    private final Panel panel;
    private final ControlPanel controlPanel;

    public Window(int width, int height) {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("PGRF1 – Úloha 3: Transformace a zobrazení drátového modelu");
        setResizable(false);
        setLayout(new BorderLayout());

        panel = new Panel(width, height);
        controlPanel = new ControlPanel();
        add(panel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.EAST);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        panel.setFocusable(true);
        panel.requestFocusInWindow();
    }

    public Panel getPanel() {
        return panel;
    }

    public ControlPanel getControlPanel() {
        return controlPanel;
    }
}
