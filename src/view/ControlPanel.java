package view;

import model.solids.CubicCurve;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import java.awt.Dimension;
import java.awt.Font;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class ControlPanel extends JPanel {

    private final JLabel statusLabel = new JLabel(" ");
    private final JSlider precisionSlider = new JSlider(4, 100, 32);
    private final JSlider surfaceSlider = new JSlider(6, 40, 16);
    private final JComboBox<CubicCurve.Type> cubicTypeBox =
            new JComboBox<>(CubicCurve.Type.values());
    private final JToggleButton animationToggle = new JToggleButton("Animace");
    private final JToggleButton projectionToggle = new JToggleButton("Perspektiva", true);
    private final JToggleButton localToggle = new JToggleButton("Lokální", true);

    private boolean suppressCallbacks;

    public ControlPanel() {
        setPreferredSize(new Dimension(280, 700));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel title = new JLabel("Ovládací panel");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));
        title.setAlignmentX(LEFT_ALIGNMENT);
        add(title);
        add(Box.createVerticalStrut(8));

        statusLabel.setAlignmentX(LEFT_ALIGNMENT);
        statusLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        add(statusLabel);
        add(Box.createVerticalStrut(10));

        addSection("Kubika");
        cubicTypeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        cubicTypeBox.setAlignmentX(LEFT_ALIGNMENT);
        add(cubicTypeBox);

        precisionSlider.setMajorTickSpacing(16);
        precisionSlider.setPaintTicks(true);
        precisionSlider.setAlignmentX(LEFT_ALIGNMENT);
        add(labeled("Přesnost křivky", precisionSlider));

        add(Box.createVerticalStrut(8));
        addSection("Helikoid");
        surfaceSlider.setMajorTickSpacing(8);
        surfaceSlider.setPaintTicks(true);
        surfaceSlider.setAlignmentX(LEFT_ALIGNMENT);
        add(labeled("Rozlišení plochy", surfaceSlider));

        add(Box.createVerticalStrut(8));
        addSection("Stav");
        projectionToggle.setAlignmentX(LEFT_ALIGNMENT);
        localToggle.setAlignmentX(LEFT_ALIGNMENT);
        animationToggle.setAlignmentX(LEFT_ALIGNMENT);
        projectionToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        localToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        animationToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        add(projectionToggle);
        add(Box.createVerticalStrut(4));
        add(localToggle);
        add(Box.createVerticalStrut(4));
        add(animationToggle);

        add(Box.createVerticalStrut(10));
        addSection("Klávesy");
        JTextArea keys = new JTextArea("""
                WSAD pohyb kamery
                QE natočení
                SHIFT / CTRL výška
                LMB rozhlížení / výběr
                P projekce
                T/R/G transformace
                L lokální/globální
                1-6 výběr tělesa
                C typ kubiky
                +/- přesnost
                SPACE animace
                """);
        keys.setEditable(false);
        keys.setOpaque(false);
        keys.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        keys.setAlignmentX(LEFT_ALIGNMENT);
        JScrollPane scroll = new JScrollPane(keys);
        scroll.setAlignmentX(LEFT_ALIGNMENT);
        scroll.setPreferredSize(new Dimension(260, 220));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        add(scroll);

        add(Box.createVerticalGlue());
    }

    private void addSection(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        label.setAlignmentX(LEFT_ALIGNMENT);
        add(label);
        add(Box.createVerticalStrut(4));
    }

    private JPanel labeled(String text, JSlider slider) {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setAlignmentX(LEFT_ALIGNMENT);
        JLabel label = new JLabel(text);
        label.setAlignmentX(LEFT_ALIGNMENT);
        slider.setAlignmentX(LEFT_ALIGNMENT);
        wrap.add(label);
        wrap.add(slider);
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        return wrap;
    }

    public void setStatus(String text) {
        statusLabel.setText("<html>" + text.replace("\n", "<br>") + "</html>");
    }

    public void syncPrecision(int value) {
        suppressCallbacks = true;
        precisionSlider.setValue(value);
        suppressCallbacks = false;
    }

    public void syncSurface(int value) {
        suppressCallbacks = true;
        surfaceSlider.setValue(value);
        suppressCallbacks = false;
    }

    public void syncCubicType(CubicCurve.Type type) {
        suppressCallbacks = true;
        cubicTypeBox.setSelectedItem(type);
        suppressCallbacks = false;
    }

    public void syncAnimation(boolean on) {
        suppressCallbacks = true;
        animationToggle.setSelected(on);
        suppressCallbacks = false;
    }

    public void syncProjection(boolean perspective) {
        suppressCallbacks = true;
        projectionToggle.setSelected(perspective);
        projectionToggle.setText(perspective ? "Perspektiva" : "Pravoúhlá");
        suppressCallbacks = false;
    }

    public void syncLocal(boolean local) {
        suppressCallbacks = true;
        localToggle.setSelected(local);
        localToggle.setText(local ? "Lokální" : "Globální");
        suppressCallbacks = false;
    }

    public void onPrecisionChanged(IntConsumer consumer) {
        precisionSlider.addChangeListener(e -> {
            if (!suppressCallbacks && !precisionSlider.getValueIsAdjusting()) {
                consumer.accept(precisionSlider.getValue());
            }
        });
    }

    public void onSurfaceChanged(IntConsumer consumer) {
        surfaceSlider.addChangeListener(e -> {
            if (!suppressCallbacks && !surfaceSlider.getValueIsAdjusting()) {
                consumer.accept(surfaceSlider.getValue());
            }
        });
    }

    public void onCubicTypeChanged(Consumer<CubicCurve.Type> consumer) {
        cubicTypeBox.addActionListener(e -> {
            if (!suppressCallbacks) {
                consumer.accept((CubicCurve.Type) cubicTypeBox.getSelectedItem());
            }
        });
    }

    public void onAnimationToggled(Consumer<Boolean> consumer) {
        animationToggle.addActionListener(e -> {
            if (!suppressCallbacks) {
                consumer.accept(animationToggle.isSelected());
            }
        });
    }

    public void onProjectionToggled(Consumer<Boolean> consumer) {
        projectionToggle.addActionListener(e -> {
            if (!suppressCallbacks) {
                consumer.accept(projectionToggle.isSelected());
            }
        });
    }

    public void onLocalToggled(Consumer<Boolean> consumer) {
        localToggle.addActionListener(e -> {
            if (!suppressCallbacks) {
                consumer.accept(localToggle.isSelected());
            }
        });
    }

    public void addFocusReturn(Runnable focusCanvas) {
        cubicTypeBox.addActionListener(e -> focusCanvas.run());
        precisionSlider.addChangeListener(e -> focusCanvas.run());
        surfaceSlider.addChangeListener(e -> focusCanvas.run());
        animationToggle.addActionListener(e -> focusCanvas.run());
        projectionToggle.addActionListener(e -> focusCanvas.run());
        localToggle.addActionListener(e -> focusCanvas.run());
    }
}
