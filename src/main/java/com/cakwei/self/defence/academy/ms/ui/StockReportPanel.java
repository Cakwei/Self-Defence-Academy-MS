package com.cakwei.self.defence.academy.ms.ui;

import com.cakwei.self.defence.academy.ms.StockReport;
import com.cakwei.self.defence.academy.ms.managers.EquipmentManager;
import com.cakwei.self.defence.academy.ms.utils.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.table.DefaultTableModel;
import java.util.Map;

/** View and search summary information on equipment stock levels using {@link StockReport}. */
public class StockReportPanel extends javax.swing.JPanel {

    private static final String[] CATEGORY_COLUMNS = {"Category", "Item Types", "Total Units"};

    private final EquipmentManager manager = new EquipmentManager();
    private DefaultTableModel tableModel;
    private DefaultTableModel categoryModel;

    public StockReportPanel() {
        initComponents();
        setupTables();
        applyTheme();
        showReport("");
    }

    private void setupTables() {
        StockReport empty = new StockReport(manager);
        tableModel = UiUtil.readOnlyModel(empty.getColumnNames());
        stockTable.setModel(tableModel);
        UiUtil.setupTable(stockTable);

        categoryModel = UiUtil.readOnlyModel(CATEGORY_COLUMNS);
        categoryTable.setModel(categoryModel);
        UiUtil.setupTable(categoryTable);
    }

