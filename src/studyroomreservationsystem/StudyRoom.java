
package studyroomreservationsystem;

/**
 *
 * @author User
 */
public abstract class StudyRoom implements Displayable {
    protected String roomID;
    protected String roomType;
    protected int capacity;
    protected String facilities;
    protected boolean isAvailable;
    
    //Constructor
    public StudyRoom(){
        this.isAvailable = true;
    }
    
    public StudyRoom(String roomID, String roomType, int capacity, String facilities){
        this.roomID = roomID;
        this.roomType = roomType;
        this.capacity = capacity;
        this.facilities = facilities;
        this.isAvailable = true;
    }
    
    //Getters
    public String getRoomID(){
        return roomID;
    }
    public String getRoomType(){
        return roomType;
    }
    public int getCapacity(){
        return capacity;
    }
    public String getFacilities(){
        return facilities;
    }
    public boolean isAvailable(){
        return isAvailable;
    }
    
    //Setters
    public void setRoomID(String roomID){
        this.roomID = roomID;
    }
    public void setRoomType(String roomType){
        this.roomType = roomType;
    }
    public void setCapacity(int capacity){
        this.capacity = capacity;
    }
    public void setFacilities(String facilities){
        this.facilities = facilities;
    }
    public void setAvailable(boolean isAvailable){
        this.isAvailable = isAvailable;
    }
    
    //Methods
    public boolean checkAvailability(){
        return isAvailable;
    }
    public String getRoomDetails(){
        return "Room ID: " + roomID
                + " | Type: " + roomType
                + " | Capacity: " + capacity
                + " | Status: " + (isAvailable ?"Available" : "Unavailable")
                + "\n   Base Facilities: " + facilities;
    }
    
    public void updateRoomDetails(String roomType, int capacity, String facilities){
        this.roomType = roomType;
        this.capacity = capacity;
        this.facilities = facilities;
    }
    
    @Override
    public String getDisplayDetails() {
        return getRoomDetails();
    }
}
