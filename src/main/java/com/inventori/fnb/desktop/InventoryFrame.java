package com.inventori.fnb.desktop;

import com.inventori.fnb.dto.IncomingGoodsReportRow;
import com.inventori.fnb.entity.*;
import com.inventori.fnb.repository.*;
import com.inventori.fnb.service.*;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

final class InventoryFrame extends JFrame {
    private static final Color GREEN = new Color(40, 120, 79);
    private static final Color DARK = new Color(16, 27, 23);
    private static final Color PAGE = new Color(243, 246, 243);
    private static final Color MUTED = new Color(102, 115, 106);
    private static final Color BORDER = new Color(224, 232, 226);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 28);

    private final User user;
    private final Set<String> authorities;
    private final InventoryService inventory;
    private final MasterDataService masterData;
    private final StockOpnameService stockOpnames;
    private final MenuPackageService menuPackages;
    private final PackageOrderService packageOrders;
    private final ReportExportService reports;
    private final UserRepository users;
    private final RoleRepository roles;
    private final UserAdministrationService userAdministration;
    private final ConfigurableApplicationContext context;
    private final JdbcTemplate jdbc;
    private final ItemRepository itemRepository;
    private final SupplierRepository supplierRepository;
    private final ItemBatchRepository batchRepository;
    private final StockMovementRepository movementRepository;
    private final StockOpnameRepository opnameRepository;
    private final MenuPackageRepository packageRepository;
    private final AlertNotificationRepository alertRepository;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);
    private final Map<String, String> pageTitles = new LinkedHashMap<>();
    private final JLabel pageTitle = new JLabel("Dashboard");
    private final JLabel pageEyebrow = new JLabel("RINGKASAN INVENTARIS");
    private JPanel dashboardPage;
    private JPanel itemsPage;
    private JPanel suppliersPage;
    private JPanel goodsInPage;
    private JPanel goodsOutPage;
    private JPanel opnamePage;
    private JPanel packagesPage;
    private JPanel cashierPage;
    private JPanel reportsPage;
    private JPanel usersPage;
    private JPanel dashboardStatCards;
    private final List<JLabel> statValues = new ArrayList<>();
    private JComboBox<ItemChoice> goodsInItem;
    private JComboBox<ItemChoice> goodsOutItem;
    private JComboBox<ItemChoice> opnameItem;
    private JComboBox<SupplierChoice> goodsInSupplier;
    private JComboBox<PackageChoice> cashierPackage;
    private JComboBox<PackageChoice> packagePicker;
    private JComboBox<LookupChoice> goodsInUnit;
    private JComboBox<LookupChoice> goodsOutUnit;
    private JComboBox<LookupChoice> opnameUnit;
    private JComboBox<LookupChoice> baseUnit;
    private JComboBox<LookupChoice> itemCategory;
    private JComboBox<LookupChoice> userRole;
    private JComboBox<String> reportType;
    private JTextField goodsInDate;
    private JTextField goodsInQuantity;
    private JTextField goodsOutQuantity;
    private JTextField opnameQuantity;
    private JTable itemsTable;
    private JTable suppliersTable;
    private JTable goodsInTable;
    private JTable goodsOutTable;
    private JTable opnamesTable;
    private JTable packagesTable;
    private JTable usersTable;
    private JTable reportTable;
    private JTextField reportStart;
    private JTextField reportEnd;
    private JComboBox<Integer> reportDays;

    InventoryFrame(User user, InventoryService inventory, MasterDataService masterData,
                   StockOpnameService stockOpnames, MenuPackageService menuPackages,
                   PackageOrderService packageOrders, ReportExportService reports,
                   UserRepository users, RoleRepository roles, UserAdministrationService userAdministration,
                   ConfigurableApplicationContext context, JdbcTemplate jdbc) {
        super("Inventori F&B");
        this.user = user;
        this.authorities = user.getAuthorities().stream().map(a -> a.getAuthority()).collect(Collectors.toUnmodifiableSet());
        this.inventory = inventory;
        this.masterData = masterData;
        this.stockOpnames = stockOpnames;
        this.menuPackages = menuPackages;
        this.packageOrders = packageOrders;
        this.reports = reports;
        this.users = users;
        this.roles = roles;
        this.userAdministration = userAdministration;
        this.context = context;
        this.jdbc = jdbc;
        this.itemRepository = context.getBean(ItemRepository.class);
        this.supplierRepository = context.getBean(SupplierRepository.class);
        this.batchRepository = context.getBean(ItemBatchRepository.class);
        this.movementRepository = context.getBean(StockMovementRepository.class);
        this.opnameRepository = context.getBean(StockOpnameRepository.class);
        this.packageRepository = context.getBean(MenuPackageRepository.class);
        this.alertRepository = context.getBean(AlertNotificationRepository.class);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1420, 900);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildWorkspace(), BorderLayout.CENTER);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) { context.close(); }
        });
        navigate("dashboard");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(DARK);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(new EmptyBorder(22, 16, 18, 16));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("▦  Inventori F&B");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 20));
        brand.setBorder(new EmptyBorder(4, 8, 28, 0));
        sidebar.add(brand);
        JLabel identity = new JLabel("●  " + user.getUsername() + "  ·  " + roleLabel());
        identity.setForeground(new Color(195, 213, 201));
        identity.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        identity.setBorder(new EmptyBorder(0, 8, 24, 0));
        sidebar.add(identity);
        addNavGroup(sidebar, "MENU UTAMA", List.of(
                nav("dashboard", "Dashboard", allRoles()),
                nav("items", "Barang", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE", "ROLE_PURCHASING")),
                nav("suppliers", "Supplier", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE", "ROLE_PURCHASING")),
                nav("goods-in", "Barang masuk", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE", "ROLE_PURCHASING")),
                nav("goods-out", "Barang keluar", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE")),
                nav("opname", "Stock opname", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE")),
                nav("packages", "Menu paket", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE")),
                nav("cashier", "Kasir", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_CASHIER")),
                nav("reports", "Laporan", roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE", "ROLE_PURCHASING")),
                nav("users", "Pengguna & role", roles("ROLE_SUPER_ADMIN"))));
        sidebar.add(Box.createVerticalGlue());
        JButton logout = navButton("Keluar");
        logout.addActionListener(event -> {
            dispose();
            context.close();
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
            button.addActionListener(event -> navigate(link.id));
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(button);
        }
        sidebar.add(Box.createVerticalStrut(18));
    }

    private JButton navButton(String text) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(new Color(219, 232, 222));
        button.setBackground(DARK);
        button.setFont(BODY_FONT);
        button.setBorder(new EmptyBorder(10, 10, 10, 10));
        button.setFocusPainted(false);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent event) { button.setBackground(new Color(35, 55, 44)); }
            @Override public void mouseExited(java.awt.event.MouseEvent event) { button.setBackground(DARK); }
        });
        return button;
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
        register("goods-out", "Barang keluar", goodsOutPage = buildGoodsOutPage());
        register("opname", "Stock opname", opnamePage = buildOpnamePage());
        register("packages", "Menu paket", packagesPage = buildPackagesPage());
        register("cashier", "Kasir", cashierPage = buildCashierPage());
        register("reports", "Laporan", reportsPage = buildReportsPage());
        register("users", "Pengguna & role", usersPage = buildUsersPage());
        workspace.add(pages, BorderLayout.CENTER);
        return workspace;
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(PAGE);
        top.setBorder(new EmptyBorder(26, 36, 10, 36));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        pageEyebrow.setForeground(GREEN);
        pageEyebrow.setFont(new Font("Segoe UI", Font.BOLD, 11));
        pageTitle.setForeground(new Color(23, 33, 27));
        pageTitle.setFont(TITLE_FONT);
        titles.add(pageEyebrow);
        titles.add(Box.createVerticalStrut(4));
        titles.add(pageTitle);
        top.add(titles, BorderLayout.WEST);
        JLabel date = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID"))));
        date.setForeground(MUTED);
        date.setFont(BODY_FONT);
        top.add(date, BorderLayout.EAST);
        return top;
    }

    private void register(String id, String title, JPanel page) {
        pageTitles.put(id, title);
        page.setBackground(PAGE);
        pages.add(page, id);
    }

    private void navigate(String id) {
        cardLayout.show(pages, id);
        pageTitle.setText(pageTitles.getOrDefault(id, "Dashboard"));
        pageEyebrow.setText(id.equals("dashboard") ? "RINGKASAN INVENTARIS" : "OPERASIONAL INVENTARIS");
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
                case "cashier" -> refreshCashierChoices();
                case "users" -> refreshUsers();
                default -> { }
            }
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private JPanel buildDashboard() {
        JPanel page = pagePanel("Posisi stok dan peringatan aktif.");
        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);
        dashboardStatCards = cards;
        cards.add(statCard("BARANG AKTIF", "0", "Jumlah SKU yang dikelola"));
        cards.add(statCard("STOK MENIPIS", "0", "Barang pada atau di bawah batas minimum"));
        cards.add(statCard("MENU PAKET", "0", "Menu dengan resep aktif"));
        page.add(cards, BorderLayout.NORTH);
        JTable alerts = table("Jenis", "Barang", "Peringatan", "Dibuat");
        dashboardAlertsTable = alerts;
        JButton refresh = primaryButton("Muat ulang ringkasan");
        refresh.addActionListener(event -> refreshDashboard());
        JPanel panel = contentPanel("Peringatan aktif", alerts);
        panel.add(refresh, BorderLayout.SOUTH);
        page.add(panel, BorderLayout.CENTER);
        return page;
    }

    private JTable dashboardAlertsTable;

    private void refreshDashboard() {
        setStat(0, String.valueOf(itemRepository.findAllByActiveTrueOrderByNameAsc().size()));
        setStat(1, String.valueOf(itemRepository.findAllWithLowStock().size()));
        setStat(2, String.valueOf(packageRepository.findAllByActiveTrueOrderByNameAsc().size()));
        fill(dashboardAlertsTable, alertRepository.findByActiveTrue().stream()
                .map(alert -> new Object[]{alert.getKind(), alert.getItem() == null ? "-" : alert.getItem().getName(),
                        alert.getMessage(), formatInstant(alert.getCreatedAt())}).toList());
    }

    private JPanel buildItemsPage() {
        JPanel page = pagePanel("Master barang mengikuti SKU, kategori, satuan, stok minimum, dan pelacakan kedaluwarsa.");
        itemsTable = table("SKU", "Nama barang", "Kategori", "Satuan dasar", "Konversi", "Stok", "Minimum", "Perishable");
        JPanel actions = actionBar();
        JButton add = primaryButton("Tambah barang");
        JButton edit = secondaryButton("Ubah pilihan");
        JButton batches = secondaryButton("Lihat batch");
        JButton deactivate = dangerButton("Nonaktifkan");
        add.addActionListener(event -> showItemEditor(null));
        edit.addActionListener(event -> withSelected(itemsTable, () -> showItemEditor(findItem(selected(itemsTable, 0)))));
        batches.addActionListener(event -> withSelected(itemsTable, () -> showBatches(selected(itemsTable, 0))));
        deactivate.addActionListener(event -> deactivateSelectedItem());
        if (hasAny(roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE"))) {
            actions.add(add); actions.add(edit); actions.add(deactivate);
        }
        actions.add(batches);
        page.add(actions, BorderLayout.NORTH);
        page.add(contentPanel("Daftar barang", itemsTable), BorderLayout.CENTER);
        return page;
    }

    private void refreshItems() {
        fill(itemsTable, itemRepository.findAllByActiveTrueOrderByNameAsc().stream()
                .map(item -> new Object[]{item.getSku(), item.getName(), categoryName(item.getCategory()), item.getBaseUnit(),
                        item.getConversionFactor().stripTrailingZeros().toPlainString() + " " + item.getConversionUnit(),
                        quantity(item.getCurrentStock()), quantity(item.getMinStock()), item.isPerishable() ? "Ya" : "Tidak"}).toList());
    }

    private JPanel buildSuppliersPage() {
        JPanel page = pagePanel("Data pemasok yang dipakai saat mencatat penerimaan barang.");
        suppliersTable = table("ID", "Nama supplier", "Kontak", "Telepon", "Email", "Lead time", "Status");
        JPanel actions = actionBar();
        JButton add = primaryButton("Tambah supplier");
        JButton edit = secondaryButton("Ubah pilihan");
        JButton history = secondaryButton("Riwayat pasokan");
        JButton deactivate = dangerButton("Nonaktifkan");
        add.addActionListener(event -> showSupplierEditor(null));
        edit.addActionListener(event -> withSelected(suppliersTable, () -> showSupplierEditor(findSupplier(selected(suppliersTable, 0)))));
        history.addActionListener(event -> withSelected(suppliersTable, () -> showSupplierHistory(Long.parseLong(selected(suppliersTable, 0)))));
        deactivate.addActionListener(event -> deactivateSelectedSupplier());
        actions.add(add); actions.add(edit); actions.add(deactivate);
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
        JPanel page = pagePanel("Penerimaan menambah stok dan membuat satu batch sesuai data barang serta supplier di database.");
        goodsInItem = new JComboBox<>();
        goodsInSupplier = new JComboBox<>();
        goodsInUnit = new JComboBox<>();
        goodsInQuantity = new JTextField();
        JTextField batch = new JTextField();
        JTextField price = new JTextField("0");
        goodsInDate = new JTextField();
        JTextField reference = new JTextField();
        JTextField documentPath = new JTextField();
        JButton browse = secondaryButton("Pilih file");
        browse.addActionListener(event -> chooseFile(documentPath));
        goodsInItem.addActionListener(event -> updateUnits(goodsInItem, goodsInUnit));
        JPanel form = formGrid();
        addFormField(form, "Barang", goodsInItem);
        addFormField(form, "Supplier", goodsInSupplier);
        addFormField(form, "Nomor batch", batch);
        JPanel qtyRow = new JPanel(new BorderLayout(8, 0)); qtyRow.setOpaque(false);
        qtyRow.add(goodsInQuantity, BorderLayout.CENTER); qtyRow.add(goodsInUnit, BorderLayout.EAST);
        addFormField(form, "Jumlah masuk", qtyRow);
        addFormField(form, "Harga beli per batch (Rp)", price);
        addFormField(form, "Tanggal kedaluwarsa (YYYY-MM-DD)", goodsInDate);
        addFormField(form, "Referensi / catatan", reference);
        JPanel docRow = new JPanel(new BorderLayout(8, 0)); docRow.setOpaque(false);
        docRow.add(documentPath, BorderLayout.CENTER); docRow.add(browse, BorderLayout.EAST);
        addFormField(form, "Referensi dokumen", docRow);
        JButton save = primaryButton("Simpan barang masuk");
        save.addActionListener(event -> receiveGoods(batch, price, reference, documentPath));
        JPanel formPanel = contentPanel("Form penerimaan", form);
        formPanel.add(save, BorderLayout.SOUTH);
        goodsInTable = table("Waktu", "SKU", "Barang", "Batch", "Supplier", "Jumlah", "Referensi");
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
        updateUnits(goodsInItem, goodsInUnit);
        List<StockMovement> rows = movementRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(movement -> movement.getType() == StockMovement.Type.IN).limit(100).toList();
        fill(goodsInTable, rows.stream().map(m -> new Object[]{formatInstant(m.getCreatedAt()), m.getItem().getSku(),
                m.getItem().getName(), m.getBatch() == null ? "-" : m.getBatch().getBatchNumber(),
                m.getBatch() == null || m.getBatch().getSupplier() == null ? "-" : m.getBatch().getSupplier().getName(),
                quantity(m.getQuantity()) + " " + m.getItem().getBaseUnit(), value(m.getReference())}).toList());
    }

    private void receiveGoods(JTextField batch, JTextField price, JTextField reference, JTextField documentPath) {
        try {
            ItemChoice item = requiredChoice(goodsInItem, "Pilih barang.");
            SupplierChoice supplier = goodsInSupplier.getSelectedItem() instanceof SupplierChoice choice ? choice : null;
            LookupChoice unit = requiredChoice(goodsInUnit, "Satuan tidak tersedia untuk barang ini.");
            BigDecimal entered = parseQuantity(goodsInQuantity.getText(), true);
            BigDecimal baseQuantity = QuantityUnit.toBaseQuantity(entered, unit.code(), item.baseUnit(),
                    item.conversionUnit(), item.conversionFactor());
            BigDecimal purchasePrice = parseMoney(price.getText());
            LocalDate expiry = parseOptionalDate(goodsInDate.getText());
            if (batch.getText().isBlank()) throw new IllegalArgumentException("Nomor batch wajib diisi.");
            requireLength(batch.getText().trim(), 80, "Nomor batch");
            requireLength(reference.getText().trim(), 200, "Catatan penerimaan");
            if (item.perishable() && expiry == null) throw new IllegalArgumentException("Tanggal kedaluwarsa wajib untuk barang perishable.");
            if (documentPath.getText().length() > 255) throw new IllegalArgumentException("Lokasi referensi dokumen maksimal 255 karakter.");
            String batchNumber = batch.getText().trim();
            inventory.receive(item.sku(), supplier == null ? null : supplier.id(), batchNumber, baseQuantity, purchasePrice,
                    expiry, reference.getText().trim(), blankToNull(documentPath.getText()));
            goodsInQuantity.setText(""); batch.setText(""); price.setText("0"); goodsInDate.setText("");
            reference.setText(""); documentPath.setText("");
            refreshGoodsIn(); refreshDashboard();
            showSuccess("Penerimaan tersimpan sebagai batch " + batchNumber + ".");
        } catch (RuntimeException exception) { showError(exception); }
    }

    private JPanel buildGoodsOutPage() {
        JPanel page = pagePanel("Pengeluaran memakai batch dengan urutan FEFO dan mencatat alasan serta referensi mutasi.");
        goodsOutItem = new JComboBox<>();
        goodsOutUnit = new JComboBox<>();
        goodsOutQuantity = new JTextField();
        JComboBox<String> reason = new JComboBox<>(new String[]{"PRODUCTION", "WASTE", "SAMPLE", "TRANSFER", "OTHER"});
        JTextField reference = new JTextField();
        goodsOutItem.addActionListener(event -> updateUnits(goodsOutItem, goodsOutUnit));
        JPanel form = formGrid();
        addFormField(form, "Barang", goodsOutItem);
        JPanel qtyRow = new JPanel(new BorderLayout(8, 0)); qtyRow.setOpaque(false);
        qtyRow.add(goodsOutQuantity, BorderLayout.CENTER); qtyRow.add(goodsOutUnit, BorderLayout.EAST);
        addFormField(form, "Jumlah keluar", qtyRow);
        addFormField(form, "Alasan", reason);
        addFormField(form, "Referensi / pemakaian", reference);
        JButton save = primaryButton("Catat barang keluar");
        save.addActionListener(event -> issueGoods(reason, reference));
        JPanel formPanel = contentPanel("Form pengeluaran", form);
        formPanel.add(save, BorderLayout.SOUTH);
        goodsOutTable = table("Waktu", "SKU", "Barang", "Batch", "Jumlah", "Alasan", "Referensi");
        page.add(formPanel, BorderLayout.NORTH);
        page.add(contentPanel("Riwayat barang keluar", goodsOutTable), BorderLayout.CENTER);
        return page;
    }

    private void refreshGoodsOut() {
        refreshItemChoices(goodsOutItem);
        updateUnits(goodsOutItem, goodsOutUnit);
        List<StockMovement> rows = movementRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(m -> m.getType() == StockMovement.Type.OUT_MANUAL || m.getType() == StockMovement.Type.OUT_PACKAGE_ORDER).limit(100).toList();
        fill(goodsOutTable, rows.stream().map(m -> new Object[]{formatInstant(m.getCreatedAt()), m.getItem().getSku(),
                m.getItem().getName(), m.getBatch() == null ? "-" : m.getBatch().getBatchNumber(),
                quantity(m.getQuantity().abs()) + " " + m.getItem().getBaseUnit(), value(m.getReason()), value(m.getReference())}).toList());
    }

    private void issueGoods(JComboBox<String> reason, JTextField reference) {
        try {
            ItemChoice item = requiredChoice(goodsOutItem, "Pilih barang.");
            LookupChoice unit = requiredChoice(goodsOutUnit, "Satuan tidak tersedia untuk barang ini.");
            requireLength(reference.getText().trim(), 200, "Referensi barang keluar");
            BigDecimal amount = QuantityUnit.toBaseQuantity(parseQuantity(goodsOutQuantity.getText(), true), unit.code(),
                    item.baseUnit(), item.conversionUnit(), item.conversionFactor());
            inventory.issueManual(item.sku(), amount, reference.getText().trim(), String.valueOf(reason.getSelectedItem()));
            goodsOutQuantity.setText(""); reference.setText("");
            refreshGoodsOut(); refreshDashboard();
            showSuccess("Barang keluar dicatat. Sistem mengalokasikan batch dengan FEFO.");
        } catch (RuntimeException exception) { showError(exception); }
    }

    private JPanel buildOpnamePage() {
        JPanel page = pagePanel("Catat stok fisik, kirim pengajuan, lalu setujui atau tolak sesuai hak akses.");
        opnameItem = new JComboBox<>();
        opnameUnit = new JComboBox<>();
        opnameQuantity = new JTextField();
        JComboBox<String> reason = new JComboBox<>(new String[]{"DAMAGED", "EXPIRED", "LOST", "INPUT_ERROR"});
        JTextField reference = new JTextField();
        opnameItem.addActionListener(event -> updateUnits(opnameItem, opnameUnit));
        JPanel form = formGrid();
        addFormField(form, "Barang", opnameItem);
        JPanel qtyRow = new JPanel(new BorderLayout(8, 0)); qtyRow.setOpaque(false);
        qtyRow.add(opnameQuantity, BorderLayout.CENTER); qtyRow.add(opnameUnit, BorderLayout.EAST);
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
        updateUnits(opnameItem, opnameUnit);
        fill(opnamesTable, opnameRepository.findAllByOrderByCreatedAtDesc().stream().map(o -> new Object[]{o.getId(),
                o.getItem().getSku(), o.getItem().getName(), quantity(o.getBookQty()), quantity(o.getPhysicalQty()),
                quantity(o.getVariance()), o.getReason(), o.getStatus(), o.getSubmittedBy(), formatInstant(o.getCreatedAt())}).toList());
    }

    private void submitOpname(JComboBox<String> reason, JTextField reference) {
        try {
            ItemChoice item = requiredChoice(opnameItem, "Pilih barang.");
            LookupChoice unit = requiredChoice(opnameUnit, "Satuan tidak tersedia untuk barang ini.");
            requireLength(reference.getText().trim(), 200, "Referensi stock opname");
            BigDecimal physical = QuantityUnit.toBaseQuantityAllowZero(parseQuantity(opnameQuantity.getText(), false),
                    unit.code(), item.baseUnit(), item.conversionUnit(), item.conversionFactor());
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
        JPanel page = pagePanel("Kelola resep menu paket berdasarkan item dan kuantitas satuan dasar.");
        packagesTable = table("ID", "Menu paket", "Bahan", "Status");
        JPanel actions = actionBar();
        JButton add = primaryButton("Tambah menu");
        JButton edit = secondaryButton("Ubah resep");
        JButton delete = dangerButton("Hapus menu");
        add.addActionListener(event -> showPackageEditor(null));
        edit.addActionListener(event -> withSelected(packagesTable, () -> showPackageEditor(findPackage(Long.parseLong(selected(packagesTable, 0))))));
        delete.addActionListener(event -> deletePackage());
        actions.add(add); actions.add(edit); actions.add(delete);
        page.add(actions, BorderLayout.NORTH);
        page.add(contentPanel("Daftar menu paket", packagesTable), BorderLayout.CENTER);
        return page;
    }

    private void refreshPackages() {
        fill(packagesTable, packageRepository.findAllByActiveTrueOrderByNameAsc().stream()
                .map(p -> new Object[]{p.getId(), p.getName(), p.getComponents().size(), "Aktif"}).toList());
    }

    private JPanel buildCashierPage() {
        JPanel page = pagePanel("Catat order menu; kebutuhan komponen dipotong atomik dari stok batch.");
        cashierPackage = new JComboBox<>();
        JTextField portions = new JTextField("1");
        JTextField reference = new JTextField();
        JPanel form = formGrid();
        addFormField(form, "Menu paket", cashierPackage);
        addFormField(form, "Jumlah porsi", portions);
        addFormField(form, "Nomor order / referensi", reference);
        JButton submit = primaryButton("Proses order");
        submit.addActionListener(event -> processPackageOrder(portions, reference));
        JPanel formPanel = contentPanel("Order kasir", form);
        formPanel.add(submit, BorderLayout.SOUTH);
        page.add(formPanel, BorderLayout.NORTH);
        page.add(new JLabel("Jika salah satu bahan tidak cukup, seluruh order dibatalkan tanpa pengurangan sebagian."), BorderLayout.CENTER);
        return page;
    }

    private void refreshCashierChoices() {
        refreshPackageChoices(cashierPackage);
    }

    private void processPackageOrder(JTextField portions, JTextField reference) {
        try {
            PackageChoice menu = requiredChoice(cashierPackage, "Pilih menu paket.");
            requireLength(reference.getText().trim(), 200, "Referensi order");
            BigDecimal quantity = parseQuantity(portions.getText(), true);
            packageOrders.processOrder(menu.id(), quantity, reference.getText().trim());
            portions.setText("1"); reference.setText(""); refreshCashierChoices(); refreshDashboard();
            showSuccess("Order diproses dan stok bahan diperbarui.");
        } catch (RuntimeException exception) { showError(exception); }
    }

    private JPanel buildReportsPage() {
        JPanel page = pagePanel("Laporan membaca pergerakan stok dan batch dari database inventory_db.");
        String[] availableReports = hasAny(roles("ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE"))
                ? new String[]{"Barang masuk", "Pemakaian barang", "Batch kedaluwarsa"}
                : new String[]{"Barang masuk"};
        reportType = new JComboBox<>(availableReports);
        reportStart = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
        reportEnd = new JTextField(LocalDate.now().toString(), 10);
        reportDays = new JComboBox<>(new Integer[]{7, 14, 30});
        JPanel filters = actionBar();
        filters.add(new JLabel("Laporan")); filters.add(reportType);
        filters.add(new JLabel("Dari (YYYY-MM-DD)")); filters.add(reportStart);
        filters.add(new JLabel("Sampai")); filters.add(reportEnd);
        filters.add(new JLabel("Horizon hari")); filters.add(reportDays);
        JButton load = primaryButton("Tampilkan");
        JButton csv = secondaryButton("Simpan CSV");
        JButton pdf = secondaryButton("Simpan PDF");
        load.addActionListener(event -> loadReport());
        csv.addActionListener(event -> exportReport(false));
        pdf.addActionListener(event -> exportReport(true));
        filters.add(load); filters.add(csv); filters.add(pdf);
        reportTable = table();
        page.add(filters, BorderLayout.NORTH);
        page.add(contentPanel("Hasil laporan", reportTable), BorderLayout.CENTER);
        return page;
    }

    private void loadReport() {
        try {
            String type = (String) reportType.getSelectedItem();
            if ("Barang masuk".equals(type)) {
                LocalDate start = LocalDate.parse(reportStart.getText().trim());
                LocalDate end = LocalDate.parse(reportEnd.getText().trim());
                List<IncomingGoodsReportRow> rows = reports.incomingGoods(start, end, null, null);
                setColumns(reportTable, "SKU", "Barang", "Batch", "Jumlah", "Satuan", "Supplier", "Harga", "Kedaluwarsa", "Tanggal masuk");
                fill(reportTable, rows.stream().map(r -> new Object[]{r.sku(), r.itemName(), r.batchNumber(), quantity(r.quantity()),
                        r.unit(), r.supplier(), rupiah(r.purchasePrice()), r.expiryDate(), r.entryDate()}).toList());
            } else if ("Pemakaian barang".equals(type)) {
                LocalDate start = LocalDate.parse(reportStart.getText().trim());
                LocalDate end = LocalDate.parse(reportEnd.getText().trim());
                var rows = reports.bestSellers(start, end);
                setColumns(reportTable, "SKU", "Barang", "Jumlah keluar", "Satuan");
                fill(reportTable, rows.stream().map(r -> new Object[]{r.getSku(), r.getItemName(), quantity(r.getTotalQuantity()), r.getBaseUnit()}).toList());
            } else {
                int days = (Integer) reportDays.getSelectedItem();
                var rows = reports.expiringBatches(days);
                setColumns(reportTable, "Batch", "SKU", "Barang", "Sisa stok", "Satuan", "Kedaluwarsa", "Status");
                fill(reportTable, rows.stream().map(b -> new Object[]{b.getBatchNumber(), b.getItem().getSku(), b.getItem().getName(),
                        quantity(b.getRemainingQty()), b.getItem().getBaseUnit(), b.getExpiredDate(),
                        b.getExpiredDate().isBefore(LocalDate.now()) ? "Expired" : "Akan kedaluwarsa"}).toList());
            }
        } catch (RuntimeException exception) { showError(exception); }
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
                extension = "batch-kedaluwarsa";
            }
            saveReport(data, extension + (pdf ? ".pdf" : ".csv"));
        } catch (RuntimeException exception) { showError(exception); }
    }

    private JPanel buildUsersPage() {
        JPanel page = pagePanel("Kelola akun yang tersimpan pada tabel users, roles, dan user_roles.");
        usersTable = table("ID", "Nama pengguna", "Role", "Status");
        JPanel actions = actionBar();
        JButton add = primaryButton("Tambah pengguna");
        JButton password = secondaryButton("Ubah password");
        JButton delete = dangerButton("Hapus pengguna");
        add.addActionListener(event -> createUser());
        password.addActionListener(event -> changeUserPassword());
        delete.addActionListener(event -> deleteUser());
        actions.add(add); actions.add(password); actions.add(delete);
        page.add(actions, BorderLayout.NORTH);
        page.add(contentPanel("Pengguna aplikasi", usersTable), BorderLayout.CENTER);
        return page;
    }

    private void refreshUsers() {
        fill(usersTable, users.findAllByOrderByUsernameAsc().stream().map(u -> new Object[]{u.getId(), u.getUsername(),
                u.getRoles().stream().map(Role::getName).collect(Collectors.joining(", ")), u.isEnabled() ? "Aktif" : "Nonaktif"}).toList());
    }

    private void showItemEditor(Item item) {
        JTextField sku = new JTextField(item == null ? "" : item.getSku(), 18);
        JTextField name = new JTextField(item == null ? "" : item.getName(), 24);
        itemCategory = new JComboBox<>(lookupChoices("categories"));
        baseUnit = new JComboBox<>(canonicalUnitChoices());
        JTextField conversionUnit = new JTextField(item == null ? "" : item.getConversionUnit(), 12);
        JTextField conversionFactor = new JTextField(item == null ? "1" : quantity(item.getConversionFactor()), 12);
        JTextField minimum = new JTextField(item == null ? "0" : quantity(item.getMinStock()), 12);
        JTextField imagePath = new JTextField(item == null ? "" : value(item.getImagePath()), 18);
        JCheckBox perishable = new JCheckBox("Barang perlu tanggal kedaluwarsa");
        perishable.setSelected(item != null && item.isPerishable());
        if (item != null) {
            sku.setEditable(false);
            selectCode(itemCategory, item.getCategory());
            selectCode(baseUnit, item.getBaseUnit());
        }
        JPanel form = formGrid();
        addFormField(form, "SKU", sku);
        addFormField(form, "Nama barang", name);
        addFormField(form, "Kategori", itemCategory);
        addFormField(form, "Satuan dasar", baseUnit);
        addFormField(form, "Satuan konversi/beli", conversionUnit);
        addFormField(form, "Faktor konversi", conversionFactor);
        addFormField(form, "Stok minimum", minimum);
        addFormField(form, "Lokasi gambar (opsional)", imagePath);
        addFormField(form, "Pelacakan", perishable);
        int result = JOptionPane.showConfirmDialog(this, form, item == null ? "Tambah barang" : "Ubah barang",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            String itemSku = sku.getText().trim();
            String itemName = name.getText().trim();
            if (itemSku.isBlank() || itemSku.length() > 40) throw new IllegalArgumentException("SKU wajib diisi, maksimal 40 karakter.");
            if (itemName.isBlank() || itemName.length() > 80) throw new IllegalArgumentException("Nama barang wajib diisi, maksimal 80 karakter.");
            LookupChoice categoryChoice = requiredChoice(itemCategory, "Pilih kategori barang.");
            LookupChoice unitChoice = requiredChoice(baseUnit, "Pilih satuan dasar.");
            if (conversionUnit.getText().isBlank() || conversionUnit.getText().trim().length() > 20) {
                throw new IllegalArgumentException("Satuan konversi wajib diisi, maksimal 20 karakter.");
            }
            String picturePath = blankToNull(imagePath.getText());
            if (picturePath != null && picturePath.length() > 255) throw new IllegalArgumentException("Lokasi gambar maksimal 255 karakter.");
            BigDecimal factor = parseQuantity(conversionFactor.getText(), true);
            BigDecimal min = parseQuantity(minimum.getText(), false);
            Item.Category category = Item.Category.valueOf(categoryChoice.code());
            Item saved;
            if (item == null) {
                saved = masterData.createItem(itemSku, itemName, category, unitChoice.code(),
                        conversionUnit.getText().trim(), factor, min, perishable.isSelected());
            } else {
                saved = masterData.updateItem(item.getSku(), item.getSku(), itemName, category, unitChoice.code(),
                        conversionUnit.getText().trim(), factor, min, perishable.isSelected());
            }
            saved.setImagePath(picturePath);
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

    private void showBatches(String sku) {
        List<ItemBatch> batches = batchRepository.findAllByItemSku(sku);
        JTable table = table("Batch", "Supplier", "Jumlah awal", "Sisa", "Harga", "Kedaluwarsa", "Referensi dokumen");
        fill(table, batches.stream().map(b -> new Object[]{b.getBatchNumber(),
                b.getSupplier() == null ? "-" : b.getSupplier().getName(), quantity(b.getInitialQty()), quantity(b.getRemainingQty()),
                rupiah(b.getPurchasePrice()), value(b.getExpiredDate()), value(b.getReferenceDocumentPath())}).toList());
        JOptionPane.showMessageDialog(this, new JScrollPane(table), "Batch barang " + sku, JOptionPane.PLAIN_MESSAGE);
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
        addFormField(form, "Email", email);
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
            String emailAddress = blankToNull(email.getText());
            if (contactName != null && contactName.length() > 100) throw new IllegalArgumentException("Nama kontak maksimal 100 karakter.");
            if (phoneNumber != null && phoneNumber.length() > 40) throw new IllegalArgumentException("Telepon maksimal 40 karakter.");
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
            JTable history = table("SKU", "Barang", "Batch", "Jumlah", "Satuan", "Harga", "Kedaluwarsa", "Tanggal masuk");
            fill(history, rows.stream().map(row -> new Object[]{row.sku(), row.itemName(), row.batchNumber(),
                    quantity(row.quantity()), row.unit(), rupiah(row.purchasePrice()), row.expiryDate(), row.entryDate()}).toList());
            JOptionPane.showMessageDialog(this, new JScrollPane(history), "Riwayat pasokan supplier", JOptionPane.PLAIN_MESSAGE);
        } catch (RuntimeException exception) { showError(exception); }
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
        addFormField(form, "Nama menu paket", name);
        addFormField(form, "Komposisi bahan", new JScrollPane(content));
        int result = JOptionPane.showConfirmDialog(this, form, recipe == null ? "Tambah menu paket" : "Ubah resep menu",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            List<String> itemIds = new ArrayList<>();
            List<BigDecimal> quantities = new ArrayList<>();
            if (name.getText().isBlank()) throw new IllegalArgumentException("Nama menu paket wajib diisi.");
            requireLength(name.getText().trim(), 100, "Nama menu paket");
            for (ComponentRow row : componentRows) {
                ItemChoice item = requiredChoice(row.item(), "Pilih bahan untuk setiap baris resep.");
                itemIds.add(item.sku());
                quantities.add(parseQuantity(row.quantity().getText(), true));
            }
            menuPackages.saveRecipe(recipe == null ? null : recipe.getId(), name.getText().trim(), itemIds, quantities);
            refreshPackages(); refreshCashierChoices();
            showSuccess("Resep menu berhasil disimpan.");
        } catch (RuntimeException exception) { showError(exception); }
    }

    private void addComponentRow(JPanel container, List<ComponentRow> rows, String selectedSku, String quantity) {
        JComboBox<ItemChoice> item = new JComboBox<>();
        itemRepository.findAllByActiveTrueOrderByNameAsc().forEach(i -> item.addItem(new ItemChoice(
                i.getSku(), i.getName(), i.getBaseUnit(), i.getConversionUnit(), i.getConversionFactor(),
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
            if (JOptionPane.showConfirmDialog(this, "Hapus menu dan komposisi resepnya?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try {
                menuPackages.deleteRecipe(id);
                refreshPackages(); refreshCashierChoices();
                showSuccess("Menu paket dihapus.");
            } catch (RuntimeException exception) { showError(exception); }
        });
    }

    private void createUser() {
        JTextField username = new JTextField(18);
        JPasswordField password = new JPasswordField(18);
        userRole = new JComboBox<>(roles.findAllByOrderByNameAsc().stream()
                .map(role -> new LookupChoice(String.valueOf(role.getId()), role.getName())).toArray(LookupChoice[]::new));
        JPanel form = formGrid();
        addFormField(form, "Nama pengguna", username);
        addFormField(form, "Password", password);
        addFormField(form, "Role", userRole);
        int result = JOptionPane.showConfirmDialog(this, form, "Tambah pengguna", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            LookupChoice choice = requiredChoice(userRole, "Pilih role.");
            userAdministration.createUser(username.getText(), new String(password.getPassword()), Long.valueOf(choice.code()));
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
                item.getName(), item.getBaseUnit(), item.getConversionUnit(), item.getConversionFactor(),
                item.isPerishable(), item.getCurrentStock())));
        if (previous != null) for (int index = 0; index < combo.getItemCount(); index++) {
            if (combo.getItemAt(index).sku().equals(previous)) combo.setSelectedIndex(index);
        }
    }

    private void refreshPackageChoices(JComboBox<PackageChoice> combo) {
        combo.removeAllItems();
        packageRepository.findAllByActiveTrueOrderByNameAsc().forEach(recipe -> combo.addItem(new PackageChoice(recipe.getId(), recipe.getName())));
    }

    private void updateUnits(JComboBox<ItemChoice> itemCombo, JComboBox<LookupChoice> unitCombo) {
        unitCombo.removeAllItems();
        if (itemCombo == null || itemCombo.getSelectedItem() == null) return;
        ItemChoice item = (ItemChoice) itemCombo.getSelectedItem();
        String base = QuantityUnit.canonicalBaseUnit(item.baseUnit());
        String baseName = Arrays.stream(lookupChoices("units"))
                .filter(choice -> QuantityUnit.canonicalBaseUnit(choice.code()).equals(base))
                .map(LookupChoice::name).findFirst().orElse(base);
        unitCombo.addItem(new LookupChoice(item.baseUnit(), "Stok = " + baseName));
        if (!sameUnit(item.baseUnit(), item.conversionUnit())) {
            unitCombo.addItem(new LookupChoice(item.conversionUnit(), "Konversi = "
                    + quantity(item.conversionFactor()) + " " + item.baseUnit()));
        }
        unitCombo.setToolTipText("Konversi mengikuti satuan beli dan faktor konversi pada master barang.");
    }

    private LookupChoice[] canonicalUnitChoices() {
        LinkedHashMap<String, LookupChoice> choices = new LinkedHashMap<>();
        for (LookupChoice unit : lookupChoices("units")) {
            choices.putIfAbsent(QuantityUnit.canonicalBaseUnit(unit.code()), unit);
        }
        return choices.values().toArray(LookupChoice[]::new);
    }

    private static boolean sameUnit(String first, String second) {
        return first != null && second != null
                && QuantityUnit.canonicalBaseUnit(first).equalsIgnoreCase(QuantityUnit.canonicalBaseUnit(second));
    }

    private LookupChoice[] lookupChoices(String table) {
        if (!Set.of("units", "categories").contains(table)) throw new IllegalArgumentException("Lookup table tidak diizinkan.");
        return jdbc.query("SELECT code, name FROM " + table + " ORDER BY name",
                (result, row) -> new LookupChoice(result.getString("code"), result.getString("name"))).toArray(LookupChoice[]::new);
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
    private MenuPackage findPackage(long id) { return packageRepository.findByIdWithComponents(id).orElseThrow(() -> new IllegalArgumentException("Menu paket tidak ditemukan.")); }

    private JPanel pagePanel(String description) {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(PAGE);
        panel.setToolTipText(description);
        return panel;
    }

    private JPanel statCard(String heading, String value, String detail) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(14, 16, 14, 16)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel label = new JLabel(heading);
        label.setForeground(MUTED); label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        JLabel number = new JLabel(value);
        number.setForeground(new Color(23, 33, 27)); number.setFont(new Font("Segoe UI", Font.BOLD, 28));
        statValues.add(number);
        JLabel caption = new JLabel(detail);
        caption.setForeground(MUTED); caption.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        card.add(label); card.add(Box.createVerticalStrut(8)); card.add(number); card.add(Box.createVerticalStrut(5)); card.add(caption);
        return card;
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
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = form.getComponentCount() / 2;
        c.anchor = GridBagConstraints.LINE_START; c.insets = new Insets(5, 4, 5, 14);
        form.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 5, 4);
        form.add(input, c);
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

    private JButton styledButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(background); button.setForeground(foreground);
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
        if (hasRole("ROLE_SUPER_ADMIN")) return "Super Admin";
        if (hasRole("ROLE_OPERATIONAL_MANAGER")) return "Manajer";
        if (hasRole("ROLE_HEAD_WAREHOUSE")) return "Kepala Gudang";
        if (hasRole("ROLE_PURCHASING")) return "Purchasing";
        if (hasRole("ROLE_CASHIER")) return "Kasir";
        return "Pengguna";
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
        if (input == null || input.isBlank()
                || !input.trim().matches("(?:[0-9]+|[0-9]{1,3}(?:[.,][0-9]{3})+)")) {
            throw new IllegalArgumentException("Harga beli harus berupa angka Rupiah.");
        }
        String digits = input.trim().replace(".", "").replace(",", "");
        BigDecimal price = new BigDecimal(digits).setScale(2);
        if (price.precision() - price.scale() > 12) throw new IllegalArgumentException("Harga beli melebihi batas kolom database.");
        return price;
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
        if (exception instanceof org.springframework.web.server.ResponseStatusException response && response.getReason() != null) {
            message = response.getReason();
        }
        JOptionPane.showMessageDialog(this, message, "Tidak dapat menyimpan data", JOptionPane.WARNING_MESSAGE);
    }

    private record Nav(String id, String title, Set<String> authorities) { }
    private static Nav nav(String id, String title, Set<String> authorities) { return new Nav(id, title, authorities); }

    private record LookupChoice(String code, String name) {
        @Override public String toString() { return name + " (" + code + ")"; }
    }

    private record ItemChoice(String sku, String name, String baseUnit, String conversionUnit,
                              BigDecimal conversionFactor, boolean perishable, BigDecimal currentStock) {
        @Override public String toString() { return sku + " — " + name + " (" + quantity(currentStock) + " " + baseUnit + ")"; }
    }

    private record SupplierChoice(Long id, String name) {
        @Override public String toString() { return name; }
    }

    private record PackageChoice(Long id, String name) {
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


