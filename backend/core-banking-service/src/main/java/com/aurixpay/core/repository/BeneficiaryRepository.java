package com.aurixpay.core.repository;

import com.aurixpay.core.dto.BeneficiaryDTO;
import com.aurixpay.core.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, UUID> {

    @Query(" SELECT new com.aurixpay.core.dto.BeneficiaryDTO(b.id, " +
            "b.beneficiaryName, b.accountNumber, b.bankName, b.nickname, b.createdAt) " +
            "FROM Beneficiary b " +
            "WHERE b.owner.id = :ownerId " +
            "ORDER BY b.createdAt DESC")
    List<BeneficiaryDTO> getAllByOwnerIdOrderByCreatedAtDesc(@Param("ownerId") UUID ownerId);

    Optional<Beneficiary> findByIdAndOwnerId(UUID id, UUID ownerId);
}