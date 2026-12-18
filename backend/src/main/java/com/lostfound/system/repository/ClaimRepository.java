package com.lostfound.system.repository;
import com.lostfound.system.entity.Claim;
import com.lostfound.system.enums.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ClaimRepository extends JpaRepository<Claim,Long> {
 List<Claim> findByClaimantId(Long claimantId);
 List<Claim> findByItemId(Long itemId);
 List<Claim> findByItem_Owner_Id(Long ownerId);
 boolean existsByClaimantIdAndItemIdAndStatus(Long claimantId,Long itemId,ClaimStatus status);
}
