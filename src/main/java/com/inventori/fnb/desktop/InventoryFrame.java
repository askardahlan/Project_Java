package com.inventori.fnb.desktop;

import com.inventori.fnb.dto.IncomingGoodsReportRow;
import com.inventori.fnb.entity.*;
import com.inventori.fnb.repository.*;
import com.inventori.fnb.service.*;
import com.formdev.flatlaf.FlatClientProperties;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.GridBagConstraints;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

final class InventoryFrame extends JFrame {
    private static final Color GREEN = new Color(17, 61, 46);
    private static final Color PAGE = new Color(248, 249, 250);
    private static final Color MUTED = new Color(102, 115, 106);
    private static final Color BORDER = new Color(224, 232, 226);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);

    private final User user;
    private final Set<String> authorities;
    private final InventoryService inventory;
    private final MasterDataService masterData;
    private final StockOpnameService stockOpnames;
    private final MenuPackageService menuPackages;
    private final ReportExportService reports;
    private final UserRepository users;
    private final RoleRepository roles;
    private final UserAdministrationService userAdministration;
    private final ConfigurableApplicationContext context;
    private final JdbcTemplate jdbc;
    private final Runnable onLogout;
    private boolean logoutRequested;
    private final ItemRepository itemRepository;
    private final SupplierRepository supplierRepository;
    private final ItemBatchRepository batchRepository;
    private final StockMovementRepository movementRepository;
    private final CashierTransactionRepository cashierTransactionRepository;
    private final com.inventori.fnb.service.SupplierItemPriceService supplierItemPrices;
    private final StockOpnameRepository opnameRepository;
    private final MenuPackageRepository packageRepository;
    private final AlertNotificationRepository alertRepository;
    private final AlertService alertService;
    private final AlertInboxService alertInbox;
    private final SupplierPortalService supplierPortal;
    private final PasswordResetService passwordResets;
    private final LowStockEmailService lowStockEmails;
    private final ResendEmailService resendEmails;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);
    private final Map<String, String> pageTitles = new LinkedHashMap<>();
    private final Map<String, JButton> navigationButtons = new LinkedHashMap<>();
    private final Map<String, JButton> dashboardFilterButtons = new LinkedHashMap<>();
    private String currentPageId = "dashboard";
    private final JLabel pageTitle = new JLabel("Dashboard");
    private JLabel notificationBadge;
    private JPanel dashboardPage;
    private JPanel itemsPage;
    private JPanel suppliersPage;
    private JPanel goodsInPage;
    private JPanel goodsOutPage;
    private JPanel opnamePage;
    private JPanel packagesPage;
    private JPanel reportsPage;
    private JPanel usersPage;
    private JPanel dashboardStatCards;
    private JPanel dashboardAlertRows;
    private JPanel itemCardsGrid;
    private JLabel dashboardAlertCount;
    private String dashboardAlertFilter = "Semua";
    private final List<JLabel> statValues = new ArrayList<>();
    private JComboBox<ItemChoice> goodsInItem;
    private JComboBox<MenuPackageChoice> goodsOutMenu;
    private JComboBox<ItemChoice> opnameItem;
    private JComboBox<SupplierChoice> goodsInSupplier;
    private JComboBox<LookupChoice> baseUnit;
    private JComboBox<LookupChoice> itemCategory;
    private JComboBox<RoleChoice> userRole;
    private JComboBox<String> reportType;
    private JLabel reportSubtitleLabel;
    private JLabel reportCountBadge;
    private JTextField goodsInDate;
    private JTextField goodsInQuantity;
    private JTextField goodsInPrice;
    private JTextField goodsOutQuantity;
    private JTextField opnameQuantity;
    private JLabel goodsInUnitLabel;
    private JLabel opnameUnitLabel;
    private JTable itemsTable;
    private JTextField itemSearch;
    private JTable suppliersTable;
    private JTable goodsInTable;
    private JTable goodsOutTable;
    private JTable opnamesTable;
    private JTable packagesTable;
    private JTable packageComponentsTable;
    private JLabel packageCountLabel;
    private JLabel packageDetailTitle;
    private JLabel packageDetailStatus;
    private JLabel packageDetailSummary;
    private TableRowSorter<DefaultTableModel> packageSorter;
    private boolean refreshingPackages;
    private JTable usersTable;
    private JTable supplierDeliveriesTable;
    private JTable reportTable;
    private JTextField reportStart;
    private JTextField reportEnd;
    private JComboBox<Integer> reportDays;

    InventoryFrame(User user, InventoryService inventory, MasterDataService masterData,
                   StockOpnameService stockOpnames, MenuPackageService menuPackages,
                   ReportExportService reports,
                   UserRepository users, RoleRepository roles, UserAdministrationService userAdministration,
                   ConfigurableApplicationContext context, JdbcTemplate jdbc, Runnable onLogout) {
        super("Inventori F&B");
        this.user = user;
        this.authorities = user.getAuthorities().stream().map(a -> a.getAuthority()).collect(Collectors.toUnmodifiableSet());
        this.inventory = inventory;
        this.masterData = masterData;
        this.stockOpnames = stockOpnames;
        this.menuPackages = menuPackages;
        this.reports = reports;
        this.users = users;
        this.roles = roles;
        this.userAdministration = userAdministration;
        this.context = context;
        this.jdbc = jdbc;
        this.onLogout = onLogout;
        this.itemRepository = context.getBean(ItemRepository.class);
        this.supplierRepository = context.getBean(SupplierRepository.class);
        this.batchRepository = context.getBean(ItemBatchRepository.class);
        this.movementRepository = context.getBean(StockMovementRepository.class);
        this.cashierTransactionRepository = context.getBean(CashierTransactionRepository.class);
        this.supplierItemPrices = context.getBean(com.inventori.fnb.service.SupplierItemPriceService.class);
        this.opnameRepository = context.getBean(StockOpnameRepository.class);
        this.packageRepository = context.getBean(MenuPackageRepository.class);
        this.alertRepository = context.getBean(AlertNotificationRepository.class);
        this.alertService = context.getBean(AlertService.class);
        this.alertInbox = context.getBean(AlertInboxService.class);
        this.supplierPortal = context.getBean(SupplierPortalService.class);
        this.passwordResets = context.getBean(PasswordResetService.class);
        this.lowStockEmails = context.getBean(LowStockEmailService.class);
        this.resendEmails = context.getBean(ResendEmailService.class);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1420, 900);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildWorkspace(), BorderLayout.CENTER);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) {
                if (!logoutRequested) context.close();
            }
        });
        navigate("dashboard");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER), new EmptyBorder(20, 14, 18, 14)));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        addNavGroup(sidebar, "MENU UTAMA", List.of(
                nav("dashboard", "Dashboard", allRoles()),
                nav("items", "Barang", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE", "ROLE_PURCHASING")),
                nav("suppliers", "Supplier", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE", "ROLE_PURCHASING")),
                nav("goods-in", "Barang Masuk", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE", "ROLE_PURCHASING")),
                nav("goods-out", "Barang Keluar", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE", "ROLE_CASHIER")),
                nav("opname", "Stock Opname", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE")),
                nav("packages", "Resep", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE")),
                nav("reports", "Laporan", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE", "ROLE_PURCHASING")),
                nav("supplier-portal", "Portal Supplier", roles("ROLE_SUPPLIER")),
                nav("users", "Pengguna & role", roles("ROLE_SUPER_ADMIN"))));
        sidebar.add(Box.createVerticalGlue());
        JButton logout = navButton("Keluar");
        logout.addActionListener(event -> {
            logoutRequested = true;
            SecurityContextHolder.clearContext();
            dispose();
            onLogout.run();
        });
        sidebar.add(logout);
        return sidebar;
    }

    private void addNavGroup(JPanel sidebar, String label, List<Nav> links) {
        JLabel groupLabel = new JLabel(label);
        groupLabel.setForeground(new Color(119, 144, 129));
        groupLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        groupLabel.setBorder(new EmptyBorder(0, 8, 8, 0));
        groupLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(groupLabel);
        for (Nav link : links) {
            if (!hasAny(link.authorities)) continue;
            JButton button = navButton(link.title);
            navigationButtons.put(link.id, button);
            button.addActionListener(event -> navigate(link.id));
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(button);
        }
        sidebar.add(Box.createVerticalStrut(18));
    }

    private JButton navButton(String text) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(new Color(55, 68, 60));
        button.setBackground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 12; focusWidth: 0; borderWidth: 0;");
        button.setBorder(new EmptyBorder(10, 12, 10, 12));
        button.setFocusPainted(false);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent event) {
                if (!GREEN.equals(button.getBackground())) button.setBackground(new Color(240, 245, 241));
            }
            @Override public void mouseExited(java.awt.event.MouseEvent event) { updateNavigationStyles(); }
        });
        return button;
    }

    private void updateNavigationStyles() {
        navigationButtons.forEach((id, button) -> {
            boolean active = id.equals(currentPageId);
            button.setBackground(active ? GREEN : Color.WHITE);
            button.setForeground(active ? Color.WHITE : new Color(55, 68, 60));
            button.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
        });
    }

    private JPanel buildWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(PAGE);
        workspace.add(buildTopBar(), BorderLayout.NORTH);
        pages.setBackground(PAGE);
        pages.setBorder(new EmptyBorder(8, 34, 28, 34));
        register("dashboard", "Dashboard", dashboardPage = buildDashboard());
        register("items", "Barang", itemsPage = buildItemsPage());
        register("suppliers", "Supplier", suppliersPage = buildSuppliersPage());
        register("goods-in", "Barang masuk", goodsInPage = buildGoodsInPage());
        register("goods-out", "Barang Keluar", goodsOutPage = buildGoodsOutPage());
        register("opname", "Stock opname", opnamePage = buildOpnamePage());
        register("packages", "Menu Resep", packagesPage = buildPackagesPage());
        register("reports", "Laporan", reportsPage = buildReportsPage());
        register("supplier-portal", "Portal Supplier", buildSupplierPortalPage());
        register("users", "Pengguna & role", usersPage = buildUsersPage());
        workspace.add(pages, BorderLayout.CENTER);
        return workspace;
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(12, 26, 12, 26)));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JLabel icon = new JLabel("✦"); icon.setOpaque(true); icon.setBackground(new Color(220, 252, 231)); icon.setForeground(GREEN);
        icon.setHorizontalAlignment(SwingConstants.CENTER); icon.setPreferredSize(new Dimension(34, 34)); icon.setFont(new Font("Segoe UI", Font.BOLD, 18));
        icon.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");
        JLabel brand = new JLabel("Ayam Basah Inventory"); brand.setForeground(new Color(23, 33, 27)); brand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        pageTitle.setForeground(MUTED); pageTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titles.add(icon); titles.add(brand); titles.add(new JLabel("·")); titles.add(pageTitle);
        top.add(titles, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        JPanel notification = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0)); notification.setOpaque(false);
        JButton bell = secondaryButton("\uD83D\uDD14");
        bell.setToolTipText("Lihat notifikasi inventaris aktif");
        bell.getAccessibleContext().setAccessibleName("Notifikasi inventaris");
        bell.addActionListener(event -> showNotifications());
        notificationBadge = new JLabel(String.valueOf(alertInbox.unreadCount(user.getId())), SwingConstants.CENTER);
        notificationBadge.setOpaque(true); notificationBadge.setBackground(new Color(220, 53, 69)); notificationBadge.setForeground(Color.WHITE);
        notificationBadge.setFont(new Font("Segoe UI", Font.BOLD, 10)); notificationBadge.setPreferredSize(new Dimension(20, 20));
        notificationBadge.putClientProperty(FlatClientProperties.STYLE, "arc: 999;");
        notification.add(bell); notification.add(notificationBadge);
        JLabel identity = new JLabel(user.getUsername() + "  ·  " + roleLabel());
        identity.setOpaque(true); identity.setBackground(Color.WHITE); identity.setForeground(GREEN);
        identity.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(6, 12, 6, 12)));
        identity.putClientProperty(FlatClientProperties.STYLE, "arc: 16;");
        identity.setFont(new Font("Segoe UI", Font.BOLD, 11));
        JLabel date = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"))));
        right.add(notification); right.add(identity);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private void register(String id, String title, JPanel page) {
        pageTitles.put(id, title);
        page.setBackground(PAGE);
        pages.add(page, id);
    }

    private void navigate(String id) {
        currentPageId = id;
        updateNavigationStyles();
        cardLayout.show(pages, id);
        pageTitle.setText(pageTitles.getOrDefault(id, "Dashboard"));
        refreshPage(id);
    }

    private void refreshPage(String id) {
        try {
            switch (id) {
                case "dashboard" -> refreshDashboard();
                case "items" -> refreshItems();
                case "suppliers" -> refreshSuppliers();
                case "goods-in" -> refreshGoodsIn();
                case "goods-out" -> refreshGoodsOut();
                case "opname" -> refreshOpnames();
                case "packages" -> refreshPackages();
                case "users" -> refreshUsers();
                case "supplier-portal" -> refreshSupplierPortal();
                default -> { }
            }
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private JPanel buildDashboard() {
        JPanel page = pagePanel("Posisi stok dan peringatan aktif.");
        JPanel content = new JPanel(); content.setOpaque(false); content.setBorder(new EmptyBorder(0, 0, 10, 0));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        JPanel welcome = new JPanel(new BorderLayout(12, 10)); welcome.setBackground(Color.WHITE);
        welcome.putClientProperty(FlatClientProperties.STYLE, "arc: 16; background: #FFFFFF;");
        welcome.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER, 1, true), new EmptyBorder(18, 20, 18, 20)));
        JPanel greeting = new JPanel(); greeting.setOpaque(false); greeting.setLayout(new BoxLayout(greeting, BoxLayout.Y_AXIS));
        JLabel tag = new JLabel("DASHBOARD  ·  " + roleLabel()); tag.setOpaque(true); tag.setBackground(new Color(220, 252, 231));
        tag.setForeground(GREEN); tag.setFont(new Font("Segoe UI", Font.BOLD, 10)); tag.setBorder(new EmptyBorder(5, 9, 5, 9));
        tag.putClientProperty(FlatClientProperties.STYLE, "arc: 16;");
        JLabel title = new JLabel("Selamat datang, " + user.getUsername()); title.setForeground(new Color(23, 33, 27)); title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        JLabel subtitle = new JLabel("Pantau stok dan tindak lanjuti peringatan inventaris Anda."); subtitle.setForeground(MUTED); subtitle.setFont(BODY_FONT);
        greeting.add(tag); greeting.add(Box.createVerticalStrut(7)); greeting.add(title); greeting.add(Box.createVerticalStrut(5)); greeting.add(subtitle);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); actions.setOpaque(false);
        JButton goodsIn = outlineButton("+ Barang Masuk"); goodsIn.addActionListener(event -> navigate("goods-in"));
        JButton checkAlerts = primaryButton("Jalankan Cek Alert & Kirim Email Sekarang");
        checkAlerts.addActionListener(event -> {
            try { alertService.refreshAlerts(); refreshDashboard(); }
            catch (RuntimeException exception) { showError(exception); }
        });
        actions.add(goodsIn); actions.add(checkAlerts); welcome.add(greeting, BorderLayout.CENTER); welcome.add(actions, BorderLayout.EAST);
        content.add(welcome); content.add(Box.createVerticalStrut(15));

        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0)); cards.setOpaque(false); dashboardStatCards = cards;
        cards.add(statCard("JENIS BARANG", "0", "SKU aktif yang dikelola", new Color(220, 252, 231), BORDER, "▦"));
        cards.add(statCard("STOK MINIMUM", "0", "Barang pada atau di bawah batas minimum", new Color(255, 247, 221), new Color(245, 158, 11), "!"));
        cards.add(statCard("BARANG KEDALUWARSA / DEKAT", "0", "Stok dengan tanggal kedaluwarsa ≤ 7 hari", new Color(254, 226, 226), BORDER, "◷"));
        content.add(cards); content.add(Box.createVerticalStrut(15));

        JPanel alertPanel = new JPanel(new BorderLayout(0, 10)); alertPanel.setBackground(Color.WHITE);
        alertPanel.putClientProperty(FlatClientProperties.STYLE, "arc: 16; background: #FFFFFF;");
        alertPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER, 1, true), new EmptyBorder(15, 17, 15, 17)));
        JPanel heading = new JPanel(new BorderLayout()); heading.setOpaque(false);
        JLabel titleLabel = new JLabel("Peringatan aktif"); titleLabel.setForeground(new Color(23, 33, 27)); titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        dashboardAlertCount = new JLabel("0 peringatan"); dashboardAlertCount.setForeground(MUTED); dashboardAlertCount.setFont(BODY_FONT);
        heading.add(titleLabel, BorderLayout.WEST); heading.add(dashboardAlertCount, BorderLayout.EAST);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0)); filters.setOpaque(false);
        for (String filter : List.of("Semua", "Stok Minimum", "Tanggal Kedaluwarsa")) {
            JButton pill = secondaryButton(filter); dashboardFilterButtons.put(filter, pill);
            pill.addActionListener(event -> { dashboardAlertFilter = filter; updateDashboardFilterStyles(); refreshDashboard(); }); filters.add(pill);
        }
        JPanel header = new JPanel(); header.setOpaque(false); header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(heading); header.add(Box.createVerticalStrut(8)); header.add(filters);
        dashboardAlertRows = new JPanel(); dashboardAlertRows.setOpaque(false); dashboardAlertRows.setLayout(new BoxLayout(dashboardAlertRows, BoxLayout.Y_AXIS));
        alertPanel.add(header, BorderLayout.NORTH); alertPanel.add(dashboardAlertRows, BorderLayout.CENTER); content.add(alertPanel);
        updateDashboardFilterStyles();
        page.add(new JScrollPane(content), BorderLayout.CENTER);
        return page;
    }

    private void updateDashboardFilterStyles() {
        dashboardFilterButtons.forEach((filter, button) -> {
            boolean selected = filter.equals(dashboardAlertFilter);
            button.setBackground(selected ? GREEN : Color.WHITE);
            button.setForeground(selected ? Color.WHITE : MUTED);
        });
    }

    private void refreshDashboard() {
        setStat(0, String.valueOf(itemRepository.findAllByActiveTrueOrderByNameAsc().size()));
        setStat(1, String.valueOf(itemRepository.findAllWithLowStock().size()));
        setStat(2, String.valueOf(batchRepository.findByRemainingQtyGreaterThanAndExpiredDateLessThanEqualOrderByExpiredDateAscIdAsc(
                BigDecimal.ZERO, LocalDate.now().plusDays(7)).size()));
        List<AlertNotification> alerts = alertRepository.findByActiveTrue().stream().filter(alert -> switch (dashboardAlertFilter) {
            case "Stok Minimum" -> alert.getKind() == AlertNotification.Kind.LOW_STOCK;
            case "Tanggal Kedaluwarsa" -> alert.getKind() != AlertNotification.Kind.LOW_STOCK;
            default -> true;
        }).toList();
        refreshNotificationCount();
        dashboardAlertCount.setText(alerts.size() + " peringatan"); dashboardAlertRows.removeAll();
        for (AlertNotification alert : alerts) {
            JPanel row = new JPanel(new BorderLayout(12, 0)); row.setOpaque(false);
            row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(9, 2, 9, 2)));
            String itemName = alert.getItem() == null ? "Barang" : alert.getItem().getName();
            JLabel thumb = new JLabel(itemName.substring(0, 1).toUpperCase(Locale.ROOT), SwingConstants.CENTER);
            thumb.setOpaque(true); thumb.setBackground(new Color(239, 244, 239)); thumb.setForeground(GREEN); thumb.setFont(new Font("Segoe UI", Font.BOLD, 16)); thumb.setPreferredSize(new Dimension(42, 42));
            if (alert.getItem() != null && alert.getItem().getImagePath() != null) {
                java.io.File imageFile = new java.io.File(alert.getItem().getImagePath());
                if (imageFile.isFile()) {
                    Image image = new ImageIcon(imageFile.getAbsolutePath()).getImage().getScaledInstance(42, 42, Image.SCALE_SMOOTH);
                    thumb.setText(""); thumb.setIcon(new ImageIcon(image));
                }
            }
            thumb.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");
            JPanel detail = new JPanel(); detail.setOpaque(false); detail.setLayout(new BoxLayout(detail, BoxLayout.Y_AXIS));
            String kind = alert.getKind() == AlertNotification.Kind.LOW_STOCK ? "LOW_STOCK" : alert.getKind().name();
            JLabel badge = new JLabel(kind); badge.setOpaque(true); badge.setBackground(new Color(254, 226, 226));
            badge.setForeground(new Color(171, 49, 49)); badge.setFont(new Font("Segoe UI", Font.BOLD, 10)); badge.setBorder(new EmptyBorder(3, 7, 3, 7));
            badge.putClientProperty(FlatClientProperties.STYLE, "arc: 12;");
            JLabel name = new JLabel(itemName); name.setForeground(new Color(23, 33, 27)); name.setFont(new Font("Segoe UI", Font.BOLD, 13));
            String stockInfo = alert.getMessage();
            if (alert.getKind() == AlertNotification.Kind.LOW_STOCK && alert.getItem() != null) {
                Item item = alert.getItem();
                stockInfo = "Sisa stok: " + quantity(item.getCurrentStock()) + " " + item.getBaseUnit() + " · Batas minimum tercapai";
            }
            JLabel info = new JLabel(stockInfo); info.setForeground(MUTED); info.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            detail.add(badge); detail.add(name); detail.add(info); row.add(thumb, BorderLayout.WEST); row.add(detail, BorderLayout.CENTER);
            if (alert.getKind() == AlertNotification.Kind.LOW_STOCK && hasAny(roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE", "ROLE_PURCHASING"))) {
                JButton receive = outlineButton("+ Input Barang Masuk"); receive.addActionListener(event -> navigate("goods-in")); row.add(receive, BorderLayout.EAST);
            }
            dashboardAlertRows.add(row);
        }
        if (alerts.isEmpty()) dashboardAlertRows.add(new JLabel("Tidak ada peringatan aktif."));
        dashboardAlertRows.revalidate(); dashboardAlertRows.repaint();
    }

    private void refreshNotificationCount() {
        if (notificationBadge != null) {
            long count = alertInbox.unreadCount(user.getId());
            notificationBadge.setText(count > 99 ? "99+" : String.valueOf(count));
            notificationBadge.setToolTipText(count + " notifikasi belum dibaca");
        }
    }

    private void showNotifications() {
        try {
            JTable table = table("ID", "Status", "Jenis", "Notifikasi", "Waktu");
            table.getColumnModel().removeColumn(table.getColumnModel().getColumn(0));
            Runnable reload = () -> {
                fill(table, alertInbox.activeForUser(user.getId()).stream().map(alert -> new Object[]{
                        alert.id(), alert.read() ? "Dibaca" : "Baru", alert.kind().name(), alert.message(),
                        formatInstant(alert.createdAt())
                }).toList());
                refreshNotificationCount();
            };
            reload.run();

            JPanel content = new JPanel(new BorderLayout(0, 12));
            content.setBorder(new EmptyBorder(14, 14, 10, 14));
            content.add(new JScrollPane(table), BorderLayout.CENTER);
            JPanel actions = actionBar();
            JButton refresh = secondaryButton("Muat ulang");
            refresh.addActionListener(event -> {
                try { reload.run(); }
                catch (RuntimeException exception) { showError(exception); }
            });
            JButton markRead = secondaryButton("Tandai dibaca");
            markRead.addActionListener(event -> updateSelectedAlertReadState(table, true, reload));
            JButton markUnread = secondaryButton("Tandai belum dibaca");
            markUnread.addActionListener(event -> updateSelectedAlertReadState(table, false, reload));
            JButton markAllRead = secondaryButton("Tandai semua dibaca");
            markAllRead.addActionListener(event -> {
                try { alertInbox.markAllRead(user.getId()); reload.run(); }
                catch (RuntimeException exception) { showError(exception); }
            });
            JButton openDashboard = primaryButton("Buka dashboard");
            openDashboard.addActionListener(event -> {
                Window window = SwingUtilities.getWindowAncestor(content);
                if (window != null) window.dispose();
                navigate("dashboard");
            });
            JButton close = secondaryButton("Tutup");
            close.addActionListener(event -> {
                Window window = SwingUtilities.getWindowAncestor(content);
                if (window != null) window.dispose();
            });
            actions.add(refresh); actions.add(markRead); actions.add(markUnread); actions.add(markAllRead);
            actions.add(openDashboard); actions.add(close);
            content.add(actions, BorderLayout.SOUTH);

            JDialog dialog = new JDialog(this, "Notifikasi inventaris", true);
            dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            dialog.setContentPane(content);
            dialog.setSize(760, 430);
            dialog.setMinimumSize(new Dimension(560, 320));
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private void updateSelectedAlertReadState(JTable table, boolean read, Runnable reload) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            showError(new IllegalArgumentException("Pilih notifikasi terlebih dahulu."));
            return;
        }
        try {
            int modelRow = table.convertRowIndexToModel(selectedRow);
            Long alertId = ((Number) table.getModel().getValueAt(modelRow, 0)).longValue();
            if (read) alertInbox.markRead(alertId, user.getId());
            else alertInbox.markUnread(alertId, user.getId());
            reload.run();
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private JPanel buildItemsPage() {
        JPanel page = pagePanel("Master barang mengikuti SKU, kategori, satuan, stok minimum, dan pelacakan kedaluwarsa.");
        page.setBorder(new EmptyBorder(4, 4, 4, 4));
        itemsTable = table("SKU", "Nama barang", "Kategori", "Satuan", "Harga satuan", "Stok", "Minimum", "Perishable");
        JPanel header = new JPanel(new BorderLayout()); header.setOpaque(false);
        JPanel titles = new JPanel(); titles.setOpaque(false); titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("MASTER DATA"); eyebrow.setForeground(GREEN); eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 11));
        JLabel title = new JLabel("Barang"); title.setForeground(new Color(23, 33, 27)); title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        titles.add(eyebrow); titles.add(Box.createVerticalStrut(3)); titles.add(title);
        JPanel actions = actionBar();
        itemSearch = new JTextField(18);
        itemSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari SKU atau nama barang");
        itemSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent event) { refreshItems(); }
            public void removeUpdate(javax.swing.event.DocumentEvent event) { refreshItems(); }
            public void changedUpdate(javax.swing.event.DocumentEvent event) { refreshItems(); }
        });
        actions.add(itemSearch);
        JButton add = primaryButton("Tambah Barang");
        add.addActionListener(event -> showItemEditor(null));
        add.putClientProperty(FlatClientProperties.STYLE, "arc: 14; focusWidth: 0;");
        if (hasAny(roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE"))) actions.add(add);
        header.add(titles, BorderLayout.WEST); header.add(actions, BorderLayout.EAST);
        ItemCardGrid grid = new ItemCardGrid(); grid.setBackground(PAGE);
        itemCardsGrid = grid;
        itemCardsGrid.setBorder(new EmptyBorder(4, 2, 18, 2));
        JScrollPane scroll = new JScrollPane(itemCardsGrid, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder()); scroll.getViewport().setBackground(PAGE);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent event) {
                grid.setColumnCount(scroll.getViewport().getWidth() >= 1040 ? 3 : 2);
            }
        });
        page.add(header, BorderLayout.NORTH); page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    private void refreshItems() {
        String search = itemSearch == null ? "" : itemSearch.getText().trim().toLowerCase(Locale.ROOT);
        List<Item> items = itemRepository.findAllByActiveTrueOrderByNameAsc().stream()
                .filter(item -> search.isEmpty() || item.getSku().toLowerCase(Locale.ROOT).contains(search)
                        || item.getName().toLowerCase(Locale.ROOT).contains(search)).toList();
        fill(itemsTable, items.stream()
                .map(item -> new Object[]{item.getSku(), item.getName(), categoryName(item.getCategory()), item.getBaseUnit(),
                        rupiah(item.getUnitPrice()), quantity(item.getCurrentStock()), quantity(item.getMinStock()), item.isPerishable() ? "Ya" : "Tidak"}).toList());
        itemCardsGrid.removeAll();
        for (int index = 0; index < items.size(); index++) itemCardsGrid.add(buildItemCard(items.get(index), index));
        itemCardsGrid.revalidate(); itemCardsGrid.repaint();
    }

    private JPanel buildItemCard(Item item, int rowIndex) {
        JPanel card = new JPanel(new BorderLayout(12, 10)); card.setBackground(GREEN);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 24; background: #113D2E;");
        card.setBorder(new EmptyBorder(16, 16, 14, 16));

        JPanel imageBox = new JPanel(new BorderLayout()); imageBox.setBackground(Color.WHITE);
        imageBox.putClientProperty(FlatClientProperties.STYLE, "arc: 18; background: #FFFFFF;");
        imageBox.setPreferredSize(new Dimension(105, 112));
        JLabel image = itemImage(item); imageBox.add(image, BorderLayout.CENTER);

        JPanel infoPanel = new JPanel(); infoPanel.setOpaque(false); infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(item.getName()); name.setForeground(Color.WHITE);
        name.setFont(new Font("Segoe UI", Font.BOLD, 14)); name.setAlignmentX(Component.LEFT_ALIGNMENT);
        name.setToolTipText(item.getName());
        JPanel stockLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); stockLine.setOpaque(false);
        stockLine.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel stock = new JLabel("Stok: " + quantity(item.getCurrentStock()) + " " + item.getBaseUnit());
        stock.setForeground(Color.WHITE); stock.setFont(new Font("Segoe UI", Font.BOLD, 11)); stock.setAlignmentX(Component.LEFT_ALIGNMENT);
        boolean critical = item.getCurrentStock().compareTo(item.getMinimumStock()) <= 0;
        JLabel status = new JLabel(critical ? "KRITIS" : "AMAN", SwingConstants.CENTER); status.setOpaque(true);
        status.setBackground(Color.WHITE); status.setForeground(critical ? new Color(190, 45, 45) : new Color(17, 120, 68));
        status.setFont(new Font("Segoe UI", Font.BOLD, 10)); status.setBorder(new EmptyBorder(3, 7, 3, 7));
        status.putClientProperty(FlatClientProperties.STYLE, "arc: 14;");
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        stockLine.add(stock); stockLine.add(Box.createHorizontalStrut(8)); stockLine.add(status);
        infoPanel.add(name); addItemDetailGap(infoPanel, 8); infoPanel.add(stockLine); addItemDetailGap(infoPanel, 4);
        infoPanel.add(itemDetail("Minimum: " + quantity(item.getMinimumStock()) + " " + item.getBaseUnit())); addItemDetailGap(infoPanel, 4);
        infoPanel.add(itemDetail("Satuan: " + item.getBaseUnit())); addItemDetailGap(infoPanel, 4);
        infoPanel.add(itemDetail("Harga default: " + rupiah(item.getUnitPrice()))); addItemDetailGap(infoPanel, 4);
        infoPanel.add(itemDetail("Kategori: " + categoryName(item.getCategory())));

        JPanel center = new JPanel(new BorderLayout(12, 0)); center.setOpaque(false);
        JPanel infoContainer = new JPanel(new BorderLayout()); infoContainer.setOpaque(false);
        infoContainer.add(infoPanel, BorderLayout.NORTH);
        center.add(imageBox, BorderLayout.WEST); center.add(infoContainer, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout(6, 0)); footer.setOpaque(false);
        JLabel code = new JLabel(item.getSku()); code.setForeground(new Color(220, 239, 225)); code.setFont(new Font("Segoe UI", Font.BOLD, 11));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0)); controls.setOpaque(false);
        if (hasAny(roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE"))) {
         JButton edit = cardActionButton("Ubah", new Color(23, 33, 27));
         edit.setForeground(new Color(23, 33, 27)); // Warna teks hijau gelap kontras
        edit.addActionListener(event -> { selectItemRow(rowIndex); withSelected(itemsTable, () -> showItemEditor(findItem(selected(itemsTable, 0)))); });
        controls.add(edit);
        }
        if (hasAny(roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE"))) {
            JButton deactivate = cardActionButton("Nonaktifkan", new Color(179, 38, 38));
            deactivate.addActionListener(event -> { selectItemRow(rowIndex); deactivateSelectedItem(); });
            controls.add(deactivate);
        }
        footer.add(code, BorderLayout.WEST); footer.add(controls, BorderLayout.EAST);
        card.add(center, BorderLayout.CENTER); card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private static JLabel itemDetail(String text) {
        JLabel label = new JLabel(text); label.setForeground(new Color(228, 239, 230));
        label.setFont(new Font("Segoe UI", Font.BOLD, 10)); label.setAlignmentX(Component.LEFT_ALIGNMENT); return label;
    }

    private static void addItemDetailGap(JPanel panel, int height) {
        Box.Filler gap = (Box.Filler) Box.createRigidArea(new Dimension(0, height));
        gap.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(gap);
    }

    private JButton cardActionButton(String text, Color foreground) {
        JButton button = new JButton(text); button.setForeground(foreground); button.setBackground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 10)); button.putClientProperty(FlatClientProperties.STYLE, "arc: 12; focusWidth: 0;");
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true), new EmptyBorder(5, 8, 5, 8)));
        button.setFocusPainted(false); return button;
    }

    private JLabel itemImage(Item item) {
        JLabel label = new JLabel("IMG", SwingConstants.CENTER); label.setForeground(new Color(145, 158, 148));
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        ImageIcon icon = loadItemImage(item);
        if (icon != null) {
            Image scaled = icon.getImage().getScaledInstance(94, 100, Image.SCALE_SMOOTH);
            label.setText(""); label.setIcon(new ImageIcon(scaled));
        }
        return label;
    }

    private ImageIcon loadItemImage(Item item) {
        if (item.getImagePath() != null && !item.getImagePath().isBlank()) {
            java.io.File file = new java.io.File(item.getImagePath());
            if (file.isFile()) return new ImageIcon(file.getAbsolutePath());
            java.net.URL stored = getClass().getResource(item.getImagePath().startsWith("/") ? item.getImagePath() : "/" + item.getImagePath());
            if (stored != null) return new ImageIcon(stored);
        }
        String slug = item.getName().trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        for (String filename : List.of(item.getSku() + ".png", item.getSku() + ".jpg", slug + ".png", slug + ".jpg", slug + ".jpeg")) {
            java.net.URL image = getClass().getResource("/images/barang/" + filename);
            if (image != null) return new ImageIcon(image);
        }
        return null;
    }

    private void selectItemRow(int row) {
        if (row >= 0 && row < itemsTable.getRowCount()) itemsTable.setRowSelectionInterval(row, row);
    }

    private JPanel buildSuppliersPage() {
        JPanel page = pagePanel("Data pemasok yang dipakai saat mencatat penerimaan barang.");
        suppliersTable = table("ID", "Nama supplier", "Kontak", "Telepon", "Email", "Lead time", "Status");
        JPanel actions = actionBar();
        JButton add = primaryButton("Tambah supplier");
        JButton edit = secondaryButton("Ubah pilihan");
        JButton history = secondaryButton("Riwayat pasokan");
        JButton itemPrices = secondaryButton("SKU & harga");
        JButton deactivate = dangerButton("Nonaktifkan");
        add.addActionListener(event -> showSupplierEditor(null));
        edit.addActionListener(event -> withSelected(suppliersTable, () -> showSupplierEditor(findSupplier(selected(suppliersTable, 0)))));
        history.addActionListener(event -> withSelected(suppliersTable, () -> showSupplierHistory(Long.parseLong(selected(suppliersTable, 0)))));
        itemPrices.addActionListener(event -> withSelected(suppliersTable, () -> showSupplierItemPrices(findSupplier(selected(suppliersTable, 0)))));
        deactivate.addActionListener(event -> deactivateSelectedSupplier());
        actions.add(add); actions.add(edit); actions.add(deactivate); actions.add(itemPrices);
        actions.add(history);
        page.add(actions, BorderLayout.NORTH);
        page.add(contentPanel("Daftar supplier", suppliersTable), BorderLayout.CENTER);
        return page;
    }

    private void refreshSuppliers() {
        fill(suppliersTable, supplierRepository.findAllByActiveTrueOrderByNameAsc().stream()
                .map(supplier -> new Object[]{supplier.getId(), supplier.getName(), value(supplier.getContactName()),
                        value(supplier.getPhone()), value(supplier.getEmail()), supplier.getLeadTimeDays() + " hari", "Aktif"}).toList());
    }

    private JPanel buildGoodsInPage() {
        JPanel page = pagePanel("Pilih barang dari master data, lalu catat jumlah, supplier, harga beli, dan tanggal kedaluwarsa.");
        goodsInItem = new JComboBox<>();
        goodsInSupplier = new JComboBox<>();
        goodsInQuantity = new JTextField();
        goodsInUnitLabel = new JLabel();
        goodsInPrice = new JTextField("0");
        goodsInDate = new JTextField(); goodsInDate.setEditable(false);
        goodsInDate.setToolTipText("Pilih tanggal melalui kalender.");
        JButton goodsInCalendar = secondaryButton("Kalender");
        goodsInCalendar.addActionListener(event -> chooseGoodsInExpiryDate());
        goodsInDate.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) { chooseGoodsInExpiryDate(); }
        });
        JButton resetGoodsInDate = secondaryButton("Reset"); resetGoodsInDate.addActionListener(event -> goodsInDate.setText(""));
        JPanel expiryRow = new JPanel(new BorderLayout(8, 0)); expiryRow.setOpaque(false);
        expiryRow.add(goodsInDate, BorderLayout.CENTER);
        JPanel expiryActions = actionBar(); expiryActions.add(goodsInCalendar); expiryActions.add(resetGoodsInDate);
        expiryRow.add(expiryActions, BorderLayout.EAST);
        JTextField reference = new JTextField();
        JTextField documentPath = new JTextField();
        JButton browse = secondaryButton("Pilih file");
        browse.addActionListener(event -> chooseFile(documentPath));
        goodsInItem.addActionListener(event -> { updateBaseUnitLabel(goodsInItem, goodsInUnitLabel); updatePurchasePrice(); });
        goodsInSupplier.addActionListener(event -> updatePurchasePrice());
        JPanel form = formGrid();
        addFormField(form, "Barang", goodsInItem);
        addFormField(form, "Supplier", goodsInSupplier);
        JPanel qtyRow = new JPanel(new BorderLayout(8, 0)); qtyRow.setOpaque(false);
        qtyRow.add(goodsInQuantity, BorderLayout.CENTER); qtyRow.add(goodsInUnitLabel, BorderLayout.EAST);
        addFormField(form, "Jumlah masuk", qtyRow);
        addFormField(form, "Harga beli per unit (Rp)", goodsInPrice);
        addFormField(form, "Tanggal kedaluwarsa (YYYY-MM-DD)", expiryRow);
        addFormField(form, "Referensi / catatan", reference);
        JPanel docRow = new JPanel(new BorderLayout(8, 0)); docRow.setOpaque(false);
        docRow.add(documentPath, BorderLayout.CENTER); docRow.add(browse, BorderLayout.EAST);
        addFormField(form, "Referensi dokumen", docRow);
        JButton save = primaryButton("Simpan barang masuk");
        save.addActionListener(event -> receiveGoods(goodsInPrice, reference, documentPath));
        JPanel formPanel = contentPanel("Form penerimaan", form);
        formPanel.add(save, BorderLayout.SOUTH);
        goodsInTable = table("Waktu", "SKU", "Barang", "Supplier", "Jumlah", "Referensi");
        page.add(formPanel, BorderLayout.NORTH);
        page.add(contentPanel("Riwayat barang masuk", goodsInTable), BorderLayout.CENTER);
        return page;
    }

    private void refreshGoodsIn() {
        refreshItemChoices(goodsInItem);
        goodsInSupplier.removeAllItems();
        goodsInSupplier.addItem(new SupplierChoice(null, "Tanpa supplier"));
        supplierRepository.findAllByActiveTrueOrderByNameAsc()
                .forEach(supplier -> goodsInSupplier.addItem(new SupplierChoice(supplier.getId(), supplier.getName())));
        updateBaseUnitLabel(goodsInItem, goodsInUnitLabel);
        List<StockMovement> rows = movementRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(movement -> movement.getType() == StockMovement.Type.IN).limit(100).toList();
        fill(goodsInTable, rows.stream().map(m -> new Object[]{formatInstant(m.getCreatedAt()), m.getItem().getSku(),
                m.getItem().getName(),
                m.getBatch() == null || m.getBatch().getSupplier() == null ? "-" : m.getBatch().getSupplier().getName(),
                quantity(m.getQuantity()) + " " + m.getItem().getBaseUnit(), value(m.getReference())}).toList());
    }

    private void updatePurchasePrice() {
        if (goodsInPrice == null || goodsInItem == null || goodsInSupplier == null) return;
        if (!(goodsInItem.getSelectedItem() instanceof ItemChoice itemChoice)) return;
        Item item = itemRepository.findById(itemChoice.sku()).orElse(null);
        if (item == null) return;
        SupplierChoice supplierChoice = goodsInSupplier.getSelectedItem() instanceof SupplierChoice selected ? selected : null;
        BigDecimal selectedPrice = supplierChoice == null ? null
                : supplierItemPrices.priceFor(supplierChoice.id(), itemChoice.sku());
        goodsInPrice.setText(rupiahInput(selectedPrice == null ? item.getUnitPrice() : selectedPrice));
    }

    private void receiveGoods(JTextField price, JTextField reference, JTextField documentPath) {
        try {
            ItemChoice item = requiredChoice(goodsInItem, "Pilih barang.");
            SupplierChoice supplier = goodsInSupplier.getSelectedItem() instanceof SupplierChoice choice ? choice : null;
            BigDecimal entered = parseQuantity(goodsInQuantity.getText(), true);
            BigDecimal purchasePrice = parseMoney(price.getText());
            LocalDate expiry = parseOptionalDate(goodsInDate.getText());
            requireLength(reference.getText().trim(), 200, "Catatan penerimaan");
            if (item.perishable() && expiry == null) throw new IllegalArgumentException("Tanggal kedaluwarsa wajib untuk barang perishable.");
            if (documentPath.getText().length() > 255) throw new IllegalArgumentException("Lokasi referensi dokumen maksimal 255 karakter.");
            inventory.receive(item.sku(), supplier == null ? null : supplier.id(), entered, purchasePrice,
                    expiry, reference.getText().trim(), blankToNull(documentPath.getText()));
            goodsInQuantity.setText(""); price.setText("0"); goodsInDate.setText("");
            reference.setText(""); documentPath.setText("");
            refreshGoodsIn(); refreshDashboard();
            showSuccess("Penerimaan barang berhasil disimpan.");
        } catch (RuntimeException exception) { showError(exception); }
    }

    private JPanel buildGoodsOutPage() {
        JPanel page = pagePanel("Pilih menu resep dan jumlah porsi. Kebutuhan bahan dihitung dari resep dan stok dialokasikan dengan FEFO.");
        goodsOutMenu = new JComboBox<>();
        goodsOutQuantity = new JTextField("1");
        JTextField noMeja = new JTextField();
        JPanel form = formGrid();
        goodsOutMenu.setToolTipText("Pilih Menu Resep yang akan dipesan");
        addFormField(form, "Menu Resep", goodsOutMenu);
        addFormField(form, "Jumlah porsi", goodsOutQuantity);
        addFormField(form, "Nomor meja", noMeja);
        JButton save = primaryButton("Catat transaksi Kasir");
        save.addActionListener(event -> issueGoods(noMeja));
        JPanel formPanel = contentPanel("Transaksi Kasir", form);
        formPanel.add(save, BorderLayout.SOUTH);
        goodsOutTable = table("Waktu", "Menu", "Porsi", "Nomor struk", "No_meja");
        page.add(formPanel, BorderLayout.NORTH);
        page.add(contentPanel("Riwayat Kasir", goodsOutTable), BorderLayout.CENTER);
        return page;
    }

    private void refreshGoodsOut() {
        if (goodsOutMenu != null) {
            Long selectedId = goodsOutMenu.getSelectedItem() instanceof MenuPackageChoice selected ? selected.id() : null;
            goodsOutMenu.removeAllItems();
            menuPackages.activePackages().forEach(menu -> goodsOutMenu.addItem(new MenuPackageChoice(menu.getId(), menu.getName())));
            if (selectedId != null) for (int i = 0; i < goodsOutMenu.getItemCount(); i++) {
                if (goodsOutMenu.getItemAt(i).id() == selectedId) { goodsOutMenu.setSelectedIndex(i); break; }
            }
        }
        fill(goodsOutTable, cashierTransactionRepository.findAllByOrderByCreatedAtDesc().stream().limit(100)
                .map(tx -> new Object[]{formatInstant(tx.getCreatedAt()), tx.getMenuName(), quantity(tx.getPortions()),
                        tx.getNomorStruk(), tx.getNoMeja()}).toList());
    }

    private void issueGoods(JTextField noMeja) {
        try {
            MenuPackageChoice menu = goodsOutMenu.getSelectedItem() instanceof MenuPackageChoice choice ? choice : null;
            if (menu == null) throw new IllegalArgumentException("Pilih menu resep.");
            if (noMeja.getText().isBlank()) throw new IllegalArgumentException("No_meja wajib diisi.");
            requireLength(noMeja.getText().trim(), 40, "No_meja");
            BigDecimal portions = parseQuantity(goodsOutQuantity.getText(), true);
            menuPackages.activePackages().stream().filter(p -> p.getId().equals(menu.id())).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Menu resep sudah tidak aktif. Silakan pilih menu lain."));
            var transaction = context.getBean(PackageOrderService.class).processOrder(menu.id(), portions,
                    noMeja.getText().trim());
            goodsOutQuantity.setText("1"); noMeja.setText("");
            refreshGoodsOut(); refreshDashboard();
            showSuccess("Transaksi tersimpan dengan struk " + transaction.getNomorStruk()
                    + ". Kebutuhan bahan dipotong dari stok dengan FEFO.");
        } catch (RuntimeException exception) { showError(exception); }
    }

    private JPanel buildOpnamePage() {
        JPanel page = pagePanel("Catat stok fisik, kirim pengajuan, lalu setujui atau tolak sesuai hak akses.");
        opnameItem = new JComboBox<>();
        opnameQuantity = new JTextField();
        opnameUnitLabel = new JLabel();
        JComboBox<String> reason = new JComboBox<>(new String[]{"DAMAGED", "EXPIRED", "LOST", "INPUT_ERROR"});
        JTextField reference = new JTextField();
        opnameItem.addActionListener(event -> updateBaseUnitLabel(opnameItem, opnameUnitLabel));
        JPanel form = formGrid();
        addFormField(form, "Barang", opnameItem);
        JPanel qtyRow = new JPanel(new BorderLayout(8, 0)); qtyRow.setOpaque(false);
        qtyRow.add(opnameQuantity, BorderLayout.CENTER); qtyRow.add(opnameUnitLabel, BorderLayout.EAST);
        addFormField(form, "Jumlah fisik", qtyRow);
        addFormField(form, "Alasan selisih", reason);
        addFormField(form, "Referensi / catatan", reference);
        JButton submit = primaryButton("Kirim pengajuan opname");
        submit.addActionListener(event -> submitOpname(reason, reference));
        JPanel formPanel = contentPanel("Input stock opname", form);
        formPanel.add(submit, BorderLayout.SOUTH);
        opnamesTable = table("ID", "SKU", "Barang", "Stok sistem", "Fisik", "Selisih", "Alasan", "Status", "Diajukan oleh", "Waktu");
        JPanel actions = actionBar();
        JButton approve = primaryButton("Setujui pilihan");
        JButton reject = dangerButton("Tolak pilihan");
        approve.addActionListener(event -> decideOpname(true));
        reject.addActionListener(event -> decideOpname(false));
        if (hasAny(roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER"))) {
            actions.add(approve); actions.add(reject);
        }
        JPanel results = contentPanel("Hasil dan persetujuan opname", opnamesTable);
        results.add(actions, BorderLayout.SOUTH);
        page.add(formPanel, BorderLayout.NORTH);
        page.add(results, BorderLayout.CENTER);
        return page;
    }

    private void refreshOpnames() {
        refreshItemChoices(opnameItem);
        updateBaseUnitLabel(opnameItem, opnameUnitLabel);
        fill(opnamesTable, opnameRepository.findAllByOrderByCreatedAtDesc().stream().map(o -> new Object[]{o.getId(),
                o.getItem().getSku(), o.getItem().getName(), quantity(o.getBookQty()), quantity(o.getPhysicalQty()),
                quantity(o.getVariance()), o.getReason(), o.getStatus(), o.getSubmittedBy(), formatInstant(o.getCreatedAt())}).toList());
    }

    private void submitOpname(JComboBox<String> reason, JTextField reference) {
        try {
            ItemChoice item = requiredChoice(opnameItem, "Pilih barang.");
            requireLength(reference.getText().trim(), 200, "Referensi stock opname");
            BigDecimal physical = parseQuantity(opnameQuantity.getText(), false);
            stockOpnames.submit(item.sku(), physical, String.valueOf(reason.getSelectedItem()),
                    blankToNull(reference.getText()), user.getUsername());
            opnameQuantity.setText(""); reference.setText(""); refreshOpnames();
            showSuccess("Pengajuan stock opname dikirim.");
        } catch (RuntimeException exception) { showError(exception); }
    }

    private void decideOpname(boolean approve) {
        withSelected(opnamesTable, () -> {
            long id = Long.parseLong(selected(opnamesTable, 0));
            try {
                if (approve) stockOpnames.approve(id, user.getUsername());
                else stockOpnames.reject(id, user.getUsername());
                refreshOpnames(); refreshDashboard();
                showSuccess(approve ? "Pengajuan disetujui dan stok disesuaikan." : "Pengajuan ditolak.");
            } catch (RuntimeException exception) { showError(exception); }
        });
    }

    private JPanel buildPackagesPage() {
        Color canvasBg = new Color(248, 250, 252);
        Color cardBorder = new Color(226, 232, 240);
        Color darkGreen = new Color(22, 58, 40);
        Color mintBg = new Color(236, 253, 245);
        Color mintBorder = new Color(167, 243, 208);
        Color softRedBg = new Color(254, 242, 242);
        Color softRedText = new Color(185, 28, 28);
        Color softRedBorder = new Color(254, 202, 202);
        Color selectionBlue = new Color(29, 112, 184);
        Color mutedText = new Color(100, 116, 139);

        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBackground(canvasBg);
        page.setBorder(new EmptyBorder(14, 18, 18, 18));

        JButton add = new JButton("+ Tambah Menu Resep");
        add.setBackground(darkGreen);
        add.setForeground(Color.WHITE);
        add.setFont(BODY_FONT.deriveFont(Font.BOLD, 13f));
        add.setFocusPainted(false);
        add.setBorder(new EmptyBorder(8, 14, 8, 14));
        add.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        add.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        add.addActionListener(event -> showPackageEditor(null));

        JButton edit = new JButton("Ubah Resep");
        edit.setBackground(mintBg);
        edit.setForeground(darkGreen);
        edit.setFont(BODY_FONT.deriveFont(Font.BOLD, 13f));
        edit.setFocusPainted(false);
        edit.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(mintBorder, 1, true),
                new EmptyBorder(7, 13, 7, 13)));
        edit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        edit.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        edit.addActionListener(event -> withSelected(packagesTable, () -> showPackageEditor(findPackage(Long.parseLong(selected(packagesTable, 0))))));

        JButton delete = new JButton("Hapus Menu Resep");
        delete.setBackground(softRedBg);
        delete.setForeground(softRedText);
        delete.setFont(BODY_FONT.deriveFont(Font.BOLD, 13f));
        delete.setFocusPainted(false);
        delete.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(softRedBorder, 1, true),
                new EmptyBorder(7, 13, 7, 13)));
        delete.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        delete.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        delete.addActionListener(event -> deletePackage());

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);
        leftActions.add(add);
        leftActions.add(edit);
        leftActions.add(delete);

        JTextField searchField = new JTextField(20);
        searchField.setPreferredSize(new Dimension(240, 34));
        searchField.setFont(BODY_FONT);
        searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari menu resep...");

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        toolbar.add(leftActions, BorderLayout.WEST);
        toolbar.add(searchField, BorderLayout.EAST);

        packagesTable = table("ID", "Menu Resep", "Jml Bahan", "Status");
        packagesTable.setSelectionBackground(selectionBlue);
        packagesTable.setSelectionForeground(Color.WHITE);
        packagesTable.setRowHeight(36);
        packagesTable.setShowVerticalLines(false);
        packagesTable.setGridColor(cardBorder);
        packageSorter = new TableRowSorter<>((DefaultTableModel) packagesTable.getModel());
        packagesTable.setRowSorter(packageSorter);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void applyFilter() {
                String q = searchField.getText().trim();
                packageSorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(q), 1));
            }
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        packagesTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && !refreshingPackages) {
                selectPackageDetails();
            }
        });

        JPanel masterCard = new JPanel(new BorderLayout(0, 10));
        masterCard.setBackground(Color.WHITE);
        masterCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cardBorder, 1, true),
                new EmptyBorder(14, 16, 14, 16)));
        masterCard.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");

        JPanel masterHeader = new JPanel(new BorderLayout());
        masterHeader.setOpaque(false);
        JLabel masterTitle = new JLabel("Daftar Menu Resep");
        masterTitle.setFont(BODY_FONT.deriveFont(Font.BOLD, 15f));
        masterTitle.setForeground(new Color(15, 23, 42));
        packageCountLabel = new JLabel("0 Menu");
        packageCountLabel.setOpaque(true);
        packageCountLabel.setBackground(mintBg);
        packageCountLabel.setForeground(darkGreen);
        packageCountLabel.setFont(BODY_FONT.deriveFont(Font.BOLD, 12f));
        packageCountLabel.setBorder(new EmptyBorder(4, 10, 4, 10));
        packageCountLabel.putClientProperty(FlatClientProperties.STYLE, "arc: 999;");
        masterHeader.add(masterTitle, BorderLayout.WEST);
        masterHeader.add(packageCountLabel, BorderLayout.EAST);

        JScrollPane masterScroll = new JScrollPane(packagesTable);
        masterScroll.setBorder(BorderFactory.createLineBorder(cardBorder, 1));
        masterScroll.getViewport().setBackground(Color.WHITE);
        masterCard.add(masterHeader, BorderLayout.NORTH);
        masterCard.add(masterScroll, BorderLayout.CENTER);

        JPanel detailCard = new JPanel(new BorderLayout(0, 10));
        detailCard.setBackground(Color.WHITE);
        detailCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cardBorder, 1, true),
                new EmptyBorder(14, 16, 14, 16)));
        detailCard.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");

        JPanel detailHeaderLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        detailHeaderLeft.setOpaque(false);
        packageDetailTitle = new JLabel("Rincian Bahan: -");
        packageDetailTitle.setFont(BODY_FONT.deriveFont(Font.BOLD, 15f));
        packageDetailTitle.setForeground(new Color(15, 23, 42));
        packageDetailStatus = new JLabel("Aktif");
        packageDetailStatus.setOpaque(true);
        packageDetailStatus.setBackground(mintBg);
        packageDetailStatus.setForeground(darkGreen);
        packageDetailStatus.setFont(BODY_FONT.deriveFont(Font.BOLD, 11f));
        packageDetailStatus.setBorder(new EmptyBorder(3, 8, 3, 8));
        packageDetailStatus.putClientProperty(FlatClientProperties.STYLE, "arc: 999;");
        detailHeaderLeft.add(packageDetailTitle);
        detailHeaderLeft.add(packageDetailStatus);

        JButton addIngredient = new JButton("+ Tambah Bahan");
        addIngredient.setBackground(darkGreen);
        addIngredient.setForeground(Color.WHITE);
        addIngredient.setFont(BODY_FONT.deriveFont(Font.BOLD, 12f));
        addIngredient.setFocusPainted(false);
        addIngredient.setBorder(new EmptyBorder(6, 12, 6, 12));
        addIngredient.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addIngredient.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        addIngredient.addActionListener(event -> withSelected(packagesTable, () -> showPackageEditor(findPackage(Long.parseLong(selected(packagesTable, 0))))));

        JPanel detailHeader = new JPanel(new BorderLayout(8, 0));
        detailHeader.setOpaque(false);
        detailHeader.add(detailHeaderLeft, BorderLayout.WEST);
        detailHeader.add(addIngredient, BorderLayout.EAST);

        packageDetailSummary = new JLabel("ID Menu: -");
        packageDetailSummary.setOpaque(true);
        packageDetailSummary.setBackground(canvasBg);
        packageDetailSummary.setForeground(mutedText);
        packageDetailSummary.setFont(BODY_FONT.deriveFont(Font.BOLD, 12f));
        packageDetailSummary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cardBorder, 1, true),
                new EmptyBorder(7, 10, 7, 10)));

        JPanel detailTop = new JPanel(new BorderLayout(0, 8));
        detailTop.setOpaque(false);
        detailTop.add(detailHeader, BorderLayout.NORTH);
        detailTop.add(packageDetailSummary, BorderLayout.SOUTH);

        packageComponentsTable = table("SKU", "Nama Bahan", "Takaran", "Satuan");
        packageComponentsTable.setRowHeight(36);
        packageComponentsTable.setShowVerticalLines(false);
        packageComponentsTable.setGridColor(cardBorder);

        JScrollPane detailScroll = new JScrollPane(packageComponentsTable);
        detailScroll.setBorder(BorderFactory.createLineBorder(cardBorder, 1));
        detailScroll.getViewport().setBackground(Color.WHITE);

        detailCard.add(detailTop, BorderLayout.NORTH);
        detailCard.add(detailScroll, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, masterCard, detailCard);
        splitPane.setResizeWeight(0.55);
        splitPane.setDividerSize(10);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        splitPane.setOpaque(false);

        page.add(toolbar, BorderLayout.NORTH);
        page.add(splitPane, BorderLayout.CENTER);
        return page;
    }

    private void refreshPackages() {
        refreshingPackages = true;
        try {
            List<MenuPackage> active = packageRepository.findAllByActiveTrueOrderByNameAsc();
            fill(packagesTable, active.stream()
                    .map(p -> new Object[]{p.getId(), p.getName(), p.getComponents().size(), "Aktif"}).toList());
            if (packageCountLabel != null) {
                packageCountLabel.setText(active.size() + " Menu");
            }
            if (!active.isEmpty()) {
                packagesTable.setRowSelectionInterval(0, 0);
            }
        } finally {
            refreshingPackages = false;
        }
        selectPackageDetails();
        if (goodsOutMenu != null) refreshGoodsOut();
    }

    private void selectPackageDetails() {
        if (packageComponentsTable == null) return;
        int viewRow = packagesTable.getSelectedRow();
        if (viewRow < 0) {
            packageDetailTitle.setText("Rincian Bahan: -");
            packageDetailSummary.setText("ID Menu: -");
            fill(packageComponentsTable, List.of());
            return;
        }
        int modelRow = packagesTable.convertRowIndexToModel(viewRow);
        long id = Long.parseLong(String.valueOf(packagesTable.getModel().getValueAt(modelRow, 0)));
        MenuPackage recipe = findPackage(id);
        packageDetailTitle.setText("Rincian Bahan: " + recipe.getName());
        packageDetailSummary.setText("ID Menu: #" + recipe.getId() + "  ·  " + recipe.getComponents().size() + " Bahan");
        fill(packageComponentsTable, recipe.getComponents().stream()
                .map(c -> new Object[]{
                        c.getItem().getSku(),
                        c.getItem().getName(),
                        QuantityUnit.recipeQuantity(c.getQuantity(), c.getItem().getBaseUnit()).toPlainString(),
                        QuantityUnit.recipeUnit(c.getItem().getBaseUnit())
                }).toList());
    }

    private JPanel buildReportsPage() {
        Color canvasBg = new Color(248, 250, 252);
        Color cardBorder = new Color(226, 232, 240);
        Color primaryDarkGreen = new Color(11, 59, 36);
        Color softGreenBg = new Color(232, 245, 238);
        Color softGreenBorder = new Color(198, 230, 213);
        Color labelGray = new Color(100, 116, 139);

        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(canvasBg);
        page.setBorder(new EmptyBorder(16, 18, 18, 18));

        String[] availableReports = hasAny(roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE"))
                ? new String[]{"Barang masuk", "Pemakaian barang", "Barang kedaluwarsa"}
                : new String[]{"Barang masuk"};
        reportType = new JComboBox<>(availableReports);
        reportType.setPreferredSize(new Dimension(160, 36));
        reportType.setFont(BODY_FONT);

        reportStart = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 9);
        reportStart.setEditable(false);
        reportStart.setBackground(Color.WHITE);
        reportStart.setFont(BODY_FONT);

        reportEnd = new JTextField(LocalDate.now().toString(), 9);
        reportEnd.setEditable(false);
        reportEnd.setBackground(Color.WHITE);
        reportEnd.setFont(BODY_FONT);

        reportDays = new JComboBox<>(new Integer[]{7, 14, 30});
        reportDays.setPreferredSize(new Dimension(76, 36));
        reportDays.setFont(BODY_FONT);

        JPanel leftGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftGroup.setOpaque(false);
        leftGroup.add(labeledFilterField("Laporan", reportType, labelGray));
        leftGroup.add(labeledFilterField("Dari", buildDatePickerField(reportStart, cardBorder), labelGray));
        leftGroup.add(labeledFilterField("Sampai", buildDatePickerField(reportEnd, cardBorder), labelGray));
        leftGroup.add(labeledFilterField("Horizon hari", reportDays, labelGray));

        JButton load = new JButton("Tampilkan");
        load.setBackground(primaryDarkGreen);
        load.setForeground(Color.WHITE);
        load.setFont(BODY_FONT.deriveFont(Font.BOLD, 13f));
        load.setFocusPainted(false);
        load.setBorder(new EmptyBorder(0, 16, 0, 16));
        load.setPreferredSize(new Dimension(108, 36));
        load.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        load.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        load.addActionListener(event -> loadReport());

        JPanel loadWrapper = new JPanel(new BorderLayout(0, 4));
        loadWrapper.setOpaque(false);
        JLabel spacer = new JLabel(" ");
        spacer.setFont(BODY_FONT.deriveFont(Font.PLAIN, 11f));
        loadWrapper.add(spacer, BorderLayout.NORTH);
        loadWrapper.add(load, BorderLayout.SOUTH);
        leftGroup.add(loadWrapper);

        JButton csv = new JButton("Simpan CSV");
        csv.setBackground(softGreenBg);
        csv.setForeground(primaryDarkGreen);
        csv.setFont(BODY_FONT.deriveFont(Font.BOLD, 13f));
        csv.setFocusPainted(false);
        csv.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(softGreenBorder, 1, true),
                new EmptyBorder(0, 14, 0, 14)));
        csv.setPreferredSize(new Dimension(118, 36));
        csv.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        csv.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        csv.addActionListener(event -> exportReport(false));

        JButton pdf = new JButton("Simpan PDF");
        pdf.setBackground(softGreenBg);
        pdf.setForeground(primaryDarkGreen);
        pdf.setFont(BODY_FONT.deriveFont(Font.BOLD, 13f));
        pdf.setFocusPainted(false);
        pdf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(softGreenBorder, 1, true),
                new EmptyBorder(0, 14, 0, 14)));
        pdf.setPreferredSize(new Dimension(118, 36));
        pdf.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        pdf.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        pdf.addActionListener(event -> exportReport(true));

        JPanel rightGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightGroup.setOpaque(false);
        rightGroup.add(csv);
        rightGroup.add(pdf);

        JPanel rightWrapper = new JPanel(new BorderLayout(0, 4));
        rightWrapper.setOpaque(false);
        JLabel rightSpacer = new JLabel(" ");
        rightSpacer.setFont(BODY_FONT.deriveFont(Font.PLAIN, 11f));
        rightWrapper.add(rightSpacer, BorderLayout.NORTH);
        rightWrapper.add(rightGroup, BorderLayout.SOUTH);

        JPanel filterCard = new JPanel(new BorderLayout(12, 0));
        filterCard.setBackground(Color.WHITE);
        filterCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cardBorder, 1, true),
                new EmptyBorder(14, 16, 14, 16)));
        filterCard.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");
        filterCard.add(leftGroup, BorderLayout.WEST);
        filterCard.add(rightWrapper, BorderLayout.EAST);

        reportTable = table();
        reportTable.setShowVerticalLines(false);
        reportTable.setShowHorizontalLines(true);
        reportTable.setGridColor(cardBorder);
        reportTable.setRowHeight(40);
        reportTable.setIntercellSpacing(new Dimension(0, 1));
        reportTable.getTableHeader().setBackground(canvasBg);
        reportTable.getTableHeader().setForeground(labelGray);
        reportTable.getTableHeader().setFont(BODY_FONT.deriveFont(Font.BOLD, 12f));
        reportTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, cardBorder));

        JPanel resultsCard = new JPanel(new BorderLayout(0, 12));
        resultsCard.setBackground(Color.WHITE);
        resultsCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cardBorder, 1, true),
                new EmptyBorder(16, 18, 16, 18)));
        resultsCard.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");

        JPanel resultsHeader = new JPanel(new BorderLayout(12, 0));
        resultsHeader.setOpaque(false);
        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        JLabel resultsTitle = new JLabel("Hasil laporan");
        resultsTitle.setFont(BODY_FONT.deriveFont(Font.BOLD, 16f));
        resultsTitle.setForeground(new Color(15, 23, 42));
        reportSubtitleLabel = new JLabel("Pilih filter lalu klik Tampilkan.");
        reportSubtitleLabel.setFont(BODY_FONT.deriveFont(Font.PLAIN, 12f));
        reportSubtitleLabel.setForeground(labelGray);
        titleStack.add(resultsTitle);
        titleStack.add(Box.createVerticalStrut(3));
        titleStack.add(reportSubtitleLabel);

        reportCountBadge = new JLabel("0 Transaksi");
        reportCountBadge.setOpaque(true);
        reportCountBadge.setBackground(softGreenBg);
        reportCountBadge.setForeground(primaryDarkGreen);
        reportCountBadge.setFont(BODY_FONT.deriveFont(Font.BOLD, 12f));
        reportCountBadge.setBorder(new EmptyBorder(5, 12, 5, 12));
        reportCountBadge.putClientProperty(FlatClientProperties.STYLE, "arc: 999;");
        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        badgeWrap.setOpaque(false);
        badgeWrap.add(reportCountBadge);

        resultsHeader.add(titleStack, BorderLayout.WEST);
        resultsHeader.add(badgeWrap, BorderLayout.EAST);

        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(cardBorder, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        resultsCard.add(resultsHeader, BorderLayout.NORTH);
        resultsCard.add(scrollPane, BorderLayout.CENTER);

        page.add(filterCard, BorderLayout.NORTH);
        page.add(resultsCard, BorderLayout.CENTER);
        return page;
    }

    private JPanel labeledFilterField(String labelText, JComponent field, Color labelColor) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 4));
        wrapper.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(BODY_FONT.deriveFont(Font.BOLD, 11f));
        label.setForeground(labelColor);
        wrapper.add(label, BorderLayout.NORTH);
        wrapper.add(field, BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel buildDatePickerField(JTextField field, Color borderColor) {
        JPanel box = new JPanel(new BorderLayout(4, 0));
        box.setBackground(Color.WHITE);
        box.setPreferredSize(new Dimension(136, 36));
        field.setBorder(new EmptyBorder(0, 8, 0, 0));
        JButton cal = new JButton("\uD83D\uDCC5");
        cal.setBackground(Color.WHITE);
        cal.setForeground(new Color(100, 116, 139));
        cal.setBorder(new EmptyBorder(0, 6, 0, 8));
        cal.setFocusPainted(false);
        cal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cal.addActionListener(event -> chooseReportDate(field));
        box.setBorder(BorderFactory.createLineBorder(borderColor, 1, true));
        box.add(field, BorderLayout.CENTER);
        box.add(cal, BorderLayout.EAST);
        return box;
    }

    private void loadReport() {
        try {
            String type = (String) reportType.getSelectedItem();
            int days = (Integer) reportDays.getSelectedItem();
            int count = 0;
            if ("Barang masuk".equals(type)) {
                LocalDate start = LocalDate.parse(reportStart.getText().trim());
                LocalDate end = LocalDate.parse(reportEnd.getText().trim());
                List<IncomingGoodsReportRow> rows = reports.incomingGoods(start, end, null, null);
                setColumns(reportTable, "Tanggal", "SKU", "Nama Barang", "Supplier", "Jumlah Masuk", "Harga", "Kedaluwarsa");
                fill(reportTable, rows.stream().map(r -> new Object[]{
                        r.entryDate(), r.sku(), r.itemName(), r.supplier(),
                        quantity(r.quantity()) + " " + r.unit(), rupiah(r.purchasePrice()),
                        "-".equals(r.expiryDate()) || r.expiryDate() == null ? "\u2014" : r.expiryDate()
                }).toList());
                count = rows.size();
                if (reportSubtitleLabel != null) {
                    reportSubtitleLabel.setText("Barang masuk \u00b7 Periode " + start + " s/d " + end + " \u00b7 Horizon " + days + " hari");
                }
                applyReportColumnRenderers(2, 4, new int[]{3, 6}, new int[]{4, 5});
            } else if ("Pemakaian barang".equals(type)) {
                LocalDate start = LocalDate.parse(reportStart.getText().trim());
                LocalDate end = LocalDate.parse(reportEnd.getText().trim());
                var rows = reports.bestSellers(start, end);
                setColumns(reportTable, "SKU", "Nama Barang", "Jumlah Keluar", "Satuan");
                fill(reportTable, rows.stream().map(r -> new Object[]{r.getSku(), r.getItemName(), quantity(r.getTotalQuantity()), r.getBaseUnit()}).toList());
                count = rows.size();
                if (reportSubtitleLabel != null) {
                    reportSubtitleLabel.setText("Pemakaian barang \u00b7 Periode " + start + " s/d " + end + " \u00b7 Horizon " + days + " hari");
                }
                applyReportColumnRenderers(1, 2, new int[]{}, new int[]{2});
            } else {
                var rows = reports.expiringItems(days);
                setColumns(reportTable, "SKU", "Nama Barang", "Sisa Stok", "Kedaluwarsa", "Status");
                fill(reportTable, rows.stream().map(b -> new Object[]{
                        b.getItem().getSku(), b.getItem().getName(),
                        quantity(b.getRemainingQty()) + " " + b.getItem().getBaseUnit(),
                        b.getExpiredDate() == null ? "\u2014" : b.getExpiredDate(),
                        b.getExpiredDate().isBefore(LocalDate.now()) ? "Expired" : "Akan kedaluwarsa"
                }).toList());
                count = rows.size();
                if (reportSubtitleLabel != null) {
                    reportSubtitleLabel.setText("Barang kedaluwarsa \u00b7 Horizon " + days + " hari");
                }
                applyReportColumnRenderers(1, 2, new int[]{3}, new int[]{2});
            }
            if (reportCountBadge != null) {
                reportCountBadge.setText(count + " Transaksi");
            }
        } catch (RuntimeException exception) { showError(exception); }
    }

    private void applyReportColumnRenderers(int boldCol, int boldRightCol, int[] mutedCols, int[] rightCols) {
        Color mutedColor = new Color(100, 116, 139);
        Set<Integer> mutedSet = new HashSet<>();
        for (int c : mutedCols) mutedSet.add(c);
        Set<Integer> rightSet = new HashSet<>();
        for (int c : rightCols) rightSet.add(c);

        for (int i = 0; i < reportTable.getColumnCount(); i++) {
            DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
            renderer.setHorizontalAlignment(rightSet.contains(i) ? SwingConstants.RIGHT : SwingConstants.LEFT);
            if (i == boldCol || i == boldRightCol) {
                renderer.setFont(BODY_FONT.deriveFont(Font.BOLD));
            }
            if (mutedSet.contains(i)) {
                renderer.setForeground(mutedColor);
            }
            reportTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    private void exportReport(boolean pdf) {
        try {
            String type = (String) reportType.getSelectedItem();
            byte[] data;
            String extension;
            if ("Barang masuk".equals(type)) {
                LocalDate start = LocalDate.parse(reportStart.getText().trim());
                LocalDate end = LocalDate.parse(reportEnd.getText().trim());
                data = pdf ? reports.incomingGoodsPdf(start, end, null, null) : reports.incomingGoodsCsv(start, end, null, null);
                extension = "barang-masuk";
            } else if ("Pemakaian barang".equals(type)) {
                LocalDate start = LocalDate.parse(reportStart.getText().trim());
                LocalDate end = LocalDate.parse(reportEnd.getText().trim());
                data = pdf ? reports.bestSellerPdf(start, end) : reports.bestSellerCsv(start, end);
                extension = "pemakaian-barang";
            } else {
                int days = (Integer) reportDays.getSelectedItem();
                data = pdf ? reports.expiringPdf(days) : reports.expiringCsv(days);
                extension = "barang-kedaluwarsa";
            }
            saveReport(data, extension + (pdf ? ".pdf" : ".csv"));
        } catch (RuntimeException exception) { showError(exception); }
    }

    private JPanel buildUsersPage() {
        JPanel page = pagePanel("Kelola role, email akun, dan pengiriman alert inventaris. Kunci Resend dibaca dari konfigurasi aplikasi.");
        usersTable = table("ID", "Nama pengguna", "Email", "Role", "Status");
        usersTable.getColumnModel().getColumn(0).setMinWidth(0);
        usersTable.getColumnModel().getColumn(0).setMaxWidth(0);
        usersTable.getColumnModel().getColumn(0).setPreferredWidth(0);
        JPanel actions = actionBar();
        JButton add = primaryButton("Tambah pengguna");
        JButton email = secondaryButton("Atur email");
        JButton resetEmail = secondaryButton("Kirim reset password");
        JButton testEmail = secondaryButton("Uji Resend");
        JButton lowStockEmail = secondaryButton("Kirim alert stok kritis");
        JButton password = secondaryButton("Ubah password");
        JButton delete = dangerButton("Hapus pengguna");
        add.addActionListener(event -> createUser());
        email.addActionListener(event -> editUserEmail());
        resetEmail.addActionListener(event -> sendUserPasswordReset());
        testEmail.addActionListener(event -> sendSelectedUserTestEmail());
        lowStockEmail.addActionListener(event -> sendCriticalStockSummary());
        password.addActionListener(event -> changeUserPassword());
        delete.addActionListener(event -> deleteUser());
        actions.add(add); actions.add(email); actions.add(resetEmail); actions.add(testEmail);
        actions.add(lowStockEmail); actions.add(password); actions.add(delete);
        page.add(actions, BorderLayout.NORTH);
        page.add(contentPanel("Pengguna aplikasi", usersTable), BorderLayout.CENTER);
        JLabel resendStatus = new JLabel(resendEmails.isConfigured()
                ? "Resend aktif — alert stok kritis diperiksa setiap 30 detik."
                : "Resend belum aktif — isi RESEND_API_KEY dan RESEND_FROM pada .env lalu jalankan ulang aplikasi.");
        resendStatus.setForeground(resendEmails.isConfigured() ? new Color(35, 112, 74) : new Color(155, 94, 25));
        resendStatus.setBorder(new EmptyBorder(8, 4, 0, 4));
        page.add(resendStatus, BorderLayout.SOUTH);
        return page;
    }

    private void refreshUsers() {
        fill(usersTable, users.findAllByOrderByUsernameAsc().stream().map(u -> new Object[]{u.getId(), u.getUsername(),
                u.getEmail() == null ? "Belum diatur" : u.getEmail(),
                u.getRoles().stream().map(Role::getName).map(InventoryFrame::roleDisplayName).collect(Collectors.joining(", ")),
                u.isEnabled() ? "Aktif" : "Nonaktif"}).toList());
    }

    private void editUserEmail() {
        withSelected(usersTable, () -> {
            long id = Long.parseLong(selected(usersTable, 0));
            JTextField email = new JTextField("Belum diatur".equals(selected(usersTable, 2)) ? "" : selected(usersTable, 2), 26);
            JPanel form = formGrid();
            addFormField(form, "Email akun", email);
            int result = JOptionPane.showConfirmDialog(this, form, "Atur email akun", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            try {
                userAdministration.updateUserEmail(id, email.getText());
                refreshUsers(); showSuccess("Email akun berhasil disimpan.");
            } catch (RuntimeException exception) { showError(exception); }
        });
    }

    private void sendUserPasswordReset() {
        withSelected(usersTable, () -> {
            String email = selected(usersTable, 2);
            if (email == null || email.isBlank() || "Belum diatur".equals(email)) {
                showError(new IllegalArgumentException("Atur email akun terlebih dahulu."));
                return;
            }
            try {
                passwordResets.requestReset(email);
                showSuccess("Jika Resend aktif, kode reset telah diminta untuk email akun tersebut.");
            } catch (RuntimeException exception) { showError(exception); }
        });
    }

    private void sendSelectedUserTestEmail() {
        withSelected(usersTable, () -> {
            String email = selected(usersTable, 2);
            if (email == null || email.isBlank() || "Belum diatur".equals(email)) {
                showError(new IllegalArgumentException("Atur email akun terlebih dahulu."));
                return;
            }
            try {
                lowStockEmails.sendTestEmail(email);
                showSuccess("Email uji berhasil dikirim ke " + email + ".");
            } catch (RuntimeException exception) { showError(exception); }
        });
    }

    private void sendCriticalStockSummary() {
        if (JOptionPane.showConfirmDialog(this, "Kirim ringkasan barang yang stoknya kritis ke pengguna inventory ber-email?",
                "Konfirmasi email alert", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            int itemCount = lowStockEmails.sendAllLowStockWarnings();
            showSuccess(itemCount == 0 ? "Tidak ada barang yang mencapai batas stok minimum."
                    : "Ringkasan alert stok kritis dikirim untuk " + itemCount + " barang.");
        } catch (RuntimeException exception) { showError(exception); }
    }

    private JPanel buildSupplierPortalPage() {
        JPanel page = pagePanel("Riwayat penerimaan barang untuk supplier yang sedang login.");
        supplierDeliveriesTable = table("No. batch", "SKU", "Nama barang", "Jumlah diterima", "Sisa stok", "Harga/unit", "Kedaluwarsa");
        page.add(contentPanel("Riwayat pasokan Anda", supplierDeliveriesTable), BorderLayout.CENTER);
        return page;
    }

    private void refreshSupplierPortal() {
        var deliveries = supplierPortal.deliveries(user.getUsername());
        fill(supplierDeliveriesTable, deliveries.stream().map(row -> new Object[]{row.batchId(), row.sku(), row.itemName(),
                quantity(row.receivedQty()), quantity(row.remainingQty()), rupiah(row.unitPrice()),
                row.expiryDate() == null ? "-" : row.expiryDate()}).toList());
    }

    private void showItemEditor(Item item) {
        JTextField sku = new JTextField(item == null ? "" : item.getSku(), 18);
        JTextField name = new JTextField(item == null ? "" : item.getName(), 24);
        itemCategory = new JComboBox<>(lookupChoices("categories"));
        baseUnit = new JComboBox<>(canonicalUnitChoices());
        JTextField minimum = new JTextField(item == null ? "0" : quantity(item.getMinStock()), 12);
        JTextField unitPrice = new JTextField(item == null ? "0" : rupiahInput(item.getUnitPrice()), 12);
        String[] imagePath = {item == null ? null : item.getImagePath()};
        JLabel imagePreview = new JLabel("IMG", SwingConstants.CENTER);
        imagePreview.setPreferredSize(new Dimension(56, 56)); imagePreview.setMinimumSize(new Dimension(56, 56));
        imagePreview.setBorder(BorderFactory.createLineBorder(BORDER));
        JLabel imageName = new JLabel(imagePath[0] == null ? "Belum ada gambar dipilih" : new java.io.File(imagePath[0]).getName());
        JButton uploadImage = secondaryButton("Upload Image");
        uploadImage.addActionListener(event -> chooseItemImage(imagePath, imagePreview, imageName));
        JPanel imageRow = new JPanel(new BorderLayout(12, 0)); imageRow.setOpaque(false);
        JPanel imageActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); imageActions.setOpaque(false);
        imageActions.add(uploadImage); imageActions.add(Box.createHorizontalStrut(10)); imageActions.add(imageName);
        imageRow.add(imagePreview, BorderLayout.WEST); imageRow.add(imageActions, BorderLayout.CENTER);
        if (imagePath[0] != null) showItemImagePreview(imagePath[0], imagePreview);

        JCheckBox perishable = new JCheckBox("Lacak tanggal kedaluwarsa");
        perishable.setSelected(item != null && item.isPerishable());
        JTextField expiryDate = new JTextField(item != null && item.getDefaultExpiryDate() != null
                ? item.getDefaultExpiryDate().format(DateTimeFormatter.ofPattern("dd/MM/uuuu")) : "", 12);
        expiryDate.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "DD/MM/YYYY");
        JButton chooseDate = secondaryButton("Kalender");
        chooseDate.addActionListener(event -> chooseItemExpiryDate(expiryDate));
        JButton resetDate = secondaryButton("Reset"); resetDate.addActionListener(event -> expiryDate.setText(""));
        JPanel expiryRow = new JPanel(new BorderLayout(8, 0)); expiryRow.setOpaque(false);
        expiryRow.add(expiryDate, BorderLayout.CENTER);
        JPanel dateActions = actionBar(); dateActions.add(chooseDate); dateActions.add(resetDate);
        expiryRow.add(dateActions, BorderLayout.EAST); expiryRow.setVisible(perishable.isSelected());
        perishable.addActionListener(event -> { expiryRow.setVisible(perishable.isSelected()); expiryRow.revalidate(); expiryRow.repaint(); });
        if (item != null) {
            sku.setEditable(false);
            selectCode(itemCategory, item.getCategory());
            selectCode(baseUnit, item.getBaseUnit());
        }
        JPanel form = formGrid();
        JPanel dialogContent = new JPanel(new BorderLayout(0, 12)); dialogContent.setBackground(Color.WHITE);
        dialogContent.setBorder(new EmptyBorder(20, 24, 16, 24));
        JPanel heading = new JPanel(); heading.setOpaque(false); heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Data Barang"); title.setFont(new Font("Segoe UI", Font.BOLD, 22)); title.setForeground(new Color(23, 33, 27));
        JLabel subtitle = new JLabel("Lengkapi informasi barang untuk data inventori."); subtitle.setFont(BODY_FONT); subtitle.setForeground(MUTED);
        heading.add(title); heading.add(Box.createVerticalStrut(4)); heading.add(subtitle);
        addFormField(form, "SKU", sku);
        addFormField(form, "Nama barang", name);
        addFormField(form, "Kategori", itemCategory);
        addFormField(form, "Satuan dasar", baseUnit);
        addFormField(form, "Harga satuan default (Rp)", unitPrice);
        addFormField(form, "Stok minimum", minimum);
        addFormField(form, "Gambar barang (opsional)", imageRow);
        addFormField(form, "Pelacakan", perishable);
        addFormField(form, "Tanggal kedaluwarsa", expiryRow);
        for (Component component : form.getComponents()) {
            if (component instanceof JLabel label) label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        }
        JScrollPane formScroll = new JScrollPane(form); formScroll.setBorder(BorderFactory.createEmptyBorder());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); footer.setOpaque(false);
        JButton cancel = secondaryButton("Batal"); JButton save = primaryButton("Simpan Barang");
        footer.add(cancel); footer.add(save);
        dialogContent.add(heading, BorderLayout.NORTH); dialogContent.add(formScroll, BorderLayout.CENTER); dialogContent.add(footer, BorderLayout.SOUTH);
        JDialog dialog = new JDialog(this, item == null ? "Tambah barang" : "Ubah barang", true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE); dialog.setContentPane(dialogContent);
        boolean[] submitted = {false};
        save.addActionListener(event -> { submitted[0] = true; dialog.dispose(); });
        cancel.addActionListener(event -> dialog.dispose());
        dialog.getRootPane().setDefaultButton(save); dialog.setSize(720, 680); dialog.setMinimumSize(new Dimension(640, 560));
        dialog.setLocationRelativeTo(this); dialog.setVisible(true);
        if (!submitted[0]) return;
        try {
            String itemSku = sku.getText().trim();
            String itemName = name.getText().trim();
            if (itemSku.isBlank() || itemSku.length() > 40) throw new IllegalArgumentException("SKU wajib diisi, maksimal 40 karakter.");
            if (itemName.isBlank() || itemName.length() > 80) throw new IllegalArgumentException("Nama barang wajib diisi, maksimal 80 karakter.");
            LookupChoice categoryChoice = requiredChoice(itemCategory, "Pilih kategori barang.");
            LookupChoice unitChoice = requiredChoice(baseUnit, "Pilih satuan dasar.");
            String picturePath = blankToNull(imagePath[0]);
            if (picturePath != null && picturePath.length() > 255) throw new IllegalArgumentException("Lokasi gambar maksimal 255 karakter.");
            LocalDate defaultExpiry = null;
            if (perishable.isSelected()) {
                if (expiryDate.getText().isBlank()) throw new IllegalArgumentException("Tanggal kedaluwarsa wajib diisi untuk barang yang dilacak.");
                defaultExpiry = LocalDate.parse(expiryDate.getText().trim(), DateTimeFormatter.ofPattern("dd/MM/uuuu"));
            }
            BigDecimal min = parseQuantity(minimum.getText(), false);
            BigDecimal price = parseUnitPrice(unitPrice.getText());
            Item.Category category = Item.Category.valueOf(categoryChoice.code());
            Item saved;
            if (item == null) {
                saved = masterData.createItem(itemSku, itemName, category, unitChoice.code(), min,
                        perishable.isSelected(), price);
            } else {
                saved = masterData.updateItem(item.getSku(), itemName, category, unitChoice.code(), min,
                        perishable.isSelected(), price);
            }
            saved.setImagePath(picturePath);
            saved.setDefaultExpiryDate(defaultExpiry);
            itemRepository.saveAndFlush(saved);
            refreshItems(); refreshDashboard();
            showSuccess(item == null ? "Barang berhasil ditambahkan." : "Data barang berhasil diperbarui.");
        } catch (RuntimeException exception) { showError(exception); }
    }

    private void deactivateSelectedItem() {
        withSelected(itemsTable, () -> {
            String sku = selected(itemsTable, 0);
            if (JOptionPane.showConfirmDialog(this, "Nonaktifkan barang " + sku + "?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try {
                masterData.deactivateItem(sku);
                refreshItems(); refreshDashboard();
                showSuccess("Barang dinonaktifkan.");
            } catch (RuntimeException exception) { showError(exception); }
        });
    }

    private void showSupplierEditor(Supplier supplier) {
        JTextField name = new JTextField(supplier == null ? "" : supplier.getName(), 22);
        JTextField contact = new JTextField(supplier == null ? "" : value(supplier.getContactName()), 22);
        JTextField phone = new JTextField(supplier == null ? "" : value(supplier.getPhone()), 18);
        JTextField email = new JTextField(supplier == null ? "" : value(supplier.getEmail()), 22);
        JTextField leadTime = new JTextField(supplier == null ? "0" : String.valueOf(supplier.getLeadTimeDays()), 8);
        JPanel form = formGrid();
        addFormField(form, "Nama supplier", name);
        addFormField(form, "Nama kontak", contact);
        addFormField(form, "Telepon", phone);
        addFormField(form, "Email *", email);
        addFormField(form, "Lead time (hari)", leadTime);
        int result = JOptionPane.showConfirmDialog(this, form, supplier == null ? "Tambah supplier" : "Ubah supplier",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            if (name.getText().isBlank() || name.getText().trim().length() > 80) throw new IllegalArgumentException("Nama supplier wajib diisi, maksimal 80 karakter.");
            int days = Integer.parseInt(leadTime.getText().trim());
            if (days < 0) throw new IllegalArgumentException("Lead time tidak boleh negatif.");
            String contactName = blankToNull(contact.getText());
            String phoneNumber = blankToNull(phone.getText());
            String emailAddress = email.getText() == null ? "" : email.getText().trim();
            if (emailAddress.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Email supplier wajib diisi.", "Email wajib", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!Pattern.matches("(?i)^[A-Z0-9._%+-]+@gmail\\.com$", emailAddress)) {
                JOptionPane.showMessageDialog(this, "Email harus berupa alamat Gmail yang valid dan berakhiran @gmail.com.",
                        "Format email tidak valid", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (contactName != null && contactName.length() > 100) throw new IllegalArgumentException("Nama kontak maksimal 100 karakter.");
            if (phoneNumber != null && !Pattern.matches("^[0-9]{1,15}$", phoneNumber))
                throw new IllegalArgumentException("Nomor telepon hanya boleh berisi angka dan maksimal 15 digit.");
            if (emailAddress != null && emailAddress.length() > 160) throw new IllegalArgumentException("Email maksimal 160 karakter.");
            if (supplier == null) masterData.createSupplier(name.getText(), contactName,
                    phoneNumber, emailAddress, days);
            else masterData.updateSupplier(supplier.getId(), name.getText(), contactName,
                    phoneNumber, emailAddress, days);
            refreshSuppliers(); refreshGoodsIn();
            showSuccess(supplier == null ? "Supplier berhasil ditambahkan." : "Data supplier berhasil diperbarui.");
        } catch (RuntimeException exception) { showError(exception); }
    }

    private void deactivateSelectedSupplier() {
        withSelected(suppliersTable, () -> {
            long id = Long.parseLong(selected(suppliersTable, 0));
            if (JOptionPane.showConfirmDialog(this, "Nonaktifkan supplier terpilih?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try {
                masterData.deactivateSupplier(id);
                refreshSuppliers(); refreshGoodsIn();
                showSuccess("Supplier dinonaktifkan.");
            } catch (RuntimeException exception) { showError(exception); }
        });
    }

    private void showSupplierHistory(Long supplierId) {
        try {
            List<IncomingGoodsReportRow> rows = reports.incomingGoods(null, null, null, supplierId);
            JTable history = table("SKU", "Barang", "Jumlah", "Satuan", "Harga", "Kedaluwarsa", "Tanggal masuk");
            fill(history, rows.stream().map(row -> new Object[]{row.sku(), row.itemName(),
                    quantity(row.quantity()), row.unit(), rupiah(row.purchasePrice()), row.expiryDate(), row.entryDate()}).toList());
            JOptionPane.showMessageDialog(this, new JScrollPane(history), "Riwayat pasokan supplier", JOptionPane.PLAIN_MESSAGE);
        } catch (RuntimeException exception) { showError(exception); }
    }

    private void showSupplierItemPrices(Supplier supplier) {
        JComboBox<ItemChoice> itemChoices = new JComboBox<>();
        JTextField search = new JTextField(18);
        JTextField price = new JTextField("0", 12);
        List<ItemChoice> allItems = itemRepository.findAllByActiveTrueOrderByNameAsc().stream()
                .map(item -> new ItemChoice(item.getSku(), item.getName(), item.getBaseUnit(),
                        item.isPerishable(), item.getCurrentStock())).toList();
        Runnable filter = () -> {
            String query = search.getText().trim().toLowerCase(Locale.ROOT);
            itemChoices.removeAllItems();
            allItems.stream().filter(choice -> query.isEmpty() || choice.sku().toLowerCase(Locale.ROOT).contains(query)
                    || choice.name().toLowerCase(Locale.ROOT).contains(query)).forEach(itemChoices::addItem);
        };
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent event) { filter.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent event) { filter.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent event) { filter.run(); }
        });
        filter.run();
        JTable table = table("SKU", "Nama barang", "Satuan", "Harga supplier");
        Runnable reload = () -> fill(table, supplierItemPrices.findForSupplier(supplier.getId()).stream()
                .map(row -> new Object[]{row.getItem().getSku(), row.getItem().getName(), row.getItem().getBaseUnit(), rupiah(row.getUnitPrice())})
                .toList());
        reload.run();
        JPanel form = formGrid();
        addFormField(form, "Cari SKU / nama", search);
        addFormField(form, "Barang", itemChoices);
        addFormField(form, "Harga beli supplier (Rp)", price);
        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.add(form, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        while (true) {
            int result = JOptionPane.showConfirmDialog(this, content,
                    "SKU dan harga — " + supplier.getName(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            try {
                ItemChoice selectedItem = requiredChoice(itemChoices, "Pilih barang aktif.");
                supplierItemPrices.setPrice(supplier.getId(), selectedItem.sku(), parseUnitPrice(price.getText()));
                reload.run();
                showSuccess("Harga supplier tersimpan untuk SKU " + selectedItem.sku() + ".");
            } catch (RuntimeException exception) { showError(exception); return; }
        }
    }

    private void showPackageEditor(MenuPackage recipe) {
        JTextField name = new JTextField(recipe == null ? "" : recipe.getName(), 28);
        JPanel rows = new JPanel();
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        List<ComponentRow> componentRows = new ArrayList<>();
        if (recipe != null) recipe.getComponents().forEach(component -> addComponentRow(rows, componentRows,
                component.getItem().getSku(), component.getRecipeInputQuantity()));
        if (componentRows.isEmpty()) addComponentRow(rows, componentRows, null, "1");
        JButton addLine = secondaryButton("Tambah bahan");
        addLine.addActionListener(event -> addComponentRow(rows, componentRows, null, "1"));
        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.add(rows, BorderLayout.CENTER);
        content.add(addLine, BorderLayout.SOUTH);
        JPanel form = formGrid();
        addFormField(form, "Nama Menu Resep", name);
        addFormField(form, "Komposisi bahan", new JScrollPane(content));
        int result = JOptionPane.showConfirmDialog(this, form, recipe == null ? "Tambah Menu Resep" : "Ubah Menu Resep",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            List<String> itemIds = new ArrayList<>();
            List<BigDecimal> quantities = new ArrayList<>();
            if (name.getText().isBlank()) throw new IllegalArgumentException("Nama Menu Resep wajib diisi.");
            requireLength(name.getText().trim(), 100, "Nama Menu Resep");
            for (ComponentRow row : componentRows) {
                ItemChoice item = requiredChoice(row.item(), "Pilih bahan untuk setiap baris resep.");
                itemIds.add(item.sku());
                quantities.add(parseQuantity(row.quantity().getText(), true));
            }
            menuPackages.saveRecipe(recipe == null ? null : recipe.getId(), name.getText().trim(), itemIds, quantities);
            refreshPackages();
            showSuccess("Menu Resep berhasil disimpan.");
        } catch (RuntimeException exception) { showError(exception); }
    }

    private void addComponentRow(JPanel container, List<ComponentRow> rows, String selectedSku, String quantity) {
        JComboBox<ItemChoice> item = new JComboBox<>();
        itemRepository.findAllByActiveTrueOrderByNameAsc().forEach(i -> item.addItem(new ItemChoice(
                i.getSku(), i.getName(), i.getBaseUnit(),
                i.isPerishable(), i.getCurrentStock())));
        if (selectedSku != null) for (int index = 0; index < item.getItemCount(); index++) {
            if (item.getItemAt(index).sku().equals(selectedSku)) item.setSelectedIndex(index);
        }
        JTextField amount = new JTextField(quantity, 7);
        JLabel unit = new JLabel(item.getItemCount() == 0 ? "" : QuantityUnit.recipeUnit(item.getItemAt(item.getSelectedIndex()).baseUnit()));
        item.addActionListener(event -> {
            ItemChoice choice = (ItemChoice) item.getSelectedItem();
            unit.setText(choice == null ? "" : QuantityUnit.recipeUnit(choice.baseUnit()));
        });
        JButton remove = dangerButton("Hapus");
        ComponentRow row = new ComponentRow(item, amount);
        remove.addActionListener(event -> { rows.remove(row); container.remove(row.panel()); container.revalidate(); container.repaint(); });
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        line.setOpaque(false);
        line.add(item); line.add(amount); line.add(unit); line.add(remove);
        row.setPanel(line);
        rows.add(row);
        container.add(line);
        container.revalidate(); container.repaint();
    }

    private void deletePackage() {
        withSelected(packagesTable, () -> {
            long id = Long.parseLong(selected(packagesTable, 0));
            if (JOptionPane.showConfirmDialog(this, "Hapus Menu Resep dan komposisi resepnya?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try {
                menuPackages.deleteRecipe(id);
                refreshPackages();
                showSuccess("Menu Resep dihapus.");
            } catch (RuntimeException exception) { showError(exception); }
        });
    }

    private void createUser() {
        JTextField username = new JTextField(18);
        JTextField email = new JTextField(22);
        JPasswordField password = new JPasswordField(18);
        userRole = new JComboBox<>(roles.findAllByOrderByNameAsc().stream()
                .filter(role -> Set.of("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_PURCHASING", "ROLE_CASHIER", "ROLE_SUPPLIER")
                        .contains(role.getName()))
                .map(role -> new RoleChoice(role.getId(), roleDisplayName(role.getName()))).toArray(RoleChoice[]::new));
        JComboBox<SupplierChoice> supplierAccount = new JComboBox<>();
        supplierRepository.findAllByActiveTrueOrderByNameAsc().forEach(supplier ->
                supplierAccount.addItem(new SupplierChoice(supplier.getId(), supplier.getName())));
        supplierAccount.setEnabled(false);
        userRole.addActionListener(event -> {
            boolean supplierRole = userRole.getSelectedItem() instanceof RoleChoice selected
                    && selected.name().equals("Supplier");
            supplierAccount.setEnabled(supplierRole);
        });
        JPanel form = formGrid();
        addFormField(form, "Nama pengguna", username);
        addFormField(form, "Email untuk alert dan reset password", email);
        addFormField(form, "Password", password);
        addFormField(form, "Role", userRole);
        addFormField(form, "Supplier", supplierAccount);
        int result = JOptionPane.showConfirmDialog(this, form, "Tambah pengguna", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            if (email.getText().isBlank()) throw new IllegalArgumentException("Email wajib diisi agar akun menerima alert dan reset password.");
            RoleChoice choice = requiredChoice(userRole, "Pilih role.");
            if (choice.name().equals("Supplier")) {
                SupplierChoice supplier = requiredChoice(supplierAccount, "Pilih supplier untuk akun ini.");
                userAdministration.createSupplierUser(username.getText(), new String(password.getPassword()), email.getText(), choice.id(), supplier.id());
            } else {
                userAdministration.createUser(username.getText(), new String(password.getPassword()), email.getText(), choice.id());
            }
            refreshUsers(); showSuccess("Pengguna berhasil dibuat.");
        } catch (RuntimeException exception) { showError(exception); }
    }

    private void changeUserPassword() {
        withSelected(usersTable, () -> {
            long id = Long.parseLong(selected(usersTable, 0));
            JPasswordField password = new JPasswordField(18);
            int result = JOptionPane.showConfirmDialog(this, password, "Password baru", JOptionPane.OK_CANCEL_OPTION);
            if (result != JOptionPane.OK_OPTION) return;
            try {
                userAdministration.changePassword(id, new String(password.getPassword()));
                showSuccess("Password berhasil diperbarui.");
            } catch (RuntimeException exception) { showError(exception); }
        });
    }

    private void deleteUser() {
        withSelected(usersTable, () -> {
            long id = Long.parseLong(selected(usersTable, 0));
            if (JOptionPane.showConfirmDialog(this, "Hapus pengguna terpilih?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try {
                userAdministration.deleteUser(id, user.getUsername());
                refreshUsers(); showSuccess("Pengguna dihapus.");
            } catch (RuntimeException exception) { showError(exception); }
        });
    }

    private void refreshItemChoices(JComboBox<ItemChoice> combo) {
        String previous = combo.getSelectedItem() instanceof ItemChoice choice ? choice.sku() : null;
        combo.removeAllItems();
        itemRepository.findAllByActiveTrueOrderByNameAsc().forEach(item -> combo.addItem(new ItemChoice(item.getSku(),
                item.getName(), item.getBaseUnit(),
                item.isPerishable(), item.getCurrentStock())));
        if (previous != null) for (int index = 0; index < combo.getItemCount(); index++) {
            if (combo.getItemAt(index).sku().equals(previous)) combo.setSelectedIndex(index);
        }
    }

    private void updateBaseUnitLabel(JComboBox<ItemChoice> itemCombo, JLabel unitLabel) {
        if (unitLabel == null) return;
        ItemChoice item = itemCombo != null && itemCombo.getSelectedItem() instanceof ItemChoice choice ? choice : null;
        unitLabel.setText(item == null ? "" : item.baseUnit());
    }

    private LookupChoice[] canonicalUnitChoices() {
        LinkedHashMap<String, LookupChoice> choices = new LinkedHashMap<>();
        for (LookupChoice unit : lookupChoices("units")) {
            choices.putIfAbsent(QuantityUnit.canonicalBaseUnit(unit.code()), unit);
        }
        return choices.values().toArray(LookupChoice[]::new);
    }

    private LookupChoice[] lookupChoices(String table) {
        if (!Set.of("units", "categories").contains(table)) throw new IllegalArgumentException("Lookup table tidak diizinkan.");
        return jdbc.query("SELECT code, name FROM " + table + " ORDER BY name",
                (result, row) -> new LookupChoice(result.getString("code"), result.getString("name"))).toArray(LookupChoice[]::new);
    }

    private void chooseItemImage(String[] selectedPath, JLabel preview, JLabel fileName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Gambar JPG atau PNG", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.io.File file = chooser.getSelectedFile();
        try {
            long size = Files.size(file.toPath());
            if (size <= 0 || size > 10L * 1024 * 1024) throw new IllegalArgumentException("Ukuran gambar harus 1 byte sampai 10 MB.");
            String extension = file.getName().substring(file.getName().lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
            if (!Set.of("jpg", "jpeg", "png").contains(extension)) throw new IllegalArgumentException("Format gambar harus JPG atau PNG.");
            java.nio.file.Path imageDirectory = java.nio.file.Path.of(System.getProperty("user.home"), ".inventory-fnb", "item-images");
            Files.createDirectories(imageDirectory);
            java.nio.file.Path stored = imageDirectory.resolve(java.util.UUID.randomUUID() + "." + extension);
            Files.copy(file.toPath(), stored);
            selectedPath[0] = stored.toAbsolutePath().toString();
            fileName.setText(file.getName());
            showItemImagePreview(selectedPath[0], preview);
        } catch (IOException exception) {
            showError(new IllegalStateException("Gambar tidak dapat disalin ke penyimpanan aplikasi.", exception));
        } catch (IllegalArgumentException exception) {
            showError(exception);
        }
    }

    private void showItemImagePreview(String path, JLabel preview) {
        ImageIcon source = null;
        java.io.File file = new java.io.File(path);
        if (file.isFile()) source = new ImageIcon(file.getAbsolutePath());
        else {
            java.net.URL resource = getClass().getResource(path.startsWith("/") ? path : "/" + path);
            if (resource != null) source = new ImageIcon(resource);
        }
        if (source == null || source.getIconWidth() <= 0 || source.getIconHeight() <= 0) {
            preview.setIcon(null); preview.setText("IMG"); return;
        }
        Image scaled = source.getImage().getScaledInstance(54, 54, Image.SCALE_SMOOTH);
        preview.setText(""); preview.setIcon(new ImageIcon(scaled));
    }

    private void chooseItemExpiryDate(JTextField dateField) {
        LocalDate initialDate;
        try { initialDate = LocalDate.parse(dateField.getText().trim(), DateTimeFormatter.ofPattern("dd/MM/uuuu")); }
        catch (RuntimeException exception) { initialDate = LocalDate.now(); }
        Date initial = Date.from(initialDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner picker = new JSpinner(new SpinnerDateModel(initial, null, null, Calendar.DAY_OF_MONTH));
        picker.setEditor(new JSpinner.DateEditor(picker, "dd/MM/yyyy"));
        if (JOptionPane.showConfirmDialog(this, picker, "Pilih tanggal kedaluwarsa",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            LocalDate selected = ((Date) picker.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            dateField.setText(selected.format(DateTimeFormatter.ofPattern("dd/MM/uuuu")));
        }
    }

    private void chooseGoodsInExpiryDate() {
        LocalDate initialDate;
        try { initialDate = LocalDate.parse(goodsInDate.getText().trim()); }
        catch (RuntimeException exception) { initialDate = LocalDate.now(); }
        Date initial = Date.from(initialDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner picker = new JSpinner(new SpinnerDateModel(initial, null, null, Calendar.DAY_OF_MONTH));
        picker.setEditor(new JSpinner.DateEditor(picker, "dd/MM/yyyy"));
        if (JOptionPane.showConfirmDialog(this, picker, "Pilih tanggal kedaluwarsa",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            goodsInDate.setText(((Date) picker.getValue()).toInstant().atZone(ZoneId.systemDefault())
                    .toLocalDate().toString());
        }
    }

    private void chooseReportDate(JTextField dateField) {
        LocalDate initialDate;
        try { initialDate = LocalDate.parse(dateField.getText().trim()); }
        catch (RuntimeException exception) { initialDate = LocalDate.now(); }
        Date initial = Date.from(initialDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner picker = new JSpinner(new SpinnerDateModel(initial, null, null, Calendar.DAY_OF_MONTH));
        picker.setEditor(new JSpinner.DateEditor(picker, "dd/MM/yyyy"));
        if (JOptionPane.showConfirmDialog(this, picker, "Pilih tanggal laporan",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            dateField.setText(((Date) picker.getValue()).toInstant().atZone(ZoneId.systemDefault())
                    .toLocalDate().toString());
        }
    }

    private void chooseFile(JTextField field) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) field.setText(chooser.getSelectedFile().getAbsolutePath());
    }

    private void saveReport(byte[] bytes, String suggestedName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(suggestedName));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Files.write(chooser.getSelectedFile().toPath(), bytes);
            showSuccess("Laporan disimpan di " + chooser.getSelectedFile().getAbsolutePath());
        } catch (IOException exception) { showError(exception); }
    }

    private Item findItem(String sku) { return itemRepository.findById(sku).orElseThrow(() -> new IllegalArgumentException("Barang tidak ditemukan.")); }
    private Supplier findSupplier(String id) { return supplierRepository.findById(Long.valueOf(id)).orElseThrow(() -> new IllegalArgumentException("Supplier tidak ditemukan.")); }
    private MenuPackage findPackage(long id) { return packageRepository.findByIdWithComponents(id).orElseThrow(() -> new IllegalArgumentException("Menu Resep tidak ditemukan.")); }

    private JPanel pagePanel(String description) {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(PAGE);
        panel.setToolTipText(description);
        return panel;
    }

    private JPanel statCard(String heading, String value, String detail, Color iconColor, Color borderColor, String iconText) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 16; background: #FFFFFF;");
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(borderColor, 1, true), new EmptyBorder(13, 15, 13, 15)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        JLabel label = new JLabel(heading);
        label.setForeground(MUTED); label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        JLabel icon = new JLabel(iconText, SwingConstants.CENTER); icon.setOpaque(true); icon.setBackground(iconColor);
        icon.setForeground(borderColor.equals(new Color(245, 158, 11)) ? new Color(161, 98, 7) : GREEN);
        icon.setFont(new Font("Segoe UI", Font.BOLD, 15)); icon.setPreferredSize(new Dimension(34, 34));
        icon.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");
        top.add(label, BorderLayout.CENTER); top.add(icon, BorderLayout.EAST);
        JLabel number = new JLabel(value);
        number.setForeground(new Color(23, 33, 27)); number.setFont(new Font("Segoe UI", Font.BOLD, 28));
        statValues.add(number);
        JLabel caption = new JLabel(detail);
        caption.setForeground(MUTED); caption.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        card.add(top); card.add(Box.createVerticalStrut(7)); card.add(number); card.add(Box.createVerticalStrut(4)); card.add(caption);
        return card;
    }

    private static String toHex(Color color) {
        return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }

    private void setStat(int index, String value) {
        if (index < statValues.size()) statValues.get(index).setText(value);
    }

    private JPanel contentPanel(String title, JComponent content) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(16, 16, 16, 16)));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 15));
        heading.setForeground(new Color(23, 33, 27));
        panel.add(heading, BorderLayout.NORTH);
        if (content instanceof JTable table) panel.add(new JScrollPane(table), BorderLayout.CENTER);
        else panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private JPanel actionBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        panel.setOpaque(false);
        return panel;
    }

    private JPanel formGrid() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(4, 4, 10, 4));
        return form;
    }

    private void addFormField(JPanel form, String label, JComponent input) {
        int fieldIndex = form.getComponentCount();
        int column = fieldIndex % 2;
        int row = fieldIndex / 2;
        JPanel field = new JPanel(new BorderLayout(0, 6));
        field.setOpaque(false);
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setForeground(new Color(55, 68, 60));
        fieldLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fieldLabel.setLabelFor(input);
        field.add(fieldLabel, BorderLayout.NORTH);
        field.add(input, BorderLayout.CENTER);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column; c.gridy = row; c.gridwidth = 1;
        c.weightx = 0.5; c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST; c.insets = new Insets(6, 4, 8, 10);
        form.add(field, c);
    }

    private JTable table(String... columns) {
        JTable table = new JTable(new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        table.setFont(BODY_FONT);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(246, 249, 246));
        table.getTableHeader().setForeground(new Color(54, 70, 59));
        return table;
    }

    private void fill(JTable table, List<Object[]> rows) {
        if (table == null) return;
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        rows.forEach(model::addRow);
    }

    private void setColumns(JTable table, String... names) {
        table.setModel(new DefaultTableModel(names, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
    }

    private JButton primaryButton(String text) { return styledButton(text, GREEN, Color.WHITE); }
    private JButton secondaryButton(String text) { return styledButton(text, new Color(238, 244, 239), new Color(39, 77, 52)); }
    private JButton dangerButton(String text) { return styledButton(text, new Color(255, 239, 237), new Color(151, 48, 40)); }
    private JButton outlineButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12)); button.setForeground(GREEN); button.setBackground(Color.WHITE);
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 12; focusWidth: 0; borderWidth: 1; borderColor: #113D2E;");
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GREEN, 1, true), new EmptyBorder(7, 11, 7, 11)));
        button.setFocusPainted(false); button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton styledButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(background); button.setForeground(foreground);
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 12; focusWidth: 0;");
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(background), new EmptyBorder(8, 12, 8, 12)));
        button.setFocusPainted(false); button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private String selected(JTable table, int column) {
        return String.valueOf(table.getValueAt(table.getSelectedRow(), column));
    }

    private void withSelected(JTable table, Runnable action) {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih satu baris terlebih dahulu.", "Belum ada pilihan", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        action.run();
    }

    private <T> T requiredChoice(JComboBox<T> combo, String message) {
        Object selected = combo.getSelectedItem();
        if (selected == null) throw new IllegalArgumentException(message);
        @SuppressWarnings("unchecked") T choice = (T) selected;
        return choice;
    }

    private void selectCode(JComboBox<LookupChoice> combo, String code) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).code().equals(code)) { combo.setSelectedIndex(i); return; }
        }
    }

    private void selectCode(JComboBox<LookupChoice> combo, Item.Category category) {
        selectCode(combo, category.name());
    }

    private String roleLabel() {
        if (hasRole("ROLE_SUPER_ADMIN")) return "Superadmin";
        if (hasRole("ROLE_OPERATIONAL_MANAGER")) return "Manager";
        if (hasRole("ROLE_HEAD_WAREHOUSE")) return "Kepala Gudang";
        if (hasRole("ROLE_PURCHASING")) return "Purchasing";
        if (hasRole("ROLE_CASHIER")) return "Cashier";
        if (hasRole("ROLE_SUPPLIER")) return "Supplier";
        return "Pengguna";
    }

    private static String roleDisplayName(String role) {
        return switch (role) {
            case "ROLE_SUPER_ADMIN" -> "Superadmin";
            case "ROLE_OPERATIONAL_MANAGER" -> "Manager";
            case "ROLE_HEAD_WAREHOUSE" -> "Kepala Gudang";
            case "ROLE_PURCHASING" -> "Purchasing";
            case "ROLE_CASHIER" -> "Cashier";
            case "ROLE_SUPPLIER" -> "Supplier";
            case "ROLE_USER" -> "Pengguna";
            default -> role;
        };
    }

    private boolean hasRole(String role) { return authorities.contains(role); }
    private boolean hasAny(Set<String> roles) { return roles.stream().anyMatch(authorities::contains); }
    private static Set<String> roles(String... values) { return Set.of(values); }
    private Set<String> allRoles() { return roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE", "ROLE_PURCHASING", "ROLE_CASHIER", "ROLE_USER"); }

    private String categoryName(Item.Category category) {
        return Arrays.stream(lookupChoices("categories")).filter(choice -> choice.code().equals(category.name()))
                .map(LookupChoice::name).findFirst().orElse(category.name());
    }

    private static String quantity(BigDecimal amount) {
        return amount == null ? "0" : amount.stripTrailingZeros().toPlainString();
    }

    private static String rupiah(BigDecimal amount) {
        return amount == null ? "Rp 0" : "Rp " + amount.stripTrailingZeros().toPlainString();
    }

    private static String formatInstant(java.time.Instant instant) {
        return instant == null ? "-" : java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")
                .withLocale(Locale.forLanguageTag("id-ID")).withZone(ZoneId.systemDefault()).format(instant);
    }

    private static String value(Object value) { return value == null ? "-" : String.valueOf(value); }
    private static String blankToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }

    private static void requireLength(String value, int maxLength, String label) {
        if (value != null && value.length() > maxLength) {
            throw new IllegalArgumentException(label + " maksimal " + maxLength + " karakter.");
        }
    }

    private static BigDecimal parseQuantity(String input, boolean positive) {
        if (input == null || input.isBlank()) throw new IllegalArgumentException("Jumlah wajib diisi.");
        String normalized = input.trim().replace(',', '.');
        if (!normalized.matches("(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)")) throw new IllegalArgumentException("Jumlah harus berupa angka desimal.");
        BigDecimal quantity = new BigDecimal(normalized);
        if (positive && quantity.signum() <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari nol.");
        if (!positive && quantity.signum() < 0) throw new IllegalArgumentException("Jumlah tidak boleh negatif.");
        try { quantity = quantity.setScale(3, java.math.RoundingMode.UNNECESSARY); }
        catch (ArithmeticException exception) { throw new IllegalArgumentException("Jumlah maksimal memiliki 3 angka desimal."); }
        if (quantity.precision() - quantity.scale() > 11) throw new IllegalArgumentException("Jumlah melebihi batas kolom database.");
        return quantity;
    }

    private static BigDecimal parseMoney(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Harga beli harus berupa angka Rupiah.");
        }
        String value = input.trim();
        String normalized;
        if (value.matches("[0-9]{1,3}(?:\\.[0-9]{3})+(?:,[0-9]{1,2})?")) {
            normalized = value.replace(".", "").replace(',', '.');
        } else if (value.matches("[0-9]+(?:[.,][0-9]{1,2})?")) {
            normalized = value.replace(',', '.');
        } else if (value.matches("[0-9]{1,3}(?:,[0-9]{3})+")) {
            normalized = value.replace(",", "");
        } else {
            throw new IllegalArgumentException("Harga beli harus berupa angka Rupiah.");
        }
        BigDecimal price = new BigDecimal(normalized).setScale(2, java.math.RoundingMode.UNNECESSARY);
        if (price.precision() - price.scale() > 12) throw new IllegalArgumentException("Harga beli melebihi batas kolom database.");
        return price;
    }

    private static BigDecimal parseUnitPrice(String input) {
        if (input == null || !input.trim().matches("[0-9]+(?:[.,][0-9]{1,2})?")) {
            throw new IllegalArgumentException("Harga satuan harus berupa angka dengan maksimal 2 desimal.");
        }
        BigDecimal price = new BigDecimal(input.trim().replace(',', '.')).setScale(2, java.math.RoundingMode.UNNECESSARY);
        if (price.precision() - price.scale() > 12) throw new IllegalArgumentException("Harga satuan melebihi batas kolom database.");
        return price;
    }

    private static String rupiahInput(BigDecimal amount) {
        return amount == null ? "0" : amount.stripTrailingZeros().toPlainString();
    }

    private static LocalDate parseOptionalDate(String value) {
        return value == null || value.isBlank() ? null : LocalDate.parse(value.trim());
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(Throwable exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) message = "Operasi tidak dapat diselesaikan.";
        JOptionPane.showMessageDialog(this, message, "Tidak dapat menyimpan data", JOptionPane.WARNING_MESSAGE);
    }

    private record Nav(String id, String title, Set<String> authorities) { }
    private static Nav nav(String id, String title, Set<String> authorities) { return new Nav(id, title, authorities); }

    private static final class ItemCardGrid extends JPanel implements Scrollable {
        private int columns = 2;

        private ItemCardGrid() { super(new GridLayout(0, 2, 16, 16)); }

        private void setColumnCount(int count) {
            if (columns == count) return;
            columns = count;
            setLayout(new GridLayout(0, columns, 16, 16));
            revalidate();
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return new Dimension(900, 500); }
        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 32; }
        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(32, visibleRect.height - 32);
        }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private record LookupChoice(String code, String name) {
        @Override public String toString() { return name + " (" + code + ")"; }
    }
    private record RoleChoice(Long id, String name) {
        @Override public String toString() { return name; }
    }

    private record ItemChoice(String sku, String name, String baseUnit,
                              boolean perishable, BigDecimal currentStock) {
        @Override public String toString() { return sku + " — " + name + " (" + quantity(currentStock) + " " + baseUnit + ")"; }
    }

    private record SupplierChoice(Long id, String name) {
        @Override public String toString() { return name; }
    }

    private record MenuPackageChoice(Long id, String name) {
        @Override public String toString() { return name; }
    }

    private static final class ComponentRow {
        private final JComboBox<ItemChoice> item;
        private final JTextField quantity;
        private JPanel panel;
        private ComponentRow(JComboBox<ItemChoice> item, JTextField quantity) { this.item = item; this.quantity = quantity; }
        JComboBox<ItemChoice> item() { return item; }
        JTextField quantity() { return quantity; }
        JPanel panel() { return panel; }
        void setPanel(JPanel panel) { this.panel = panel; }
    }
}


