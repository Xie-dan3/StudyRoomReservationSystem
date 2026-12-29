
package studyroomreservationsystem;

/**
 *
 * @author User
 */
public class SpecializedEquipment {
    private String equipmentID;
    private String equipmentName;
    private boolean isAvailable;
    //Constructor
    public SpecializedEquipment(){
        this.isAvailable = true;
    }
    
    public SpecializedEquipment(String equipmentID, String equipmentName){
        this.equipmentID = equipmentID;
        this.equipmentName = equipmentName;
        this.isAvailable = true;
    }
    //Getters
    public String getEquipmentID(){
        return equipmentID;
    }
    
    public String getEquipmentName(){
        return equipmentName;
    }
    
    public boolean isAvailable(){
        return isAvailable;
    }
    //Setters
    public void setEquipmentID(String equipmentID){
        this.equipmentID = equipmentID;
    }
    public void setEquipmentName(String equipmentName){
        this.equipmentName = equipmentName;
    }
    public void setAvailable(boolean isAvailable){
        this.isAvailable = isAvailable;
    }
    //Methods
    public String getEquipmentDetails(){
        return equipmentName + " [" + equipmentID + "](" + (isAvailable ?"Available" : "In Use") + ")";
    }
    @Override
    public String toString(){
        return getEquipmentDetails();
    }
}
