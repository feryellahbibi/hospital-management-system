package com.example.demo;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.Patient;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.MedicalRecord;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.MedicalRecordRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.web.servlet.error.ErrorMvcAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;

@SpringBootApplication(exclude = {ErrorMvcAutoConfiguration.class})
public class DemoApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Override
    public void run(String... args) {
        System.out.println("\n\n=================================================");
        System.out.println("  Application démarrée avec succès !");
        System.out.println("  URL de l'application : http://localhost:9090");
        System.out.println("  Console H2 : http://localhost:9090/h2-console");
        System.out.println("  API Patients : http://localhost:9090/api/patients");
        System.out.println("=================================================\n\n");
    }

    @Bean
    public CommandLineRunner initData(
            DoctorRepository doctorRepository,
            PatientRepository patientRepository,
            AppointmentRepository appointmentRepository,
            MedicalRecordRepository medicalRecordRepository) {
        return args -> {
            // Création de médecins
            Doctor doctor1 = new Doctor();
            doctor1.setFirstName("Jean");
            doctor1.setLastName("Dupont");
            doctor1.setEmail("jean.dupont@hospital.com");
            doctor1.setPhone("0123456789");
            doctor1.setSpecialization("Cardiologie");
            doctor1.setDepartment("Cardiologie");
            doctor1.setWorkingHours("9h-17h");
            doctorRepository.save(doctor1);
            doctor1.setLicenseNumber("MED12345");
            doctor1.setYearsOfExperience(10);
            doctor1.setConsultationFee("80€");
            doctor1.setAvailable(true);
            doctor1 = doctorRepository.save(doctor1);

            Doctor doctor2 = new Doctor();
            doctor2.setFirstName("Marie");
            doctor2.setLastName("Martin");
            doctor2.setEmail("marie.martin@hospital.com");
            doctor2.setPhone("0987654321");
            doctor2.setSpecialization("Pédiatrie");
            doctor2.setDepartment("Pédiatrie");
            doctor2.setWorkingHours("8h-16h");
            doctor2.setQualification("MD, Pédiatrie");
            doctor2.setLicenseNumber("MED54321");
            doctor2.setYearsOfExperience(8);
            doctor2.setConsultationFee("75€");
            doctor2.setAvailable(true);
            doctor2 = doctorRepository.save(doctor2);

            // Création de patients
            Patient patient1 = new Patient();
            patient1.setFirstName("Pierre");
            patient1.setLastName(
            "Durand");
            patient1.setEmail("pierre.durand@example.com");
            patient1.setPhone("0612345678");
            patient1.setAddress("123 Rue de Paris, 75001 Paris");
            patient1.setDateOfBirth(LocalDate.of(1980, Month.JANUARY, 15));
            patient1.setBloodType("A+");
            patient1.setGender("M");
            patient1.setEmergencyContact("0601020304");
            patient1.setInsuranceProvider("CPAM");
            patient1.setInsuranceNumber("123456789");
            patient1 = patientRepository.save(patient1);

            Patient patient2 = new Patient();
            patient2.setFirstName("Sophie");
            patient2.setLastName(
            "Petit");
            patient2.setEmail("sophie.petit@example.com");
            patient2.setPhone("0698765432");
            patient2.setAddress("456 Avenue des Champs, 69002 Lyon");
            patient2.setDateOfBirth(LocalDate.of(1990, Month.MAY, 22));
            patient2.setBloodType("O-");
            patient2.setGender("F");
            patient2.setEmergencyContact("0690908080");
            patient2.setInsuranceProvider("MGEN");
            patient2.setInsuranceNumber("987654321");
            patient2 = patientRepository.save(patient2);

            // Création de rendez-vous
            // Création de rendez-vous
            Appointment appointment1 = new Appointment();
            appointment1.setPatient(patient1);
            appointment1.setDoctor(doctor1);
            appointment1.setAppointmentDateTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
            appointment1.setReason("Consultation de routine");
            appointment1.setStatus("SCHEDULED");
            appointmentRepository.save(appointment1);

            Appointment appointment2 = new Appointment();
            appointment2.setPatient(patient2);
            appointment2.setDoctor(doctor2);
            appointment2.setAppointmentDateTime(LocalDateTime.now().plusDays(2).withHour(14).withMinute(30));
            appointment2.setReason("Vaccination annuelle");
            appointment2.setStatus("SCHEDULED");
            appointmentRepository.save(appointment2);

            // Création de dossiers médicaux
            MedicalRecord record1 = new MedicalRecord();
            record1.setPatient(patient1);
            record1.setDoctor(doctor1);
            record1.setDiagnosis("Hypertension artérielle");
            record1.setTreatment("Médicaments antihypertenseurs");
            record1.setPrescription("Amlodipine 5mg, 1 comprimé par jour");
            record1.setNotes("À surveiller régulièrement");
            record1.setStatus("ACTIVE");
            medicalRecordRepository.save(record1);

            MedicalRecord record2 = new MedicalRecord();
            record2.setPatient(patient2);
            record2.setDoctor(doctor2);
            record2.setDiagnosis("Vaccination DTP");
            record2.setTreatment("Vaccin DTPolio");
            record2.setPrescription("Rappel dans 10 ans");
            record2.setNotes("Aucune réaction indésirable");
            record2.setStatus("ACTIVE");
            medicalRecordRepository.save(record2);
        };
    }
}
