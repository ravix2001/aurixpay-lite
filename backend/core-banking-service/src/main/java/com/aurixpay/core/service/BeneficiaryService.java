package com.aurixpay.core.service;

import com.aurixpay.core.dto.BeneficiaryDTO;
import com.aurixpay.core.entity.Beneficiary;
import com.aurixpay.core.entity.User;
import com.aurixpay.core.exceptions.BadRequestException;
import com.aurixpay.core.repository.BeneficiaryRepository;
import com.aurixpay.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final UserRepository userRepository;

    @Transactional
    public BeneficiaryDTO create(String email, BeneficiaryDTO request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setOwner(user);
        beneficiary.setBeneficiaryName(request.getBeneficiaryName());
        beneficiary.setAccountNumber(request.getAccountNumber());
        beneficiary.setBankName(request.getBankName());
        beneficiary.setNickname(request.getNickname());

        beneficiaryRepository.save(beneficiary);

        request.setId(beneficiary.getId());
        request.setCreatedAt(beneficiary.getCreatedAt());

        return request;
    }

    @Transactional(readOnly = true)
    public List<BeneficiaryDTO> getAll(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        return beneficiaryRepository.getAllByOwnerIdOrderByCreatedAtDesc(user.getId());
    }

    @Transactional
    public void delete(String email, UUID beneficiaryId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        Beneficiary beneficiary = beneficiaryRepository
                .findByIdAndOwnerId(beneficiaryId, user.getId())
                .orElseThrow(() -> new BadRequestException("Beneficiary not found"));

        beneficiaryRepository.delete(beneficiary);
    }
}