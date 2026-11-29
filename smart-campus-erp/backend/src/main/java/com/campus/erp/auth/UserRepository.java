package com.campus.erp.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> findFirstByStudentId(UUID studentId);

    List<User> findByStudentId(UUID studentId);

    Optional<User> findFirstByFacultyId(UUID facultyId);

    Optional<User> findFirstByFacultyIdAndRole(UUID facultyId, UserRole role);

    List<User> findByFacultyId(UUID facultyId);

    List<User> findByRole(UserRole role);

    boolean existsByRoleAndEnabledTrue(UserRole role);

    long countByRoleAndEnabledTrue(UserRole role);

    @Query("SELECT u FROM User u, com.campus.erp.faculty.Faculty f WHERE u.facultyId = f.id AND u.role = com.campus.erp.auth.UserRole.HOD AND f.department.id = :departmentId")
    List<User> findHodsByDepartmentId(@Param("departmentId") UUID departmentId);
}
