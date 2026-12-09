package com.beautysalon.client.ui;

import com.beautysalon.client.api.ApiClient;
import com.beautysalon.client.model.UserInfo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;

public class DashboardFrame extends JFrame {

    private final ApiClient apiClient;
    private final UserInfo user;

    private final Color backgroundColor = DarkTheme.BACKGROUND;
    private final Color accentColor = DarkTheme.ACCENT;
    private final Color textColor = DarkTheme.TEXT;

    private final List<TableView> tableViews = new ArrayList<>();

    public DashboardFrame(ApiClient apiClient, UserInfo user) {
        DarkTheme.install();
        this.apiClient = apiClient;
        this.user = user;

        setTitle("Салон красоты");
        setSize(1180, 760);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createInterface();
    }

    private void createInterface() {
        boolean admin = user.isAdmin();

        JPanel mainPanel = new JPanel(new BorderLayout(18, 18));
        mainPanel.setBackground(backgroundColor);
        mainPanel.setBorder(new EmptyBorder(22, 26, 24, 26));

        // Header card
        DarkTheme.RoundedPanel header = new DarkTheme.RoundedPanel(
                DarkTheme.SURFACE, DarkTheme.BORDER, 24
        );
        header.setLayout(new BorderLayout(18, 8));
        header.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel brandPanel = new JPanel();
        brandPanel.setOpaque(false);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("BEAUTY SALON  /  СИСТЕМА УПРАВЛЕНИЯ");
        eyebrow.setFont(new Font("SansSerif", Font.BOLD, 10));
        eyebrow.setForeground(DarkTheme.ACCENT_HOVER);

        JLabel title = new JLabel("Салон красоты");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(textColor);

        JLabel subtitle = new JLabel(admin
                ? "Рабочее пространство администратора"
                : "Ваши услуги, свободное время и записи");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(DarkTheme.MUTED);

        brandPanel.add(eyebrow);
        brandPanel.add(Box.createVerticalStrut(5));
        brandPanel.add(title);
        brandPanel.add(Box.createVerticalStrut(4));
        brandPanel.add(subtitle);

        JPanel accountPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        accountPanel.setOpaque(false);

        DarkTheme.RoundedPanel userBadge = new DarkTheme.RoundedPanel(
                DarkTheme.CARD_ALT, DarkTheme.BORDER, 18
        );
        userBadge.setLayout(new BoxLayout(userBadge, BoxLayout.Y_AXIS));
        userBadge.setBorder(new EmptyBorder(8, 14, 8, 14));

        JLabel userName = new JLabel(user.getLogin());
        userName.setFont(new Font("SansSerif", Font.BOLD, 13));
        userName.setForeground(DarkTheme.TEXT);
        userName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userRole = new JLabel(admin ? "АДМИНИСТРАТОР" : "КЛИЕНТ");
        userRole.setFont(new Font("SansSerif", Font.BOLD, 9));
        userRole.setForeground(DarkTheme.ACCENT_HOVER);
        userRole.setAlignmentX(Component.LEFT_ALIGNMENT);

        userBadge.add(userName);
        userBadge.add(Box.createVerticalStrut(3));
        userBadge.add(userRole);

        DarkTheme.RoundedButton logoutButton = new DarkTheme.RoundedButton(
                "Выйти", DarkTheme.ButtonStyle.GHOST
        );
        logoutButton.addActionListener(e -> {
            apiClient.logout();
            dispose();
            new LoginFrame(apiClient).setVisible(true);
        });

        accountPanel.add(userBadge);
        accountPanel.add(logoutButton);

        header.add(brandPanel, BorderLayout.WEST);
        header.add(accountPanel, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        DarkTheme.styleTabbedPane(tabs);

        if (admin) {
            addTableTab(tabs, "Мастера", "/api/masters",
                    new String[]{"ID", "ФИО", "Телефон", "Активен"},
                    new String[]{"id", "full_name", "phone", "is_active"},
                    "masters");

            addTableTab(tabs, "Услуги", "/api/services",
                    new String[]{"ID", "Название", "Описание", "Продолжительность", "Цена", "Активна"},
                    new String[]{"id", "name", "description", "duration_minutes", "price", "is_active"},
                    "services");

            addTableTab(tabs, "Расписание", "/api/time-slots",
                    new String[]{"ID", "ID мастера", "Мастер", "Начало", "Окончание", "Свободно"},
                    new String[]{"id", "master_id", "master_name", "starts_at", "ends_at", "is_available"},
                    "time-slots");

            addTableTab(tabs, "Все записи", "/api/appointments",
                    new String[]{"ID", "Клиент", "Мастер", "Услуга", "Начало", "Окончание", "Цена"},
                    new String[]{"id", "client_name", "master_name", "service_name", "starts_at", "ends_at", "price"},
                    "appointments");
        } else {
            addTableTab(tabs, "Услуги", "/api/services",
                    new String[]{"ID", "Название", "Описание", "Продолжительность", "Цена"},
                    new String[]{"id", "name", "description", "duration_minutes", "price"},
                    null);

            addTableTab(tabs, "Свободное время", "/api/time-slots/available",
                    new String[]{"ID", "Мастер", "Начало", "Окончание"},
                    new String[]{"id", "master_name", "starts_at", "ends_at"},
                    "available-slots");

            addTableTab(tabs, "Мои записи", "/api/appointments",
                    new String[]{"ID", "Мастер", "Услуга", "Начало", "Окончание", "Цена"},
                    new String[]{"id", "master_name", "service_name", "starts_at", "ends_at", "price"},
                    "client-appointments");
        }

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(tabs, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void addTableTab(
            JTabbedPane tabs,
            String title,
            String endpoint,
            String[] columnNames,
            String[] fields,
            String entity) {

        JPanel tabPanel = new JPanel(new BorderLayout(12, 12));
        tabPanel.setBackground(backgroundColor);
        tabPanel.setBorder(new EmptyBorder(10, 2, 4, 2));

        DarkTheme.RoundedPanel card = new DarkTheme.RoundedPanel(
                DarkTheme.SURFACE, DarkTheme.BORDER, 22
        );
        card.setLayout(new BorderLayout(12, 12));
        card.setBorder(new EmptyBorder(17, 18, 14, 18));

        // Search row
        JPanel searchPanel = new JPanel(new BorderLayout(12, 0));
        searchPanel.setOpaque(false);

        JPanel searchLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchLeft.setOpaque(false);

        JLabel searchLabel = new JLabel("Поиск по таблице");
        searchLabel.setForeground(DarkTheme.MUTED);
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        JTextField searchField = new JTextField(25);
        DarkTheme.styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(290, 39));

        searchLeft.add(searchLabel);
        searchLeft.add(Box.createHorizontalStrut(13));
        searchLeft.add(searchField);

        JLabel sectionLabel = new JLabel(title.toUpperCase(Locale.ROOT));
        sectionLabel.setForeground(DarkTheme.ACCENT_HOVER);
        sectionLabel.setFont(new Font("SansSerif", Font.BOLD, 10));

        searchPanel.add(searchLeft, BorderLayout.WEST);
        searchPanel.add(sectionLabel, BorderLayout.EAST);

        // Table model
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        DarkTheme.styleTable(table);

        for (int i = 0; i < columnNames.length; i++) {
            String column = columnNames[i].toLowerCase(Locale.ROOT);
            if (column.contains("актив") || column.contains("свободно")) {
                table.getColumnModel().getColumn(i)
                        .setCellRenderer(new DarkTheme.StatusCellRenderer());
            }
        }

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void updateSearch() {
                String text = searchField.getText().trim();
                if (text.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(text)));
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) { updateSearch(); }

            @Override
            public void removeUpdate(DocumentEvent e) { updateSearch(); }

            @Override
            public void changedUpdate(DocumentEvent e) { updateSearch(); }
        });

