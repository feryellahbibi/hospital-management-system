package com.example.demo.service;

import com.example.demo.entity.MedicalRecord;
import com.example.demo.entity.Patient;
import com.example.demo.exception.EntityNotFoundException;
import com.example.demo.repository.MedicalRecordRepository;
import com.example.demo.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalRecordService {
    
    private final MedicalRecordRepository medicalRecordRepository;
    private final PatientRepository patientRepository;
    private final DoctorService doctorService;

    public List<MedicalRecord> getAllMedicalRecords() {
        return medicalRecordRepository.findAll();
    }

    public MedicalRecord getMedicalRecordById(Long id) {
        return medicalRecordRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Dossier médical non trouvé avec l'ID : " + id));
    }

    public List<MedicalRecord> getMedicalRecordsByPatient(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new EntityNotFoundException("Patient non trouvé avec l'ID : " + patientId));
        return medicalRecordRepository.findByPatient(patient);
    }

    public MedicalRecord createMedicalRecord(MedicalRecord medicalRecord) {
        // Vérifier que le patient existe
        patientRepository.findById(medicalRecord.getPatient().getId())
                .orElseThrow(() -> new EntityNotFoundException("Patient non trouvé"));
                
        // Vérifier que le médecin existe
        if (medicalRecord.getDoctor() != null && medicalRecord.getDoctor().getId() != null) {
            doctorService.getDoctorById(medicalRecord.getDoctor().getId());
        }
        
        medicalRecord.setRecordDate(LocalDateTime.now());
        medicalRecord.setStatus("ACTIVE");
        
        return medicalRecordRepository.save(medicalRecord);
    }

    public MedicalRecord updateMedicalRecord(Long id, MedicalRecord medicalRecordDetails) {
        MedicalRecord medicalRecord = getMedicalRecordById(id);
        
        if (medicalRecordDetails.getDiagnosis() != null) {
            medicalRecord.setDiagnosis(medicalRecordDetails.getDiagnosis());
        }
        
        if (medicalRecordDetails.getTreatment() != null) {
            medicalRecord.setTreatment(medicalRecordDetails.getTreatment());
        }
        
        if (medicalRecordDetails.getPrescription() != null) {
            medicalRecord.setPrescription(medicalRecordDetails.getPrescription());
        }
        
        if (medicalRecordDetails.getNotes() != null) {
            medicalRecord.setNotes(medicalRecordDetails.getNotes());
        }
        
        if (medicalRecordDetails.getStatus() != null) {
            medicalRecord.setStatus(medicalRecordDetails.getStatus());
        }
        
        return medicalRecordRepository.save(medicalRecord);
    }

    public void deleteMedicalRecord(Long id) {
        MedicalRecord medicalRecord = getMedicalRecordById(id);
        medicalRecordRepository.delete(medicalRecord);
    }
}
