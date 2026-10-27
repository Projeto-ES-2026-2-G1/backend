package com.projeto.backend.repository;

import com.projeto.backend.model.Company;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, UUID> {

    List<Company> findAllByUser_Id(UUID userId);

    List<Company> findAllByUser_IdAndPrimaryCompanyTrue(UUID userId);

    Optional<Company> findByIdAndUser_Id(UUID id, UUID userId);

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndIdNot(String cnpj, UUID id);
}
