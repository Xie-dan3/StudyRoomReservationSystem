package studyroomreservationsystem;

import java.util.List;

public interface Reportable {
    String REPORT_TITLE = "RESERVATION & ROOM UTILIZATION REPORT";
    void processReportData(List<Reservation> reservations);
    String generateReport(List<Reservation> reservations);
}