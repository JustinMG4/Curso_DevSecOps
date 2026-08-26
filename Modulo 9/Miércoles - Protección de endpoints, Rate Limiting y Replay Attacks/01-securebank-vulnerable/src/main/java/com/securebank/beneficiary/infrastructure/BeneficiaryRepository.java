package com.securebank.beneficiary.infrastructure;
import com.securebank.beneficiary.domain.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {}
