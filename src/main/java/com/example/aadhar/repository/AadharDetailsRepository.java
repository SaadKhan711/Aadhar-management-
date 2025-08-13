package com.example.aadhar.repository;
// ... (code is the same)
import com.example.aadhar.entity.AadharDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface AadharDetailsRepository extends JpaRepository<AadharDetails, Long> {
    Optional<AadharDetails> findByAadharNumber(String aadharNumber);
    @Query("SELECT ad FROM AadharDetails ad LEFT JOIN FETCH ad.documents LEFT JOIN FETCH ad.address WHERE ad.aadharNumber = :aadharNumber")
    Optional<AadharDetails> findByAadharNumberWithDetails(@Param("aadharNumber") String aadharNumber);
    @Query("SELECT DISTINCT ad FROM AadharDetails ad LEFT JOIN FETCH ad.documents LEFT JOIN FETCH ad.address")
    List<AadharDetails> findAllWithDetails();
    void deleteByAadharNumber(String aadharNumber);
}