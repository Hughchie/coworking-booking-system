package com.accelerate.coworking.panels;

import com.accelerate.coworking.MainJframe;
import com.accelerate.coworking.manager.ReportsManager;
import com.accelerate.coworking.manager.ReportsManager.ReportData;
import com.accelerate.coworking.manager.ReportsManager.ReportType;
import com.accelerate.coworking.manager.ReportsManager.SummaryData;
import com.accelerate.coworking.ui.AppTheme;
import com.accelerate.coworking.ui.SwingStyles;
import com.github.lgooddatepicker.components.DatePicker;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;

/**
 * Live operational reports for bookings, rooms, clients, and Wi-Fi access.
 */
public class ReportsPanel extends JPanel {

    private static final String RESULTS_EMPTY_CARD = "results-empty";
    private static final String RESULTS_TABLE_CARD = "results-table";

    private final MainJframe mainFrame;
    private final ReportsManager reportsManager = new ReportsManager();

    private final JLabel lblTitle = new JLabel("Reports and Analytics");
    private final JLabel lblSubtitle = new JLabel(
            "Generate operational reports for bookings, rooms, clients, "
            + "and Wi-Fi access."
    );

    private final JComboBox<ReportType> cboReportType =
            new JComboBox<>(ReportType.values());
    private final DatePicker dateStart = new DatePicker();
    private final DatePicker dateEnd = new DatePicker();

    private final JButton btnGenerate = new JButton("Generate Report");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnExport = new JButton("Export CSV");

    private final JLabel[] summaryTitleLabels = {
        new JLabel("TOTAL RECORDS"),
        new JLabel("PENDING"),
        new JLabel("CONFIRMED"),
        new JLabel("CANCELLED")
    };
    private final JLabel[] summaryValueLabels = {
        new JLabel("0"),
        new JLabel("0"),
        new JLabel("0"),
        new JLabel("0")
    };

    private final JLabel lblResultTotal = new JLabel("Total: 0");
    private final DefaultTableModel reportTableModel =
            new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
    private final JTable tblReport = new JTable(reportTableModel);
    private final JScrollPane scrReport = new JScrollPane(tblReport);
    private final CardLayout resultsCardLayout = new CardLayout();
    private final JPanel pnlResultsContent = new JPanel(resultsCardLayout);
    private final JLabel lblResultsEmpty = new JLabel(
            "Select a report type and date range, then generate the report.",
            SwingConstants.CENTER
    );

    private final JLabel lblStatus = new JLabel(
            "Ready. Select a report type and date range."
    );

    private ReportData currentReport;
    private boolean reportGenerated;
    private boolean updatingCriteria;

    public ReportsPanel(MainJframe mainFrame) {
        this.mainFrame = mainFrame;
        initializePanel();
        configureEvents();
        updateSummaryLabels();
        clearReportResults(
                "Select a report type and date range, then generate the report."
        );
        updateControlStates();
    }

    private void initializePanel() {
        setLayout(new BorderLayout(0, AppTheme.SECTION_GAP));
        setBackground(AppTheme.BACKGROUND);
        setBorder(new EmptyBorder(
                AppTheme.OUTER_MARGIN,
                AppTheme.OUTER_MARGIN,
                10,
                AppTheme.OUTER_MARGIN
        ));

        add(createPageHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        configureFields();
        configureButtons();
        configureTable();
    }

    private JPanel createPageHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        SwingStyles.styleTitle(lblTitle);
        SwingStyles.styleSubtitle(lblSubtitle);

        header.add(lblTitle);
        header.add(Box.createVerticalStrut(3));
        header.add(lblSubtitle);
        return header;
    }

