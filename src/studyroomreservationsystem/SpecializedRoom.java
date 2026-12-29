
package studyroomreservationsystem;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author User
 */
public class SpecializedRoom extends StudyRoom{
    private List<SpecializedEquipment> equipmentList;
    
    //Constructor
    public SpecializedRoom(){
        super();
        this.roomType = "Specialized Study Room";
        this.equipmentList = new ArrayList<>();
    }
    
    public SpecializedRoom(String roomID, int capacity, String facilities){
        super(roomID, "Specialized Study Room", capacity, facilities);
        this.equipmentList = new ArrayList<>();
    }
    
    //Getter
    public List<SpecializedEquipment> getEquipmentList(){
        return equipmentList;
    }
    //Setter
    public void setEquipmentList(List<SpecializedEquipment> equipmentList){
        this.equipmentList = equipmentList;
    }
    
    //Methods
    public void addEquipment(SpecializedEquipment equipment){
        if (equipment != null){
           equipmentList.add(equipment);
        }
    }
    
    public boolean removeEquipment(String equipmentID){
        for(int i = 0; i < equipmentList.size(); i++){
            if(equipmentList.get(i).getEquipmentID().equalsIgnoreCase(equipmentID)){
                equipmentList.remove(i);
                return true;
            }
        }
        return false;
    }   
    public List<SpecializedEquipment> getAvailableEquipment(){
        List<SpecializedEquipment> available = new ArrayList<>();
        for(SpecializedEquipment eq: equipmentList){
            if(eq.isAvailable()){
                available.add(eq);
            }
        }
        return available;
     }
    
    @Override
    public String getRoomDetails(){
        StringBuilder eqText = new StringBuilder();
        if(equipmentList.isEmpty()){
            eqText.append("None");
        }else{
            for(int i = 0; i < equipmentList.size(); i++){
                eqText.append(equipmentList.get(i).getEquipmentDetails());
                if(i< equipmentList.size() - 1){
                    eqText.append(",");
                }
            }
        }
        return super.getRoomDetails() + "\n     Requestable Equipment: " + eqText;
    }
    
}
