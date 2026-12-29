
package studyroomreservationsystem;

/**
 *
 * @author User
 */
public class LabRoom extends StudyRoom {
    private int pcCount;
    private String builtInEquipment;
    //Constructor
    public LabRoom(){
        super();
        this.roomType = "PC Lab";
    }
    
    public LabRoom(String roomID, int capacity, String facilities, int pcCount, String builtInEquipment){
        super(roomID, "PC Lab", capacity, facilities);
        this.pcCount = pcCount;
        this.builtInEquipment = builtInEquipment;
    }
    //Getter
    public int getPcCount(){
        return pcCount;
    }
    public String getBuiltInEquipment(){
        return builtInEquipment;
    }
    public void setPcCount(int pcCount){
        this.pcCount = pcCount;
    }
    
    public void setBuiltInEquipment(String builtInEquipment){
        this.builtInEquipment = builtInEquipment;
    }
    
    //Methods
    @Override
    public String getRoomDetails(){
        return super.getRoomDetails()
                +"\n    Built-in Lab Equipment: " + builtInEquipment
                + " | Desktop PCs: " + pcCount;
    }
    
}
