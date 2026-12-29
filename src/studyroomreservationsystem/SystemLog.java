
package studyroomreservationsystem;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
/**
 *
 * @author User
 */
public class SystemLog implements Displayable {
    private String logID;
    private String logType;
    private String userID;
    private String roomID;
    private String roomType;
    private String action;
    private LocalDate date;
    private LocalTime timestamp;
    
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH.mm.ss");
    //Constructor
    public SystemLog(){
        
    }

    public SystemLog(String logID, String logType, String userID, String roomID, String roomType, String action, LocalDate date, LocalTime timestamp) {
        this.logID = logID;
        this.logType = logType;
        this.userID = userID;
        this.roomID = roomID;
        this.roomType = roomType;
        this.action = action;
        this.date = date;
        this.timestamp = timestamp;
    }
    
    //Getters

    public String getLogID() {
        return logID;
    }

    public String getLogType() {
        return logType;
    }

    public String getUserID() {
        return userID;
    }

    public String getRoomID() {
        return roomID;
    }

    public String getRoomType() {
        return roomType;
    }

    public String getAction() {
        return action;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTimestamp() {
        return timestamp;
    }

    public static DateTimeFormatter getTIME_FORMAT() {
        return TIME_FORMAT;
    }

    //Setters

    public void setLogID(String logID) {
        this.logID = logID;
    }

    public void setLogType(String logType) {
        this.logType = logType;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public void setRoomID(String roomID) {
        this.roomID = roomID;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setTimestamp(LocalTime timestamp) {
        this.timestamp = timestamp;
    }
    
    //Methods
    public void recordActivity(String logType, String userID, String roomID, String roomType, String action, LocalDate date, LocalTime timestamp){
        this.logType = logType;
        this.userID = userID;
        this.roomID = roomID;
        this.roomType = roomType;
        this.action = action;
        this.date = date;
        this.timestamp = timestamp;
    }
    
    public String getLogDetails(){
        String formattedTime = (timestamp != null) ? timestamp.format(TIME_FORMAT) : "N/A";
        return String.format("%-8s | %-12s | %-8s | %-6s | %-22s | %-22s | %-10s | %-8s",
                logID, logType, userID, roomID, roomType, action, date, formattedTime);
    }
    
    @Override
    public String getDisplayDetails() {
        return getLogDetails();
    }
}
