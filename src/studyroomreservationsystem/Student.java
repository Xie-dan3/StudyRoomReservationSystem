
package studyroomreservationsystem;

/**
 *
 * @author User
 */
public class Student extends User{
    private String studentID;
    //Constructor
    public Student(){
        super();
        this.role = "Student";
    }
    
    public Student(String name, String studentID, String email, String username, String password){
        super(name, email, username, password, "Student");
        this.studentID = studentID;
    }
    
    //Getters
    public String getStudentID(){
        return studentID;
    }
    
    public void setStudentID(String studentID){
        this.studentID = studentID;
    }
     
    @Override
    public String getUserID(){
        return studentID;
    }
    
    @Override
    public void displayDashboard(){
        System.out.println("\n=====================================");
        System.out.println("    STUDENT DASHBOARD : Welcome, " + name);
        System.out.println("    Student ID: " + studentID);
        System.out.println("=====================================");
        System.out.println("1. View Available Rooms");
        System.out.println("2. Make Room Reservation");
        System.out.println("3. View My Reservations");
        System.out.println("4. Cancel Reservation");
        System.out.println("5. Logout");
        System.out.println("=====================================");
    }
}
