package manager;

import model.*;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileManager {

    public static void savePatient(Patient p) {
        writeToFile("patients.txt", p.getId() + "," + p.getName() + "," + p.getPhone(), true);
    }

    public static void saveDoctor(Doctor d) {
        writeToFile("doctors.txt", d.getId() + "," + d.getName() + "," + d.getSpecialty(), true);
    }

    public static void saveAppointment(Appointment a) {
        writeToFile("appointments.txt", a.getPatient().getId() + "," + a.getDoctor().getId() + "," + a.getDate() + "," + a.getTime(), true);
    }

    public static void updateAllPatients(List<Patient> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("patients.txt", false))) {
            for (Patient p : list) pw.println(p.getId() + "," + p.getName() + "," + p.getPhone());
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void updateAllDoctors(List<Doctor> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("doctors.txt", false))) {
            for (Doctor d : list) pw.println(d.getId() + "," + d.getName() + "," + d.getSpecialty());
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void updateAllAppointments(List<Appointment> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("appointments.txt", false))) {
            for (Appointment a : list) {
                pw.println(a.getPatient().getId() + "," + a.getDoctor().getId() + "," + a.getDate() + "," + a.getTime());
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void writeToFile(String filename, String data, boolean append) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename, append))) {
            pw.println(data);
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static List<Patient> loadPatients() {
        List<Patient> list = new ArrayList<>();
        File file = new File("patients.txt");
        if (!file.exists()) return list;
        try (Scanner s = new Scanner(file)) {
            while (s.hasNextLine()) {
                String line = s.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",");
                if (p.length >= 3) list.add(new Patient(Integer.parseInt(p[0].trim()), p[1], p[2]));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public static List<Doctor> loadDoctors() {
        List<Doctor> list = new ArrayList<>();
        File file = new File("doctors.txt");
        if (!file.exists()) return list;
        try (Scanner s = new Scanner(file)) {
            while (s.hasNextLine()) {
                String line = s.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",");
                if (p.length >= 3) list.add(new Doctor(Integer.parseInt(p[0].trim()), p[1], p[2]));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public static void loadAppointments(AppointmentManager am, List<Patient> pList, List<Doctor> dList) {
        File file = new File("appointments.txt");
        if (!file.exists()) return;
        try (Scanner s = new Scanner(file)) {
            while (s.hasNextLine()) {
                String line = s.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",");
                if (p.length < 4) continue;
                int pid = Integer.parseInt(p[0]);
                int did = Integer.parseInt(p[1]);
                LocalDate date = LocalDate.parse(p[2]);
                LocalTime time = LocalTime.parse(p[3]);
                Patient pat = pList.stream().filter(x -> x.getId() == pid).findFirst().orElse(null);
                Doctor doc = dList.stream().filter(x -> x.getId() == did).findFirst().orElse(null);
                if (pat != null && doc != null) am.addAppointment(new Appointment(pat, doc, date, time));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}