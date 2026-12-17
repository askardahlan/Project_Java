package com.inventori.fnb.desktop;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.prefs.Preferences;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import com.inventori.fnb.entity.Role;
import com.inventori.fnb.entity.User;
import com.inventori.fnb.repository.RoleRepository;
import com.inventori.fnb.repository.UserRepository;
import com.inventori.fnb.service.InventoryService;
import com.inventori.fnb.service.MasterDataService;
import com.inventori.fnb.service.MenuPackageService;
import com.inventori.fnb.service.ReportExportService;
import com.inventori.fnb.service.StockOpnameService;
import com.inventori.fnb.service.UserAdministrationService;
import com.inventori.fnb.service.PasswordResetService;

@org.springframework.stereotype.Component
@ConditionalOnProperty(name = "app.desktop.enabled", havingValue = "true", matchIfMissing = true)
@Order(Ordered.LOWEST_PRECEDENCE)
public class SwingDesktopRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(SwingDesktopRunner.class);
    private static final String REMEMBERED_USERNAME_KEY = "remembered-username";

    private final UserRepository users;
    private final RoleRepository roles;
    private final UserAdministrationService userAdministration;
    private final PasswordEncoder passwordEncoder;
    private final InventoryService inventory;
    private final MasterDataService masterData;
    private final StockOpnameService stockOpnames;
    private final MenuPackageService menuPackages;
    private final ReportExportService reports;
    private final ConfigurableApplicationContext context;
    private final JdbcTemplate jdbc;

    public SwingDesktopRunner(UserRepository users, RoleRepository roles,
                              UserAdministrationService userAdministration, PasswordEncoder passwordEncoder,
                              InventoryService inventory, MasterDataService masterData,
                              StockOpnameService stockOpnames, MenuPackageService menuPackages,
                              ReportExportService reports,
                              ConfigurableApplicationContext context, JdbcTemplate jdbc) {
        this.users = users;
        this.roles = roles;
        this.userAdministration = userAdministration;
        this.passwordEncoder = passwordEncoder;
        this.inventory = inventory;
        this.masterData = masterData;
        this.stockOpnames = stockOpnames;
        this.menuPackages = menuPackages;
        this.reports = reports;
        this.context = context;
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (GraphicsEnvironment.isHeadless()) {
            log.info("Lingkungan tanpa layar; UI Swing tidak dibuka.");
            return;
        }
        SwingUtilities.invokeLater(this::openLogin);
    }

    private void openLogin() {
        try {
            configureLookAndFeel();
            if (users.count() == 0 && !createFirstAdministrator()) {
                context.close();
                return;
            }
            while (context.isActive()) {
                User user = showLoginDialog();
                if (user == null) {
                    context.close();
                    return;
                }
                InventoryFrame frame = new InventoryFrame(user, inventory, masterData, stockOpnames,
                        menuPackages, reports, users, roles, userAdministration, context, jdbc,
                        () -> SwingUtilities.invokeLater(this::openLogin));
                frame.setVisible(true);
                return;
            }
        } catch (RuntimeException exception) {
            log.error("Gagal membuka aplikasi desktop Inventori F&B.", exception);
            JOptionPane.showMessageDialog(null, exception.getMessage(), "Aplikasi tidak dapat dibuka",
                    JOptionPane.ERROR_MESSAGE);
            context.close();
        }
    }

    private boolean createFirstAdministrator() {
        Role admin = roles.findByName("ROLE_SUPER_ADMIN")
                .orElseThrow(() -> new IllegalStateException("Role Super Admin belum tersedia."));
        while (context.isActive()) {
            JTextField username = new JTextField("admin", 20);
            JTextField email = new JTextField(20);
            JPasswordField password = new JPasswordField(20);
            JPasswordField confirmation = new JPasswordField(20);
            JPanel form = formPanel();
            addField(form, "Nama pengguna", username);
            addField(form, "Email pemulihan akun", email);
            addField(form, "Password (min. 8 karakter)", password);
            addField(form, "Ulangi password", confirmation);
            int result = JOptionPane.showConfirmDialog(null, form,
                    "Buat akun administrator pertama", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return false;
            String rawPassword = new String(password.getPassword());
            if (!rawPassword.equals(new String(confirmation.getPassword()))) {
                JOptionPane.showMessageDialog(null, "Password dan konfirmasi tidak sama.", "Data belum valid",
                        JOptionPane.WARNING_MESSAGE);
                continue;
            }
            if (email.getText().isBlank()) {
                JOptionPane.showMessageDialog(null, "Email wajib diisi untuk alert dan pemulihan password.", "Data belum valid",
                        JOptionPane.WARNING_MESSAGE);
                continue;
            }
            try {
                userAdministration.createUser(username.getText(), rawPassword, email.getText(), admin.getId());
                JOptionPane.showMessageDialog(null, "Akun administrator berhasil dibuat. Silakan masuk.",
                        "Setup selesai", JOptionPane.INFORMATION_MESSAGE);
                return true;
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(null, safeMessage(exception), "Data belum valid", JOptionPane.WARNING_MESSAGE);
            }
        }
        return false;
    }

    private User showLoginDialog() {
        while (context.isActive()) {
            JDialog dialog = new JDialog((Frame) null, "Ayam Basah Inventory", true);
            dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            JPanel canvas = new JPanel(new GridBagLayout()); canvas.setBackground(new Color(248, 250, 252));
            canvas.setBorder(new EmptyBorder(28, 24, 28, 24));

            JPanel content = new JPanel(); content.setOpaque(false); content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
            content.setAlignmentX(Component.CENTER_ALIGNMENT);
            JPanel branding = new JPanel(); branding.setOpaque(false); branding.setLayout(new BoxLayout(branding, BoxLayout.Y_AXIS));
            branding.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel brandIcon = new JLabel("✦", SwingConstants.CENTER); brandIcon.setOpaque(true); brandIcon.setBackground(new Color(19, 62, 43));
            brandIcon.setForeground(Color.WHITE); brandIcon.setFont(new Font("Segoe UI", Font.BOLD, 25)); brandIcon.setPreferredSize(new Dimension(54, 54));
            brandIcon.setMaximumSize(new Dimension(54, 54)); brandIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
            brandIcon.putClientProperty(FlatClientProperties.STYLE, "arc: 16;");
            JLabel brandTitle = new JLabel("Ayam Basah Inventory"); brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
            brandTitle.setForeground(new Color(25, 43, 33)); brandTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel brandSubtitle = new JLabel("Sistem Manajemen Inventori & Gudang F&B"); brandSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            brandSubtitle.setForeground(new Color(112, 124, 116)); brandSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
            branding.add(brandIcon); branding.add(Box.createVerticalStrut(12)); branding.add(brandTitle);
            branding.add(Box.createVerticalStrut(5)); branding.add(brandSubtitle);
            content.add(branding); content.add(Box.createVerticalStrut(24));

            JPanel card = new JPanel(new GridBagLayout()); card.setBackground(Color.WHITE);
            card.putClientProperty(FlatClientProperties.STYLE, "arc: 20; background: #FFFFFF;");
            card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                    new EmptyBorder(24, 26, 22, 26)));
            JPanel formColumn = new JPanel(); formColumn.setOpaque(false);
            formColumn.setLayout(new BoxLayout(formColumn, BoxLayout.Y_AXIS));
            formColumn.setMinimumSize(new Dimension(360, 0));
            formColumn.setMaximumSize(new Dimension(360, Integer.MAX_VALUE));
            formColumn.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel heading = new JLabel("Masuk ke Akun"); heading.setForeground(new Color(24, 38, 29));
            heading.setFont(new Font("Segoe UI", Font.BOLD, 21)); heading.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel description = new JLabel("<html><div style='width:340px'>Masukkan username dan kata sandi Anda untuk melanjutkan.</div></html>");
            description.setForeground(new Color(112, 124, 116)); description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            description.setAlignmentX(Component.LEFT_ALIGNMENT);
            formColumn.add(heading); addLoginGap(formColumn, 6); formColumn.add(description); addLoginGap(formColumn, 22);

            JLabel usernameLabel = loginLabel("Username"); usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            Preferences preferences = Preferences.userNodeForPackage(SwingDesktopRunner.class);
            String rememberedUsername = preferences.get(REMEMBERED_USERNAME_KEY, "");
            JTextField username = new JTextField(rememberedUsername, 25); username.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                    "contoh: warehouse atau manager");
            JPanel usernameField = loginInput("♙", username); usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
            formColumn.add(usernameLabel); addLoginGap(formColumn, 7); formColumn.add(usernameField); addLoginGap(formColumn, 16);

            JLabel passwordLabel = loginLabel("Kata Sandi"); passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            JPasswordField password = new JPasswordField(25); password.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan kata sandi");
            JPanel passwordInput = loginInput("▣", password);
            char echo = password.getEchoChar();
            JButton eye = new JButton("◉"); eye.setFocusable(false); eye.setBorderPainted(false); eye.setContentAreaFilled(false);
            eye.setForeground(new Color(112, 124, 116)); eye.setToolTipText("Tampilkan/sembunyikan kata sandi");
            eye.addActionListener(event -> password.setEchoChar(password.getEchoChar() == 0 ? echo : (char) 0));
            passwordInput.add(eye, BorderLayout.EAST); passwordInput.setAlignmentX(Component.LEFT_ALIGNMENT);
            formColumn.add(passwordLabel); addLoginGap(formColumn, 7); formColumn.add(passwordInput); addLoginGap(formColumn, 13);

            JButton forgotPassword = new JButton("Lupa password? Kirim kode ke email");
            forgotPassword.setBorderPainted(false); forgotPassword.setContentAreaFilled(false); forgotPassword.setFocusPainted(false);
            forgotPassword.setForeground(new Color(17, 91, 63)); forgotPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            forgotPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
            forgotPassword.addActionListener(event -> showForgotPasswordFlow());
            formColumn.add(forgotPassword); addLoginGap(formColumn, 10);

            JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); options.setOpaque(false); options.setAlignmentX(Component.LEFT_ALIGNMENT);
            options.setPreferredSize(new Dimension(360, 28)); options.setMaximumSize(new Dimension(360, 28));
            JCheckBox remember = new JCheckBox("Ingat username di perangkat ini", !rememberedUsername.isBlank());
            remember.setOpaque(false); remember.setForeground(new Color(55, 68, 60));
            remember.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            remember.setToolTipText("Hanya username yang disimpan; kata sandi tidak disimpan.");
            options.add(remember);
            formColumn.add(options); addLoginGap(formColumn, 20);

            JButton submit = new JButton("<html><span style='color:#FFFFFF;'>Masuk ke Dashboard</span></html>");
            Color primaryGreen = new Color(17, 61, 46);
            Color hoverGreen = new Color(23, 75, 57);
            Color pressedGreen = new Color(13, 48, 36);
            submit.setBackground(primaryGreen); submit.setForeground(Color.WHITE); submit.setFont(new Font("Segoe UI", Font.BOLD, 14));
            submit.setAlignmentX(Component.LEFT_ALIGNMENT); submit.setPreferredSize(new Dimension(360, 46));
            submit.setMaximumSize(new Dimension(360, 46));
            submit.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 12; focusWidth: 0; background: #113D2E; foreground: #FFFFFF; hoverBackground: #174B39; pressedBackground: #0D3024;");
            submit.setBorder(new EmptyBorder(12, 16, 12, 16));
            submit.setContentAreaFilled(true); submit.setOpaque(true); submit.setRolloverEnabled(true);
            submit.getModel().addChangeListener(event -> {
                var model = submit.getModel();
                submit.setBackground(model.isPressed() ? pressedGreen : model.isRollover() ? hoverGreen : primaryGreen);
            });
            boolean[] submitted = {false};
            submit.addActionListener(event -> { submitted[0] = true; dialog.dispose(); });
            formColumn.add(submit); addLoginGap(formColumn, 17);
            JSeparator divider = new JSeparator(); divider.setForeground(new Color(230, 235, 231)); divider.setAlignmentX(Component.LEFT_ALIGNMENT);
            divider.setMaximumSize(new Dimension(360, 2));
            formColumn.add(divider); addLoginGap(formColumn, 13);
            JLabel note = new JLabel("<html><div style='text-align:center;width:340px'>♧ &nbsp; Hak akses disesuaikan otomatis berdasarkan peran akun (Manajer Operasional atau Kepala Gudang).</div></html>", SwingConstants.CENTER);
            note.setForeground(new Color(112, 124, 116)); note.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            note.setAlignmentX(Component.LEFT_ALIGNMENT); formColumn.add(note);

            Dimension formSize = formColumn.getPreferredSize();
            formColumn.setPreferredSize(new Dimension(360, formSize.height));
            GridBagConstraints formConstraints = new GridBagConstraints();
            formConstraints.gridx = 0; formConstraints.gridy = 0; formConstraints.anchor = GridBagConstraints.CENTER;
            card.add(formColumn, formConstraints);
            Dimension cardSize = card.getPreferredSize();
            card.setPreferredSize(new Dimension(440, cardSize.height));
            card.setMaximumSize(new Dimension(440, Integer.MAX_VALUE));
            card.setAlignmentX(Component.CENTER_ALIGNMENT);
            content.add(card);
            GridBagConstraints constraints = new GridBagConstraints(); constraints.gridx = 0; constraints.gridy = 0;
            constraints.anchor = GridBagConstraints.CENTER; constraints.fill = GridBagConstraints.NONE;
            constraints.weightx = 1; constraints.weighty = 1;
            canvas.add(content, constraints);
            dialog.setContentPane(canvas); dialog.getRootPane().setDefaultButton(submit);
            dialog.setResizable(false); dialog.pack();
            dialog.setMinimumSize(new Dimension(520, 680));
            dialog.setSize(Math.max(dialog.getWidth(), 520), Math.max(dialog.getHeight(), 680));
            dialog.setLocationRelativeTo(null); dialog.setVisible(true);
            if (!submitted[0]) return null;
            User user = users.findByUsername(username.getText().trim()).orElse(null);
            if (user != null && user.isEnabled()
                    && passwordEncoder.matches(new String(password.getPassword()), user.getPassword())) {
                if (remember.isSelected()) preferences.put(REMEMBERED_USERNAME_KEY, user.getUsername());
                else preferences.remove(REMEMBERED_USERNAME_KEY);
                return user;
            }
            JOptionPane.showMessageDialog(null, "Nama pengguna atau password salah.", "Gagal masuk",
                    JOptionPane.WARNING_MESSAGE);
        }
        return null;
    }

    private void showForgotPasswordFlow() {
        String email = JOptionPane.showInputDialog(null, "Masukkan email yang terdaftar pada akun Anda.",
                "Lupa password", JOptionPane.QUESTION_MESSAGE);
        if (email == null || email.isBlank()) return;
        try {
            context.getBean(PasswordResetService.class).requestReset(email);
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(null, safeMessage(exception), "Permintaan reset gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(null,
                "Jika email cocok dengan akun dan Resend aktif, kode berlaku 20 menit akan dikirim. Periksa inbox atau spam.",
                "Permintaan reset password", JOptionPane.INFORMATION_MESSAGE);

        JTextField token = new JTextField(32);
        JPasswordField newPassword = new JPasswordField(24);
        JPasswordField confirmation = new JPasswordField(24);
        JPanel form = formPanel();
        addField(form, "Kode dari email", token);
        addField(form, "Password baru (min. 8 karakter)", newPassword);
        addField(form, "Ulangi password baru", confirmation);
        int result = JOptionPane.showConfirmDialog(null, form, "Atur ulang password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        if (!java.util.Arrays.equals(newPassword.getPassword(), confirmation.getPassword())) {
            JOptionPane.showMessageDialog(null, "Password dan konfirmasi tidak sama.", "Data belum valid", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            context.getBean(PasswordResetService.class).resetPassword(token.getText(), new String(newPassword.getPassword()));
            JOptionPane.showMessageDialog(null, "Password berhasil diubah. Silakan masuk dengan password baru.",
                    "Reset selesai", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(null, safeMessage(exception), "Reset gagal", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static JLabel loginLabel(String text) {
        JLabel label = new JLabel(text); label.setForeground(new Color(48, 62, 53));
        label.setFont(new Font("Segoe UI", Font.BOLD, 12)); return label;
    }

    private static void addLoginGap(JPanel column, int height) {
        Box.Filler gap = (Box.Filler) Box.createRigidArea(new Dimension(0, height));
        gap.setAlignmentX(Component.LEFT_ALIGNMENT);
        column.add(gap);
    }

    private static JPanel loginInput(String iconText, JComponent input) {
        JPanel panel = new JPanel(new BorderLayout(9, 0)); panel.setBackground(Color.WHITE);
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #FFFFFF;");
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 228, 222), 1, true),
                new EmptyBorder(3, 11, 3, 9)));
        JLabel icon = new JLabel(iconText); icon.setForeground(new Color(111, 126, 116)); icon.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 16));
        input.setBorder(BorderFactory.createEmptyBorder(9, 0, 9, 0)); input.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(icon, BorderLayout.WEST); panel.add(input, BorderLayout.CENTER); panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        return panel;
    }

    private static JPanel formPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 8, 12));
        return panel;
    }

    private static void addField(JPanel panel, String label, JComponent input) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = panel.getComponentCount() / 2;
        constraints.anchor = GridBagConstraints.LINE_START;
        constraints.insets = new Insets(5, 0, 5, 12);
        panel.add(new JLabel(label), constraints);
        constraints.gridx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        panel.add(input, constraints);
    }

    private static void configureLookAndFeel() {
        try {
            FlatLightLaf.setup();
        } catch (RuntimeException exception) {
            log.warn("FlatLaf gagal diaktifkan; memakai tampilan Swing bawaan.", exception);
        }
        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", new Font("Segoe UI", Font.BOLD, 12));
    }

    private static String safeMessage(RuntimeException exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? "Data tidak dapat disimpan." : message;
    }
}
