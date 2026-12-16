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
 * Developed by: Mohamed (GUI bonus). Base class of every page: a title, a subtitle, a body, and a refresh() method.
 */
package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import service.LostFoundSystem;

public abstract class Page extends JPanel {
    protected final LostFoundSystem system;
    protected final MainWindow window;

    protected Page(MainWindow window, String title, String subtitle) {
        this.window = window;
        this.system = window.getSystem();
        setLayout(new BorderLayout(0, 18));
        setBackground(Style.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(Style.title(title), BorderLayout.NORTH);
        header.add(Style.muted(subtitle), BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);
    }

    protected void setBody(JComponent body) {
        add(body, BorderLayout.CENTER);
    }

    /** Reload everything this page shows from the system. */
    public abstract void refresh();
}
