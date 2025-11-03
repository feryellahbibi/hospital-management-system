package com.example.demo.service;

import com.example.demo.entity.Appointment;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.Patient;
import com.example.demo.exception.DoctorNotAvailableException;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {
    
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Rendez-vous non trouvé avec l'ID : " + id));
    }

    public List<Appointment> getAppointmentsByPatient(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new EntityNotFoundException("Patient non trouvé avec l'ID : " + patientId));
        return appointmentRepository.findByPatient(patient);
    }

    public List<Appointment> getAppointmentsByDoctor(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new EntityNotFoundException("Médecin non trouvé avec l'ID : " + doctorId));
        return appointmentRepository.findByDoctor(doctor);
    }

    @Transactional
    public Appointment createAppointment(Appointment appointment) {
        // Vérifier la disponibilité du médecin
        if (!isDoctorAvailable(appointment.getDoctor(), appointment.getAppointmentDateTime())) {
            throw new DoctorNotAvailableException("Le médecin n'est pas disponible à cette heure");
        }
        
        // Vérifier que le patient existe
        patientRepository.findById(appointment.getPatient().getId())
                .orElseThrow(() -> new EntityNotFoundException("Patient non trouvé"));
                
        // Vérifier que le médecin existe
        doctorRepository.findById(appointment.getDoctor().getId())
                .orElseThrow(() -> new EntityNotFoundException("Médecin non trouvé"));
        
        appointment.setStatus("SCHEDULED");
        return appointmentRepository.save(appointment);
    }

    public Appointment updateAppointment(Long id, Appointment appointmentDetails) {
        Appointment appointment = getAppointmentById(id);
        
        if (appointmentDetails.getAppointmentDateTime() != null) {
            if (!isDoctorAvailable(appointment.getDoctor(), appointmentDetails.getAppointmentDateTime())) {
                throw new DoctorNotAvailableException("Le médecin n'est pas disponible à cette heure");
            }
            appointment.setAppointmentDateTime(appointmentDetails.getAppointmentDateTime());
        }
        
        if (appointmentDetails.getStatus() != null) {
            appointment.setStatus(appointmentDetails.getStatus());
        }
        
        if (appointmentDetails.getReason() != null) {
            appointment.setReason(appointmentDetails.getReason());
        }
        
        if (appointmentDetails.getNotes() != null) {
            appointment.setNotes(appointmentDetails.getNotes());
        }
        
        return appointmentRepository.save(appointment);
    }

    public void deleteAppointment(Long id) {
        Appointment appointment = getAppointmentById(id);
        appointmentRepository.delete(appointment);
    }
    
    // Méthode utilitaire pour récupérer un médecin par son ID
    public Doctor getDoctorById(Long doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new EntityNotFoundException("Médecin non trouvé avec l'ID : " + doctorId));
    }

    public boolean isDoctorAvailable(Doctor doctor, LocalDateTime dateTime) {
        // Vérifie si le médecin a déjà un rendez-vous à cette heure
        List<Appointment> existingAppointments = appointmentRepository
                .findByDoctorAndAppointmentDateTimeBetween(
                        doctor,
                        dateTime.minusMinutes(29), // 30 minutes avant
                        dateTime.plusMinutes(29)   // 30 minutes après
                );
        
        return existingAppointments.isEmpty();
    }
}
