/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package studyroomreservationsystem;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
/**
 *
 * @author User
 */
public class MakeReservationFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MakeReservationFrame.class.getName());

    /**
     * Creates new form MakeReservationFrame
     */
    private final StudyRoomReservationSystem system;
    private final Student student;
    private final StudentDashboardFrame parentFrame;
    private List<StudyRoom> displayedRooms = new ArrayList<>();

    public MakeReservationFrame() {
        this(new StudyRoomReservationSystem(), null, null);
    }

    public MakeReservationFrame(StudyRoomReservationSystem system, Student student, StudentDashboardFrame parentFrame) {
        this.system = system;
        this.student = student;
        this.parentFrame = parentFrame;
        initComponents();
        setLocationRelativeTo(parentFrame);
        setupDefaults();
    }

    private void setupDefaults() {
        LocalDate defaultDate = LocalDate.now();
        if (system.getAvailableTimeSlotsForDate(defaultDate).isEmpty()) {
            defaultDate = defaultDate.plusDays(1);
        }
        txtDate.setText(defaultDate.toString());
        refreshTimeSlotsForDate();

       
        txtDate.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refreshTimeSlotsForDate(); }
            @Override
            public void removeUpdate(DocumentEvent e) { refreshTimeSlotsForDate(); }
            @Override
            public void changedUpdate(DocumentEvent e) { refreshTimeSlotsForDate(); }
        });

        loadRoomsForSelectedType();
    }

    private void refreshTimeSlotsForDate() {
        if (system == null) {
            return;
        }
        try {
            LocalDate date = LocalDate.parse(txtDate.getText().trim());
            List<String> validSlots = system.getAvailableTimeSlotsForDate(date);
            cmbTimeSlot.removeAllItems();
            for (String slot : validSlots) {
                cmbTimeSlot.addItem(slot);
            }
        } catch (DateTimeParseException ignored) {
            
        }
    }

      private void loadRoomsForSelectedType() {
            if (system == null) {
                return;
            }
            int categoryChoice = cmbRoomType.getSelectedIndex() + 1;
            displayedRooms = system.findRoomsByCategory(categoryChoice);

            cmbRoom.removeAllItems();
            for (StudyRoom r : displayedRooms) {
                String status = r.isAvailable() ? "Available" : "Unavailable";
                cmbRoom.addItem(r.getRoomID() + " | Cap: " + r.getCapacity() + " | " + status);
            }

            refreshEquipmentCheckboxes();
        }

    private void refreshEquipmentCheckboxes() {
        if (system == null) {
            return;
        }
        boolean isSpecialized = (cmbRoomType.getSelectedIndex() == 1);
        SpecializedRoom selectedSR = null;

        int roomIdx = cmbRoom.getSelectedIndex();
        if (isSpecialized && displayedRooms != null && roomIdx >= 0 && roomIdx < displayedRooms.size()) {
            StudyRoom r = displayedRooms.get(roomIdx);
            if (r instanceof SpecializedRoom) {
                selectedSR = (SpecializedRoom) r;
            }
        }

        updateEquipmentCheckbox(chkProjector, "Projector", isSpecialized, selectedSR);
        updateEquipmentCheckbox(chkSmartTV, "Smart TV", isSpecialized, selectedSR);
        updateEquipmentCheckbox(chkPASystem, "PA System", isSpecialized, selectedSR);
    }
    
    private void updateEquipmentCheckbox(JCheckBox chk, String eqName, boolean isSpecialized, SpecializedRoom sr) {
        String code = system.getEquipmentCodeByName(eqName);
        int stock = system.getEquipmentStockByName(eqName);
        String labelPrefix = (code != null) ? (code + " - " + eqName) : eqName;

        if (!isSpecialized || sr == null) {
            chk.setText(labelPrefix + " (" + stock + " left)");
            chk.setEnabled(false);
            chk.setSelected(false);
        } else if (stock <= 0) {
            chk.setText(labelPrefix + " (Out of Stock)");
            chk.setEnabled(false);
            chk.setSelected(false);
        } else {
            chk.setText(labelPrefix + " (" + stock + " left)");
            chk.setEnabled(true);
        }
    }

  

    private void enforceMaxTwo(JCheckBox clicked) {
        int count = (chkProjector.isSelected() ? 1 : 0)
                + (chkSmartTV.isSelected() ? 1 : 0)
                + (chkPASystem.isSelected() ? 1 : 0);
        if (count > 2) {
            clicked.setSelected(false);
            JOptionPane.showMessageDialog(this,
                    "You can only select up to 2 equipment items.",
                    "Equipment Limit", JOptionPane.WARNING_MESSAGE);
        }
    }
   

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblRoomType = new javax.swing.JLabel();
        cmbRoomType = new javax.swing.JComboBox<>();
        lblRoom = new javax.swing.JLabel();
        cmbRoom = new javax.swing.JComboBox<>();
        pnlEquipment = new javax.swing.JPanel();
        chkProjector = new javax.swing.JCheckBox();
        chkPASystem = new javax.swing.JCheckBox();
        chkSmartTV = new javax.swing.JCheckBox();
        lblDate = new javax.swing.JLabel();
        txtDate = new javax.swing.JTextField();
        lblTimeSlot = new javax.swing.JLabel();
        cmbTimeSlot = new javax.swing.JComboBox<>();
        btnCancel = new javax.swing.JButton();
        btnConfirm = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Make Room Reservation");
        setResizable(false);

        pnlHeader.setBackground(new java.awt.Color(0, 102, 102));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("BOOK A STUDY ROOM");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblTitle)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblTitle)
                .addContainerGap(33, Short.MAX_VALUE))
        );

        lblRoomType.setText("Room Type                :");

        cmbRoomType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Basic Study Room", "Specialized Study Room", "PC Lab", " " }));
        cmbRoomType.addActionListener(this::cmbRoomTypeActionPerformed);

        lblRoom.setText("Select Room              :");

        cmbRoom.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbRoom.addActionListener(this::cmbRoomActionPerformed);

        pnlEquipment.setBorder(javax.swing.BorderFactory.createTitledBorder("Specialized Room Equipment (Choose up to 2)"));

        chkProjector.setText("Projector");
        chkProjector.addActionListener(this::chkProjectorActionPerformed);

        chkPASystem.setText("PA System");
        chkPASystem.addActionListener(this::chkPASystemActionPerformed);

        chkSmartTV.setText("Smart TV");
        chkSmartTV.addActionListener(this::chkSmartTVActionPerformed);

        javax.swing.GroupLayout pnlEquipmentLayout = new javax.swing.GroupLayout(pnlEquipment);
        pnlEquipment.setLayout(pnlEquipmentLayout);
        pnlEquipmentLayout.setHorizontalGroup(
            pnlEquipmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEquipmentLayout.createSequentialGroup()
                .addGroup(pnlEquipmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(chkProjector)
                    .addComponent(chkPASystem)
                    .addComponent(chkSmartTV))
                .addGap(0, 173, Short.MAX_VALUE))
        );
        pnlEquipmentLayout.setVerticalGroup(
            pnlEquipmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEquipmentLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(chkProjector)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(chkSmartTV)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(chkPASystem)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lblDate.setText("Date (YYYY-MM-DD) :");

        lblTimeSlot.setText("Time Slot                    :");

        cmbTimeSlot.setEditable(true);
        cmbTimeSlot.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnCancel.setText("Cancel");
        btnCancel.addActionListener(this::btnCancelActionPerformed);

        btnConfirm.setText("Submit Reservation");
        btnConfirm.addActionListener(this::btnConfirmActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(pnlEquipment, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(lblTimeSlot)
                                        .addComponent(lblDate, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(btnCancel)
                                    .addGap(56, 56, 56)))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(cmbTimeSlot, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtDate, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnConfirm))
                            .addGap(8, 8, 8)))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblRoom, javax.swing.GroupLayout.DEFAULT_SIZE, 117, Short.MAX_VALUE)
                            .addComponent(lblRoomType, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbRoom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbRoomType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(189, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblRoomType)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(cmbRoomType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cmbRoom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblRoom))))
                .addGap(15, 15, 15)
                .addComponent(pnlEquipment, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDate)
                    .addComponent(txtDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTimeSlot)
                    .addComponent(cmbTimeSlot, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 50, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancel)
                    .addComponent(btnConfirm))
                .addGap(39, 39, 39))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbRoomTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRoomTypeActionPerformed
        loadRoomsForSelectedType();
    }//GEN-LAST:event_cmbRoomTypeActionPerformed

    private void chkProjectorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkProjectorActionPerformed
        enforceMaxTwo(chkProjector);
    }//GEN-LAST:event_chkProjectorActionPerformed

    private void chkSmartTVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSmartTVActionPerformed
        enforceMaxTwo(chkSmartTV);
    }//GEN-LAST:event_chkSmartTVActionPerformed

    private void chkPASystemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkPASystemActionPerformed
        enforceMaxTwo(chkPASystem);
    }//GEN-LAST:event_chkPASystemActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnConfirmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmActionPerformed
        int roomIdx = cmbRoom.getSelectedIndex();
        if (roomIdx < 0 || displayedRooms.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No room selected.",
                    "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StudyRoom selectedRoom = displayedRooms.get(roomIdx);

        LocalDate date;
        try {
            date = LocalDate.parse(txtDate.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Please use YYYY-MM-DD.",
                    "Invalid Date", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Object slotObj = cmbTimeSlot.getSelectedItem();
        String timeSlot = (slotObj != null) ? slotObj.toString().trim() : "";
        if (timeSlot.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select or enter a time slot.",
                    "Invalid Time Slot", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (date.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this,
                    "You cannot book a past date. Please select today or a future date.",
                    "Invalid Date", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!system.isTimeSlotBookable(date, timeSlot)) {
            JOptionPane.showMessageDialog(this,
                    "That time slot has already started, ended, or is invalid.\n"
                    + "Please choose an upcoming time slot (format HH:mm-HH:mm).",
                    "Invalid Time Slot", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<String> eqList = new ArrayList<>();
        if (chkProjector.isSelected()) eqList.add("Projector");
        if (chkSmartTV.isSelected()) eqList.add("Smart TV");
        if (chkPASystem.isSelected()) eqList.add("PA System");

        Reservation res;
        if (eqList.isEmpty()) {
            res = system.makeReservation(student, selectedRoom.getRoomID(), date, timeSlot);
        } else {
            res = system.makeReservation(student, selectedRoom.getRoomID(), date, timeSlot, String.join(", ", eqList));
        }

        if (res != null) {
            JOptionPane.showMessageDialog(this,
                    "Reservation submitted!\nStatus: Pending Approval\n\n" + res.getDisplayDetails(),
                    "Pending Approval", JOptionPane.INFORMATION_MESSAGE);
            if (parentFrame != null) {
                parentFrame.refreshData();
            }
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Selected room slot is unavailable. Please select another room or time slot.",
                    "Room Unavailable", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnConfirmActionPerformed

    private void cmbRoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRoomActionPerformed
        refreshEquipmentCheckboxes();
    }//GEN-LAST:event_cmbRoomActionPerformed

    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new MakeReservationFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnConfirm;
    private javax.swing.JCheckBox chkPASystem;
    private javax.swing.JCheckBox chkProjector;
    private javax.swing.JCheckBox chkSmartTV;
    private javax.swing.JComboBox<String> cmbRoom;
    private javax.swing.JComboBox<String> cmbRoomType;
    private javax.swing.JComboBox<String> cmbTimeSlot;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblRoom;
    private javax.swing.JLabel lblRoomType;
    private javax.swing.JLabel lblTimeSlot;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlEquipment;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTextField txtDate;
    // End of variables declaration//GEN-END:variables
}
