package com.iiitb.erp.security;

import com.iiitb.erp.repository.EmployeeRepository;
import com.iiitb.erp.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Google email -> role.
 *   employee of app.admin-department (Outreach) -> ROLE_ADMIN
 *   student                                     -> ROLE_USER
 *   anyone else (incl. other departments)       -> no access
 */
@Component
public class UserRoleResolver {
    private final EmployeeRepository employeeRepository;
    private final StudentRepository studentRepository;
    private final String adminDepartment;

    public UserRoleResolver(EmployeeRepository employeeRepository,
                            StudentRepository studentRepository,
                            @Value("${app.admin-department:Outreach}") String adminDepartment) {
        this.employeeRepository = employeeRepository;
        this.studentRepository = studentRepository;
        this.adminDepartment = adminDepartment;
    }

    @Transactional(readOnly = true)
    public Optional<String> resolveRole(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        if (employeeRepository.existsByEmailIgnoreCaseAndDepartment_NameIgnoreCase(email, adminDepartment)) {
            return Optional.of(Roles.ROLE_ADMIN);
        }
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            return Optional.of(Roles.ROLE_USER);
        }
        return Optional.empty();
    }
}
