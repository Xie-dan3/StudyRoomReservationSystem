
package studyroomreservationsystem;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
/**
 *
 * @author User
 */
public class StudyRoomReservationSystem {
    
    
    private static final String USERS_FILE = "users.txt";
    private static final String ROOMS_FILE = "rooms.txt";
    private static final String RESERVATIONS_FILE = "reservations.txt";
    private static final String LOGS_FILE = "logs.txt";
    private static final DateTimeFormatter FILE_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    public static final String[] STANDARD_TIME_SLOTS = {"08:00-10:00", "10:00-12:00", "14:00-16:00", "16:00-18:00"};
    
    private List<User> users;
    private List<StudyRoom> rooms;
    private List<Reservation> reservations;
    private List<SystemLog> logs;
    
    private int reservationCounter = 1;
    private int reportCounter = 1;
    private int logCounter = 1;
    
    private static final String EQUIPMENT_FILE = "equipment.txt";

    private Map<String, String> equipmentNames;   
    private Map<String, Integer> equipmentStock;  
    private int equipmentCounter = 1;

    public StudyRoomReservationSystem() {
        this.users = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.reservations = new ArrayList<>();
        this.logs = new ArrayList<>();
        this.equipmentNames = new LinkedHashMap<>();
        this.equipmentStock = new LinkedHashMap<>();
        loadAllData();
    }
    
    private void loadAllData(){
        loadUsers();
        loadRooms();
        loadReservations();
        loadLogs();
        loadEquipment();
        releaseExpiredReservations();
    }
    
    public void saveAllData(){
        saveUsers();
        saveRooms();
        saveReservations();
        saveLogs();
        saveEquipment();
    }
    
    private void loadUsers(){
        File file = new File(USERS_FILE);
        if (!file.exists()){
            System.out.println("Warning: " + USERS_FILE + " not found at " + file.getAbsolutePath());
            return;
        }
        try(BufferedReader br = new BufferedReader(new FileReader(file))){
            String line;
            while((line = br.readLine()) != null){
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                if(parts.length < 6) continue;
                
                String role = parts[0].trim();
                String name = parts[1].trim();
                String id = parts[2].trim();
                String email = parts[3].trim();
                String username = parts[4].trim();
                String password = parts[5].trim();
                
                if("ADMIN".equalsIgnoreCase(role)){
                    users.add(new Admin(name, id, email, username,  password));
                } else if("STUDENT".equalsIgnoreCase(role)){
                    users.add(new Student(name, id, email, username, password));
                }
            }
        } catch(IOException e){
            System.out.println("Error loading " + USERS_FILE + ": " + e.getMessage());
        }
        
        //System.out.println("Loaded users: " + users.size());
        
    }
    
    private void saveUsers(){
        try(PrintWriter pw = new PrintWriter(new FileWriter(USERS_FILE))){
            for (User u : users){
                String roleTag = (u instanceof Admin) ? "ADMIN" : "STUDENT";
                pw.println(roleTag + "|" + u.getName() + "|" + u.getUserID() + "|" + u.getEmail() + "|" + u.getUsername() + "|" + u.getPassword());
            }
        } catch (IOException e){
            System.out.println("Error saving " + USERS_FILE + ": " + e.getMessage());
        }
    }
    
   private void loadRooms(){
       File file = new File(ROOMS_FILE);
       if(!file.exists()){
           System.out.println("Warning: " + ROOMS_FILE + " not found at " + file.getAbsolutePath());
           return;
       }
       try(BufferedReader br = new BufferedReader(new FileReader(file))){
           String line;
           while((line = br.readLine()) != null){
               line = line.trim();
               if(line.isEmpty()) continue;
               String[] parts = line.split("\\|", -1);
               if(parts.length < 5) continue;
               
               String category = parts[0].trim();
               String roomID = parts[1].trim();
               int capacity = Integer.parseInt(parts[2].trim());
               String facilities = parts[3].trim();
               boolean available = Boolean.parseBoolean(parts[4].trim());
               
               StudyRoom room = null;
               if("BASIC".equalsIgnoreCase(category)){
                   room = new BasicRoom(roomID, capacity, facilities);
               }else if("SPECIALIZED".equalsIgnoreCase(category)){
                   SpecializedRoom sr = new SpecializedRoom(roomID, capacity, facilities);
                   if(parts.length >= 6 && !parts[5].trim().isEmpty()){
                       String[] eqItems = parts[5].trim().split(";");
                       for (String eqItem : eqItems){
                           String[] eqParts = eqItem.split(":", -1);
                           if(eqParts.length >= 3){
                               SpecializedEquipment eq = new SpecializedEquipment(eqParts[0].trim(), eqParts[1].trim());
                               eq.setAvailable(Boolean.parseBoolean(eqParts[2].trim()));
                               sr.addEquipment(eq);
                           }
                       }
                   }
                   room = sr;
               }else if("LAB".equalsIgnoreCase(category) && parts.length >= 7){
                   int pcCount = Integer.parseInt(parts[5].trim());
                   String builtIn = parts[6].trim();
                   room = new LabRoom(roomID, capacity, facilities, pcCount,builtIn);
               }
               
               if(room != null){
                   room.setAvailable(available);
                   rooms.add(room);
               }
           }
       }catch(IOException | NumberFormatException e){
           System.out.println("Error loading " + ROOMS_FILE + ": " + e.getMessage());
       }
   }
   
   public void saveRooms(){
       try(PrintWriter pw = new PrintWriter(new FileWriter(ROOMS_FILE))){
           for(StudyRoom r : rooms){
               if(r instanceof SpecializedRoom){
                    SpecializedRoom sr = (SpecializedRoom)r;
                    StringBuilder eqStr = new StringBuilder();
                    List<SpecializedEquipment> list = sr.getEquipmentList();
                    for(int i = 0; i < list.size(); i++){
                        SpecializedEquipment eq = list.get(i);
                        eqStr.append(eq.getEquipmentID()).append(":")
                                .append(eq.getEquipmentName()).append(":")
                                .append(eq.isAvailable());
                            if(i < list.size() - 1){
                                eqStr.append(";");
                            }
                    }
                    pw.println("SPECIALIZED|" + sr.getRoomID() + "|" + sr.getCapacity() + "|" + sr.getFacilities() + "|" + sr.isAvailable() + "|" + eqStr);
                } else if(r instanceof LabRoom){
                    LabRoom lr = (LabRoom) r;
                    pw.println("LAB|" + lr.getRoomID() + "|" + lr.getCapacity() + "|" + lr.getFacilities() + "|" + lr.isAvailable() + "|" + lr.getPcCount() + "|" + lr.getBuiltInEquipment());
                } else{
                    pw.println("BASIC|" + r.getRoomID() + "|" + r.getCapacity() + "|" + r.getFacilities() + "|" + r.isAvailable());
                }
            }            
        } catch(IOException e){
            System.out.println("Error saving " + ROOMS_FILE + ": " + e.getMessage());
        }
   }
  
