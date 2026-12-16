/*
 * Campus Lost and Found System
 * Team members:
 *   - Mohamed Mabrouk - [25102402]
 *   - Abdullah Ibrahim - [25102335]
 *   - Jana Ibrahim - [25102376]
 *   - Rodina Ayman - [25102337]
 *   - Youssef Nasr - [25102386]
 *   - Farah Tawfik - [25100243]
 *
 * Developed by: Mohamed (GUI bonus). The main window: a colored menu on the left, one page on the right.
 * It calls ONLY service.LostFoundSystem (through the pages). No logic and no SQL here.
 */
package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import service.LostFoundSystem;

public class MainWindow extends JFrame implements ActionListener {
    private static final String[] KEYS = {"dashboard", "items", "lost", "claims", "reports"};
    private static final String[] NAMES = {"Dashboard", "Found items", "Lost reports", "Claims", "Reports"};

    private final LostFoundSystem system;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final MenuButton[] menu = new MenuButton[KEYS.length];
    private final Page[] pages = new Page[KEYS.length];
    private final JTextField staff = new JTextField("Front Desk");
    private final JLabel message = new JLabel(" ");

    public MainWindow(LostFoundSystem system) {
        super("Campus Lost & Found");
        this.system = system;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { MainWindow.this.system.close(); }
        });

        pages[0] = new DashboardPage(this);
        pages[1] = new ItemsPage(this);
        pages[2] = new LostReportsPage(this);
        pages[3] = new ClaimsPage(this);
        pages[4] = new ReportsPage(this);
        for (int i = 0; i < pages.length; i++) content.add(pages[i], KEYS[i]);

        // message line at the bottom of the page area
        message.setOpaque(true);
        message.setBackground(Style.BG);
        message.setFont(Style.BOLD);
        message.setBorder(BorderFactory.createEmptyBorder(8, 28, 10, 28));
        JPanel right = new JPanel(new BorderLayout());
        right.add(content, BorderLayout.CENTER);
        right.add(message, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        refreshAll();
        showPage("dashboard");
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(Style.SIDEBAR);
        side.setPreferredSize(new Dimension(220, 100));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(24, 14, 20, 14));

        JLabel logo = new JLabel("Lost & Found");
        logo.setFont(new Font("SansSerif", Font.BOLD, 22));
        logo.setForeground(Color.WHITE);
        side.add(logo);
        side.add(Box.createVerticalStrut(24));
        for (int i = 0; i < KEYS.length; i++) {
            menu[i] = new MenuButton(NAMES[i], KEYS[i]);
            side.add(menu[i]);
            side.add(Box.createVerticalStrut(4));
        }
        side.add(Box.createVerticalGlue());

        JLabel who = new JLabel("Your name");
        who.setFont(new Font("SansSerif", Font.BOLD, 12));
        who.setForeground(new Color(0xA5B4FC));
        side.add(who);
        side.add(Box.createVerticalStrut(4));
        staff.setFont(Style.BASE);
        staff.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        side.add(staff);
        side.add(Box.createVerticalStrut(14));

        boolean saving = system.isDatabaseConnected();
        JLabel db = new JLabel(saving ? "Saving to the database" : "Memory only (not saved)");
        db.setFont(new Font("SansSerif", Font.PLAIN, 12));
        db.setForeground(saving ? new Color(0x4ADE80) : new Color(0xFBBF24));
        side.add(db);
        return side;
    }

    /** One entry of the left menu; the open page is drawn highlighted. */
    private class MenuButton extends JButton {
        private final String key;

        MenuButton(String text, String key) {
            super(text);
            this.key = key;
            setActionCommand(key);
            addActionListener(MainWindow.this);
            setFont(Style.BOLD);
            setForeground(Color.WHITE);
            setHorizontalAlignment(LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setAlignmentX(LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            if (key.equals(current)) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Style.PRIMARY);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g.dispose();
            }
            super.paintComponent(g0);
        }
    }

    private String current = "dashboard";

    public void actionPerformed(ActionEvent e) {
        showPage(e.getActionCommand());
    }

    // ---------- used by the pages ----------

    public LostFoundSystem getSystem() { return system; }

    public String staffName() { return staff.getText().trim(); }

    /** Show a page: dashboard, items, lost, claims or reports. */
    public void showPage(String key) {
        current = key;
        cards.show(content, key);
        for (int i = 0; i < KEYS.length; i++) {
            menu[i].repaint();
            if (KEYS[i].equals(key)) pages[i].refresh();
        }
        message.setText(" ");
    }

    /** Reload every page after something changed. */
    public void refreshAll() {
        for (int i = 0; i < pages.length; i++) pages[i].refresh();
    }

    /** One line at the bottom: green when it worked, red when it did not. */
    public void say(String text, boolean ok) {
        message.setForeground(ok ? Style.GREEN : Style.RED);
        message.setText(text);
    }

    /** Open the Claims page with this item number already typed. */
    public void startClaim(int itemId) {
        ((ClaimsPage) pages[3]).setItemNumber(itemId);
        showPage("claims");
    }
}
