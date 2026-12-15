package com.inventori.fnb.desktop;

import com.inventori.fnb.entity.Role;
import com.inventori.fnb.entity.User;
import com.inventori.fnb.repository.RoleRepository;
import com.inventori.fnb.repository.UserRepository;
import com.inventori.fnb.service.InventoryService;
import com.inventori.fnb.service.MasterDataService;
import com.inventori.fnb.service.MenuPackageService;
import com.inventori.fnb.service.PackageOrderService;
import com.inventori.fnb.service.ReportExportService;
import com.inventori.fnb.service.StockOpnameService;
import com.inventori.fnb.service.UserAdministrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
@ConditionalOnProperty(name = "app.desktop.enabled", havingValue = "true", matchIfMissing = true)
@Order(Ordered.LOWEST_PRECEDENCE)
public class SwingDesktopRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(SwingDesktopRunner.class);

    private final UserRepository users;
    private final RoleRepository roles;
    private final UserAdministrationService userAdministration;
    private final PasswordEncoder passwordEncoder;
    private final InventoryService inventory;
    private final MasterDataService masterData;
    private final StockOpnameService stockOpnames;
    private final MenuPackageService menuPackages;
    private final PackageOrderService packageOrders;
    private final ReportExportService reports;
    private final ConfigurableApplicationContext context;
    private final JdbcTemplate jdbc;

    public SwingDesktopRunner(UserRepository users, RoleRepository roles,
                              UserAdministrationService userAdministration, PasswordEncoder passwordEncoder,
                              InventoryService inventory, MasterDataService masterData,
                              StockOpnameService stockOpnames, MenuPackageService menuPackages,
                              PackageOrderService packageOrders, ReportExportService reports,
                              ConfigurableApplicationContext context, JdbcTemplate jdbc) {
        this.users = users;
        this.roles = roles;
        this.userAdministration = userAdministration;
        this.passwordEncoder = passwordEncoder;
        this.inventory = inventory;
        this.masterData = masterData;
        this.stockOpnames = stockOpnames;
        this.menuPackages = menuPackages;
        this.packageOrders = packageOrders;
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
                        menuPackages, packageOrders, reports, users, roles, userAdministration, context, jdbc);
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
            JPasswordField password = new JPasswordField(20);
            JPasswordField confirmation = new JPasswordField(20);
            JPanel form = formPanel();
            addField(form, "Nama pengguna", username);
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
            try {
                userAdministration.createUser(username.getText(), rawPassword, admin.getId());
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
            JTextField username = new JTextField(20);
            JPasswordField password = new JPasswordField(20);
            JPanel form = formPanel();
            addField(form, "Nama pengguna", username);
            addField(form, "Password", password);
            int result = JOptionPane.showConfirmDialog(null, form, "Masuk ke Inventori F&B",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return null;
            User user = users.findByUsername(username.getText().trim()).orElse(null);
            if (user != null && user.isEnabled()
                    && passwordEncoder.matches(new String(password.getPassword()), user.getPassword())) {
                return user;
            }
            JOptionPane.showMessageDialog(null, "Nama pengguna atau password salah.", "Gagal masuk",
                    JOptionPane.WARNING_MESSAGE);
        }
        return null;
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
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException exception) {
            log.debug("Look and feel sistem tidak tersedia; memakai tampilan Swing bawaan.", exception);
        }
        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", new Font("Segoe UI", Font.BOLD, 12));
    }

    private static String safeMessage(RuntimeException exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? "Data tidak dapat disimpan." : message;
    }
}
