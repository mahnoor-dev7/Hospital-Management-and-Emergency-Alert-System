import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
public class DataStore {

    public static final String USERS_FILE = "users.txt";
    public static final String PATIENTS_FILE = "patients.txt";
    public static final String NOTES_FILE = "patient_notes.txt";
    public static final String VITALS_FILE = "patient_vitals.txt";
    public static final String MEDS_FILE = "patient_meds.txt";
    public static final String ALERTS_FILE = "alerts.txt";
    public static final String ROOMS_FILE = "rooms.txt";
    public static final String INCIDENTS_FILE = "incidents.txt";
    public static final String VISITOR_FILE = "visitor_log.txt";

    public static final String[] ALERT_TYPES = {
            "Cardiac Arrest", "Medical Emergency", "Fire", "Security Threat",
            "Ambulance Required", "Equipment Failure"
    };

    public static String timestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss"));
    }

    private static String clean(String s) {
        if (s == null) return "";
        return s.replace(",", ";").replace("\n", " ").trim();
    }

    private static String n(String s) { return s == null ? "" : s; }
    public static User createUser(String fullName, String username, String password, String role) {
        switch (role) {
            case "Doctor": return new Doctor(fullName, username, password);
            case "Nurse": return new Nurse(fullName, username, password);
            case "Security": return new SecurityStaff(fullName, username, password);
            case "Receptionist": return new Receptionist(fullName, username, password);
            default: throw new IllegalArgumentException("Unknown role: " + role);
        }
    }

    public static List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(USERS_FILE);
        if (!file.exists()) return users;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 4) continue;
                users.add(createUser(p[0], p[1], p[2], p[3]));
            }
        } catch (IOException ignored) { }
        return users;
    }

    public static List<User> loadUsersByRole(String role) {
        List<User> all = loadUsers();
        List<User> filtered = new ArrayList<>();
        for (User u : all) if (u.getRole().equals(role)) filtered.add(u);
        return filtered;
    }

    public static boolean usernameExists(String username) {
        for (User u : loadUsers()) if (u.getUsername().equals(username)) return true;
        return false;
    }

    public static User findUser(String username, String password) {
        for (User u : loadUsers()) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) return u;
        }
        return null;
    }

    public static void registerUser(String fullName, String username, String password, String role) throws IOException {
        try (FileWriter fw = new FileWriter(USERS_FILE, true)) {
            fw.write(clean(fullName) + "," + clean(username) + "," + clean(password) + "," + clean(role) + "\n");
        }
    }

    public static List<Room> loadRooms() {
        List<Room> rooms = new ArrayList<>();
        File file = new File(ROOMS_FILE);
        if (!file.exists()) {
            for (int i = 101; i <= 112; i++) {
                rooms.add(new Room(String.valueOf(i), false, "", false));
            }
            saveRooms(rooms);
            return rooms;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 4) continue;
                rooms.add(new Room(p[0], Boolean.parseBoolean(p[1]), p[2], Boolean.parseBoolean(p[3])));
            }
        } catch (IOException ignored) { }
        return rooms;
    }

    public static void saveRooms(List<Room> rooms) {
        try (FileWriter fw = new FileWriter(ROOMS_FILE, false)) {
            for (Room r : rooms) {
                fw.write(r.getRoomNumber() + "," + r.isOccupied() + "," + n(r.getPatientId()) + "," + r.isSecured() + "\n");
            }
        } catch (IOException ignored) { }
    }
    public static List<Patient> loadPatients() {
        List<Patient> patients = new ArrayList<>();
        File file = new File(PATIENTS_FILE);
        if (!file.exists()) return patients;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 9) continue;
                Patient patient = new Patient(p[0], p[1], Integer.parseInt(p[2]), p[3], p[4], p[5], p[6], p[7],
                        Boolean.parseBoolean(p[8]));
                patients.add(patient);
            }
        } catch (IOException ignored) { }

        loadNotesInto(patients);
        loadVitalsInto(patients);
        loadMedsInto(patients);
        loadFlagsInto(patients);
        return patients;
    }

    public static void savePatients(List<Patient> patients) {
        try (FileWriter fw = new FileWriter(PATIENTS_FILE, false)) {
            for (Patient p : patients) {
                fw.write(p.getId() + "," + clean(p.getName()) + "," + p.getAge() + "," + clean(p.getComplaint()) + ","
                        + p.getRoom() + "," + n(p.getAssignedDoctor()) + "," + n(p.getAssignedNurse()) + ","
                        + p.getStatus() + "," + p.isDischargeApprovedByDoctor() + "\n");
            }
        } catch (IOException ignored) { }

        try (FileWriter fw = new FileWriter(NOTES_FILE, false)) {
            for (Patient p : patients)
                for (String note : p.getTreatmentNotes())
                    fw.write(p.getId() + "|" + note + "\n");
        } catch (IOException ignored) { }

        try (FileWriter fw = new FileWriter(VITALS_FILE, false)) {
            for (Patient p : patients)
                for (String v : p.getVitalsLog())
                    fw.write(p.getId() + "|" + v + "\n");
        } catch (IOException ignored) { }

        try (FileWriter fw = new FileWriter(MEDS_FILE, false)) {
            for (Patient p : patients)
                for (String m : p.getMedicineLog())
                    fw.write(p.getId() + "|" + m + "\n");
        } catch (IOException ignored) { }

        try (FileWriter fw = new FileWriter("patient_flags.txt", false)) {
            for (Patient p : patients)
                if (p.isFlaggedForDoctor())
                    fw.write(p.getId() + "|" + clean(p.getFlagReason()) + "\n");
        } catch (IOException ignored) { }
    }

    private static void loadNotesInto(List<Patient> patients) {
        File file = new File(NOTES_FILE);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split("\\|", 2);
                if (p.length < 2) continue;
                for (Patient pt : patients) if (pt.getId().equals(p[0])) pt.getTreatmentNotes().add(p[1]);
            }
        } catch (IOException ignored) { }
    }

    private static void loadVitalsInto(List<Patient> patients) {
        File file = new File(VITALS_FILE);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split("\\|", 2);
                if (p.length < 2) continue;
                for (Patient pt : patients) if (pt.getId().equals(p[0])) pt.getVitalsLog().add(p[1]);
            }
        } catch (IOException ignored) { }
    }

    private static void loadMedsInto(List<Patient> patients) {
        File file = new File(MEDS_FILE);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split("\\|", 2);
                if (p.length < 2) continue;
                for (Patient pt : patients) if (pt.getId().equals(p[0])) pt.getMedicineLog().add(p[1]);
            }
        } catch (IOException ignored) { }
    }

    private static void loadFlagsInto(List<Patient> patients) {
        File file = new File("patient_flags.txt");
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split("\\|", 2);
                if (p.length < 2) continue;
                for (Patient pt : patients) if (pt.getId().equals(p[0])) pt.flagForDoctor(p[1]);
            }
        } catch (IOException ignored) { }
    }

    public static String nextPatientId(List<Patient> existing) {
        int max = 0;
        for (Patient p : existing) {
            try { max = Math.max(max, Integer.parseInt(p.getId().replaceAll("[^0-9]", ""))); }
            catch (NumberFormatException ignored) { }
        }
        return "P" + (max + 1);
    }
    public static List<Alert> loadAlerts() {
        List<Alert> alerts = new ArrayList<>();
        File file = new File(ALERTS_FILE);
        if (!file.exists()) return alerts;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 12) continue;
                alerts.add(new Alert(p[0], p[1], p[2], Priority.valueOf(p[3]), AlertStatus.valueOf(p[4]),
                        p[5], p[6], emptyToNull(p[7]), emptyToNull(p[8]), emptyToNull(p[9]), emptyToNull(p[10]),
                        emptyToNull(p[11])));
            }
        } catch (IOException ignored) { }
        return alerts;
    }

    private static String emptyToNull(String s) { return (s == null || s.isEmpty()) ? null : s; }

    public static void saveAlerts(List<Alert> alerts) {
        try (FileWriter fw = new FileWriter(ALERTS_FILE, false)) {
            for (Alert a : alerts) {
                fw.write(a.getId() + "," + a.getType() + "," + a.getRoom() + "," + a.getPriority() + ","
                        + a.getStatus() + "," + a.getTimestamp() + "," + a.getSentBy() + ","
                        + n(a.getAcknowledgedBy()) + "," + n(a.getAcknowledgedAt()) + ","
                        + n(a.getResolvedBy()) + "," + n(a.getResolvedAt()) + "," + n(a.getOnSiteNurse()) + "\n");
            }
        } catch (IOException ignored) { }
    }

    public static String nextAlertId(List<Alert> existing) {
        int max = 0;
        for (Alert a : existing) {
            try { max = Math.max(max, Integer.parseInt(a.getId().replaceAll("[^0-9]", ""))); }
            catch (NumberFormatException ignored) { }
        }
        return "A" + (max + 1);
    }
    public static void appendIncident(String security, String detail) {
        try (FileWriter fw = new FileWriter(INCIDENTS_FILE, true)) {
            fw.write(timestamp() + "," + clean(security) + "," + clean(detail) + "\n");
        } catch (IOException ignored) { }
    }

    public static List<String> loadIncidents() {
        return loadPlainLines(INCIDENTS_FILE);
    }

    public static void appendVisitorLog(String security, String detail) {
        try (FileWriter fw = new FileWriter(VISITOR_FILE, true)) {
            fw.write(timestamp() + "," + clean(security) + "," + clean(detail) + "\n");
        } catch (IOException ignored) { }
    }

    public static List<String> loadVisitorLog() {
        return loadPlainLines(VISITOR_FILE);
    }

    private static List<String> loadPlainLines(String filename) {
        List<String> lines = new ArrayList<>();
        File file = new File(filename);
        if (!file.exists()) return lines;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) if (!line.trim().isEmpty()) lines.add(line);
        } catch (IOException ignored) { }
        return lines;
    }
}
