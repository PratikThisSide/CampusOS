package com.campus.erp.placement;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompanyRepository extends JpaRepository<Company, UUID> {
    Optional<Company> findByNameIgnoreCase(String name);
    Optional<Company> findByCodeIgnoreCase(String code);
    Page<Company> findByTier(CompanyTier tier, Pageable pageable);
    long countByTier(CompanyTier tier);
}
