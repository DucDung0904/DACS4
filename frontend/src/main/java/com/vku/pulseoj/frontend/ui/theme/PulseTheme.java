package com.vku.pulseoj.frontend.ui.theme;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.Theme;
import org.fife.ui.rtextarea.Gutter;
import org.fife.ui.rtextarea.RTextScrollPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Centralized Modern Design System ("Pulse Slate & Cobalt") for PulseOJ.
 * Provides consistent FlatLaf configuration, color tokens, typography,
 * and styling helpers across Master, Worker, and Contestant Client UIs.
 */
public final class PulseTheme {

    private static final Logger logger = LoggerFactory.getLogger(PulseTheme.class);

    // =========================================================================
    // Surfaces & Borders
    // =========================================================================
    public static final Color BG_CANVAS = new Color(244, 246, 250);        // #F4F6FA
    public static final Color BG_SURFACE = Color.WHITE;                    // #FFFFFF
    public static final Color BG_SUBTLE = new Color(248, 250, 252);        // #F8FAFC
    public static final Color BG_HOVER = new Color(241, 245, 249);         // #F1F5F9
    public static final Color BG_TERMINAL = new Color(15, 23, 42);         // #0F172A
    public static final Color BG_TERMINAL_HEADER = new Color(30, 41, 59);  // #1E293B
    public static final Color FG_TERMINAL = new Color(226, 232, 240);      // #E2E8F0

    public static final Color BORDER_LIGHT = new Color(226, 232, 240);     // #E2E8F0
    public static final Color BORDER_SUBTLE = new Color(238, 242, 247);    // #EEF2F7
    public static final Color BORDER_STRONG = new Color(203, 213, 225);    // #CBD5E1

