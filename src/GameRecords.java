import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class GameRecords {

    private static final String DB_FILE = "game_records.txt";
    private static String currentPlayer = "Player";
    private static final int[] sessionScores = new int[5]; // index 0 = L1 ... 4 = L5

    private static final Color BG = new Color(11, 26, 16);
    private static final Color GOLD = new Color(242, 182, 50);
    private static final Color GOLD_DARK = new Color(184, 133, 26);
    private static final Color CREAM = new Color(244, 235, 208);
    private static final Color EDGE = new Color(36, 70, 46);

    // medal colors for the top 3
    private static final Color MEDAL_GOLD = new Color(255, 215, 100);
    private static final Color MEDAL_SILVER = new Color(210, 215, 225);
    private static final Color MEDAL_BRONZE = new Color(205, 127, 50);

    private static final String FONT = "Courier New";

    // ------------------------------------------------------------------ data

    /** Starts a fresh run for the given player name. */
    public static void startNewSession(String name) {
        String clean = (name == null || name.trim().isEmpty()) ? "Player" : name.trim().replace("|", "");
        currentPlayer = clean;
        Arrays.fill(sessionScores, 0);
    }

    /** Records the ending score of a cleared level (1..5). */
    public static void recordLevelScore(int level, int score) {
        if (level >= 1 && level <= 5) {
            sessionScores[level - 1] = score;
        }
    }

    /** Saves the completed 5-level run to game_records.txt. */
    public static void saveCompletedRun() {
        int total = 0;
        for (int s : sessionScores) total += s;

        String line = String.format("%d|%d|%d|%d|%d|%d|%s",
            sessionScores[0], sessionScores[1], sessionScores[2],
            sessionScores[3], sessionScores[4], total, currentPlayer);

        try {
            Files.writeString(
                Path.of(DB_FILE),
                line + System.lineSeparator(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.err.println("Failed to save record: " + e.getMessage());
        }
    }

    /** Reads all saved records from game_records.txt, sorted highest total first. */
    private static List<String[]> loadAllRecords() {
        List<String[]> rows = new ArrayList<>();
        Path path = Path.of(DB_FILE);
        if (!Files.exists(path)) return rows;

        try {
            for (String raw : Files.readAllLines(path)) {
                if (raw.isBlank()) continue;
                String[] parts = raw.split("\\|", 7);
                if (parts.length == 7) {
                    rows.add(parts);
                }
            }
            rows.sort((a, b) -> Integer.compare(parseIntSafe(b[5]), parseIntSafe(a[5])));
        } catch (IOException e) {
            System.err.println("Failed to load records: " + e.getMessage());
        }
        return rows;
    }

    private static int parseIntSafe(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    // ------------------------------------------------------------------ name prompt

    /** Pops up a styled modal dialog after clicking Start so the player can enter their name. */
    public static String promptPlayerName(Component parent) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Enter Name", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        JPanel root = new GameBackground(new BorderLayout(0, 20), 1);
        root.setBorder(BorderFactory.createEmptyBorder(34, 48, 30, 48));

        JLabel heading = new JLabel("ENTER YOUR NAME", SwingConstants.CENTER);
        heading.setFont(new Font(FONT, Font.BOLD, 32));
        heading.setForeground(GOLD);

        JTextField nameField = new JTextField(16);
        nameField.setFont(new Font(FONT, Font.BOLD, 26));
        nameField.setForeground(CREAM);
        nameField.setBackground(new Color(5, 12, 8));
        nameField.setCaretColor(GOLD);
        nameField.setHorizontalAlignment(JTextField.CENTER);
        nameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(GOLD, 3),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        final String[] result = {null};

        JButton confirm = createDialogButton("Begin Quest", true);
        confirm.setPreferredSize(new Dimension(210, 54));
        confirm.addActionListener(e -> {
            String typed = nameField.getText().trim();
            result[0] = typed.isEmpty() ? "Player" : typed;
            dialog.dispose();
        });

        JButton cancel = createDialogButton("Cancel", false);
        cancel.setPreferredSize(new Dimension(150, 54));
        cancel.addActionListener(e -> {
            result[0] = null;
            dialog.dispose();
        });

        nameField.addActionListener(e -> confirm.doClick());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btnRow.setOpaque(false);
        btnRow.add(confirm);
        btnRow.add(cancel);

        root.add(heading, BorderLayout.NORTH);
        root.add(nameField, BorderLayout.CENTER);
        root.add(btnRow, BorderLayout.SOUTH);

        javax.swing.Timer anim = new javax.swing.Timer(70, e -> root.repaint());
        anim.start();
        dialog.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { anim.stop(); }
        });

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setSize(Math.max(dialog.getWidth(), 560), dialog.getHeight());
        dialog.setLocationRelativeTo(owner);
        SwingUtilities.invokeLater(nameField::requestFocusInWindow);
        dialog.setVisible(true);

        return result[0];
    }

    // ------------------------------------------------------------------ Hall of Records

    // column widths: rank, player, L1..L5, total
    private static final int[] COLS = {80, 230, 66, 66, 66, 66, 66, 110};
    private static final int ROW_W = 80 + 230 + 66 * 5 + 110; // 750
    private static final int ROW_H = 42;

    /** Shows the leaderboard of all saved records (Hall of Records). */
    public static void showSummaryDialog(Window owner) {
        JDialog dialog = new JDialog(owner, "Hall of Records", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        JPanel root = new GameBackground(new BorderLayout(0, 14), 5);
        root.setBorder(BorderFactory.createEmptyBorder(30, 40, 26, 40));

        List<String[]> records = loadAllRecords();

        // find the run that was just played (same name and same total) so it can be highlighted
        int myTotal = 0;
        for (int s : sessionScores) myTotal += s;
        int highlight = -1;
        if (myTotal > 0) {
            for (int i = 0; i < records.size(); i++) {
                if (records.get(i)[6].equals(currentPlayer) && parseIntSafe(records.get(i)[5]) == myTotal) {
                    highlight = i;
                    break;
                }
            }
        }

        // ---- title
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        TitleBar title = new TitleBar("HALL OF RECORDS");
        JLabel sub = new JLabel("Top adventurers of MathEMazing", SwingConstants.CENTER);
        sub.setFont(new Font(FONT, Font.PLAIN, 17));
        sub.setForeground(CREAM);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(title);
        top.add(sub);

        // ---- table
        JPanel table = new JPanel();
        table.setOpaque(false);
        table.setLayout(new BoxLayout(table, BoxLayout.Y_AXIS));

        table.add(new RecordRow(
            new String[] {"RANK", "PLAYER", "LVL 1", "LVL 2", "LVL 3", "LVL 4", "LVL 5", "TOTAL"},
            GOLD, new Color(0, 0, 0, 200), null, true));
        table.add(Box.createVerticalStrut(6));

        if (records.isEmpty()) {
            JPanel empty = new JPanel(new GridLayout(2, 1));
            empty.setOpaque(false);
            empty.setPreferredSize(new Dimension(ROW_W, 120));
            empty.setMaximumSize(new Dimension(ROW_W, 120));
            JLabel l1 = new JLabel("NO COMPLETED RUNS YET", SwingConstants.CENTER);
            l1.setFont(new Font(FONT, Font.BOLD, 22));
            l1.setForeground(CREAM);
            JLabel l2 = new JLabel("Clear all 5 levels to enter the Hall.", SwingConstants.CENTER);
            l2.setFont(new Font(FONT, Font.PLAIN, 16));
            l2.setForeground(GOLD);
            empty.add(l1);
            empty.add(l2);
            table.add(empty);
        } else {
            for (int i = 0; i < records.size(); i++) {
                String[] r = records.get(i);
                Color rankColor = i == 0 ? MEDAL_GOLD : i == 1 ? MEDAL_SILVER : i == 2 ? MEDAL_BRONZE : CREAM;
                Color fill = (i % 2 == 0) ? new Color(0, 0, 0, 150) : new Color(20, 20, 50, 150);
                String name = r[6].length() > 14 ? r[6].substring(0, 13) + "." : r[6];
                if (i == highlight) name = name + " (YOU)";
                table.add(new RecordRow(
                    new String[] {ordinal(i + 1), name, r[0], r[1], r[2], r[3], r[4], r[5]},
                    rankColor, fill, i == highlight ? GOLD : null, false));
                table.add(Box.createVerticalStrut(4));
            }
        }

        JPanel view = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        view.setOpaque(false);
        view.add(table);

        JScrollPane scroll = new JScrollPane(view,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setPreferredSize(new Dimension(ROW_W + 30, 360));

        // ---- footer
        int best = records.isEmpty() ? 0 : parseIntSafe(records.get(0)[5]);
        JLabel stats = new JLabel("RUNS: " + records.size() + "     BEST: " + best, SwingConstants.CENTER);
        stats.setFont(new Font(FONT, Font.BOLD, 16));
        stats.setForeground(GOLD);

        JButton closeBtn = createDialogButton("Continue", true);
        closeBtn.setPreferredSize(new Dimension(230, 56));
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnRow.setOpaque(false);
        btnRow.add(closeBtn);

        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setOpaque(false);
        south.add(stats, BorderLayout.NORTH);
        south.add(btnRow, BorderLayout.SOUTH);

        root.add(top, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close");
        root.getActionMap().put("close", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { dialog.dispose(); }
        });

        javax.swing.Timer anim = new javax.swing.Timer(70, e -> root.repaint());
        anim.start();
        dialog.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { anim.stop(); }
        });

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private static String ordinal(int n) {
        int mod100 = n % 100;
        if (mod100 >= 11 && mod100 <= 13) return n + "TH";
        switch (n % 10) {
            case 1: return n + "ST";
            case 2: return n + "ND";
            case 3: return n + "RD";
            default: return n + "TH";
        }
    }

    // ------------------------------------------------------------------ UI pieces

    /** Panel with the animated pixel background and frame from GameTheme. */
    private static class GameBackground extends JPanel {
        private final int level;

        GameBackground(LayoutManager layout, int level) {
            super(layout);
            this.level = level;
            setBackground(Color.BLACK);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            GameTheme.drawBackground((Graphics2D) g, getWidth(), getHeight(), level);
        }
    }

    /** Big gold title with a shadow and a dashed underline. */
    private static class TitleBar extends JComponent {
        private final String text;

        TitleBar(String text) {
            this.text = text;
            setPreferredSize(new Dimension(100, 76));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int size = 46;
            FontMetrics fm;
            while (true) {
                g2.setFont(new Font(FONT, Font.BOLD, size));
                fm = g2.getFontMetrics();
                if (fm.stringWidth(text) <= getWidth() - 10 || size <= 20) break;
                size--;
            }
            int x = (getWidth() - fm.stringWidth(text)) / 2;
            int y = fm.getAscent() + 4;
            g2.setColor(Color.BLACK);
            g2.drawString(text, x + 4, y + 4);
            g2.setColor(GOLD);
            g2.drawString(text, x, y);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[] {14f, 8f}, 0f));
            g2.drawLine(x, y + 14, x + fm.stringWidth(text), y + 14);
            g2.dispose();
        }
    }

    /** One row of the leaderboard (also used for the header). */
    private static class RecordRow extends JPanel {
        private final Color fill;
        private final Color border;
        private final boolean header;

        RecordRow(String[] cells, Color textColor, Color fill, Color border, boolean header) {
            super(new FlowLayout(FlowLayout.LEFT, 0, 0));
            this.fill = fill;
            this.border = border;
            this.header = header;
            setOpaque(false);
            setPreferredSize(new Dimension(ROW_W, ROW_H));
            setMaximumSize(new Dimension(ROW_W, ROW_H));

            for (int i = 0; i < cells.length; i++) {
                JLabel l = new JLabel(cells[i], i == 1 ? SwingConstants.LEFT : SwingConstants.CENTER);
                l.setPreferredSize(new Dimension(COLS[i], ROW_H));
                l.setFont(new Font(FONT, Font.BOLD, header ? 15 : (i == 0 || i == 7 ? 19 : 17)));
                // rank and total stand out; level scores are a bit softer
                Color c = textColor;
                if (!header && i >= 2 && i <= 6) c = CREAM;
                if (!header && i == 1) c = CREAM;
                if (!header && i == 7) c = GOLD;
                l.setForeground(c);
                if (i == 1) l.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
                add(l);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(fill);
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (header) {
                g2.setColor(GOLD);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
            } else {
                g2.setColor(border != null ? border : EDGE);
                g2.setStroke(new BasicStroke(border != null ? 3f : 1f));
                g2.drawRect(1, 1, getWidth() - 3, getHeight() - 3);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static JButton createDialogButton(String label, boolean filled) {
        JButton btn = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight(), edge = 6;
                int shift = getModel().isPressed() ? edge / 2 : 0;
                int bodyH = h - edge;

                if (filled) {
                    g2.setColor(GOLD_DARK);
                    g2.fillRect(0, shift + edge, w, bodyH);
                    g2.setColor(getModel().isRollover() ? new Color(250, 200, 80) : GOLD);
                    g2.fillRect(0, shift, w, bodyH);
                    g2.setColor(new Color(42, 29, 5));
                } else {
                    g2.setColor(Color.BLACK);
                    g2.fillRect(0, shift + edge, w, bodyH);
                    g2.setColor(getModel().isRollover() ? new Color(24, 52, 32) : BG);
                    g2.fillRect(0, shift, w, bodyH);
                    g2.setColor(CREAM);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRect(1, shift + 1, w - 3, bodyH - 3);
                }
                g2.setFont(new Font(FONT, Font.BOLD, 20));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                    shift + (bodyH - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}