package com.example.airportManager.service.impl;

import com.example.airportManager.model.EmployeeProfile;
import com.example.airportManager.model.PassengerProfile;
import com.example.airportManager.model.User;
import com.example.airportManager.repository.EmployeeProfileRepository;
import com.example.airportManager.repository.PassengerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Creates or updates the employee/passenger profile rows attached to a
 * {@link User}, so {@link UserServiceImpl} can coordinate user CRUD without
 * also owning the field-by-field profile persistence logic that used to be
 * duplicated between its create() and update() methods.
 * <p>
 * Each method here serves both callers: a field is only written when the
 * caller passes a non-null value, and a new profile row is only created
 * (rather than left absent) when the fields required to populate it are
 * present. That lets UserServiceImpl.create() pass every field and
 * UserServiceImpl.update() pass only the fields that changed through the
 * exact same method.
 * <p>
 * Also keeps the in-memory {@code User} association pointed at the saved
 * profile, so a caller building a response DTO from that same
 * {@code User} instance - without a redundant re-fetch - sees the
 * profile it just created or updated.
 */
@Service
@RequiredArgsConstructor
class UserProfileService {

    private final EmployeeProfileRepository employeeProfileRepository;
    private final PassengerProfileRepository passengerProfileRepository;

    @Transactional
    public void upsertEmployeeProfile(User user, String position, String department, String grade, LocalDate hireDate) {
        EmployeeProfile profile = employeeProfileRepository.findById(user.getId()).orElse(null);

        if (profile == null) {
            if (position == null || department == null || hireDate == null) {
                return;
            }
            profile = new EmployeeProfile();
            profile.setUser(user);
        }

        if (position != null) profile.setPosition(position);
        if (department != null) profile.setDepartment(department);
        if (grade != null) profile.setGrade(grade);
        if (hireDate != null) profile.setHireDate(hireDate);

        EmployeeProfile saved = employeeProfileRepository.save(profile);
        user.setEmployeeProfile(saved);
    }

    @Transactional
    public void upsertPassengerProfile(User user, String docType, String docNumber, String nationality,
                                        String loyaltyTier, String emergencyContact) {
        PassengerProfile profile = passengerProfileRepository.findById(user.getId()).orElse(null);

        if (profile == null) {
            if (docType == null || docNumber == null || nationality == null) {
                return;
            }
            profile = new PassengerProfile();
            profile.setUser(user);
        }

        if (docType != null) profile.setDocType(docType);
        if (docNumber != null) profile.setDocNumber(docNumber);
        if (nationality != null) profile.setNationality(nationality);
        if (loyaltyTier != null) profile.setLoyaltyTier(loyaltyTier);
        if (emergencyContact != null) profile.setEmergencyContact(emergencyContact);

        PassengerProfile saved = passengerProfileRepository.save(profile);
        user.setPassengerProfile(saved);
    }
}