    private JPanel createMainContent() {
        JPanel main = new JPanel(new GridBagLayout());
        main.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        gbc.gridy = 0;
        gbc.weighty = 0;
        gbc.insets = new Insets(0, 0, AppTheme.SECTION_GAP / 2, 0);
        main.add(createControlsCard(), gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(
                AppTheme.SECTION_GAP / 2,
                0,
                AppTheme.SECTION_GAP / 2,
                0
        );
        main.add(createSummaryCards(), gbc);

        gbc.gridy = 2;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(AppTheme.SECTION_GAP / 2, 0, 0, 0);
        main.add(createResultsCard(), gbc);

        return main;
    }

    private JPanel createControlsCard() {
        JPanel card = createCard(null);

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(AppTheme.SURFACE);
        body.setBorder(new EmptyBorder(12, 12, 12, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.SOUTHWEST;
        gbc.insets = new Insets(0, 0, 0, 10);

        gbc.gridx = 0;
        gbc.weightx = 0.30;
        body.add(createLabeledControl("Report Type", cboReportType), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.20;
        body.add(createLabeledControl("Start Date", dateStart), gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.20;
        body.add(createLabeledControl("End Date", dateEnd), gbc);

        gbc.gridx = 3;
        gbc.weightx = 1.0;
        body.add(Box.createHorizontalGlue(), gbc);

        gbc.weightx = 0;
        gbc.gridx = 4;
        body.add(btnGenerate, gbc);

        gbc.gridx = 5;
        body.add(btnRefresh, gbc);

        gbc.gridx = 6;
        gbc.insets = new Insets(0, 0, 0, 0);
        body.add(btnExport, gbc);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createLabeledControl(String text, Component component) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);

        JLabel label = new JLabel(text);
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(11f));
        label.setForeground(AppTheme.PRIMARY_DARK);

        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSummaryCards() {
        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setOpaque(false);

        for (int i = 0; i < summaryTitleLabels.length; i++) {
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(AppTheme.SURFACE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppTheme.BORDER),
                    new EmptyBorder(12, 12, 12, 12)
            ));
            card.setPreferredSize(new Dimension(100, 82));

            JLabel title = summaryTitleLabels[i];
            title.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(10f));
            title.setForeground(AppTheme.TEXT_MUTED);
            title.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel value = summaryValueLabels[i];
            value.setFont(AppTheme.TITLE_FONT.deriveFont(Font.BOLD, 22f));
            value.setForeground(AppTheme.PRIMARY_DARK);
            value.setAlignmentX(Component.LEFT_ALIGNMENT);

            card.add(title);
            card.add(Box.createVerticalStrut(5));
            card.add(value);
            row.add(card);
        }

        return row;
    }

    private JPanel createResultsCard() {
        JPanel card = createCardWithRightLabel(
                "Report Results",
                lblResultTotal
        );

        JPanel emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setBackground(AppTheme.SURFACE);
        lblResultsEmpty.setFont(
                AppTheme.BODY_FONT.deriveFont(Font.ITALIC)
        );
        lblResultsEmpty.setForeground(AppTheme.TEXT_MUTED);
        emptyPanel.add(lblResultsEmpty);

        pnlResultsContent.setOpaque(false);
        pnlResultsContent.add(emptyPanel, RESULTS_EMPTY_CARD);
        pnlResultsContent.add(scrReport, RESULTS_TABLE_CARD);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(AppTheme.SURFACE);
        body.setBorder(new EmptyBorder(10, 10, 10, 10));
        body.add(pnlResultsContent, BorderLayout.CENTER);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createStatusBar() {
        JPanel statusPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 4, 0)
        );
        statusPanel.setOpaque(false);
        statusPanel.setBorder(BorderFactory.createMatteBorder(
                1,
                0,
                0,
                0,
                AppTheme.BORDER
        ));

        SwingStyles.styleStatusLabel(lblStatus);
        lblStatus.setIcon(null);
        statusPanel.add(lblStatus);
        return statusPanel;
    }

