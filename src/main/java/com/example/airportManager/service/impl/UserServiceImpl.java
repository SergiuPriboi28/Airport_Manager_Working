package com.example.airportManager.service.impl;

import com.example.airportManager.dto.user.*;
import com.example.airportManager.exception.ConflictException;
import com.example.airportManager.model.*;
import com.example.airportManager.repository.*;
import com.example.airportManager.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserProfileService userProfileService;

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponseDTO> listAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
        return toResponseDTO(user);
    }

    @Override
    @Transactional
    public UserResponseDTO create(UserCreateDTO dto) {
        if (userRepository.existsByEmail(dto.email())) {
            throw new ConflictException("Email already registered: " + dto.email());
        }

        User user = new User();
        user.setEmail(dto.email());
        user.setPhone(dto.phone());
        user.setPasswordHash(passwordEncoder.encode(dto.password()));
        user.setStatus(UserStatus.ACTIVE);
        user.setRoles(resolveRoles(dto.roles()));

        User savedUser = userRepository.save(user);

        if (dto.roles().contains(RoleName.EMPLOYEE)) {
            userProfileService.upsertEmployeeProfile(savedUser, dto.position(), dto.department(), dto.grade(), dto.hireDate());
        }

        if (dto.roles().contains(RoleName.PASSENGER)) {
            userProfileService.upsertPassengerProfile(savedUser, dto.docType(), dto.docNumber(), dto.nationality(), dto.loyaltyTier(), dto.emergencyContact());
        }

        return toResponseDTO(savedUser);
    }

    @Override
    @Transactional
    public UserResponseDTO update(UUID id, UserUpdateDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));

        if (!user.getEmail().equals(dto.email()) && userRepository.existsByEmail(dto.email())) {
            throw new ConflictException("Email already registered: " + dto.email());
        }

        user.setEmail(dto.email());
        user.setPhone(dto.phone());

        if (dto.password() != null && !dto.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(dto.password()));
        }

        if (dto.status() != null) {
            user.setStatus(dto.status());
        }

        if (dto.roles() != null && !dto.roles().isEmpty()) {
            user.setRoles(resolveRoles(dto.roles()));
        }

        User savedUser = userRepository.save(user);

        if (dto.roles() != null && dto.roles().contains(RoleName.EMPLOYEE)) {
            userProfileService.upsertEmployeeProfile(savedUser, dto.position(), dto.department(), dto.grade(), dto.hireDate());
        }

        if (dto.roles() != null && dto.roles().contains(RoleName.PASSENGER)) {
            userProfileService.upsertPassengerProfile(savedUser, dto.docType(), dto.docNumber(), dto.nationality(), dto.loyaltyTier(), dto.emergencyContact());
        }

        return toResponseDTO(savedUser);
    }

    private Set<Role> resolveRoles(Set<RoleName> roleNames) {
        Set<Role> roles = new HashSet<>();
        for (RoleName roleName : roleNames) {
            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new IllegalStateException("Role not found: " + roleName));
            roles.add(role);
        }
        return roles;
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    private UserResponseDTO toResponseDTO(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        EmployeeProfileDTO employeeProfileDTO = null;
        if (user.getEmployeeProfile() != null) {
            EmployeeProfile ep = user.getEmployeeProfile();
            employeeProfileDTO = new EmployeeProfileDTO(
                    ep.getPosition(),
                    ep.getDepartment(),
                    ep.getGrade(),
                    ep.getHireDate()
            );
        }

        PassengerProfileDTO passengerProfileDTO = null;
        if (user.getPassengerProfile() != null) {
            PassengerProfile pp = user.getPassengerProfile();
            passengerProfileDTO = new PassengerProfileDTO(
                    pp.getDocType(),
                    pp.getDocNumber(),
                    pp.getNationality(),
                    pp.getLoyaltyTier(),
                    pp.getEmergencyContact()
            );
        }

        return new UserResponseDTO(
                user.getId(),
                user.getEmail(),
                user.getPhone(),
                user.getStatus(),
                roleNames,
                user.getCreatedAt(),
                user.getUpdatedAt(),
                employeeProfileDTO,
                passengerProfileDTO
        );
    }
}