   private void loadReservations(){
       File file = new File(RESERVATIONS_FILE);
       if(!file.exists()){
           System.out.println("Warning: " + RESERVATIONS_FILE + " not found at " + file.getAbsolutePath());
           return;
       }
       try(BufferedReader br = new BufferedReader(new FileReader(file))){
           String line;
           while((line = br.readLine()) != null){
               line = line.trim();
               if(line.isEmpty()) continue;
               String[] parts = line.split("\\|", -1);
               if(parts.length < 7) continue;
               
               String resID = parts[0].trim();
               String studentID = parts[1].trim();
               String roomID = parts[2].trim();
               LocalDate date = LocalDate.parse(parts[3].trim());
               String timeSlot = parts[4].trim();
               String status = parts[5].trim();
               String extraEq = parts[6].trim();
               
               Student student = findStudentByID(studentID);
               StudyRoom room = findRoomByID(roomID);
               if(student != null && room != null){
                   Reservation res = new Reservation(resID, student, room, date, timeSlot, status);
                   res.setExtraEquipment(extraEq);
                   reservations.add(res);
                   updateCounterFromID(resID, "RES");
               }
           }
       }catch(IOException | DateTimeParseException e){
           System.out.println("Error loading " + RESERVATIONS_FILE + ":" + e.getMessage());
       }
   }
    
   private void saveReservations(){
       try(PrintWriter pw = new PrintWriter(new FileWriter(RESERVATIONS_FILE))){
           for(Reservation r : reservations){
               pw.println(r.getReservationID() + "|" + r.getStudent().getStudentID() + "|" + r.getRoom().getRoomID() + "|" + r.getDate() + "|" + r.getTimeSlot() + "|" + r.getStatus() + "|" + r.getExtraEquipment());
           }
       }catch(IOException e){
           System.out.println("Error saving " + RESERVATIONS_FILE + ": " + e.getMessage());
       }
   }
   
   private void loadLogs(){
       File file = new File(LOGS_FILE);
       if(!file.exists()){
           System.out.println("Warning: " + LOGS_FILE + " not found at " + file.getAbsolutePath());
           return;
       }
       try(BufferedReader br = new BufferedReader(new FileReader(file))){
           String line;
           while((line = br.readLine()) != null){
               line = line.trim();
               if(line.isEmpty()) continue;
               String[] parts = line.split("\\|", -1);
               if(parts.length < 8) continue;
               
               String logID = parts[0].trim();
               String logType = parts[1].trim();
               String userID = parts[2].trim();
               String roomID = parts[3].trim();
               String roomType = parts[4].trim();
               String action = parts[5].trim();
               LocalDate date = LocalDate.parse(parts[6].trim());
               String rawTime = parts[7].trim().replace(".", ":");
               LocalTime time = LocalTime.parse(rawTime, FILE_TIME_FORMAT);
               
               logs.add(new SystemLog(logID, logType, userID, roomID, roomType, action, date, time));
               updateCounterFromID(logID, "LOG");
           }
       }catch(IOException | DateTimeParseException e){
           System.out.println("Error loading " + LOGS_FILE + ": " + e.getMessage());
       }
   }
   
   private void saveLogs(){
       try(PrintWriter pw = new PrintWriter(new FileWriter(LOGS_FILE))){
           for (SystemLog log : logs){
               String timeStr = (log.getTimestamp() != null)
                       ? log.getTimestamp().format(FILE_TIME_FORMAT)
                       : "00:00:00";
               pw.println(log.getLogID() + "|" + log.getLogType() + "|" + log.getUserID() + "|" + log.getRoomID() + "|" + log.getRoomType() + "|" + log.getAction() + "|" + log.getDate() + "|" + timeStr); 
           }
       }catch(IOException e){
           System.out.println("Error saving " + LOGS_FILE + ": " + e.getMessage());
       }
   }
   
