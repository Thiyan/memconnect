package at.jku.memconnect.fundraising.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import at.jku.memconnect.fundraising.model.FundraisingCampaign;

public interface CampaignRepository extends JpaRepository<FundraisingCampaign, Long>,
        JpaSpecificationExecutor<FundraisingCampaign> {

    @Override
    @EntityGraph(attributePaths = {"category", "createdBy"})
    Page<FundraisingCampaign> findAll(Specification<FundraisingCampaign> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "createdBy"})
    Optional<FundraisingCampaign> findWithDetailsById(Long id);
}