        // Table area inside a separate card
        DarkTheme.RoundedPanel tableHolder = new DarkTheme.RoundedPanel(
                DarkTheme.CARD, DarkTheme.BORDER, 17
        );
        tableHolder.setLayout(new BorderLayout());
        tableHolder.setBorder(new EmptyBorder(5, 5, 5, 5));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(null);
        scrollPane.setBackground(DarkTheme.CARD);
        scrollPane.getViewport().setBackground(DarkTheme.CARD);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        tableHolder.add(scrollPane, BorderLayout.CENTER);

        // Footer actions
        JLabel statusLabel = new JLabel("Загрузка данных...");
        statusLabel.setForeground(DarkTheme.MUTED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.add(statusLabel, BorderLayout.WEST);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonsPanel.setOpaque(false);

        JButton refreshButton = createButton("Обновить");

        if ("masters".equals(entity)
                || "services".equals(entity)
                || "time-slots".equals(entity)) {

            JButton addButton = createButton("Добавить");
            JButton editButton = createButton("Изменить");
            JButton deleteButton = createButton(
                    "time-slots".equals(entity) ? "Удалить" : "Деактивировать");

            addButton.addActionListener(e -> {
                if ("masters".equals(entity)) {
                    showMasterDialog(table, model, endpoint, false);
                } else if ("services".equals(entity)) {
                    showServiceDialog(table, model, endpoint, false);
                } else {
                    showTimeSlotDialog(table, model, endpoint, false);
                }
            });

            editButton.addActionListener(e -> {
                if ("masters".equals(entity)) {
                    showMasterDialog(table, model, endpoint, true);
                } else if ("services".equals(entity)) {
                    showServiceDialog(table, model, endpoint, true);
                } else {
                    showTimeSlotDialog(table, model, endpoint, true);
                }
            });

            deleteButton.addActionListener(e -> {
                if ("time-slots".equals(entity)) {
                    deleteSelectedSlot(table, model, endpoint);
                } else {
                    deactivateSelected(table, model, endpoint);
                }
            });

            buttonsPanel.add(addButton);
            buttonsPanel.add(editButton);
            buttonsPanel.add(deleteButton);
        }

        if ("available-slots".equals(entity)) {
            JButton bookButton = createButton("Записаться");
            bookButton.addActionListener(e -> bookSelectedSlot(table, model));
            buttonsPanel.add(bookButton);
        }

        if ("client-appointments".equals(entity)
                || "appointments".equals(entity)) {
            JButton moveButton = createButton("Перенести запись");
            JButton cancelButton = createButton("Отменить запись");

            moveButton.addActionListener(e -> rescheduleSelectedAppointment(table, model));
            cancelButton.addActionListener(e -> cancelSelectedAppointment(table, model));

            buttonsPanel.add(moveButton);
            buttonsPanel.add(cancelButton);
        }

        refreshButton.addActionListener(e -> refreshTable(
                endpoint, fields, model, statusLabel, refreshButton));
        buttonsPanel.add(refreshButton);

        bottomPanel.add(buttonsPanel, BorderLayout.EAST);

        card.add(searchPanel, BorderLayout.NORTH);
        card.add(tableHolder, BorderLayout.CENTER);
        card.add(bottomPanel, BorderLayout.SOUTH);

        tabPanel.add(card, BorderLayout.CENTER);
        tabs.addTab(title, tabPanel);

        TableView view = new TableView(
                endpoint, fields, model, statusLabel, refreshButton
        );
        tableViews.add(view);
        refreshTable(endpoint, fields, model, statusLabel, refreshButton);
    }