    private void applyTheme() {
        setBackground(DojoTheme.CANVAS_BG);
        headerPanel.setBackground(DojoTheme.CANVAS_BG);
        statsPanel.setBackground(DojoTheme.CANVAS_BG);
        searchPanel.setBackground(DojoTheme.CARD_BG);
        searchPanel.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));

        for (javax.swing.JPanel card : new javax.swing.JPanel[]{statsCard1, statsCard2, statsCard3, statsCard4}) {
            card.setBackground(DojoTheme.CARD_BG);
            card.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));
        }

        jScrollPane1.getViewport().setBackground(DojoTheme.CARD_BG);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(DojoTheme.CARD_BORDER, 1));
        categoryScrollPane.getViewport().setBackground(DojoTheme.CARD_BG);

        DojoTheme.styleTable(stockTable);
        DojoTheme.styleTable(categoryTable);
        stockTable.getColumnModel().getColumn(5).setCellRenderer(new StatusBadgeRenderer());

        DojoTheme.stylePrimaryButton(searchBtn);
        DojoTheme.styleSecondaryButton(showAllBtn);
        DojoTheme.styleSecondaryButton(exportCsvBtn);
        searchField.putClientProperty("JTextField.placeholderText", "Filter by equipment ID, name, or category...");
    }

    private void showReport(String keyword) {
        StockReport report = new StockReport(manager);
        report.setKeywordFilter(keyword);
        report.generate();

        tableModel.setRowCount(0);
        for (Object[] row : report.getTableData()) {
            tableModel.addRow(row);
        }

        categoryModel.setRowCount(0);
        for (Map.Entry<String, int[]> entry : report.getCategorySummary().entrySet()) {
            categoryModel.addRow(new Object[]{entry.getKey(), entry.getValue()[0], entry.getValue()[1]});
        }

        statValueLabel1.setText(String.valueOf(report.getTotalItemTypes()));
        statValueLabel2.setText(String.valueOf(report.getTotalUnits()));
        statValueLabel3.setText(String.valueOf(report.countByStatus(StockReport.LOW_STOCK)));
        statValueLabel4.setText(String.valueOf(report.countByStatus(StockReport.OUT_OF_STOCK)));
        thresholdNoteLabel.setText("Low stock = fewer than " + StockReport.LOW_STOCK_THRESHOLD
                + " units.  |  Generated: " + report.getFormattedGeneratedAt());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        statsPanel = new javax.swing.JPanel();
        statsCard1 = new javax.swing.JPanel();
        statTitleLabel1 = new javax.swing.JLabel();
        statValueLabel1 = new javax.swing.JLabel();
        statSubLabel1 = new javax.swing.JLabel();
        statsCard2 = new javax.swing.JPanel();
        statTitleLabel2 = new javax.swing.JLabel();
        statValueLabel2 = new javax.swing.JLabel();
        statSubLabel2 = new javax.swing.JLabel();
        statsCard3 = new javax.swing.JPanel();
        statTitleLabel3 = new javax.swing.JLabel();
        statValueLabel3 = new javax.swing.JLabel();
        statSubLabel3 = new javax.swing.JLabel();
        statsCard4 = new javax.swing.JPanel();
        statTitleLabel4 = new javax.swing.JLabel();
        statValueLabel4 = new javax.swing.JLabel();
        statSubLabel4 = new javax.swing.JLabel();
        searchPanel = new javax.swing.JPanel();
        searchLabel = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        searchBtn = new javax.swing.JButton();
        showAllBtn = new javax.swing.JButton();
        exportCsvBtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        stockTable = new javax.swing.JTable();
        categoryScrollPane = new javax.swing.JScrollPane();
        categoryTable = new javax.swing.JTable();
        thresholdNoteLabel = new javax.swing.JLabel();

        setBackground(new java.awt.Color(241, 245, 249));

        headerPanel.setBackground(new java.awt.Color(241, 245, 249));

        titleLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 26)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(15, 23, 42));
        titleLabel.setText("Equipment Inventory Stock Report");

        statsPanel.setBackground(new java.awt.Color(241, 245, 249));
        statsPanel.setLayout(new java.awt.GridLayout(1, 4, 12, 0));

        statsCard1.setBackground(new java.awt.Color(255, 255, 255));
        statsCard1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        statTitleLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 10)); // NOI18N
        statTitleLabel1.setForeground(new java.awt.Color(100, 116, 139));
        statTitleLabel1.setText("EQUIPMENT TYPES");

        statValueLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 20)); // NOI18N
        statValueLabel1.setForeground(new java.awt.Color(15, 23, 42));
        statValueLabel1.setText("0");

        statSubLabel1.setFont(new java.awt.Font("Helvetica Neue", 0, 11)); // NOI18N
        statSubLabel1.setForeground(new java.awt.Color(71, 85, 105));
        statSubLabel1.setText("Distinct records");

        javax.swing.GroupLayout statsCard1Layout = new javax.swing.GroupLayout(statsCard1);
        statsCard1.setLayout(statsCard1Layout);
        statsCard1Layout.setHorizontalGroup(
            statsCard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(statsCard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(statTitleLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statValueLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statSubLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        statsCard1Layout.setVerticalGroup(
            statsCard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard1Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(statTitleLabel1)
                .addGap(2, 2, 2)
                .addComponent(statValueLabel1)
                .addGap(2, 2, 2)
                .addComponent(statSubLabel1)
                .addGap(8, 8, 8))
        );

        statsPanel.add(statsCard1);

        statsCard2.setBackground(new java.awt.Color(255, 255, 255));
        statsCard2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        statTitleLabel2.setFont(new java.awt.Font("Helvetica Neue", 1, 10)); // NOI18N
        statTitleLabel2.setForeground(new java.awt.Color(100, 116, 139));
        statTitleLabel2.setText("TOTAL UNITS");

        statValueLabel2.setFont(new java.awt.Font("Helvetica Neue", 1, 20)); // NOI18N
        statValueLabel2.setForeground(new java.awt.Color(15, 23, 42));
        statValueLabel2.setText("0");

        statSubLabel2.setFont(new java.awt.Font("Helvetica Neue", 0, 11)); // NOI18N
        statSubLabel2.setForeground(new java.awt.Color(71, 85, 105));
        statSubLabel2.setText("Combined inventory");

        javax.swing.GroupLayout statsCard2Layout = new javax.swing.GroupLayout(statsCard2);
        statsCard2.setLayout(statsCard2Layout);
        statsCard2Layout.setHorizontalGroup(
            statsCard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard2Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(statsCard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(statTitleLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statValueLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statSubLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        statsCard2Layout.setVerticalGroup(
            statsCard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard2Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(statTitleLabel2)
                .addGap(2, 2, 2)
                .addComponent(statValueLabel2)
                .addGap(2, 2, 2)
                .addComponent(statSubLabel2)
                .addGap(8, 8, 8))
        );

        statsPanel.add(statsCard2);

        statsCard3.setBackground(new java.awt.Color(255, 255, 255));
        statsCard3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        statTitleLabel3.setFont(new java.awt.Font("Helvetica Neue", 1, 10)); // NOI18N
        statTitleLabel3.setForeground(new java.awt.Color(100, 116, 139));
        statTitleLabel3.setText("LOW STOCK");

        statValueLabel3.setFont(new java.awt.Font("Helvetica Neue", 1, 20)); // NOI18N
        statValueLabel3.setForeground(new java.awt.Color(180, 83, 9));
        statValueLabel3.setText("0");

        statSubLabel3.setFont(new java.awt.Font("Helvetica Neue", 0, 11)); // NOI18N
        statSubLabel3.setForeground(new java.awt.Color(71, 85, 105));
        statSubLabel3.setText("Fewer than 5 units");

        javax.swing.GroupLayout statsCard3Layout = new javax.swing.GroupLayout(statsCard3);
        statsCard3.setLayout(statsCard3Layout);
        statsCard3Layout.setHorizontalGroup(
            statsCard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(statsCard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(statTitleLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statValueLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statSubLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        statsCard3Layout.setVerticalGroup(
            statsCard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard3Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(statTitleLabel3)
                .addGap(2, 2, 2)
                .addComponent(statValueLabel3)
                .addGap(2, 2, 2)
                .addComponent(statSubLabel3)
                .addGap(8, 8, 8))
        );

        statsPanel.add(statsCard3);

        statsCard4.setBackground(new java.awt.Color(255, 255, 255));
        statsCard4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        statTitleLabel4.setFont(new java.awt.Font("Helvetica Neue", 1, 10)); // NOI18N
        statTitleLabel4.setForeground(new java.awt.Color(100, 116, 139));
        statTitleLabel4.setText("OUT OF STOCK");

        statValueLabel4.setFont(new java.awt.Font("Helvetica Neue", 1, 20)); // NOI18N
        statValueLabel4.setForeground(new java.awt.Color(185, 28, 28));
        statValueLabel4.setText("0");

        statSubLabel4.setFont(new java.awt.Font("Helvetica Neue", 0, 11)); // NOI18N
        statSubLabel4.setForeground(new java.awt.Color(71, 85, 105));
        statSubLabel4.setText("Zero quantity");

        javax.swing.GroupLayout statsCard4Layout = new javax.swing.GroupLayout(statsCard4);
        statsCard4.setLayout(statsCard4Layout);
        statsCard4Layout.setHorizontalGroup(
            statsCard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(statsCard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(statTitleLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statValueLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(statSubLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        statsCard4Layout.setVerticalGroup(
            statsCard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(statsCard4Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(statTitleLabel4)
                .addGap(2, 2, 2)
                .addComponent(statValueLabel4)
                .addGap(2, 2, 2)
                .addComponent(statSubLabel4)
                .addGap(8, 8, 8))
        );

        statsPanel.add(statsCard4);

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(titleLabel)
                    .addComponent(statsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 868, Short.MAX_VALUE))
                .addContainerGap())
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(statsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        searchPanel.setBackground(new java.awt.Color(255, 255, 255));
        searchPanel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        searchLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        searchLabel.setForeground(new java.awt.Color(71, 85, 105));
        searchLabel.setText("Filter by equipment ID / name / category:");

        searchField.setColumns(20);
        searchField.addActionListener(this::searchFieldActionPerformed);

        searchBtn.setText("Search");
        searchBtn.addActionListener(this::searchBtnActionPerformed);

        showAllBtn.setText("Show All");
        showAllBtn.addActionListener(this::showAllBtnActionPerformed);

        exportCsvBtn.setText("Export CSV");
        exportCsvBtn.addActionListener(this::exportCsvBtnActionPerformed);

        javax.swing.GroupLayout searchPanelLayout = new javax.swing.GroupLayout(searchPanel);
        searchPanel.setLayout(searchPanelLayout);
        searchPanelLayout.setHorizontalGroup(
            searchPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(searchPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(searchLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(searchBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(showAllBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(exportCsvBtn)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        searchPanelLayout.setVerticalGroup(
            searchPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(searchPanelLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(searchPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(searchLabel)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchBtn)
                    .addComponent(showAllBtn)
                    .addComponent(exportCsvBtn))
                .addGap(10, 10, 10))
        );

        stockTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Name", "Category", "Quantity", "Condition", "Stock Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(stockTable);

        categoryScrollPane.setBorder(javax.swing.BorderFactory.createTitledBorder("Units by Category"));

        categoryTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "Category", "Item Types", "Total Units"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        categoryScrollPane.setViewportView(categoryTable);

        thresholdNoteLabel.setFont(new java.awt.Font("Helvetica Neue", 0, 12)); // NOI18N
        thresholdNoteLabel.setForeground(new java.awt.Color(71, 85, 105));
        thresholdNoteLabel.setText("Low stock = fewer than 5 units.");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(searchPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(categoryScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(thresholdNoteLabel)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(searchPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(categoryScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(thresholdNoteLabel)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void searchFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchFieldActionPerformed
        showReport(searchField.getText());
    }//GEN-LAST:event_searchFieldActionPerformed

    private void searchBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBtnActionPerformed
        showReport(searchField.getText());
    }//GEN-LAST:event_searchBtnActionPerformed

    private void showAllBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_showAllBtnActionPerformed
        searchField.setText("");
        showReport("");
    }//GEN-LAST:event_showAllBtnActionPerformed

    private void exportCsvBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportCsvBtnActionPerformed
        com.cakwei.self.defence.academy.ms.utils.CsvExportUtil.exportTableToCsv(this, stockTable, "stock_report.csv");
    }//GEN-LAST:event_exportCsvBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton exportCsvBtn;
    private javax.swing.JScrollPane categoryScrollPane;
    private javax.swing.JTable categoryTable;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton searchBtn;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JPanel searchPanel;
    private javax.swing.JButton showAllBtn;
    private javax.swing.JLabel statSubLabel1;
    private javax.swing.JLabel statSubLabel2;
    private javax.swing.JLabel statSubLabel3;
    private javax.swing.JLabel statSubLabel4;
    private javax.swing.JLabel statTitleLabel1;
    private javax.swing.JLabel statTitleLabel2;
    private javax.swing.JLabel statTitleLabel3;
    private javax.swing.JLabel statTitleLabel4;
    private javax.swing.JLabel statValueLabel1;
    private javax.swing.JLabel statValueLabel2;
    private javax.swing.JLabel statValueLabel3;
    private javax.swing.JLabel statValueLabel4;
    private javax.swing.JPanel statsCard1;
    private javax.swing.JPanel statsCard2;
    private javax.swing.JPanel statsCard3;
    private javax.swing.JPanel statsCard4;
    private javax.swing.JPanel statsPanel;
    private javax.swing.JTable stockTable;
    private javax.swing.JLabel thresholdNoteLabel;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}
