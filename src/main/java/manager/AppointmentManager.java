package manager;

import model.Appointment;
import model.Doctor;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AppointmentManager {
    private List<Appointment> appointments = new ArrayList<>();

    public boolean isDoctorAvailable(Doctor doctor, LocalDate date, LocalTime time) {
        for (Appointment a : appointments) {
            if (a.getDoctor().getId() == doctor.getId() &&
                    a.getDate().equals(date) &&
                    a.getTime().equals(time)) {
                return false;
            }
        }
        return true;
    }

    public void addAppointment(Appointment a) {
        appointments.add(a);
    }

    public void removeAppointment(Appointment a) {
        appointments.remove(a);
    }

    public void updateAppointment(Appointment oldApp, Appointment newApp) {
        int index = appointments.indexOf(oldApp);
        if (index != -1) {
            appointments.set(index, newApp);
        }
    }

    public List<Appointment> getAppointmentsByDoctor(int doctorId) {
        return appointments.stream()
                .filter(a -> a.getDoctor().getId() == doctorId)
                .collect(Collectors.toList());
    }

    public List<Appointment> getAppointmentsByPatient(int patientId) {
        return appointments.stream()
                .filter(a -> a.getPatient().getId() == patientId)
                .collect(Collectors.toList());
    }

    public List<Appointment> getTodayAppointments() {
        return appointments.stream()
                .filter(a -> a.getDate().equals(LocalDate.now()))
                .collect(Collectors.toList());
    }

    public List<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments);
    }

    public List<Appointment> searchAppointments(String keyword) {
        return appointments.stream()
                .filter(a -> a.getPatient().getName().toLowerCase().contains(keyword.toLowerCase()) ||
                        a.getDoctor().getName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }
}