    private void refreshTable(
            String endpoint,
            String[] fields,
            DefaultTableModel model,
            JLabel statusLabel,
            JButton refreshButton) {

        refreshButton.setEnabled(false);
        statusLabel.setText("Загрузка данных...");

        SwingWorker<List<Map<String, Object>>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Map<String, Object>> doInBackground() throws Exception {
                return apiClient.getList(endpoint);
            }

            @Override
            protected void done() {
                try {
                    List<Map<String, Object>> rows = get();
                    model.setRowCount(0);

                    for (Map<String, Object> row : rows) {
                        Object[] values = new Object[fields.length];
                        for (int i = 0; i < fields.length; i++) {
                            values[i] = formatValue(row.get(fields[i]), fields[i]);
                        }
                        model.addRow(values);
                    }
                    statusLabel.setText("Записей: " + rows.size());
                } catch (Exception e) {
                    statusLabel.setText("Ошибка загрузки данных");
                    showError(e);
                } finally {
                    refreshButton.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void refreshAllTables() {
        for (TableView view : tableViews) {
            refreshTable(view.endpoint(), view.fields(), view.model(),
                    view.statusLabel(), view.refreshButton());
        }
    }

    private Object formatValue(Object value, String field) {
        if (value == null) return "";

        if (value instanceof Number number) {
            double n = number.doubleValue();
            if ("price".equals(field)) {
                return String.format(Locale.US, "%.2f", n);
            }
            if (n == Math.rint(n)) {
                return String.valueOf((long) n);
            }
        }

        if (value instanceof Boolean bool) {
            return bool ? "Да" : "Нет";
        }

        return value;
    }

    private void showMasterDialog(
            JTable table, DefaultTableModel model, String endpoint, boolean edit) {

        int row = getSelectedRow(table);
        if (edit && row == -1) {
            showMessage("Выберите мастера.");
            return;
        }

        long id = -1;
        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();

        if (edit) {
            id = Long.parseLong(model.getValueAt(row, 0).toString());
            nameField.setText(model.getValueAt(row, 1).toString());
            phoneField.setText(model.getValueAt(row, 2).toString());
        }

        JPanel form = createForm(
                new String[]{"ФИО мастера:", "Телефон:"},
                new JTextField[]{nameField, phoneField});

        int result = JOptionPane.showConfirmDialog(this, form,
                edit ? "Изменение мастера" : "Добавление мастера",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) return;
        if (nameField.getText().trim().isEmpty()) {
            showMessage("Введите ФИО мастера.");
            return;
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("fullName", nameField.getText().trim());
        data.put("phone", phoneField.getText().trim());
        long masterId = id;

        performAction(() -> {
            if (edit) apiClient.put(endpoint + "/" + masterId, data);
            else apiClient.post(endpoint, data);
            return null;
        }, "Данные мастера сохранены.");
    }

    private void showServiceDialog(
            JTable table, DefaultTableModel model, String endpoint, boolean edit) {

        int row = getSelectedRow(table);
        if (edit && row == -1) {
            showMessage("Выберите услугу.");
            return;
        }

        long id = -1;
        JTextField nameField = new JTextField();
        JTextField descriptionField = new JTextField();
        JTextField durationField = new JTextField();
        JTextField priceField = new JTextField();

        if (edit) {
            id = Long.parseLong(model.getValueAt(row, 0).toString());
            nameField.setText(model.getValueAt(row, 1).toString());
            descriptionField.setText(model.getValueAt(row, 2).toString());
            durationField.setText(model.getValueAt(row, 3).toString());
            priceField.setText(model.getValueAt(row, 4).toString());
        }

        JPanel form = createForm(
                new String[]{"Название:", "Описание:", "Продолжительность (мин.):", "Цена:"},
                new JTextField[]{nameField, descriptionField, durationField, priceField});

        int result = JOptionPane.showConfirmDialog(this, form,
                edit ? "Изменение услуги" : "Добавление услуги",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) return;

        try {
            if (nameField.getText().trim().isEmpty()) {
                showMessage("Введите название услуги.");
                return;
            }

            int duration = Integer.parseInt(durationField.getText().trim());
            BigDecimal price = new BigDecimal(priceField.getText().trim().replace(',', '.'));

            if (duration <= 0 || price.signum() < 0) {
                showMessage("Продолжительность должна быть положительной, цена — неотрицательной.");
                return;
            }

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("name", nameField.getText().trim());
            data.put("description", descriptionField.getText().trim());
            data.put("durationMinutes", duration);
            data.put("price", price);

            long serviceId = id;
            performAction(() -> {
                if (edit) apiClient.put(endpoint + "/" + serviceId, data);
                else apiClient.post(endpoint, data);
                return null;
            }, "Данные услуги сохранены.");

        } catch (NumberFormatException e) {
            showMessage("Введите корректные числовые значения.");
        }
    }

    private void showTimeSlotDialog(
            JTable table, DefaultTableModel model, String endpoint, boolean edit) {

        int row = getSelectedRow(table);
        if (edit && row == -1) {
            showMessage("Выберите временное окно.");
            return;
        }

        if (edit && "Нет".equalsIgnoreCase(model.getValueAt(row, 5).toString())) {
            showMessage("Нельзя изменять уже занятое окно.");
            return;
        }

        long slotId = edit
                ? Long.parseLong(model.getValueAt(row, 0).toString())
                : -1;

        SwingWorker<List<Map<String, Object>>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Map<String, Object>> doInBackground() throws Exception {
                return apiClient.getList("/api/masters");
            }

            @Override
            protected void done() {
                try {
                    List<Map<String, Object>> masters = get();
                    if (masters.isEmpty()) {
                        showMessage("Нет действующих мастеров.");
                        return;
                    }
                    showTimeSlotForm(model, endpoint, edit, slotId, row, masters);
                } catch (Exception e) {
                    showError(e);
                }
            }
        };
        worker.execute();
    }

    private void showTimeSlotForm(
            DefaultTableModel model,
            String endpoint,
            boolean edit,
            long slotId,
            int row,
            List<Map<String, Object>> masters) {

        JComboBox<MasterOption> masterBox = new JComboBox<>();
        for (Map<String, Object> master : masters) {
            long id = ((Number) master.get("id")).longValue();
            String name = master.get("full_name").toString();
            masterBox.addItem(new MasterOption(id, name));
        }
        DarkTheme.styleComboBox(masterBox);

        LocalDateTime defaultStart = LocalDateTime.now().plusDays(1)
                .withHour(10).withMinute(0).withSecond(0).withNano(0);

        JTextField startField = new JTextField(defaultStart.toString());
        JTextField endField = new JTextField(defaultStart.plusHours(1).toString());
        DarkTheme.styleTextField(startField);
        DarkTheme.styleTextField(endField);

        if (edit) {
            long currentMasterId = Long.parseLong(model.getValueAt(row, 1).toString());
            for (int i = 0; i < masterBox.getItemCount(); i++) {
                if (masterBox.getItemAt(i).id() == currentMasterId) {
                    masterBox.setSelectedIndex(i);
                    break;
                }
            }
            startField.setText(normalizeDateTime(model.getValueAt(row, 3).toString()));
            endField.setText(normalizeDateTime(model.getValueAt(row, 4).toString()));
        }

        JPanel form = createForm(
                new String[]{"Мастер:", "Начало:", "Окончание:"},
                new JTextField[]{new JTextField(), startField, endField});
        form.remove(1);
        form.add(masterBox, 1);

        JPanel container = new JPanel(new BorderLayout(5, 10));
        container.setBackground(DarkTheme.SURFACE);
        container.setBorder(new EmptyBorder(8, 8, 8, 8));
        container.add(form, BorderLayout.CENTER);

        JLabel hint = new JLabel("Формат: ГГГГ-ММ-ДДTЧЧ:ММ:СС");
        hint.setForeground(DarkTheme.MUTED);
        container.add(hint, BorderLayout.SOUTH);

        int result = JOptionPane.showConfirmDialog(this, container,
                edit ? "Изменение свободного окна" : "Добавление свободного окна",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) return;

        try {
            MasterOption selected = (MasterOption) masterBox.getSelectedItem();
            if (selected == null) {
                showMessage("Выберите мастера.");
                return;
            }

            LocalDateTime startsAt = LocalDateTime.parse(startField.getText().trim());
            LocalDateTime endsAt = LocalDateTime.parse(endField.getText().trim());

            if (!endsAt.isAfter(startsAt)) {
                showMessage("Окончание должно быть позже начала.");
                return;
            }

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("masterId", selected.id());
            data.put("startsAt", startsAt.toString());
            data.put("endsAt", endsAt.toString());

            performAction(() -> {
                if (edit) apiClient.put(endpoint + "/" + slotId, data);
                else apiClient.post(endpoint, data);
                return null;
            }, edit ? "Временное окно изменено." : "Временное окно добавлено.");

        } catch (Exception e) {
            showMessage("Проверьте дату и время. Пример: 2026-12-05T10:00:00");
        }
    }

    private void deleteSelectedSlot(
            JTable table, DefaultTableModel model, String endpoint) {

        int row = getSelectedRow(table);
        if (row == -1) {
            showMessage("Выберите временное окно.");
            return;
        }

        if ("Нет".equalsIgnoreCase(model.getValueAt(row, 5).toString())) {
            showMessage("Это окно занято. Сначала отмените запись клиента.");
            return;
        }

        long id = Long.parseLong(model.getValueAt(row, 0).toString());
        int result = JOptionPane.showConfirmDialog(this,
                "Удалить выбранное свободное окно?",
                "Подтверждение", JOptionPane.YES_NO_OPTION);

        if (result != JOptionPane.YES_OPTION) return;

        performAction(() -> {
            apiClient.delete(endpoint + "/" + id);
            return null;
        }, "Временное окно удалено.");
    }

    private void bookSelectedSlot(JTable table, DefaultTableModel model) {
        int row = getSelectedRow(table);
        if (row == -1) {
            showMessage("Сначала выберите свободное время.");
            return;
        }

        long slotId = Long.parseLong(model.getValueAt(row, 0).toString());
        String masterName = model.getValueAt(row, 1).toString();
        String startsAt = model.getValueAt(row, 2).toString();
        String endsAt = model.getValueAt(row, 3).toString();

        loadServicesAndSlotsForBooking(slotId, masterName, startsAt, endsAt);
    }

    private void loadServicesAndSlotsForBooking(
            long slotId, String masterName, String startsAt, String endsAt) {

        SwingWorker<List<Map<String, Object>>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Map<String, Object>> doInBackground() throws Exception {
                return apiClient.getList("/api/services");
            }

            @Override
            protected void done() {
                try {
                    List<Map<String, Object>> services = get();
                    if (services.isEmpty()) {
                        showMessage("Нет доступных услуг.");
                        return;
                    }
                    showBookingDialog(services, slotId, masterName, startsAt, endsAt);
                } catch (Exception e) {
                    showError(e);
                }
            }
        };
        worker.execute();
    }

    private void showBookingDialog(
            List<Map<String, Object>> services,
            long slotId,
            String masterName,
            String startsAt,
            String endsAt) {

        JComboBox<ServiceOption> serviceBox = new JComboBox<>();
        for (Map<String, Object> service : services) {
            long id = ((Number) service.get("id")).longValue();
            String name = service.get("name").toString();
            int duration = ((Number) service.get("duration_minutes")).intValue();
            String price = service.get("price").toString();
            serviceBox.addItem(new ServiceOption(id, name, duration, price));
        }
        DarkTheme.styleComboBox(serviceBox);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 12));
        form.setBackground(DarkTheme.SURFACE);
        addDialogLabel(form, "Мастер:");
        addDialogValue(form, masterName);
        addDialogLabel(form, "Начало:");
        addDialogValue(form, startsAt);
        addDialogLabel(form, "Окончание:");
        addDialogValue(form, endsAt);
        addDialogLabel(form, "Услуга:");
        form.add(serviceBox);

        int result = JOptionPane.showConfirmDialog(this, form,
                "Запись на услугу", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        ServiceOption selected = (ServiceOption) serviceBox.getSelectedItem();
        if (selected == null) return;

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("slotId", slotId);
        data.put("serviceId", selected.id());

        performAction(() -> {
            apiClient.post("/api/appointments", data);
            return null;
        }, "Вы успешно записались на услугу!");
    }

    private void rescheduleSelectedAppointment(JTable table, DefaultTableModel model) {
        int row = getSelectedRow(table);
        if (row == -1) {
            showMessage("Выберите запись.");
            return;
        }

        long appointmentId = Long.parseLong(model.getValueAt(row, 0).toString());
        loadRescheduleOptions(appointmentId);
    }

    private void loadRescheduleOptions(long appointmentId) {
        SwingWorker<RescheduleData, Void> worker = new SwingWorker<>() {
            @Override
            protected RescheduleData doInBackground() throws Exception {
                List<Map<String, Object>> slots = apiClient.getList("/api/time-slots/available");
                List<Map<String, Object>> services = apiClient.getList("/api/services");
                return new RescheduleData(slots, services);
            }

            @Override
            protected void done() {
                try {
                    RescheduleData data = get();
                    if (data.slots().isEmpty()) {
                        showMessage("Нет доступных окон для переноса.");
                        return;
                    }
                    if (data.services().isEmpty()) {
                        showMessage("Нет доступных услуг.");
                        return;
                    }
                    showRescheduleDialog(appointmentId, data.slots(), data.services());
                } catch (Exception e) {
                    showError(e);
                }
            }
        };
        worker.execute();
    }

    private void showRescheduleDialog(
            long appointmentId,
            List<Map<String, Object>> slots,
            List<Map<String, Object>> services) {

        JComboBox<SlotOption> slotBox = new JComboBox<>();
        for (Map<String, Object> slot : slots) {
            long id = ((Number) slot.get("id")).longValue();
            String label = slot.get("master_name") + " | "
                    + slot.get("starts_at") + " — " + slot.get("ends_at");
            slotBox.addItem(new SlotOption(id, label));
        }
        DarkTheme.styleComboBox(slotBox);

        JComboBox<ServiceOption> serviceBox = new JComboBox<>();
        for (Map<String, Object> service : services) {
            serviceBox.addItem(new ServiceOption(
                    ((Number) service.get("id")).longValue(),
                    service.get("name").toString(),
                    ((Number) service.get("duration_minutes")).intValue(),
                    service.get("price").toString()
            ));
        }
        DarkTheme.styleComboBox(serviceBox);

        JPanel form = new JPanel(new GridLayout(2, 2, 10, 12));
        form.setBackground(DarkTheme.SURFACE);
        addDialogLabel(form, "Новое время:");
        form.add(slotBox);
        addDialogLabel(form, "Услуга:");
        form.add(serviceBox);

        int result = JOptionPane.showConfirmDialog(this, form,
                "Перенос записи", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        SlotOption selectedSlot = (SlotOption) slotBox.getSelectedItem();
        ServiceOption selectedService = (ServiceOption) serviceBox.getSelectedItem();
        if (selectedSlot == null || selectedService == null) return;

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("slotId", selectedSlot.id());
        request.put("serviceId", selectedService.id());

        performAction(() -> {
            apiClient.put("/api/appointments/" + appointmentId, request);
            return null;
        }, "Запись успешно перенесена.");
    }

    private void cancelSelectedAppointment(JTable table, DefaultTableModel model) {
        int row = getSelectedRow(table);
        if (row == -1) {
            showMessage("Выберите запись.");
            return;
        }

        long appointmentId = Long.parseLong(model.getValueAt(row, 0).toString());
        int result = JOptionPane.showConfirmDialog(this,
                "Отменить выбранную запись?",
                "Подтверждение отмены", JOptionPane.YES_NO_OPTION);
        if (result != JOptionPane.YES_OPTION) return;

        performAction(() -> {
            apiClient.delete("/api/appointments/" + appointmentId);
            return null;
        }, "Запись отменена. Временное окно снова свободно.");
    }

    private void deactivateSelected(
            JTable table, DefaultTableModel model, String endpoint) {

        int row = getSelectedRow(table);
        if (row == -1) {
            showMessage("Сначала выберите строку.");
            return;
        }

        long id = Long.parseLong(model.getValueAt(row, 0).toString());
        String name = model.getValueAt(row, 1).toString();

        int result = JOptionPane.showConfirmDialog(this,
                "Деактивировать: " + name + "?",
                "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (result != JOptionPane.YES_OPTION) return;

        performAction(() -> {
            apiClient.delete(endpoint + "/" + id);
            return null;
        }, "Объект деактивирован.");
    }

    private JPanel createForm(String[] labels, JTextField[] fields) {
        JPanel panel = new JPanel(new GridLayout(labels.length, 2, 10, 12));
        panel.setBackground(DarkTheme.SURFACE);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i]);
            DarkTheme.styleLabel(label);
            DarkTheme.styleTextField(fields[i]);
            panel.add(label);
            panel.add(fields[i]);
        }
        return panel;
    }

