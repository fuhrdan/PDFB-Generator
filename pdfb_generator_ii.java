// PdfBombGui.java
// build: javac PdfBombGui.java
// run:   java PdfBombGui

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Random;

public class PdfBombGui {

    static final int TYPE_OVERDRAW = 0;
    static final int TYPE_GRID     = 1;
    static final int TYPE_FRACTAL  = 2;

    static final String[] SIZE_NAMES = {
            "A4 (595 x 842)", "Letter (612 x 792)", "A0 (2384 x 3370)",
            "Poster (10000 x 10000)", "Huge (1e6 x 1e6)",
            "Absurd (1e8 x 1e8)", "Custom"
    };
    static final int[][] SIZE_DIMS = {
            {595, 842}, {612, 792}, {2384, 3370}, {10000, 10000},
            {1000000, 1000000}, {100000000, 100000000}, {0, 0}
    };

    static final String[] PRESET_NAMES = {
            "Custom", "Mild", "Moderate", "Nasty", "Watch the world burn"
    };
    static final String[] PRESET_NOTES = {
            "Manual control over every field.",
            "Opens in about a second. Use it to confirm the file is valid.",
            "A few seconds of fan noise. Roughly 17 million operations.",
            "Minutes and gigabytes of working set. Run it in a VM.",
            "Effectively never finishes. 12^22 operations across 10 pages."
    };

    private final JSpinner depthSpinner   = new JSpinner(new SpinnerNumberModel(14, 1, 40, 1));
    private final JSpinner branchSpinner  = new JSpinner(new SpinnerNumberModel(4, 1, 16, 1));
    private final JSpinner pagesSpinner   = new JSpinner(new SpinnerNumberModel(1, 1, 500, 1));
    private final JSpinner annotsSpinner  = new JSpinner(new SpinnerNumberModel(0, 0, 500000, 1000));
    private final JSpinner widthSpinner   = new JSpinner(new SpinnerNumberModel(595, 1, 2000000000, 100));
    private final JSpinner heightSpinner  = new JSpinner(new SpinnerNumberModel(842, 1, 2000000000, 100));
    private final JComboBox<String> sizeCombo = new JComboBox<>(SIZE_NAMES);
    private final JComboBox<String> typeCombo =
            new JComboBox<>(new String[]{"Overdraw (brutal)", "Tiled grid", "Fractal (visible)"});
    private final JComboBox<String> presetCombo = new JComboBox<>(PRESET_NAMES);
    private final JCheckBox groupCheck    = new JCheckBox("Transparency group per form", true);
    private final JTextField outField     = new JTextField("bomb.pdf", 28);
    private final JLabel presetNote       = new JLabel(PRESET_NOTES[0]);
    private final JLabel estimateLabel    = new JLabel(" ");
    private final JTextArea logArea       = new JTextArea(9, 56);
    private final JButton generateButton  = new JButton("Generate");

    private boolean applyingPreset = false;

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new PdfBombGui().buildUi());
    }

    private void buildUi() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(12, 12, 12, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.WEST;
        int row = 0;

        addRow(form, c, row++, "Preset:", presetCombo);
        presetNote.setFont(presetNote.getFont().deriveFont(java.awt.Font.ITALIC));
        presetNote.setForeground(new java.awt.Color(0x55, 0x55, 0x55));
        c.gridx = 1; c.gridy = row++; c.gridwidth = 1;
        form.add(presetNote, c);

        addRow(form, c, row++, "Nesting depth (L):", depthSpinner);
        addRow(form, c, row++, "Copies per level (B):", branchSpinner);
        addRow(form, c, row++, "Pages:", pagesSpinner);
        addRow(form, c, row++, "Annotations per page:", annotsSpinner);
        addRow(form, c, row++, "Page size:", sizeCombo);

        widthSpinner.setEnabled(false);
        heightSpinner.setEnabled(false);
        JPanel dims = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        dims.add(new JLabel("W:"));
        dims.add(widthSpinner);
        dims.add(new JLabel("H:"));
        dims.add(heightSpinner);
        addRow(form, c, row++, "Custom dims (pt):", dims);

        addRow(form, c, row++, "Bomb style:", typeCombo);
        addRow(form, c, row++, "", groupCheck);

        JPanel fileRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        fileRow.add(outField);
        JButton browse = new JButton("Browse...");
        browse.addActionListener(e -> chooseFile());
        fileRow.add(browse);
        addRow(form, c, row++, "Output file:", fileRow);

        c.gridx = 0; c.gridy = row++; c.gridwidth = 2;
        estimateLabel.setFont(estimateLabel.getFont().deriveFont(java.awt.Font.BOLD));
        form.add(estimateLabel, c);

        c.gridy = row++;
        form.add(generateButton, c);

        logArea.setEditable(false);
        logArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));

        JFrame frame = new JFrame("PDF