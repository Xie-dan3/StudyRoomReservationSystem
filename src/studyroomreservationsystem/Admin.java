
package studyroomreservationsystem;

/**
 *
 * @author User
 */
public class Admin extends User {
    private String adminID;
    //Constructor
    public Admin(){
        super();
        this.role = "Admin";
    }
    
    public Admin(String name, String adminID, String email, String username, String password){
        super(name, email, username, password, "Admin");
        this.adminID = adminID;
    }
    //Getters
    public String getAdminID(){
        return adminID;
    }
    //Setters
    public void setAdminID(String adminID){
        this.adminID = adminID;
    }
    
    @Override
    public String getUserID(){
        return adminID;
    }
    
    @Override
    public void displayDashboard(){
        System.out.println("\n=====================================");
        System.out.println("    ADMIN DASHBOARD : Welcome, " + name);
        System.out.println("    Admin ID: " + adminID);
        System.out.println("=====================================");
        System.out.println("1. Approve/Reject Reservations");
        System.out.println("2. Manage Study Rooms");
        System.out.println("3. View System Logs");
        System.out.println("4. Generate Report");
        System.out.println("5. Logout");
        System.out.println("=====================================");
    }
}