    private void addDialogLabel(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        DarkTheme.styleLabel(label);
        panel.add(label);
    }

    private void addDialogValue(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setForeground(DarkTheme.TEXT);
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        panel.add(label);
    }

    private void performAction(Callable<Void> action, String successMessage) {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                return action.call();
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(DashboardFrame.this,
                            successMessage, "Успешно", JOptionPane.INFORMATION_MESSAGE);
                    refreshAllTables();
                } catch (Exception e) {
                    showError(e);
                }
            }
        };
        worker.execute();
    }

    private int getSelectedRow(JTable table) {
        int row = table.getSelectedRow();
        return row == -1 ? -1 : table.convertRowIndexToModel(row);
    }

    private String normalizeDateTime(String value) {
        String normalized = value.trim().replace(' ', 'T');
        try {
            return LocalDateTime.parse(normalized).toString();
        } catch (Exception ignored) {
            try {
                return OffsetDateTime.parse(normalized).toLocalDateTime().toString();
            } catch (Exception ignoredAgain) {
                return normalized;
            }
        }
    }

    private JButton createButton(String text) {
        DarkTheme.ButtonStyle style;

        if (text.contains("Деактивировать") || text.contains("Удалить")
                || text.contains("Отменить")) {
            style = DarkTheme.ButtonStyle.DANGER;
        } else if (text.contains("Добавить") || text.contains("Записаться")) {
            style = DarkTheme.ButtonStyle.PRIMARY;
        } else if (text.contains("Выйти")) {
            style = DarkTheme.ButtonStyle.GHOST;
        } else {
            style = DarkTheme.ButtonStyle.SECONDARY;
        }

        return new DarkTheme.RoundedButton(text, style);
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Информация", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(Exception e) {
        Throwable error = e;
        if (e instanceof ExecutionException && e.getCause() != null) {
            error = e.getCause();
        }
        String message = error.getMessage();
        if (message == null) message = "Неизвестная ошибка.";
        JOptionPane.showMessageDialog(this, message,
                "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    private record MasterOption(long id, String name) {
        @Override
        public String toString() { return name; }
    }

    private record ServiceOption(long id, String name, int duration, String price) {
        @Override
        public String toString() {
            return name + " — " + price + " ₽, " + duration + " мин.";
        }
    }

    private record SlotOption(long id, String label) {
        @Override
        public String toString() { return label; }
    }

    private record RescheduleData(
            List<Map<String, Object>> slots,
            List<Map<String, Object>> services) {}

    private record TableView(
            String endpoint,
            String[] fields,
            DefaultTableModel model,
            JLabel statusLabel,
            JButton refreshButton) {}
}
