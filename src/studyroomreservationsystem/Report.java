package studyroomreservationsystem;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Report implements Reportable, Displayable {
    private String reportID;
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalReservations;
    private String mostBookedRoomType;
    private String mostPopularTimeSlot;
    private String reportSummary;

    // Constructors
    public Report() {
    }

    public Report(String reportID, LocalDate startDate, LocalDate endDate, int totalReservations, String mostBookedRoomType, String mostPopularTimeSlot, String reportSummary) {
        this.reportID = reportID;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalReservations = totalReservations;
        this.mostBookedRoomType = mostBookedRoomType;
        this.mostPopularTimeSlot = mostPopularTimeSlot;
        this.reportSummary = reportSummary;
    }

    // Getters
    public String getReportID() { return reportID; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public int getTotalReservations() { return totalReservations; }
    public String getMostBookedRoomType() { return mostBookedRoomType; }
    public String getMostPopularTimeSlot() { return mostPopularTimeSlot; }
    public String getReportSummary() { return reportSummary; }

    // Setters
    public void setReportID(String reportID) { this.reportID = reportID; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public void setTotalReservations(int totalReservations) { this.totalReservations = totalReservations; }
    public void setMostBookedRoomType(String mostBookedRoomType) { this.mostBookedRoomType = mostBookedRoomType; }
    public void setMostPopularTimeSlot(String mostPopularTimeSlot) { this.mostPopularTimeSlot = mostPopularTimeSlot; }
    public void setReportSummary(String reportSummary) { this.reportSummary = reportSummary; }

    
    @Override
    public void processReportData(List<Reservation> reservations) {
        this.totalReservations = 0;
        Map<String, Integer> roomTypeCount = new HashMap<>();
        Map<String, Integer> timeSlotCount = new HashMap<>();

        if (reservations != null) {
            for (Reservation r : reservations) {
                if (r.getDate() != null
                        && !r.getDate().isBefore(startDate)
                        && !r.getDate().isAfter(endDate)) {
                    this.totalReservations++;

                    String type = r.getRoom().getRoomType();
                    roomTypeCount.put(type, roomTypeCount.getOrDefault(type, 0) + 1);

                    String slot = r.getTimeSlot();
                    timeSlotCount.put(slot, timeSlotCount.getOrDefault(slot, 0) + 1);
                }
            }
        }

        this.mostBookedRoomType = "N/A";
        int maxRoom = 0;
        for (Map.Entry<String, Integer> entry : roomTypeCount.entrySet()) {
            if (entry.getValue() > maxRoom) {
                maxRoom = entry.getValue();
                this.mostBookedRoomType = entry.getKey();
            }
        }

        this.mostPopularTimeSlot = "N/A";
        int maxSlot = 0;
        for (Map.Entry<String, Integer> entry : timeSlotCount.entrySet()) {
            if (entry.getValue() > maxSlot) {
                maxSlot = entry.getValue();
                this.mostPopularTimeSlot = entry.getKey();
            }
        }
    }

    @Override
    public String generateReport(List<Reservation> reservations) {
        processReportData(reservations);

        this.reportSummary = "\n=================================================="
                + "\n       " + Reportable.REPORT_TITLE
                + "\n=================================================="
                + "\nReport ID               : " + reportID
                + "\nDate Range              : " + startDate + " to " + endDate
                + "\nTotal Reservations      : " + totalReservations
                + "\nMost Reserved Room Type : " + mostBookedRoomType
                + "\nMost Popular Time Slot  : " + mostPopularTimeSlot
                + "\n==================================================";

        return this.reportSummary;
    }

  
    @Override
    public String getDisplayDetails() {
        return (reportSummary != null) ? reportSummary : "No report generated yet.";
    }
}