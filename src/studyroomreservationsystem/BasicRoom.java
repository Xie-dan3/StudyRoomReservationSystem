
package studyroomreservationsystem;

/**
 *
 * @author User
 */
public class BasicRoom extends StudyRoom{
    //Constructor
    public BasicRoom(){
        super();
        this.roomType = "Basic Study Room";
    }
    
    public BasicRoom(String roomID, int capacity, String facilities){
        super(roomID, "Basic Study Room", capacity, facilities);
    }
    
    @Override
    public String getRoomDetails(){
        return super.getRoomDetails();
    }
    
}
