//package com.fa.training.medreminder.config;
//
//import com.fa.training.medreminder.entity.*;
//import com.fa.training.medreminder.entity.enums.FrequencyType;
//import com.fa.training.medreminder.entity.enums.MealContext;
//import com.fa.training.medreminder.entity.enums.MedicationStatus;
//import com.fa.training.medreminder.entity.enums.PrescriptionStatus;
//import com.fa.training.medreminder.repository.contract.*;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//import java.util.List;
//
//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class DataSeeder implements CommandLineRunner {
//
//    private final IRoleRepository roleRepository;
//    private final IAccountRepository accountRepository;
//    private final IDoctorRepository doctorRepository;
//    private final IPatientRepository patientRepository;
//    private final IPrescriptionRepository prescriptionRepository;
//    private final IMedicineRepository medicineRepository;
//    private final IPrescriptionDetailRepository prescriptionDetailRepository;
//    private final IMedicationScheduleRepository medicationScheduleRepository;
//    private final IMedicationCalendarRepository calendarRepository;
//    private final PasswordEncoder passwordEncoder;
//
////    @Override
////    public void run(String... args) {
////        seedRoles();
////        seedAdminAccount();
////        seedDoctorAccounts();
////        seedPatientAccounts();
////
////        log.info("Wiping old schedules and calendars...");
////        calendarRepository.deleteAll();
////        medicationScheduleRepository.deleteAll();
////        prescriptionDetailRepository.deleteAll();
////        prescriptionRepository.deleteAll();
////
////        seedPrescriptionsAndSchedules();
////        seedMissedMedications();
////    }
//
//    private void seedRoles() {
//        if (roleRepository.count() == 0) {
//            List<Role> roles = List.of(
//                    Role.builder().name("ADMIN").build(),
//                    Role.builder().name("DOCTOR").build(),
//                    Role.builder().name("PATIENT").build()
//            );
//            roleRepository.saveAll(roles);
//            log.info("Seeded {} roles", roles.size());
//        }
//    }
//
//    private void seedAdminAccount() {
//        if (accountRepository.count() == 0) {
//            Role adminRole = roleRepository.findByName("ADMIN")
//                    .orElseThrow(() -> new RuntimeException("ADMIN role not found"));
//            Account admin = Account.builder()
//                    .username("admin")
//                    .password(passwordEncoder.encode("admin123"))
//                    .email("admin@medreminder.com")
//                    .active(true)
//                    .role(adminRole)
//                    .build();
//            accountRepository.save(admin);
//            log.info("Seeded admin account: username=admin, password=admin123");
//        }
//    }
//
//    private void seedDoctorAccounts() {
//        if (doctorRepository.count() == 0) {
//            Role doctorRole = roleRepository.findByName("DOCTOR")
//                    .orElseThrow(() -> new RuntimeException("DOCTOR role not found"));
//
//            //Add accounts first
//            Account acc1 = Account.builder()
//                    .username("doctor1")
//                    .password(passwordEncoder.encode("doctor1"))
//                    .email("doctor1@medreminder.com")
//                    .active(true)
//                    .role(doctorRole)
//                    .build();
//
//            Account acc2 = Account.builder()
//                    .username("doctor2")
//                    .password(passwordEncoder.encode("doctor2"))
//                    .email("doctor2@medreminder.com")
//                    .active(true)
//                    .role(doctorRole)
//                    .build();
//
//            Account acc3 = Account.builder()
//                    .username("doctor3")
//                    .password(passwordEncoder.encode("doctor3"))
//                    .email("doctor3@medreminder.com")
//                    .active(true)
//                    .role(doctorRole)
//                    .build();
//
//            Account acc4 = Account.builder()
//                    .username("doctor4")
//                    .password(passwordEncoder.encode("doctor4"))
//                    .email("doctor4@medreminder.com")
//                    .active(false)
//                    .role(doctorRole)
//                    .build();
//            accountRepository.save(acc1);
//            accountRepository.save(acc2);
//            accountRepository.save(acc3);
//            accountRepository.save(acc4);
//
//            //Then add doctor
//            Doctor doc1 = Doctor.builder()
//                    .name("Doctor An")
//                    .department("Internal Medicine")
//                    .account(acc1)
//                    .build();
//
//            Doctor doc2 = Doctor.builder()
//                    .name("Doctor Binh")
//                    .department("External Medicine")
//                    .account(acc2)
//                    .build();
//
//            Doctor doc3 = Doctor.builder()
//                    .name("Doctor Cuong")
//                    .department("Pediatrics")
//                    .account(acc3)
//                    .build();
//
//            Doctor doc4 = Doctor.builder()
//                    .name("Doctor Dung")
//                    .department("Obstetrics and Gynecology")
//                    .account(acc4)
//                    .build();
//
//            doctorRepository.save(doc1);
//            doctorRepository.save(doc2);
//            doctorRepository.save(doc3);
//            doctorRepository.save(doc4);
//
//            log.info("Seeded doctor account successfully!");
//        }
//    }
//
//    private void seedPatientAccounts() {
//        if (patientRepository.count() == 0) {
//            Role patientRole = roleRepository.findByName("PATIENT")
//                    .orElseThrow(() -> new RuntimeException("PATIENT role not found"));
//
//            //Add accounts first
//            Account acc1 = Account.builder()
//                    .username("patient1")
//                    .password(passwordEncoder.encode("patient1"))
//                    .email("patient1@medreminder.com")
//                    .active(true)
//                    .role(patientRole)
//                    .build();
//
//            Account acc2 = Account.builder()
//                    .username("patient2")
//                    .password(passwordEncoder.encode("patient2"))
//                    .email("patient2@medreminder.com")
//                    .active(true)
//                    .role(patientRole)
//                    .build();
//
//            Account acc3 = Account.builder()
//                    .username("patient3")
//                    .password(passwordEncoder.encode("patient3"))
//                    .email("patient3@medreminder.com")
//                    .active(true)
//                    .role(patientRole)
//                    .build();
//
//            Account acc4 = Account.builder()
//                    .username("patient4")
//                    .password(passwordEncoder.encode("patient4"))
//                    .email("patient4@medreminder.com")
//                    .active(true)
//                    .role(patientRole)
//                    .build();
//            accountRepository.save(acc1);
//            accountRepository.save(acc2);
//            accountRepository.save(acc3);
//            accountRepository.save(acc4);
//
//            //Then add patient
//            Patient pat1 = Patient.builder()
//                    .name("Patient AnhNV")
//                    .gender(true)
//                    .weight(50F)
//                    .height(150F)
//                    .account(acc1)
//                    .build();
//
//            Patient pat2 = Patient.builder()
//                    .name("Patient BinhNV")
//                    .gender(false)
//                    .weight(58F)
//                    .height(154F)
//                    .account(acc2)
//                    .build();
//
//            Patient pat3 = Patient.builder()
//                    .name("Patient CuongPQ")
//                    .gender(false)
//                    .weight(45F)
//                    .height(148F)
//                    .account(acc3)
//                    .build();
//
//            Patient pat4 = Patient.builder()
//                    .name("Patient DungND")
//                    .gender(true)
//                    .weight(66F)
//                    .height(167F)
//                    .account(acc4)
//                    .build();
//
//            patientRepository.save(pat1);
//            patientRepository.save(pat2);
//            patientRepository.save(pat3);
//            patientRepository.save(pat4);
//
//            log.info("Seeded patient account successfully!");
//        }
//    }
//
//    private void seedPrescriptionsAndSchedules() {
//
//        List<Doctor> doctors = doctorRepository.findAll();
//        List<Patient> patients = patientRepository.findAll();
//        List<Medicine> medicines = medicineRepository
//                .findAll(PageRequest.of(0, 2))
//                .getContent();
//
//        if (doctors.size() < 2 || patients.size() < 2 || medicines.size() < 2) {
//            log.warn(
//                    "Not enough data to seed prescriptions. doctors={}, patients={}, medicines={}",
//                    doctors.size(),
//                    patients.size(),
//                    medicines.size()
//            );
//            return;
//        }
//
//        Doctor doc1 = doctors.get(0);
//        Doctor doc2 = doctors.get(1);
//
//        Patient pat1 = patients.get(0);
//        Patient pat2 = patients.get(1);
//
//        Medicine medicine1 = medicines.get(0);
//        Medicine medicine2 = medicines.get(1);
//
//        LocalDate today = LocalDate.now();
//        LocalTime testingTime = LocalTime.now().plusMinutes(2);
//
//        Prescription prescription1 = Prescription.builder()
//                .name("Post-Checkup Medication")
//                .doctor(doc1)
//                .patient(pat1)
//                .diagnosis("Mild seasonal flu and slight fever")
//                .status(PrescriptionStatus.ACTIVE)
//                .issueDate(today)
//                .note("Drink plenty of water")
//                .build();
//
//        Prescription prescription2 = Prescription.builder()
//                .name("Bacterial Infection Treatment")
//                .doctor(doc2)
//                .patient(pat2)
//                .diagnosis("Strep throat")
//                .status(PrescriptionStatus.ACTIVE)
//                .issueDate(today)
//                .note("Must complete the full course of antibiotics.")
//                .build();
//
//        prescriptionRepository.saveAll(List.of(prescription1, prescription2));
//
//        PrescriptionDetail detail1 = PrescriptionDetail.builder()
//                .prescription(prescription1)
//                .medicine(medicine1)
//                .dosage("1 tablet")
//                .frequencyType(FrequencyType.DAILY)
//                .frequencyValues("{\"days\": [\"MON\", \"TUE\", \"WED\", \"THU\", \"FRI\", \"SAT\", \"SUN\"]}")
//                .startDate(today)
//                .endDate(today.plusDays(5))
//                .note("Take after meals to avoid stomach upset")
//                .build();
//
//        PrescriptionDetail detail2 = PrescriptionDetail.builder()
//                .prescription(prescription2)
//                .medicine(medicine2)
//                .dosage("1 capsule")
//                .frequencyType(FrequencyType.DAILY)
//                .frequencyValues("{\"days\": [\"MON\", \"TUE\", \"WED\", \"THU\", \"FRI\", \"SAT\", \"SUN\"]}")
//                .startDate(today)
//                .endDate(today.plusDays(7))
//                .note("Take with a full glass of water")
//                .build();
//
//        prescriptionDetailRepository.saveAll(List.of(detail1, detail2));
//
//        MedicationSchedule schedule1 = MedicationSchedule.builder()
//                .prescriptionDetail(detail1)
//                .takeTime(LocalTime.of(8, 0))
//                .mealContext(MealContext.AFTER_EATING)
//                .build();
//
//        MedicationSchedule upcomingSchedule1 = MedicationSchedule.builder()
//                .prescriptionDetail(detail1)
//                .takeTime(testingTime)
//                .mealContext(MealContext.AFTER_EATING)
//                .build();
//
//        MedicationSchedule upcomingSchedule2 = MedicationSchedule.builder()
//                .prescriptionDetail(detail2)
//                .takeTime(testingTime)
//                .mealContext(MealContext.BEFORE_EATING)
//                .build();
//
//        medicationScheduleRepository.saveAll(
//                List.of(schedule1, upcomingSchedule1, upcomingSchedule2)
//        );
//
//        MedicationCalendar calendar1 = MedicationCalendar.builder()
//                .medicationSchedule(schedule1)
//                .scheduledDate(today)
//                .status(MedicationStatus.TAKEN)
//                .updatedAt(LocalDateTime.now())
//                .build();
//
//        MedicationCalendar upcomingCalendar1 = MedicationCalendar.builder()
//                .medicationSchedule(upcomingSchedule1)
//                .scheduledDate(today)
//                .status(MedicationStatus.NOT_YET)
//                .updatedAt(LocalDateTime.now())
//                .build();
//
//        MedicationCalendar upcomingCalendar2 = MedicationCalendar.builder()
//                .medicationSchedule(upcomingSchedule2)
//                .scheduledDate(today)
//                .status(MedicationStatus.NOT_YET)
//                .updatedAt(LocalDateTime.now())
//                .build();
//
//        calendarRepository.saveAll(
//                List.of(calendar1, upcomingCalendar1, upcomingCalendar2)
//        );
//
//        log.info("Seeded prescriptions, schedules, and calendar successfully");
//    }
//
//    private void seedMissedMedications() {
//        // Fetch existing data to attach to
//        Doctor doctorAn = doctorRepository.findAll().get(0);
//        Patient patientAnh = patientRepository.findAll().get(0);
//        Medicine auropodox = medicineRepository
//                .findByNameContainingIgnoreCase("auropodox", PageRequest.of(0, 10)).getContent().get(0);
//
//        LocalDate today = LocalDate.now();
//        LocalDate yesterday = today.minusDays(1);
//        LocalTime twoHoursAgo = LocalTime.now().minusHours(2);
//
//        // SCENARIO 1: Missed Yesterday
//        Prescription prescription1 = Prescription.builder()
//                .name("Yesterday's Missed Meds")
//                .doctor(doctorAn)
//                .patient(patientAnh)
//                .diagnosis("Testing Yesterday's Missed Logic")
//                .status(PrescriptionStatus.ACTIVE)
//                .issueDate(yesterday)
//                .build();
//        prescriptionRepository.save(prescription1);
//
//        PrescriptionDetail detail1 = PrescriptionDetail.builder()
//                .prescription(prescription1)
//                .medicine(auropodox)
//                .dosage("1 tablet")
//                .frequencyType(FrequencyType.DAILY)
//                .frequencyValues("{\"days\": [\"MON\", \"TUE\", \"WED\", \"THU\", \"FRI\", \"SAT\", \"SUN\"]}")
//                .startDate(yesterday)
//                .endDate(today.plusDays(5))
//                .build();
//        prescriptionDetailRepository.save(detail1);
//
//        MedicationSchedule schedule1 = MedicationSchedule.builder()
//                .prescriptionDetail(detail1)
//                .takeTime(LocalTime.of(10, 0)) // Time doesn't matter, date is yesterday
//                .mealContext(MealContext.AFTER_EATING)
//                .build();
//        medicationScheduleRepository.save(schedule1);
//
//        MedicationCalendar calendar1 = MedicationCalendar.builder()
//                .medicationSchedule(schedule1)
//                .scheduledDate(yesterday) // Set to YESTERDAY
//                .status(MedicationStatus.NOT_YET)
//                .updatedAt(LocalDateTime.now())
//                .build();
//        calendarRepository.save(calendar1);
//
//
//        // SCENARIO 2: Missed Today (Past Grace Period)
//        Prescription prescription2 = Prescription.builder()
//                .name("Today's Missed Meds")
//                .doctor(doctorAn)
//                .patient(patientAnh)
//                .diagnosis("Testing Grace Period Logic")
//                .status(PrescriptionStatus.ACTIVE)
//                .issueDate(today)
//                .build();
//        prescriptionRepository.save(prescription2);
//
//        PrescriptionDetail detail2 = PrescriptionDetail.builder()
//                .prescription(prescription2)
//                .medicine(auropodox)
//                .dosage("2 tablets")
//                .frequencyType(FrequencyType.DAILY)
//                .frequencyValues("{\"days\": [\"MON\", \"TUE\", \"WED\", \"THU\", \"FRI\", \"SAT\", \"SUN\"]}")
//                .startDate(today)
//                .endDate(today.plusDays(5))
//                .build();
//        prescriptionDetailRepository.save(detail2);
//
//        MedicationSchedule schedule2 = MedicationSchedule.builder()
//                .prescriptionDetail(detail2)
//                .takeTime(twoHoursAgo) // Set to 2 HOURS AGO
//                .mealContext(MealContext.BEFORE_EATING)
//                .build();
//        medicationScheduleRepository.save(schedule2);
//
//        MedicationCalendar calendar2 = MedicationCalendar.builder()
//                .medicationSchedule(schedule2)
//                .scheduledDate(today) // Set to TODAY
//                .status(MedicationStatus.NOT_YET)
//                .updatedAt(LocalDateTime.now())
//                .build();
//        calendarRepository.save(calendar2);
//
//        log.info("Seeded 2 expired medications successfully");
//    }
//}
