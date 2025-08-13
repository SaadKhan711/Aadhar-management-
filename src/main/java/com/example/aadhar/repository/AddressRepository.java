package com.example.aadhar.repository;
// ... (no changes here, code is the same)
import com.example.aadhar.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {}