    private JPanel createCard(String title) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(AppTheme.SURFACE);
        card.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        if (title != null) {
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(AppTheme.BACKGROUND);
            header.setBorder(new EmptyBorder(10, 12, 10, 12));

            JLabel label = new JLabel(title);
            label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(12f));
            label.setForeground(AppTheme.PRIMARY_DARK);
            header.add(label, BorderLayout.WEST);
            card.add(header, BorderLayout.NORTH);
        }
        return card;
    }

    private JPanel createCardWithRightLabel(
            String title,
            JLabel rightLabel
    ) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(AppTheme.SURFACE);
        card.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.TABLE_HEADER);
        header.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel label = new JLabel(title);
        label.setFont(AppTheme.LABEL_BOLD_FONT.deriveFont(12f));
        label.setForeground(AppTheme.PRIMARY_DARK);
        rightLabel.setFont(AppTheme.STATUS_FONT.deriveFont(11f));
        rightLabel.setForeground(AppTheme.TEXT_MUTED);

        header.add(label, BorderLayout.WEST);
        header.add(rightLabel, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);
        return card;
    }

    private void configureFields() {
        SwingStyles.styleInput(cboReportType);
        cboReportType.setSelectedItem(ReportType.BOOKING_SUMMARY);
        cboReportType.setPreferredSize(new Dimension(190, 35));

        dateStart.getSettings().setFormatForDatesCommonEra("dd/MM/uuuu");
        dateEnd.getSettings().setFormatForDatesCommonEra("dd/MM/uuuu");
        styleDatePicker(dateStart, "Choose start date");
        styleDatePicker(dateEnd, "Choose end date");
    }

    private void styleDatePicker(DatePicker picker, String tooltip) {
        picker.setOpaque(false);
        picker.setPreferredSize(new Dimension(145, AppTheme.CONTROL_HEIGHT));
        picker.setMinimumSize(new Dimension(125, AppTheme.CONTROL_HEIGHT));
        picker.getComponentDateTextField().setFont(AppTheme.BODY_FONT);
        picker.getComponentToggleCalendarButton().setFocusable(false);
        picker.getComponentToggleCalendarButton().setToolTipText(tooltip);
    }

    private void configureButtons() {
        SwingStyles.styleAccentButton(btnGenerate);
        SwingStyles.styleSecondaryButton(btnRefresh);
        SwingStyles.stylePrimaryButton(btnExport);

        btnGenerate.setPreferredSize(new Dimension(125, 35));
        btnRefresh.setPreferredSize(new Dimension(90, 35));
        btnExport.setPreferredSize(new Dimension(100, 35));

        btnGenerate.setIcon(null);
        btnRefresh.setIcon(null);
        btnExport.setIcon(null);
    }

    private void configureTable() {
        SwingStyles.styleTable(tblReport, scrReport);
        tblReport.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tblReport.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION
        );
    }

    private void configureEvents() {
        cboReportType.addActionListener(event -> criteriaChanged());
        dateStart.addDateChangeListener(event -> criteriaChanged());
        dateEnd.addDateChangeListener(event -> criteriaChanged());

        btnGenerate.addActionListener(event -> generateReport(true));
        btnRefresh.addActionListener(event -> refreshReport());
        btnExport.addActionListener(event -> exportCsv());
    }

    private void criteriaChanged() {
        if (updatingCriteria) {
            return;
        }

        updateSummaryLabels();
        updateControlStates();

        if (reportGenerated) {
            reportGenerated = false;
            currentReport = null;
            resetSummaryValues();
            clearReportResults(
                    "Report criteria changed. Generate the report again."
            );
            SwingStyles.showStatus(
                    lblStatus,
                    "Report criteria changed. Generate the report again."
            );
        } else {
            showDateRangeStatus();
        }
    }

    private void showDateRangeStatus() {
        LocalDate startDate = dateStart.getDate();
        LocalDate endDate = dateEnd.getDate();

        if (startDate != null
                && endDate != null
                && startDate.isAfter(endDate)) {
            SwingStyles.showError(
                    lblStatus,
                    "Start date cannot be later than end date."
            );
        } else {
            SwingStyles.showStatus(
                    lblStatus,
                    "Ready. Select a report type and date range."
            );
        }
    }

    private void generateReport(boolean showMessage) {
        LocalDate startDate = dateStart.getDate();
        LocalDate endDate = dateEnd.getDate();
        ReportType reportType = selectedReportType();

        if (reportType == null) {
            SwingStyles.showError(lblStatus, "Select a report type.");
            return;
        }
        if (startDate == null || endDate == null) {
            SwingStyles.showError(lblStatus, "Select a complete date range.");
            return;
        }
        if (startDate.isAfter(endDate)) {
            SwingStyles.showError(
                    lblStatus,
                    "Start date cannot be later than end date."
            );
            return;
        }

        setBusy(true);

        try {
            currentReport = reportsManager.generateReport(
                    reportType,
                    startDate,
                    endDate
            );
            reportGenerated = true;
            populateReport(currentReport, reportType);

            int total = currentReport.rows().size();
            if (total == 0) {
                SwingStyles.showStatus(
                        lblStatus,
                        "No records found for the selected report and date range."
                );
            } else if (showMessage) {
                SwingStyles.showSuccess(
                        lblStatus,
                        "Report generated successfully. "
                        + total
                        + " record(s) found."
                );
            } else {
                SwingStyles.showStatus(
                        lblStatus,
                        "Report refreshed. "
                        + total
                        + " record(s) found."
                );
            }
        } catch (SQLException exception) {
            showDatabaseError("Unable to generate the report.", exception);
        } finally {
            setBusy(false);
            updateControlStates();
        }
    }

    private void refreshReport() {
        if (!hasValidCriteria()) {
            SwingStyles.showStatus(
                    lblStatus,
                    "Select a valid date range before refreshing."
            );
            return;
        }
        generateReport(false);
    }

    private void populateReport(
            ReportData report,
            ReportType reportType
    ) {
        reportTableModel.setRowCount(0);
        reportTableModel.setColumnIdentifiers(
                report.columns().toArray(String[]::new)
        );

        for (Object[] row : report.rows()) {
            reportTableModel.addRow(row);
        }

        updateSummaryValues(report.summary());
        lblResultTotal.setText("Total: " + report.rows().size());
        configureDynamicColumns(reportType, report.statusColumn());

        if (report.rows().isEmpty()) {
            lblResultsEmpty.setText(
                    "No records found for the selected report and date range."
            );
            resultsCardLayout.show(
                    pnlResultsContent,
                    RESULTS_EMPTY_CARD
            );
        } else {
            resultsCardLayout.show(
                    pnlResultsContent,
                    RESULTS_TABLE_CARD
            );
        }

        pnlResultsContent.revalidate();
        pnlResultsContent.repaint();
    }

    private void configureDynamicColumns(
            ReportType reportType,
            int statusColumn
    ) {
        int[] widths = switch (reportType) {
            case BOOKING_SUMMARY ->
                new int[]{115, 160, 135, 110, 95, 95, 95, 95};
            case ROOM_UTILIZATION ->
                new int[]{110, 145, 140, 85, 105, 125, 125, 115};
            case CLIENT_ACTIVITY ->
                new int[]{110, 165, 135, 105, 90, 90, 105, 90};
            case WIFI_ACCESS_SUMMARY ->
                new int[]{110, 165, 180, 155, 155, 100, 90};
        };

        TableColumnModel columns = tblReport.getColumnModel();
        for (int i = 0; i < widths.length && i < columns.getColumnCount(); i++) {
            columns.getColumn(i).setPreferredWidth(widths[i]);
        }

        if (statusColumn >= 0 && statusColumn < columns.getColumnCount()) {
            columns.getColumn(statusColumn).setCellRenderer(
                    new StatusBadgeRenderer()
            );
        }

        int[] centerColumns = switch (reportType) {
            case BOOKING_SUMMARY -> new int[]{6};
            case ROOM_UTILIZATION -> new int[]{3, 4, 5, 6, 7};
            case CLIENT_ACTIVITY -> new int[]{3, 4, 5, 6};
            case WIFI_ACCESS_SUMMARY -> new int[]{5};
        };

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        for (int column : centerColumns) {
            if (column >= 0 && column < columns.getColumnCount()) {
                columns.getColumn(column).setCellRenderer(centerRenderer);
            }
        }

        if (statusColumn >= 0 && statusColumn < columns.getColumnCount()) {
            columns.getColumn(statusColumn).setCellRenderer(
                    new StatusBadgeRenderer()
            );
        }
    }

    private void updateSummaryLabels() {
        ReportType reportType = selectedReportType();
        if (reportType == null) {
            reportType = ReportType.BOOKING_SUMMARY;
        }

        String[] labels = switch (reportType) {
            case BOOKING_SUMMARY ->
                new String[]{"TOTAL RECORDS", "PENDING", "CONFIRMED", "CANCELLED"};
            case ROOM_UTILIZATION ->
                new String[]{"TOTAL ROOMS", "TOTAL BOOKINGS", "CONFIRMED", "COMPLETED"};
            case CLIENT_ACTIVITY ->
                new String[]{"TOTAL CLIENTS", "TOTAL BOOKINGS", "CONFIRMED", "CANCELLED"};
            case WIFI_ACCESS_SUMMARY ->
                new String[]{"TOTAL SESSIONS", "ACTIVE", "EXPIRED", "REVOKED"};
        };

        for (int i = 0; i < labels.length; i++) {
            summaryTitleLabels[i].setText(labels[i]);
        }
    }

    private void updateSummaryValues(SummaryData summary) {
        summaryValueLabels[0].setText(String.valueOf(summary.total()));
        summaryValueLabels[1].setText(String.valueOf(summary.second()));
        summaryValueLabels[2].setText(String.valueOf(summary.third()));
        summaryValueLabels[3].setText(String.valueOf(summary.fourth()));
    }

    private void resetSummaryValues() {
        for (JLabel label : summaryValueLabels) {
            label.setText("0");
        }
    }

    private void clearReportResults(String message) {
        reportTableModel.setRowCount(0);
        reportTableModel.setColumnCount(0);
        lblResultTotal.setText("Total: 0");
        lblResultsEmpty.setText(message);
        resultsCardLayout.show(pnlResultsContent, RESULTS_EMPTY_CARD);
        pnlResultsContent.revalidate();
        pnlResultsContent.repaint();
        updateControlStates();
    }

    private void exportCsv() {
        if (currentReport == null || currentReport.rows().isEmpty()) {
            SwingStyles.showStatus(
                    lblStatus,
                    "Generate a report with records before exporting."
            );
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Report as CSV");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "CSV files (*.csv)",
                "csv"
        ));
        chooser.setSelectedFile(new File(defaultExportFileName()));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File target = ensureCsvExtension(chooser.getSelectedFile());
        if (target.exists()) {
            int answer = JOptionPane.showConfirmDialog(
                    this,
                    "The file already exists. Replace it?",
                    "Replace CSV File",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                target.toPath(),
                StandardCharsets.UTF_8
        )) {
            writer.write('\ufeff');
            writeCsvRow(writer, currentReport.columns().toArray());
            for (Object[] row : currentReport.rows()) {
                writeCsvRow(writer, row);
            }

            SwingStyles.showSuccess(
                    lblStatus,
                    "Report exported successfully: " + target.getName()
            );
            JOptionPane.showMessageDialog(
                    this,
                    "Report exported successfully.\n" + target.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to export the CSV file.\n" + exception.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );
            SwingStyles.showError(lblStatus, "Unable to export the report.");
        }
    }

    private void writeCsvRow(BufferedWriter writer, Object[] values)
            throws IOException {

        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                writer.write(',');
            }
            writer.write(csvValue(values[i]));
        }
        writer.newLine();
    }

    private String csvValue(Object value) {
        String text = value == null ? "" : value.toString();
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    private String defaultExportFileName() {
        ReportType reportType = selectedReportType();
        String type = reportType == null
                ? "report"
                : reportType.displayName()
                        .toLowerCase(Locale.ENGLISH)
                        .replace(' ', '_')
                        .replace('-', '_');
        return type
                + "_"
                + dateStart.getDate()
                + "_to_"
                + dateEnd.getDate()
                + ".csv";
    }

    private File ensureCsvExtension(File file) {
        if (file.getName().toLowerCase(Locale.ENGLISH).endsWith(".csv")) {
            return file;
        }
        return new File(file.getParentFile(), file.getName() + ".csv");
    }

    private void setBusy(boolean busy) {
        cboReportType.setEnabled(!busy);
        dateStart.setEnabled(!busy);
        dateEnd.setEnabled(!busy);
        btnGenerate.setEnabled(!busy && hasValidCriteria());
        btnRefresh.setEnabled(!busy);
        btnExport.setEnabled(
                !busy
                && currentReport != null
                && !currentReport.rows().isEmpty()
        );
    }

    private void updateControlStates() {
        btnGenerate.setEnabled(hasValidCriteria());
        btnExport.setEnabled(
                currentReport != null
                && !currentReport.rows().isEmpty()
        );
        btnRefresh.setEnabled(true);
    }

    private boolean hasValidCriteria() {
        LocalDate startDate = dateStart.getDate();
        LocalDate endDate = dateEnd.getDate();
        return selectedReportType() != null
                && startDate != null
                && endDate != null
                && !startDate.isAfter(endDate);
    }

    private ReportType selectedReportType() {
        Object selected = cboReportType.getSelectedItem();
        return selected instanceof ReportType reportType ? reportType : null;
    }

    private void showDatabaseError(String message, SQLException exception) {
        exception.printStackTrace();
        JOptionPane.showMessageDialog(
                this,
                message + "\n" + exception.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
        SwingStyles.showError(lblStatus, message);
    }

    /** Called by MainJframe whenever the Reports card becomes visible. */
    public void refreshData() {
        if (reportGenerated && hasValidCriteria()) {
            generateReport(false);
        } else {
            updateSummaryLabels();
            updateControlStates();
        }
    }

    private static final class StatusBadgeRenderer
            extends JPanel implements TableCellRenderer {

        private final JLabel badge = new JLabel("", SwingConstants.CENTER);

        private StatusBadgeRenderer() {
            super(new FlowLayout(FlowLayout.CENTER, 0, 5));
            setOpaque(true);
            badge.setOpaque(true);
            badge.setFont(AppTheme.BODY_FONT.deriveFont(Font.BOLD, 10f));
            badge.setBorder(new EmptyBorder(3, 8, 3, 8));
            add(badge);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
        ) {
            String status = value == null ? "" : value.toString();
            badge.setText(status);
            setBackground(isSelected
                    ? table.getSelectionBackground()
                    : table.getBackground());

            switch (status) {
                case "Pending" -> {
                    badge.setBackground(AppTheme.PENDING_BG);
                    badge.setForeground(AppTheme.PENDING_FG);
                }
                case "Confirmed", "Active", "Available" -> {
                    badge.setBackground(AppTheme.CONFIRMED_BG);
                    badge.setForeground(AppTheme.CONFIRMED_FG);
                }
                case "Cancelled", "Revoked" -> {
                    badge.setBackground(AppTheme.CANCELLED_BG);
                    badge.setForeground(AppTheme.CANCELLED_FG);
                }
                case "Completed", "Expired", "Archived", "Maintenance" -> {
                    badge.setBackground(AppTheme.COMPLETED_BG);
                    badge.setForeground(AppTheme.COMPLETED_FG);
                }
                default -> {
                    badge.setBackground(AppTheme.TABLE_HEADER);
                    badge.setForeground(AppTheme.TEXT_MUTED);
                }
            }
            return this;
        }
    }
}
