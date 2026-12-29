
package studyroomreservationsystem;

import java.time.LocalDate;

/**
 *
 * @author User
 */
public class Reservation implements Displayable {
    private String reservationID;
    private LocalDate date;
    private String timeSlot;
    private String status;
    private String extraEquipment;
    private Student student;
    private StudyRoom room;
    
    public Reservation(){
        this.extraEquipment = "None";
    }
    
    public Reservation(String reservationID, Student student, StudyRoom room, LocalDate date, String timeSlot, String status){
        this.reservationID = reservationID;
        this.student = student;
        this.room = room;
        this.date = date;
        this.timeSlot = timeSlot;
        this.status = status;
        this.extraEquipment = "None";
    }
    
    //Getters
    public String getReservationID(){
        return reservationID;
    }
    public LocalDate getDate(){
        return date;
    }
    public String getTimeSlot(){
        return timeSlot;
    }
    public String getStatus(){
        return status;
    }
    public String getExtraEquipment(){
        return extraEquipment;
    }
    public Student getStudent(){
        return student;
    }
    public StudyRoom getRoom(){
        return room;
    }
    
    public void setReservationID(String reservationID){
        this.reservationID = reservationID;
    }
    public void setDate(LocalDate date){
        this.date = date;
    }
    public void setTimeSlot(String timeSlot){
        this.timeSlot = timeSlot;
    }
    public void setStatus(String status){
        this.status = status;
    }
    public void setExtraEquipment(String extraEquipment){
        if(extraEquipment == null || extraEquipment.trim().isEmpty()){
            this.extraEquipment = "None";
        }else{
            this.extraEquipment = extraEquipment;
        }
    }
    public void setStudent(Student student){
        this.student = student;
    }
    public void setRoom(StudyRoom room){
        this.room = room;
    }
    
    //Methods
    public void submitApprovalRequest(){
        this.status = "Pending Approval";
    }
    
    public boolean isActive(){
        return "Pending Approval".equalsIgnoreCase(status)
                || "Approved".equalsIgnoreCase(status);
    }
    
    public String getReservationDetails(){
        String displayID = "Rejected Approval".equalsIgnoreCase(status)
                ? "N/A (Rejected)"
                : reservationID;
        
        return "Reservation ID  : " + displayID
                + "\nStudent         : " + student.getName() + " (" + student.getStudentID() + ")"
                + "\nRoom            : " + room.getRoomID() + " - " + room.getRoomType()
                + "\nBase Facilities : " + room.getFacilities()
                + "\nExtra Equipment : " + extraEquipment
                + "\nDate            : " + date
                + "\nTime Slot       : " + timeSlot
                + "\nStatus          : " + status;
    }
    
    @Override
    public String getDisplayDetails() {
        return getReservationDetails();
    }
    
}