    // =========================================================================
    // Typography Colors
    // =========================================================================
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);        // #0F172A
    public static final Color TEXT_SECONDARY = new Color(51, 65, 85);      // #334155
    public static final Color TEXT_MUTED = new Color(100, 116, 139);       // #64748B
    public static final Color TEXT_FAINT = new Color(148, 163, 184);       // #94A3B8

    // =========================================================================
    // Brand & Semantic Palette
    // =========================================================================
    public static final Color PRIMARY = new Color(37, 99, 235);            // #2563EB
    public static final Color PRIMARY_HOVER = new Color(29, 78, 216);      // #1D4ED8
    public static final Color PRIMARY_PRESSED = new Color(30, 64, 175);    // #1E40AF
    public static final Color PRIMARY_SOFT_BG = new Color(239, 246, 255);  // #EFF6FF
    public static final Color PRIMARY_SOFT_FG = new Color(29, 78, 216);    // #1D4ED8
    public static final Color PRIMARY_SOFT_BORDER = new Color(191, 219, 254);

    public static final Color INDIGO = new Color(79, 70, 229);             // #4F46E5
    public static final Color INDIGO_HOVER = new Color(67, 56, 202);       // #4338CA
    public static final Color INDIGO_PRESSED = new Color(55, 48, 163);     // #3730A3
    public static final Color INDIGO_SOFT_BG = new Color(238, 242, 255);   // #EEF2FF
    public static final Color INDIGO_SOFT_FG = new Color(67, 56, 202);     // #4338CA
    public static final Color INDIGO_SOFT_BORDER = new Color(199, 210, 254);

    public static final Color SUCCESS = new Color(5, 150, 105);            // #059669
    public static final Color SUCCESS_HOVER = new Color(4, 120, 87);       // #047857
    public static final Color SUCCESS_PRESSED = new Color(6, 95, 70);      // #065F46
    public static final Color SUCCESS_SOFT_BG = new Color(236, 253, 245);  // #ECFDF5
    public static final Color SUCCESS_SOFT_FG = new Color(4, 120, 87);     // #047857
    public static final Color SUCCESS_SOFT_BORDER = new Color(167, 243, 208);

    public static final Color WARNING = new Color(217, 119, 6);            // #D97706
    public static final Color WARNING_HOVER = new Color(180, 83, 9);       // #B45309
    public static final Color WARNING_PRESSED = new Color(146, 64, 14);    // #92400E
    public static final Color WARNING_SOFT_BG = new Color(255, 251, 235);  // #FFFBEB
    public static final Color WARNING_SOFT_FG = new Color(180, 83, 9);     // #B45309
    public static final Color WARNING_SOFT_BORDER = new Color(253, 230, 138);

    public static final Color DANGER = new Color(220, 38, 38);             // #DC2626
    public static final Color DANGER_HOVER = new Color(185, 28, 28);       // #B91C1C
    public static final Color DANGER_PRESSED = new Color(153, 27, 27);     // #991B1B
    public static final Color DANGER_SOFT_BG = new Color(254, 242, 242);   // #FEF2F2
    public static final Color DANGER_SOFT_FG = new Color(185, 28, 28);     // #B91C1C
    public static final Color DANGER_SOFT_BORDER = new Color(254, 202, 202);

    public static final Color PURPLE = new Color(124, 58, 237);            // #7C3AED
    public static final Color PURPLE_HOVER = new Color(109, 40, 217);      // #6D28D9
    public static final Color PURPLE_PRESSED = new Color(91, 33, 182);     // #5B21B6
    public static final Color PURPLE_SOFT_BG = new Color(245, 243, 255);   // #F5F3FF
    public static final Color PURPLE_SOFT_FG = new Color(109, 40, 217);    // #6D28D9
    public static final Color PURPLE_SOFT_BORDER = new Color(221, 214, 254);

    public static final Color CYAN_SOFT_BG = new Color(236, 254, 255);     // #ECFEFF
    public static final Color CYAN_SOFT_FG = new Color(14, 116, 144);      // #0E7490
    public static final Color CYAN_SOFT_BORDER = new Color(165, 243, 252);

    public static final Color NEUTRAL_SOFT_BG = new Color(241, 245, 249);  // #F1F5F9
    public static final Color NEUTRAL_SOFT_FG = new Color(51, 65, 85);     // #334155
    public static final Color NEUTRAL_SOFT_BORDER = new Color(203, 213, 225);

    // =========================================================================
    // Typography
    // =========================================================================
    public static final String UI_FONT_FAMILY = resolveFontFamily("Segoe UI", Font.SANS_SERIF);
    public static final String MONO_FONT_FAMILY = resolveFontFamily("Cascadia Mono", "Consolas", Font.MONOSPACED);

    public static final Font FONT_APP_TITLE = new Font(UI_FONT_FAMILY, Font.BOLD, 17);
    public static final Font FONT_SECTION_TITLE = new Font(UI_FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SUBTITLE = new Font(UI_FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_BODY = new Font(UI_FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(UI_FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_LABEL = new Font(UI_FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font(UI_FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_BADGE = new Font(UI_FONT_FAMILY, Font.BOLD, 11);
    public static final Font FONT_BUTTON = new Font(UI_FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_TAB = new Font(UI_FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_MONO = new Font(MONO_FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_MONO_BOLD = new Font(MONO_FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_CODE = new Font(MONO_FONT_FAMILY, Font.PLAIN, 13);

    private PulseTheme() {
    }

    private static String resolveFontFamily(String... candidates) {
        try {
            Set<String> available = new HashSet<>(
                    Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
            );
            for (String candidate : candidates) {
                if (available.contains(candidate)) {
                    return candidate;
                }
            }
        } catch (Exception ignored) {
            // Headless / fallback
        }
        return candidates[candidates.length - 1];
    }

    /**
     * Installs the unified modern FlatLightLaf theme and UIManager defaults.
     * Should be invoked once at application startup on all 3 launchers.
     */
    public static void install() {
        try {
            FlatLightLaf.setup();

            // Base surfaces & global typography
            UIManager.put("defaultFont", FONT_BODY);
            UIManager.put("Panel.background", BG_CANVAS);
            UIManager.put("OptionPane.background", BG_SURFACE);
            UIManager.put("Viewport.background", BG_SURFACE);
            UIManager.put("RootPane.background", BG_CANVAS);
            UIManager.put("Label.foreground", TEXT_PRIMARY);

            // Modern rounded radii
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ProgressBar.arc", 999);
            UIManager.put("CheckBox.arc", 5);
            UIManager.put("ComboBox.buttonArc", 10);

            // Clean subtle focus & input borders
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Component.innerFocusWidth", 0);
            UIManager.put("Component.focusColor", new Color(147, 197, 253));
            UIManager.put("Component.focusedBorderColor", PRIMARY);
            UIManager.put("Component.borderColor", BORDER_STRONG);
            UIManager.put("Component.disabledBorderColor", BORDER_LIGHT);
            UIManager.put("TextField.background", BG_SURFACE);
            UIManager.put("PasswordField.background", BG_SURFACE);
            UIManager.put("ComboBox.background", BG_SURFACE);
            UIManager.put("Spinner.background", BG_SURFACE);
            UIManager.put("TextField.margin", new Insets(5, 10, 5, 10));
            UIManager.put("PasswordField.margin", new Insets(5, 10, 5, 10));
            UIManager.put("ComboBox.padding", new Insets(4, 8, 4, 8));

            // Slim modern scrollbars
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
            UIManager.put("ScrollBar.track", BG_SUBTLE);
            UIManager.put("ScrollBar.thumb", new Color(203, 213, 225));
            UIManager.put("ScrollBar.hoverThumbColor", new Color(148, 163, 184));
            UIManager.put("ScrollBar.pressedThumbColor", TEXT_MUTED);
            UIManager.put("ScrollPane.borderColor", BORDER_LIGHT);

            // Sleek split panes
            UIManager.put("SplitPane.background", BG_CANVAS);
            UIManager.put("SplitPane.dividerSize", 8);
            UIManager.put("SplitPaneDivider.gripDotCount", 3);
            UIManager.put("SplitPaneDivider.gripDotSize", 3);
            UIManager.put("SplitPaneDivider.gripGap", 3);
            UIManager.put("SplitPaneDivider.gripColor", BORDER_STRONG);

            // Crisp modern tables
            UIManager.put("Table.rowHeight", 34);
            UIManager.put("Table.background", BG_SURFACE);
            UIManager.put("Table.foreground", TEXT_PRIMARY);
            UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.gridColor", BORDER_SUBTLE);
            UIManager.put("Table.selectionBackground", new Color(239, 246, 255));
            UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
            UIManager.put("Table.selectionInactiveBackground", BG_HOVER);
            UIManager.put("Table.selectionInactiveForeground", TEXT_PRIMARY);
            UIManager.put("Table.cellMargins", new Insets(4, 10, 4, 10));
            UIManager.put("Table.focusCellHighlightBorder", BorderFactory.createEmptyBorder(0, 10, 0, 10));
            UIManager.put("TableHeader.height", 36);
            UIManager.put("TableHeader.background", BG_SUBTLE);
            UIManager.put("TableHeader.foreground", TEXT_SECONDARY);
            UIManager.put("TableHeader.font", new Font(UI_FONT_FAMILY, Font.BOLD, 12));
            UIManager.put("TableHeader.bottomSeparatorColor", BORDER_LIGHT);
            UIManager.put("TableHeader.separatorColor", BORDER_SUBTLE);

            // Modern underline TabbedPane
            UIManager.put("TabbedPane.tabHeight", 40);
            UIManager.put("TabbedPane.tabInsets", new Insets(8, 18, 8, 18));
            UIManager.put("TabbedPane.selectedBackground", BG_SURFACE);
            UIManager.put("TabbedPane.background", BG_SURFACE);
            UIManager.put("TabbedPane.hoverColor", new Color(241, 245, 249));
            UIManager.put("TabbedPane.underlineColor", PRIMARY);
            UIManager.put("TabbedPane.inactiveUnderlineColor", new Color(147, 197, 253));
            UIManager.put("TabbedPane.tabSelectionHeight", 3);
            UIManager.put("TabbedPane.selectedForeground", PRIMARY);
            UIManager.put("TabbedPane.foreground", TEXT_SECONDARY);
            UIManager.put("TabbedPane.showTabSeparators", false);
            UIManager.put("TabbedPane.contentSeparatorHeight", 1);
            UIManager.put("TabbedPane.contentAreaColor", BORDER_LIGHT);
            UIManager.put("TabbedPane.focusColor", new Color(239, 246, 255));

            // Progress bar defaults
            UIManager.put("ProgressBar.background", new Color(226, 232, 240));
            UIManager.put("ProgressBar.foreground", PRIMARY);
            UIManager.put("ProgressBar.selectionForeground", Color.WHITE);
            UIManager.put("ProgressBar.selectionBackground", TEXT_PRIMARY);

            // TitledBorder clean fallback (for any standard Swing border)
            UIManager.put("TitledBorder.titleColor", TEXT_SECONDARY);
            UIManager.put("TitledBorder.font", FONT_LABEL);
            UIManager.put("TitledBorder.border", BorderFactory.createLineBorder(BORDER_LIGHT, 1));

            // Dark crisp tooltips
            UIManager.put("ToolTip.background", new Color(30, 41, 59));
            UIManager.put("ToolTip.foreground", Color.WHITE);
            UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));

            // Button defaults
            UIManager.put("Button.margin", new Insets(6, 14, 6, 14));
            UIManager.put("Button.background", BG_SURFACE);
            UIManager.put("Button.foreground", TEXT_SECONDARY);
            UIManager.put("Button.borderColor", BORDER_STRONG);
            UIManager.put("Button.hoverBackground", BG_SUBTLE);
            UIManager.put("Button.pressedBackground", BG_HOVER);
            UIManager.put("Button.focusedBorderColor", PRIMARY);
        } catch (Exception e) {
            logger.warn("Failed to initialize PulseTheme FlatLightLaf: {}", e.getMessage());
        }
    }

    // =========================================================================
    // Button Styling Helpers
    // =========================================================================

    public static void stylePrimaryButton(JButton btn) {
        applyButtonStyle(btn, PRIMARY, Color.WHITE, PRIMARY_HOVER, PRIMARY_PRESSED, null, 0, "6,14,6,14");
    }

    public static void styleIndigoButton(JButton btn) {
        applyButtonStyle(btn, INDIGO, Color.WHITE, INDIGO_HOVER, INDIGO_PRESSED, null, 0, "6,14,6,14");
    }

    public static void stylePurpleButton(JButton btn) {
        applyButtonStyle(btn, PURPLE, Color.WHITE, PURPLE_HOVER, PURPLE_PRESSED, null, 0, "6,14,6,14");
    }

    public static void styleSuccessButton(JButton btn) {
        applyButtonStyle(btn, SUCCESS, Color.WHITE, SUCCESS_HOVER, SUCCESS_PRESSED, null, 0, "6,14,6,14");
    }

    public static void styleWarningButton(JButton btn) {
        applyButtonStyle(btn, WARNING, Color.WHITE, WARNING_HOVER, WARNING_PRESSED, null, 0, "6,14,6,14");
    }

    public static void styleDangerButton(JButton btn) {
        applyButtonStyle(btn, DANGER, Color.WHITE, DANGER_HOVER, DANGER_PRESSED, null, 0, "6,14,6,14");
    }

    public static void styleMutedSolidButton(JButton btn) {
        applyButtonStyle(btn, TEXT_MUTED, Color.WHITE, TEXT_SECONDARY, TEXT_PRIMARY, null, 0, "6,14,6,14");
    }

    public static void styleSecondaryButton(JButton btn) {
        applyButtonStyle(btn, BG_SURFACE, TEXT_SECONDARY, BG_SUBTLE, BG_HOVER, BORDER_STRONG, 1, "6,12,6,12");
    }

    public static void styleSoftButton(JButton btn, Color bg, Color fg, Color borderColor) {
        Color hover = darken(bg, 0.04f);
        Color pressed = darken(bg, 0.08f);
        applyButtonStyle(btn, bg, fg, hover, pressed, borderColor, 1, "6,12,6,12");
    }

    public static void styleCompactSoftButton(JButton btn, Color bg, Color fg, Color borderColor) {
        Color hover = darken(bg, 0.04f);
        Color pressed = darken(bg, 0.08f);
        applyButtonStyle(btn, bg, fg, hover, pressed, borderColor, 1, "4,10,4,10");
    }

    public static void styleCompactSecondaryButton(JButton btn) {
        applyButtonStyle(btn, BG_SURFACE, TEXT_SECONDARY, BG_SUBTLE, BG_HOVER, BORDER_STRONG, 1, "4,10,4,10");
    }

    public static void applyButtonStyle(
            JButton btn,
            Color bg,
            Color fg,
            Color hoverBg,
            Color pressedBg,
            Color borderColor,
            int borderWidth,
            String marginCsv
    ) {
        btn.setFont(FONT_BUTTON);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setIconTextGap(6);
        btn.setFocusable(true);

        StringBuilder style = new StringBuilder();
        style.append("arc: 10;");
        style.append("background: ").append(toHex(bg)).append(';');
        style.append("foreground: ").append(toHex(fg)).append(';');
        style.append("hoverBackground: ").append(toHex(hoverBg)).append(';');
        style.append("pressedBackground: ").append(toHex(pressedBg)).append(';');
        style.append("disabledBackground: #E2E8F0;");
        style.append("disabledText: #94A3B8;");
        style.append("borderWidth: ").append(borderWidth).append(';');
        if (borderWidth > 0 && borderColor != null) {
            style.append("borderColor: ").append(toHex(borderColor)).append(';');
            style.append("hoverBorderColor: ").append(toHex(darken(borderColor, 0.08f))).append(';');
        }
        style.append("focusWidth: 1; innerFocusWidth: 0;");
        style.append("margin: ").append(marginCsv);
        btn.putClientProperty(FlatClientProperties.STYLE, style.toString());
    }

    public static void setIcon(AbstractButton btn, Icon icon) {
        btn.setIcon(icon);
        btn.setIconTextGap(7);
    }

    // =========================================================================
    // Component Polish Helpers
    // =========================================================================

    public static void styleTable(JTable table) {
        styleTable(table, 34);
    }

    public static void styleTable(JTable table, int rowHeight) {
        table.setRowHeight(rowHeight);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_SUBTLE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBackground(BG_SURFACE);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_BODY);
        table.setSelectionBackground(new Color(239, 246, 255));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setReorderingAllowed(false);
            header.setBackground(BG_SUBTLE);
            header.setForeground(TEXT_SECONDARY);
            header.setFont(new Font(UI_FONT_FAMILY, Font.BOLD, 12));
            header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        }
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1));
        scrollPane.getViewport().setBackground(BG_SURFACE);
    }

    public static void styleBorderlessScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BG_SURFACE);
    }

    public static void styleSplitPane(JSplitPane splitPane) {
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        splitPane.setContinuousLayout(true);
        splitPane.setOpaque(false);
        splitPane.setDividerSize(8);
    }

    public static void styleMainTabbedPane(JTabbedPane tabs) {
        tabs.setFont(FONT_TAB);
        tabs.setOpaque(true);
        tabs.setBackground(BG_SURFACE);
        tabs.putClientProperty(FlatClientProperties.TABBED_PANE_SHOW_CONTENT_SEPARATOR, true);
        tabs.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_HEIGHT, 42);
    }

    public static void styleSubTabbedPane(JTabbedPane tabs) {
        tabs.setFont(FONT_LABEL);
        tabs.setOpaque(true);
        tabs.setBackground(BG_SURFACE);
        tabs.putClientProperty(FlatClientProperties.TABBED_PANE_SHOW_CONTENT_SEPARATOR, true);
        tabs.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_HEIGHT, 36);
    }

    public static void styleProgressBar(JProgressBar bar, Color accentColor) {
        bar.setForeground(accentColor);
        bar.setBackground(new Color(226, 232, 240));
        bar.setFont(new Font(UI_FONT_FAMILY, Font.BOLD, 11));
        bar.putClientProperty(FlatClientProperties.STYLE, "arc: 999");
    }

    public static void styleTextField(JTextField field, String placeholder) {
        field.setFont(FONT_BODY);
        if (placeholder != null && !placeholder.isBlank()) {
            field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        }
        field.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
    }

    public static void styleSearchField(JTextField field, String placeholder) {
        styleTextField(field, placeholder);
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, PulseIcons.search(14, TEXT_MUTED));
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
    }

    public static void stylePasswordField(JPasswordField field, String placeholder) {
        field.setFont(FONT_BODY);
        if (placeholder != null && !placeholder.isBlank()) {
            field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        }
        field.putClientProperty(FlatClientProperties.STYLE, "arc: 10; showRevealButton: true");
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_BODY);
        combo.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
    }

    /**
     * Applies a refined IDE-like light syntax theme to RSyntaxTextArea and its gutter.
     */
    public static void styleCodeEditor(RSyntaxTextArea editor, RTextScrollPane scrollPane) {
        try (InputStream in = PulseTheme.class.getResourceAsStream("/org/fife/ui/rsyntaxtextarea/themes/idea.xml")) {
            if (in != null) {
                Theme.load(in).apply(editor);
            }
        } catch (Exception e) {
            logger.debug("Fallback to default RSyntaxTextArea theme: {}", e.getMessage());
        }

        editor.setFont(FONT_CODE);
        editor.setBackground(BG_SURFACE);
        editor.setCurrentLineHighlightColor(new Color(239, 246, 255));
        editor.setSelectionColor(new Color(191, 219, 254));
        editor.setAntiAliasingEnabled(true);
        editor.setCodeFoldingEnabled(true);
        editor.setAnimateBracketMatching(true);
        editor.setBracketMatchingEnabled(true);
        editor.setTabSize(4);
        editor.setMargin(new Insets(8, 10, 8, 10));

        if (scrollPane != null) {
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.setLineNumbersEnabled(true);
            scrollPane.setFoldIndicatorEnabled(true);
            Gutter gutter = scrollPane.getGutter();
            if (gutter != null) {
                gutter.setBackground(BG_SUBTLE);
                gutter.setBorderColor(BORDER_LIGHT);
                gutter.setLineNumberColor(TEXT_FAINT);
                gutter.setLineNumberFont(new Font(MONO_FONT_FAMILY, Font.PLAIN, 12));
                gutter.setFoldBackground(BG_SUBTLE);
                gutter.setArmedFoldBackground(BG_HOVER);
            }
        }
    }

    public static void styleDarkConsole(JTextArea console, JScrollPane scrollPane) {
        console.setEditable(false);
        console.setFont(FONT_MONO);
        console.setBackground(BG_TERMINAL);
        console.setForeground(FG_TERMINAL);
        console.setCaretColor(FG_TERMINAL);
        console.setSelectionColor(new Color(51, 65, 85));
        console.setSelectedTextColor(Color.WHITE);
        console.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        if (scrollPane != null) {
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.getViewport().setBackground(BG_TERMINAL);
        }
    }

    public static Border subtleMatteBottom() {
        return BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT);
    }

    public static Border subtleMatteTop() {
        return BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_LIGHT);
    }

    public static void makeTransparent(JComponent component) {
        component.setOpaque(false);
    }

    public static String toHex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    public static Color darken(Color c, float factor) {
        int r = Math.max(0, Math.round(c.getRed() * (1f - factor)));
        int g = Math.max(0, Math.round(c.getGreen() * (1f - factor)));
        int b = Math.max(0, Math.round(c.getBlue() * (1f - factor)));
        return new Color(r, g, b, c.getAlpha());
    }

    /**
     * Resolves semantic pill colors [bg, fg, border] for a verdict string.
     */
    public static Color[] resolveVerdictColors(String verdictText) {
        if (verdictText == null) {
            return new Color[]{NEUTRAL_SOFT_BG, NEUTRAL_SOFT_FG, NEUTRAL_SOFT_BORDER};
        }
        String str = verdictText.trim();
        if (str.startsWith("AC") || str.contains("Accepted")) {
            return new Color[]{SUCCESS_SOFT_BG, SUCCESS_SOFT_FG, SUCCESS_SOFT_BORDER};
        }
        if (str.startsWith("WA")) {
            return new Color[]{DANGER_SOFT_BG, DANGER_SOFT_FG, DANGER_SOFT_BORDER};
        }
        if (str.startsWith("TLE")) {
            return new Color[]{WARNING_SOFT_BG, WARNING_SOFT_FG, WARNING_SOFT_BORDER};
        }
        if (str.startsWith("RE")) {
            return new Color[]{PURPLE_SOFT_BG, PURPLE_SOFT_FG, PURPLE_SOFT_BORDER};
        }
        if (str.startsWith("CE")) {
            return new Color[]{NEUTRAL_SOFT_BG, TEXT_PRIMARY, BORDER_STRONG};
        }
        if (str.startsWith("RUNNING")) {
            return new Color[]{PRIMARY_SOFT_BG, PRIMARY_SOFT_FG, PRIMARY_SOFT_BORDER};
        }
        return new Color[]{WARNING_SOFT_BG, WARNING_SOFT_FG, WARNING_SOFT_BORDER};
    }

    /**
     * Resolves semantic pill colors [bg, fg, border] for a problem schedule badge string.
     */
    public static Color[] resolveScheduleColors(String badgeText) {
        String text = badgeText != null ? badgeText : "";
        if (text.startsWith("Đang mở")) {
            return new Color[]{SUCCESS_SOFT_BG, SUCCESS_SOFT_FG, SUCCESS_SOFT_BORDER};
        }
        if (text.startsWith("Sắp mở")) {
            return new Color[]{WARNING_SOFT_BG, WARNING_SOFT_FG, WARNING_SOFT_BORDER};
        }
        if (text.startsWith("Đã đóng")) {
            return new Color[]{DANGER_SOFT_BG, DANGER_SOFT_FG, DANGER_SOFT_BORDER};
        }
        return new Color[]{NEUTRAL_SOFT_BG, NEUTRAL_SOFT_FG, NEUTRAL_SOFT_BORDER};
    }

    public static void styleHintLabel(JLabel label) {
        label.setFont(new Font(UI_FONT_FAMILY, Font.PLAIN, 12));
        label.setForeground(TEXT_MUTED);
    }

    public static void styleFieldLabel(JLabel label) {
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_SECONDARY);
    }

    public static JPanel createHeaderContainer(Color bg) {
        JPanel p = new JPanel();
        p.setBackground(bg);
        return p;
    }
}