    private void loadEquipment() {
        File file = new File(EQUIPMENT_FILE);
        if (!file.exists()) {
            // Default stock if file has not been created yet
            equipmentNames.put("EQ01", "Projector"); equipmentStock.put("EQ01", 2);
            equipmentNames.put("EQ02", "Smart TV");  equipmentStock.put("EQ02", 2);
            equipmentNames.put("EQ03", "PA System"); equipmentStock.put("EQ03", 1);
            equipmentCounter = 4;
            saveEquipment();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 3) continue;

                String code = parts[0].trim();
                String name = parts[1].trim();
                int stock = Integer.parseInt(parts[2].trim());
                equipmentNames.put(code, name);
                equipmentStock.put(code, Math.max(0, stock));
                updateCounterFromID(code, "EQ");
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading " + EQUIPMENT_FILE + ": " + e.getMessage());
        }
    }

    public void saveEquipment() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(EQUIPMENT_FILE))) {
            for (String code : equipmentNames.keySet()) {
                pw.println(code + "|" + equipmentNames.get(code) + "|" + equipmentStock.getOrDefault(code, 0));
            }
        } catch (IOException e) {
            System.out.println("Error saving " + EQUIPMENT_FILE + ": " + e.getMessage());
        }
    }

    public Map<String, String> getEquipmentNames() {
        return equipmentNames;
    }

    public Map<String, Integer> getEquipmentStock() {
        return equipmentStock;
    }


    public String getEquipmentCodeByName(String name) {
        for (Map.Entry<String, String> entry : equipmentNames.entrySet()) {
            if (entry.getValue().equalsIgnoreCase(name.trim())) {
                return entry.getKey();
            }
        }
        return null;
    }

    public int getEquipmentStockByName(String name) {
        String code = getEquipmentCodeByName(name);
        return (code != null) ? equipmentStock.getOrDefault(code, 0) : 0;
    }

    public boolean addEquipmentStock(String code, int qty, String adminID) {
        if (!equipmentNames.containsKey(code) || qty <= 0) return false;
        int newQty = equipmentStock.getOrDefault(code, 0) + qty;
        equipmentStock.put(code, newQty);
        saveEquipment();
        addSystemLog("ROOM", adminID, "N/A", "Specialized Study Room",
                "Added " + qty + "x " + code + " (" + equipmentNames.get(code) + ")");
        return true;
    }

    public boolean removeEquipmentStock(String code, int qty, String adminID) {
        if (!equipmentNames.containsKey(code) || qty <= 0) return false;
        int current = equipmentStock.getOrDefault(code, 0);
        int newQty = Math.max(0, current - qty);
        equipmentStock.put(code, newQty);
        saveEquipment();
        addSystemLog("ROOM", adminID, "N/A", "Specialized Study Room",
                "Removed " + qty + "x " + code + " (" + equipmentNames.get(code) + ")");
        return true;
    }

    public boolean hasSufficientEquipment(String extraEquipment) {
        if (extraEquipment == null || extraEquipment.trim().isEmpty()
                || "None".equalsIgnoreCase(extraEquipment.trim())) {
            return true;
        }
        for (String item : extraEquipment.split(",")) {
            if (getEquipmentStockByName(item.trim()) <= 0) {
                return false;
            }
        }
        return true;
    }

    private void deductEquipment(String extraEquipment) {
        if (extraEquipment == null || extraEquipment.trim().isEmpty()
                || "None".equalsIgnoreCase(extraEquipment.trim())) {
            return;
        }
        for (String item : extraEquipment.split(",")) {
            String code = getEquipmentCodeByName(item.trim());
            if (code != null) {
                int current = equipmentStock.getOrDefault(code, 0);
                equipmentStock.put(code, Math.max(0, current - 1));
            }
        }
        saveEquipment();
    }

    private void restoreEquipment(String extraEquipment) {
        if (extraEquipment == null || extraEquipment.trim().isEmpty()
                || "None".equalsIgnoreCase(extraEquipment.trim())) {
            return;
        }
        for (String item : extraEquipment.split(",")) {
            String code = getEquipmentCodeByName(item.trim());
            if (code != null) {
                int current = equipmentStock.getOrDefault(code, 0);
                equipmentStock.put(code, current + 1);
            }
        }
        saveEquipment();
    }
    
    private void assignRoomEquipment(SpecializedRoom sr, String extraEquipment) {
        clearRoomEquipment(sr);
        if (extraEquipment == null || extraEquipment.trim().isEmpty()
                || "None".equalsIgnoreCase(extraEquipment.trim())) {
            return;
        }
        for (String item : extraEquipment.split(",")) {
            String eqName = item.trim();
            String code = getEquipmentCodeByName(eqName);
            if (code != null && sr.getEquipmentList().size() < 2) {
                sr.addEquipment(new SpecializedEquipment(code, equipmentNames.get(code)));
            }
        }
    }

    private void clearRoomEquipment(SpecializedRoom sr) {
        List<SpecializedEquipment> copy = new ArrayList<>(sr.getEquipmentList());
        for (SpecializedEquipment eq : copy) {
            sr.removeEquipment(eq.getEquipmentID());
        }
    }

    private boolean isReservationTimeUp(Reservation r) {
        LocalDate today = LocalDate.now();
        if (r.getDate().isBefore(today)) {
            return true;
        }
        if (r.getDate().isAfter(today)) {
            return false;
        }
        String slot = r.getTimeSlot();
        if (slot != null && slot.contains("-")) {
            String[] parts = slot.split("-");
            if (parts.length == 2) {
                try {
                    LocalTime endTime = LocalTime.parse(parts[1].trim(), DateTimeFormatter.ofPattern("H:mm"));
                    return !LocalTime.now().isBefore(endTime);
                } catch (DateTimeParseException ignored) {
                }
            }
        }
        return false;
    }
    
        public boolean isTimeSlotBookable(LocalDate date, String timeSlot) {
        if (date == null || timeSlot == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        if (date.isBefore(today)) {
            return false;
        }

        String[] parts = timeSlot.split("-");
        if (parts.length != 2) {
            return false;
        }

        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("H:mm");
            LocalTime startTime = LocalTime.parse(parts[0].trim(), fmt);
            LocalTime endTime = LocalTime.parse(parts[1].trim(), fmt);

            // End time must be after start time
            if (!endTime.isAfter(startTime)) {
                return false;
            }

            // For today, block any slot that has already started (past, ongoing, or about to end)
            if (date.equals(today) && !LocalTime.now().isBefore(startTime)) {
                return false;
            }
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public List<String> getAvailableTimeSlotsForDate(LocalDate date) {
        List<String> validSlots = new ArrayList<>();
        for (String slot : STANDARD_TIME_SLOTS) {
            if (isTimeSlotBookable(date, slot)) {
                validSlots.add(slot);
            }
        }
        return validSlots;
    }

    public void releaseExpiredReservations() {
        boolean changed = false;
        for (Reservation r : reservations) {
            if (r.isActive() && isReservationTimeUp(r)) {
                String newStatus = "Approved".equalsIgnoreCase(r.getStatus()) ? "Completed" : "Expired";
                r.setStatus(newStatus);

                StudyRoom room = r.getRoom();
                if (room instanceof SpecializedRoom) {
                    clearRoomEquipment((SpecializedRoom) room);
                }
                restoreEquipment(r.getExtraEquipment());

                if (!hasActiveReservationForRoom(room.getRoomID())) {
                    room.setAvailable(true);
                }

                addSystemLog("RESERVATION", r.getStudent().getStudentID(),
                        room.getRoomID(), room.getRoomType(),
                        "Reservation " + newStatus + " (Equipment Cleared)");
                changed = true;
            }
        }
        if (changed) {
            saveRooms();
            saveReservations();
            saveEquipment();
        }
    }

   private void updateCounterFromID(String id, String prefix){
       if(id != null && id.toUpperCase().startsWith(prefix)){
           try{
               int num = Integer.parseInt(id.substring(prefix.length()));
               if("RES".equals(prefix) && num >= reservationCounter){
                   reservationCounter = num + 1;
               }else if("LOG".equals(prefix) && num >= logCounter){
                   logCounter = num + 1;
               }else if ("EQ".equals(prefix) && num >= equipmentCounter) {
                    equipmentCounter = num + 1;
               }
           }catch(NumberFormatException ignored){
               
           }
       }
   }
   
   //GETTERS AND SETTERS
   public List<User> getUsers(){
       return users;
   }
   
   public List<StudyRoom> getRooms(){
       return rooms;
   }
   
   public List<Reservation> getReservations(){
       return reservations;
   }
   
   public List<SystemLog> getLogs(){
       return logs;
   }
   
   public void setUsers(List<User> users){
       this.users = users;
   }
   
   public void setRooms(List<StudyRoom> rooms){
       this.rooms = rooms;
   }
   
   public void setReservations(List<Reservation> reservations){
       this.reservations =  reservations;
   }
   
   public void setLogs(List<SystemLog> logs){
       this.logs = logs;
   }
   
   public boolean validateRegistrationDetails(String studentID, String email, String username){
       if(studentID == null || studentID.trim().isEmpty()
               || email == null || !email.contains("@")
               || username == null || username.trim().isEmpty()){
           return false;
       }
       
       for(User u : users){
           if(u.getUsername().equalsIgnoreCase(username) || u.getEmail().equalsIgnoreCase(email)){
               return false;
           }
           if(u instanceof Student && ((Student) u).getStudentID().equalsIgnoreCase(studentID)){
           return false;
           }
       }
       return true;
   }
           
   public boolean registerStudent(String name, String studentID, String email, String username, String password){
       if(!validateRegistrationDetails(studentID, email, username)){
           return false;
       }
       Student student = new Student(name,studentID, email,  username, password);
       users.add(student);
       saveUsers();
       addSystemLog("USER", studentID, "Student Registered");
       return true;
   }        
   
   public User login(String username, String password){
       for(User u : users){
           if(u.verifyCredentials(username, password)){
               addSystemLog("AUTH", u.getUserID(), "User Logged In");
               return u;
           }
       }
       return null;
   }
   
   private Student findStudentByID(String studentID){
       for(User u : users){
           if(u instanceof Student && ((Student) u).getStudentID().equalsIgnoreCase(studentID)){
               return (Student) u;
           }
       }
       return null;
   }
           
   public List<StudyRoom> retrieveAvailableRooms(){
       releaseExpiredReservations();
       List<StudyRoom> available = new ArrayList<>();
       for(StudyRoom r :rooms){
           if(r.checkAvailability()){
               available.add(r);
           }
       }
       return available;
   }
   
   public List<StudyRoom> retrieveAllRooms(){
       releaseExpiredReservations();
       return new ArrayList<>(rooms);
   }
   
   public boolean addStudyRoom(StudyRoom room, String adminID){
       if(room == null) return false;
       for(StudyRoom r : rooms){
           if(r.getRoomID().equalsIgnoreCase(room.getRoomID())){
               return false;
           }
       }
       rooms.add(room);
       saveRooms();
       addSystemLog("ROOM", adminID, room.getRoomID(), room.getRoomType(), "Added Study Room");
       return true;
   }
   
   public boolean updateStudyRoom(String roomID, String roomType, int capacity, String facilities, String adminID){
       for(StudyRoom r : rooms){
           if(r.getRoomID().equalsIgnoreCase(roomID)){
                r.updateRoomDetails(roomType, capacity, facilities);
                saveRooms();
                addSystemLog("ROOM", adminID, r.getRoomID(), r.getRoomType(), "Updated Study Room");
                return true;
           }
       }
       return false;
   }
   
   public boolean removeStudyRoom(String roomID, String adminID){
       if(hasActiveReservationForRoom(roomID)){
           return false;
       }
       for(int i = 0; i < rooms.size(); i++){
           StudyRoom r = rooms.get(i);
           if(r.getRoomID().equalsIgnoreCase(roomID)){
                rooms.remove(i);
                saveRooms();
                addSystemLog("ROOM", adminID, r.getRoomID(), r.getRoomType(), "Removed Study Room");
                return true;
           }
       }
       return false;
   }
   
   public boolean hasActiveReservationForRoom(String roomID){
       for(Reservation r : reservations){
           if(r.getRoom().getRoomID().equalsIgnoreCase(roomID) &&  r.isActive()){
               return true;
           }
       }
       return false;
   }
   
   public boolean verifyRoomAvailability(String roomID, LocalDate date, String timeSlot){
       if (!isTimeSlotBookable(date, timeSlot)) {
            return false;
       }
       StudyRoom targetRoom = findRoomByID(roomID);
       if(targetRoom == null || !targetRoom.checkAvailability()){
           return false;
       }
       for(Reservation res : reservations){
           if(res.getRoom().getRoomID().equalsIgnoreCase(roomID)
                   && res.getDate().equals(date)
                   && res.getTimeSlot().equalsIgnoreCase(timeSlot)
                   &&res.isActive()){
               return false;
           }
       }
       return true;
   }
   
   public StudyRoom findRoomByID(String roomID){
       for(StudyRoom r : rooms){
           if(r.getRoomID().equalsIgnoreCase(roomID)){
               return r;
           }
       }
       return null;
   }
   
   public List<StudyRoom> findRoomsByCategory(int categoryChoice){
       List<StudyRoom> matched = new ArrayList<>();
       for(StudyRoom r : rooms){
           if(categoryChoice == 1 && r instanceof BasicRoom){
               matched.add(r);
           }else if(categoryChoice == 2 && r instanceof SpecializedRoom){
               matched.add(r);
           }else if(categoryChoice == 3 && r instanceof LabRoom){
               matched.add(r);
           }
       }
       return matched;
   }
   
   public Reservation makeReservation(Student student, String roomID, LocalDate date, String timeSlot, String extraEquipment){
       if(!verifyRoomAvailability(roomID, date, timeSlot)){
           return null;
       }
       if (!hasSufficientEquipment(extraEquipment)) {
            return null;
       }
       StudyRoom room = findRoomByID(roomID);
       String resID = String.format("RES%03d", reservationCounter++);
       Reservation reservation = new Reservation(resID, student, room, date, timeSlot, "Pending Approval");
       reservation.setExtraEquipment(extraEquipment);
       submitApprovalRequest(reservation);
       reservations.add(reservation);
       
       room.setAvailable(false);
       
       deductEquipment(extraEquipment);
       if(room instanceof SpecializedRoom) {
            assignRoomEquipment((SpecializedRoom) room, extraEquipment);
       }
       saveRooms();
       saveReservations();
       addSystemLog("RESERVATION", student.getStudentID(), room.getRoomID(), room.getRoomType(), "Created Reservation");
       return reservation;
   }
   
   public Reservation makeReservation(Student student, String roomID, LocalDate date, String timeSlot){
       return makeReservation(student, roomID,  date, timeSlot, "None");
   }
   
   public void submitApprovalRequest(Reservation reservation){
       if(reservation != null){
           reservation.submitApprovalRequest();
       }
   }
   
   public List<Reservation> retrieveStudentReservations(String studentID){
       releaseExpiredReservations();
       List<Reservation> result = new ArrayList<>();
       for(Reservation r : reservations){
           if(r.getStudent().getStudentID().equalsIgnoreCase(studentID)){
               result.add(r);
           }
       }
       return result;
   }
   
   public List<Reservation> getActiveReservations(String studentID){
       List<Reservation> active = new ArrayList<>();
       for(Reservation r : reservations){
           if(r.getStudent().getStudentID().equalsIgnoreCase(studentID) && r.isActive()){
               active.add(r);
           }
       }
       return active;
   }
   
   public boolean cancelReservation(String reservationID){
       for(Reservation r : reservations){
           if(r.getReservationID().equalsIgnoreCase(reservationID) && r.isActive()){
               r.setStatus("Cancelled");
               
               StudyRoom room = r.getRoom();
               if(!hasActiveReservationForRoom(room.getRoomID())){
                   room.setAvailable(true);
               }
               
               restoreEquipment(r.getExtraEquipment());
               if (room instanceof SpecializedRoom) {
                    clearRoomEquipment((SpecializedRoom) room);
               }
               saveRooms();
               saveReservations();
               addSystemLog("RESERVATION", r.getStudent().getStudentID(), room.getRoomID(), room.getRoomType(), "Cancelled Reservation");
               return true;
           }
       }
       return false;
   }
   
   public List<Reservation> getPendingReservation(){
       releaseExpiredReservations();
       List<Reservation> pending = new ArrayList<>();
       for(Reservation r : reservations){
           if("Pending Approval".equalsIgnoreCase(r.getStatus())){
               pending.add(r);
           }
       }
       return pending;
   }
   
   public boolean approveReservation(String reservationID, String adminID){
       for(Reservation r : reservations){
           if(r.getReservationID().equalsIgnoreCase(reservationID)
                   && "Pending Approval".equalsIgnoreCase(r.getStatus())){
               
               for(Reservation other : reservations){
                   if(other != r
                           && "Approved". equalsIgnoreCase(other.getStatus())
                           && other.getRoom().getRoomID().equalsIgnoreCase(r.getRoom().getRoomID())
                           && other.getDate().equals(r.getDate())
                           && other.getTimeSlot().equalsIgnoreCase(r.getTimeSlot())){
                       return false;
                   }
               }
               
               r.setStatus("Approved");
               r.getRoom().setAvailable(false);
               
               saveRooms();
               saveReservations();
               addSystemLog("APPROVAL", adminID, r.getRoom().getRoomID(), r.getRoom().getRoomType(), "Approved " + reservationID);
               return true;
           }
       }
       return false;
   }
   
  public boolean rejectReservation(String reservationID, String adminID){
      for(Reservation r :  reservations){
          if(r.getReservationID().equalsIgnoreCase(reservationID)
                  && "Pending Approval".equalsIgnoreCase(r.getStatus())){
              r.setStatus("Rejected Approval");
              
              StudyRoom room = r.getRoom();
              if(!hasActiveReservationForRoom(room.getRoomID())){
                  room.setAvailable(true);
              }
              
              restoreEquipment(r.getExtraEquipment());
              if (room instanceof SpecializedRoom) {
                    clearRoomEquipment((SpecializedRoom) room);
              }
              saveRooms();
              saveReservations();
              addSystemLog("APPROVAL", adminID, room.getRoomID(), room.getRoomType(), "Rejected " + reservationID);
              return true;
          }
      }
      return false;
  }
  
  public void addSystemLog(String logType, String userID, String roomID, String roomType, String action){
      String logID = String.format("LOG%03d", logCounter++);
      SystemLog log = new SystemLog(logID, logType, userID, roomID, roomType, action, LocalDate.now(), LocalTime.now());
      logs.add(log);
      saveLogs();
  }
  
  public void addSystemLog(String logType, String userID, String action){
      addSystemLog(logType, userID, "N/A", "N/A", action);
  }
  
  public List<SystemLog> retrieveActivityLogs(){
      return new ArrayList<>(logs);
  }
  
  public List<SystemLog> retrieveLogsByType(String logType){
      List<SystemLog> filtered = new ArrayList<>();
      for(SystemLog log : logs){
          if(log.getLogType().equalsIgnoreCase(logType)){
              filtered.add(log);
          }
      }
      return filtered;
  }
  
  public boolean validateDateRange(LocalDate startDate, LocalDate endDate){
      return startDate != null && endDate != null && !endDate.isBefore(startDate);
  }
  
  public Report generateReport(LocalDate startDate, LocalDate endDate){
      if(!validateDateRange(startDate, endDate)){
          return null;
      }
      Reportable reportable = new Report();
      Report report = (Report) reportable;
      report.setReportID(String.format("RPT%03d", reportCounter++));
      report.setStartDate(startDate);
      report.setEndDate(endDate);
      reportable.generateReport(reservations);
      return report;
  }
   
    public static void main(String[] args) {
        StudyRoomReservationSystem system = new StudyRoomReservationSystem();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        while(running){
            System.out.println("\n=========================================");
            System.out.println("    STUDY ROOM RESERVATION SYSTEM (CLI)");
            System.out.println("1. Login");
            System.out.println("2. Register as Student");
            System.out.println("3. Exit");
            System.out.println("=========================================");
            System.out.print("Select option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch(choice){
                case "1":
                    handleLogin(system, scanner);
                    break;
                case "2":
                    handleRegister(system, scanner);
                    break;
                case "3":
                    system.saveAllData();
                    System.out.println("All data saved. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
        scanner.close();
    }
    
    private static void displayItem(Displayable item){
        if(item != null){
            System.out.println(item.getDisplayDetails());
            System.out.println(Displayable.SEPARATOR);
        }
    }
    
    private static void handleLogin(StudyRoomReservationSystem system, Scanner scanner){
        System.out.println("\n-- Login (type '0' as username to go back) ---");
        while(true){
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            if("0".equals(username)){
                return;
            }
            System.out.print("Password: ");
            String password = scanner.nextLine().trim();
            
            User user = system.login(username, password);
            if(user == null){
                System.out.println("Invalid username or password. Please re-enter your credentials."); 
            }else if(user instanceof Student){
                runStudentMenu(system, (Student) user, scanner);
                return;
            }else if(user instanceof Admin){
                runAdminMenu(system, (Admin) user, scanner);
                return;
            }
        }
    }
    
    private static void handleRegister(StudyRoomReservationSystem system, Scanner scanner){
        System.out.println("\n--- Student Registration ---");
        System.out.print("Full Name     : ");
        String name = scanner.nextLine().trim();
        System.out.print("Student ID    : ");
        String studentID = scanner.nextLine().trim();
        System.out.print("Email         : ");
        String email = scanner.nextLine().trim();
        System.out.print("Username      : ");
        String username = scanner.nextLine().trim();
        System.out.print("Password      : ");
        String password = scanner.nextLine().trim();
        
        System.out.print("Confirm Registration? (Y to Register / N to Cancel): ");
        String confirm = scanner.nextLine().trim().toUpperCase();
        if(!"Y".equals(confirm)){
            System.out.println("Registration cancelled. Returning to main menu.");
            return;
        }
        
        if(system.registerStudent(name, studentID, email, username, password)){
            System.out.println("Registration Successful! You can now log in.");
        }else{
            System.out.println("Registration failed. Ensure email is valid and Student ID, email and username are unique.");
        }
    }
    
    private static void runStudentMenu(StudyRoomReservationSystem system, Student student, Scanner scanner){
        boolean loggedIn = true;
        while(loggedIn){
            student.displayDashboard();
            System.out.print("Select option: ");
            String choice = scanner.nextLine().trim();
            
            switch(choice){
                case "1":
                    handleViewAvailableRooms(system);
                    break;
                case "2":
                    handleMakeReservation(system, student, scanner);
                    break;
                case  "3":
                    handleViewStudentReservations(system,  student);
                    break;
                case "4":
                    handleCancelReservation(system, student, scanner);
                    break;
                case "5":
                    System.out.println("Logging out...");
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }
    
    private static void handleViewAvailableRooms(StudyRoomReservationSystem system){
        List<StudyRoom> availableRooms = system.retrieveAvailableRooms();
        System.out.println("\n-- Available Study Rooms (Date: " + LocalDate.now() + ") ---");
        System.out.println("Available Time Slots: " + String.join(" | ", STANDARD_TIME_SLOTS));
        System.out.println(Displayable.SEPARATOR);
        if(availableRooms.isEmpty()){
            System.out.println("No rooms currently available.");
        }else{
            for(StudyRoom r : availableRooms){
                displayItem(r);
            }
        }
    }
    
    private static void handleMakeReservation(StudyRoomReservationSystem system, Student student, Scanner scanner){
        while(true){
            System.out.println("\n---  Make Room Reservation ---");
            System.out.println("Select Room Type:");
            System.out.println("1. Basic Study Room");
            System.out.println("2. Specialized Study Room");
            System.out.println("3. PC Lab");
            System.out.println("0. Cancel /  Back");
            System.out.print("Enter choice: ");
            String typeInput = scanner.nextLine().trim();
            
            if("0".equals(typeInput)){
                return;
            }
            
            int typeChoice;
            try{
                typeChoice = Integer.parseInt(typeInput);
            }catch(NumberFormatException e){
                System.out.println("Invalid choice.");
                continue;
            }
            
            if(typeChoice < 1 || typeChoice > 3){
                System.out.println("Invalid room type.");
                continue;
            }
            
            List<StudyRoom> roomsOfType = system.findRoomsByCategory(typeChoice);
            if(roomsOfType.isEmpty()){
                System.out.println("No rooms found for this room type.");
                continue;
            }
            
            System.out.println("\nRooms in selected category:");
            for(StudyRoom r :roomsOfType){
                displayItem(r);
            }
            
            System.out.print("Enter Room ID to reserve: ");
            String roomID = scanner.nextLine().trim();
            StudyRoom selectedRoom = system.findRoomByID(roomID);
            
            if(selectedRoom == null || !roomsOfType.contains(selectedRoom)){
                System.out.println("Invalid RoomID for the selected room type.");
                continue;
            }
            
            String extraEq = "None";
            if(typeChoice == 2 && selectedRoom instanceof SpecializedRoom){
                SpecializedRoom sr = (SpecializedRoom) selectedRoom;
                List<SpecializedEquipment> availEq = sr.getAvailableEquipment();
                
                List<String> eqOptions = new ArrayList<>();
                if(!availEq.isEmpty()){
                    for(SpecializedEquipment eq : availEq){
                        eqOptions.add(eq.getEquipmentName());
                    }
                }else{
                    eqOptions.add("Projector");
                    eqOptions.add("Smart TV");
                    eqOptions.add("PA System");
                }
                
                while(true){
                    System.out.println("\n--- Specify Specialized Room Needs(Max 2) ---");
                    for(int i = 0; i < eqOptions.size(); i++){
                        System.out.println((i + 1) + ". " + eqOptions.get(i));
                    }
                    System.out.println("0. None");
                    System.out.print("Select up to 2 equipment (e.g., 1 or 1,2 or 0 for None): ");
                    String eqChoice = scanner.nextLine().trim();
                    
                    if("0".equals(eqChoice) || eqChoice.isEmpty()){
                        extraEq = "None";
                        break;
                    }
                    
                    List<String> selectedNames = new ArrayList<>();
                    boolean validInput = true;
                    
                    for(String pick : eqChoice.split(",")){
                        try{
                            int idx = Integer.parseInt(pick.trim());
                            if(idx >= 1 && idx <= eqOptions.size()){
                                String name = eqOptions.get(idx - 1);
                                if(!selectedNames.contains(name)){
                                    selectedNames.add(name);
                                }
                            }else{
                                validInput = false;
                                break;
                            }
                        }catch(NumberFormatException e){
                            validInput = false;
                            break;
                        }
                    }
                    
                    if(!validInput || selectedNames.isEmpty()){
                        System.out.println("Invalid input. Enter 0, one number (e.g., 1), or two numbers (e.g., 1,2).");
                    }else if(selectedNames.size() > 2){
                        System.out.println("You can only choose up to 2 equipment items. Please try again.");
                    }else{
                        extraEq = String.join(", ", selectedNames);
                        break;
                    }
                }
            }
            
            System.out.print("Enter Preferred Date (YYYY-MM-DD): ");
            LocalDate date;
            try{
                date = LocalDate.parse(scanner.nextLine().trim());
            }catch(DateTimeParseException e){
                System.out.println("Invalid date format. Please use YYYY-MM-DD");
                continue;
            }
            
            System.out.println("Standard Time Slots: ");
            for(int i = 0; i < STANDARD_TIME_SLOTS.length; i++){
                System.out.println((i + 1) + ". " +  STANDARD_TIME_SLOTS[i]);
            }
            System.out.print("Select Time Slot (1-" + STANDARD_TIME_SLOTS.length + ") or type custom slot:");
            String slotInput = scanner.nextLine().trim();
            String timeSlot;
            try{
                int slotIdx = Integer.parseInt(slotInput);
                if(slotIdx >= 1 && slotIdx <= STANDARD_TIME_SLOTS.length){
                    timeSlot = STANDARD_TIME_SLOTS[slotIdx - 1];
                }else{
                    timeSlot = slotInput;
                }
            }catch(NumberFormatException e){
                timeSlot = slotInput;
            }
            
            Reservation res;
            if("None".equalsIgnoreCase(extraEq)){
                res = system.makeReservation(student, roomID, date,timeSlot);
            }else{
                res = system.makeReservation(student, roomID, date, timeSlot, extraEq);
            }
            
            if(res != null){
                System.out.println("\nStatus: Pending Approval");
                displayItem(res);
                return;
            }else{
                System.out.println("Selected room slot is unavailable. Please select another room or  time slot.");
            }
        }
    }
    
    private static void handleViewStudentReservations(StudyRoomReservationSystem system, Student student){
        List<Reservation> myRes = system.retrieveStudentReservations(student.getStudentID());
        System.out.println("\n--- My Reservations ---");
        if(myRes.isEmpty()){
            System.out.println("You have no reservations.");
        }else{
            for(Reservation r : myRes){
                if("Rejected Approval".equalsIgnoreCase(r.getStatus())){
                    System.out.println("Reservation Rejected");
                }
                displayItem(r);
            }
        }
    }
    
    private static void handleCancelReservation(StudyRoomReservationSystem system, Student student, Scanner scanner){
        List<Reservation> activeRes = system.getActiveReservations(student.getStudentID());
        if(activeRes.isEmpty()){
            System.out.println("You have no active reservations to cancel.");
            return;
        }
        
        System.out.println("\n--- Active Reservations ---");
        for(Reservation r : activeRes){
            System.out.println(r.getReservationID() + " (" + r.getRoom().getRoomID() + "|" + r.getRoom().getRoomType() + ") " + r.getDate() + "|" + r.getTimeSlot() + "|" + r.getStatus());
        }
        
        System.out.print("Enter Reservation ID to cancel (or press Enter to go back): ");
        String cancelID = scanner.nextLine().trim();
        if(cancelID.isEmpty()) return;
        
        boolean ownsReservation = false;
        for(Reservation r : activeRes){
            if(r.getReservationID().equalsIgnoreCase(cancelID)){
                ownsReservation = true;
                break;
            }
        }
            if(!ownsReservation){
                System.out.println("Reservation ID not found in your active reservations.");
                return;
            }
            
            System.out.print("Confirm cancellation of " + cancelID + "? (Y/N): ");
            String confirm = scanner.nextLine().trim().toUpperCase();
            if(!"Y".equals(confirm)){
                System.out.println("Cancellation aborted.");
                return;
            }
            
            if(system.cancelReservation(cancelID)){
                System.out.println("Reservation cancelled successfully.");
            }else{
                System.out.println("Could not cancel reservation.");
            }
        }
    private static void runAdminMenu(StudyRoomReservationSystem system, Admin admin, Scanner scanner){
        boolean loggedIn= true;
        while(loggedIn){
            admin.displayDashboard();
            System.out.print("Select option: ");
            String choice = scanner.nextLine().trim();
                
            switch(choice){
                case "1":
                    handleApprovals(system, admin, scanner);
                    break;
                case "2":
                    handleManageRooms(system, admin, scanner);
                    break;
                case "3":
                    handleViewLogs(system, scanner);
                    break;
                case "4":
                    handleGenerateReport(system, scanner);
                    break;
                case "5":
                    System.out.println("Logging out...");
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Invalid option.");
                }
            }
        }
    
    private static void handleApprovals(StudyRoomReservationSystem system, Admin admin, Scanner scanner){
        List<Reservation> pending = system.getPendingReservation();
        System.out.println("\n--- Pending Reservations ---");
        if(pending.isEmpty()){
            System.out.println("No pending reservations.");
            return;
        }
        
        for(Reservation r : pending){
            System.out.println(r.getReservationID() + " | Student: " + r.getStudent().getName() + " (" + r.getStudent().getStudentID() + ") | Room: " + r.getRoom().getRoomID() + " | " + r.getDate() + " | " + r.getTimeSlot());
            
        }
        
        System.out.print("\nEnter Reservation ID to review (or press Enter to go back): ");
        String resID = scanner.nextLine().trim();
        if(resID.isEmpty()) return;
        
        Reservation selected = null;
        for(Reservation r : pending){
            if(r.getReservationID().equalsIgnoreCase(resID)){
                selected = r;
                break;
            }
        }
        if(selected == null){
            System.out.println("Pending reservation not found.");
            return;
        }
        
        System.out.println("\n--- Reservation Details ---");
        displayItem(selected);
        System.out.print("Approve (A) or Reject(R)? ");
        String action = scanner.nextLine().trim().toUpperCase();
        
        if("A".equals(action)){
            if(system.approveReservation(resID, admin.getAdminID())){
                System.out.println("Reservation approved successfully.");
            }else{
                System.out.println("Unable to approve reservation (room slot conflict).");
            }
        }else if("R".equals(action)){
            if(system.rejectReservation(resID, admin.getAdminID())){
                System.out.println("Reservation was rejected.");
            }else{
                System.out.println("Reservation not found or not pending.");
            }
        }else{
            System.out.println("Invalid action.");
        }
    }
    
    private static void handleManageRooms(StudyRoomReservationSystem system, Admin admin, Scanner scanner){
        System.out.println("\n--- Manage Study Room ---");
        System.out.println("1. View All Rooms");
        System.out.println("2. Add Study Room");
        System.out.println("3. Update Study Room");
        System.out.println("4. Delete Study Room");
        System.out.println("5. Toggle Room Availability");
        System.out.println("6. Manage Specialized Room Equipment");
        System.out.print("Select option: ");
        String choice = scanner.nextLine().trim();
        
        switch(choice){
            case "1":
                System.out.println("\n--- All Study Rooms ---");
                for(StudyRoom r : system.retrieveAllRooms()){
                    displayItem(r);
                }
                break;
                
            case "2":
                System.out.println("RoomType: 1. Basic Study Room | 2. Specialized Room | 3. PC Lab");
                System.out.print("Choose type: ");
                String typeChoice = scanner.nextLine().trim();
                System.out.print("Room ID: ");
                String id = scanner.nextLine().trim();
                System.out.print("Capacity: ");
                int cap;
                try{
                    cap = Integer.parseInt(scanner.nextLine().trim());
                }catch(NumberFormatException e){
                    System.out.println("Invalid number.");
                    return;
                }
                System.out.print("Base Facilities: ");
                String fac = scanner.nextLine().trim();
                
                StudyRoom newRoom;
                if("1".equals(typeChoice)){
                    newRoom = new BasicRoom(id, cap, fac);
                }else if("2".equals(typeChoice)){
                    newRoom = new SpecializedRoom(id, cap, fac);
                }else if("3".equals(typeChoice)){
                    System.out.print("PC Count: ");
                    int pcCount;
                    try{
                        pcCount = Integer.parseInt(scanner.nextLine().trim());
                    }catch(NumberFormatException e){
                        System.out.println("Invalid PC count.");
                        return;
                    }
                    System.out.print("Built-in Equipment: ");
                    String builtIn = scanner.nextLine().trim();
                    newRoom = new LabRoom(id, cap, fac, pcCount, builtIn);
                }else{
                    System.out.println("Invalid room type.");
                    return;
                }
                
                if(system.addStudyRoom(newRoom, admin.getAdminID())){
                    System.out.println("Room added successfully.");
                }else{
                    System.out.println("Failed to add room (Room ID may already exist).");
                }
                break;
                
            case "3":
                System.out.print("Room ID to update: ");
                String updID = scanner.nextLine().trim();
                System.out.print("New Room Type: ");
                String updType = scanner.nextLine().trim();
                System.out.print("New Capacity: ");
                int updCap;
                try{
                    updCap = Integer.parseInt(scanner.nextLine().trim());
                }catch(NumberFormatException e){
                    System.out.println("Invalid number.");
                    return;
                }
                System.out.print("New Facilities: ");
                String updFac = scanner.nextLine().trim();
                
                if(system.updateStudyRoom(updID, updType, updCap, updFac, admin.getAdminID())){
                    System.out.println("Room updated successfully.");
                }else{
                    System.out.println("Room not found.");
                }
                break;
                
            case "4":
                System.out.print("Room ID to delete: ");
                String remID = scanner.nextLine().trim();
                if(system.findRoomByID(remID) == null){
                    System.out.println("Room not found.");
                    return;
                }
                if(system.hasActiveReservationForRoom(remID)){
                    System.out.println("Cannot delete room " + remID + ": it currently has active reservations.");
                    return;
                }
                System.out.print("Confirm deletion of room " + remID + "? (Y/N): ");
                String confirmDel = scanner.nextLine().trim().toUpperCase();
                if(!"Y".equals(confirmDel)){
                    System.out.println("Deletion cancelled.");
                    return;
                }
                if(system.removeStudyRoom(remID, admin.getAdminID())){
                    System.out.println("Room deleted successfully.");
                }else{
                    System.out.println("Could not delete room.");
                }
                break;
                
            case "5":
                System.out.print("Room ID to toggle availability: ");
                String togID = scanner.nextLine().trim();
                StudyRoom togRoom = system.findRoomByID(togID);
                if(togRoom == null){
                    System.out.println("Room not found.");
                }else{
                    togRoom.setAvailable(!togRoom.isAvailable());
                    system.saveRooms();
                    system.addSystemLog("ROOM", admin.getAdminID(), togRoom.getRoomID(), togRoom.getRoomType(), "Set Available=" + togRoom.isAvailable());
                    System.out.println("Room " + togRoom.getRoomID() + " is now " + (togRoom.isAvailable() ? "Available" : "Unavailable") + ".");
                }
                break;
                
            case "6":
                System.out.print("Enter Specialized Room ID: ");
                String srID = scanner.nextLine().trim();
                StudyRoom srFound = system.findRoomByID(srID);
                if(!(srFound instanceof SpecializedRoom)){
                    System.out.println("Specialized room not found.");
                    return;
                }
                SpecializedRoom sr = (SpecializedRoom) srFound;
                System.out.println("Current Equipment: " + sr.getEquipmentList());
                System.out.println("1. Add Equipment 2. Remove Equipment");
                System.out.print("Choose action: ");
                String eqChoice = scanner.nextLine().trim();
                if("1".equals(eqChoice)){
                    System.out.print("Equipment ID: ");
                    String eqID = scanner.nextLine().trim();
                    System.out.print("Equipment Name: ");
                    String eqName = scanner.nextLine().trim();
                    sr.addEquipment(new SpecializedEquipment(eqID, eqName));
                    system.saveRooms();
                    system.addSystemLog("ROOM", admin.getAdminID(), sr.getRoomID(), sr.getRoomType(), "Added Equipment " + eqID);
                    System.out.println("Equipment added.");
                }else if("2".equals(eqChoice)){
                    System.out.print("Equipment ID to remove: ");
                    String eqRemID = scanner.nextLine().trim();
                    if(sr.removeEquipment(eqRemID)){
                        system.saveRooms();
                        system.addSystemLog("ROOM", admin.getAdminID(), sr.getRoomID(), sr.getRoomType(), "Removed Equipment " + eqRemID);
                        System.out.println("Equipment removed.");
                    }else{
                        System.out.println("Equipment ID not found.");
                    }
                }else{
                    System.out.println("Invalid option.");
                }
                break;
                
            default:
                System.out.println("Invalid option.");
        }
    }
    
    private static void handleViewLogs(StudyRoomReservationSystem system, Scanner scanner){
        System.out.println("\n1. All Logs | 2. Filter by Type(USER, AUTH, ROOM, RESERVATION, APPROVAL)");
        System.out.print("Select option: ");
        String choice = scanner.nextLine().trim();
        
        List<SystemLog> logList;
        if("2".equals(choice)){
            System.out.print("Enter Log Type: ");
            String type = scanner.nextLine().trim();
            logList = system.retrieveLogsByType(type);
        }else{
            logList = system.retrieveActivityLogs();
        }
        
        System.out.println("\nLOG ID    | TYPE      | USER ID   | ROOM  | ROOM TYPE         | ACTION            | DATE      | TIME");
        System.out.println("------------------------------------------------------------------------------------------------------");
        if(logList.isEmpty()){
            System.out.println("No logs found.");
        }else{
            for(Displayable log : logList){
                System.out.println(log.getDisplayDetails());
            }
        }
    }
    
    private static void handleGenerateReport(StudyRoomReservationSystem system, Scanner scanner){
        try{
            System.out.print("Start Date (YYYY-MM-DD): ");
            LocalDate start = LocalDate.parse(scanner.nextLine().trim());
            System.out.print("End Date (YYYY-MM-DD): ");
            LocalDate end = LocalDate.parse(scanner.nextLine().trim());
            
            Displayable report = system.generateReport(start, end);
            if(report == null){
                System.out.println("Invalid date range.  End date cannot be before start date.");
            }else{
                displayItem(report);
            }
        }catch(DateTimeParseException e){
            System.out.println("Invalid date format. Please use YYYY-MM-DD.");
        }
    }
}
