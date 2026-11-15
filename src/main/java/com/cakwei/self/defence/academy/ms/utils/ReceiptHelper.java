package com.cakwei.self.defence.academy.ms.utils;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Shared helper for displaying and saving formatted payment receipts.
 */
public final class ReceiptHelper {

    private ReceiptHelper() {
    }

    public static String formatReceipt(String paymentId, String bookingId, String studentName,
                                       String className, String amount, String date,
                                       String method, String status) {
        return String.join(System.lineSeparator(),
                "============================================",
                "       SELF-DEFENCE ACADEMY MS",
                "            PAYMENT RECEIPT",
                "============================================",
                "Receipt / Payment ID : " + safe(paymentId),
                "Booking ID           : " + safe(bookingId),
                "Student              : " + safe(studentName),
                "Class                : " + safe(className),
                "Amount Paid ($)      : " + safe(amount),
                "Payment Date         : " + safe(date),
                "Payment Method       : " + safe(method),
                "Status               : " + safe(status),
                "============================================",
                "       Thank you for training with us!",
                "============================================"
        );
    }

    public static void showReceiptDialog(Component parent, String paymentId, String bookingId,
                                         String studentName, String className, String amount,
                                         String date, String method, String status) {
        String receiptText = formatReceipt(paymentId, bookingId, studentName, className, amount, date, method, status);

        JTextArea area = new JTextArea(receiptText);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setMargin(new Insets(10, 12, 10, 12));

        Object[] options = {"Save Receipt (.txt)", "Close"};
        int choice = JOptionPane.showOptionDialog(
                parent,
                new JScrollPane(area),
                "Payment Receipt - " + safe(paymentId),
                JOptionPane.YES_NO_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[1]
        );

        if (choice == JOptionPane.YES_OPTION) {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Save Payment Receipt");
            chooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
            chooser.setSelectedFile(new File("Receipt_" + safe(paymentId) + ".txt"));
            if (chooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".txt")) {
                    file = new File(file.getAbsolutePath() + ".txt");
                }
                try {
                    Files.writeString(file.toPath(), receiptText + System.lineSeparator(), StandardCharsets.UTF_8);
                    JOptionPane.showMessageDialog(parent,
                            "Receipt saved to:\n" + file.getAbsolutePath(),
                            "Receipt Saved",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(parent,
                            "Failed to save receipt: " + ex.getMessage(),
                            "Save Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private static String safe(String val) {
        return (val == null || val.isBlank()) ? "-" : val.trim();
    }
}
