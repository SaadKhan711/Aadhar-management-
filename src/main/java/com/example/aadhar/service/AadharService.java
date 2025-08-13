package com.example.aadhar.service;
// ... (code is the same)
import com.example.aadhar.entity.AadharDetails;
import com.example.aadhar.entity.Address;
import com.example.aadhar.repository.AadharDetailsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
@Service
public class AadharService {
    @Autowired
    private AadharDetailsRepository aadharDetailsRepository;
    @Transactional
    public AadharDetails createAadharDetails(AadharDetails aadharDetails) {
        if (aadharDetails.getAddress() != null) {
            aadharDetails.getAddress().setAadharDetails(aadharDetails);
        }
        return aadharDetailsRepository.save(aadharDetails);
    }
    @Transactional(readOnly = true)
    public Optional<AadharDetails> getAadharDetailsByAadharNumber(String aadharNumber) {
        return aadharDetailsRepository.findByAadharNumberWithDetails(aadharNumber);
    }
    @Transactional(readOnly = true)
    public List<AadharDetails> getAllAadharDetails() {
        return aadharDetailsRepository.findAllWithDetails();
    }
    @Transactional
    public Optional<AadharDetails> updateAadharDetails(String aadharNumber, AadharDetails updatedDetails) {
        return aadharDetailsRepository.findByAadharNumber(aadharNumber).map(existingDetails -> {
            existingDetails.setName(updatedDetails.getName());
            existingDetails.setDateOfBirth(updatedDetails.getDateOfBirth());
            existingDetails.setGender(updatedDetails.getGender());
            existingDetails.setPhoneNumber(updatedDetails.getPhoneNumber());
            existingDetails.setEmail(updatedDetails.getEmail());
            if (updatedDetails.getAddress() != null) {
                if (existingDetails.getAddress() != null) {
                    existingDetails.getAddress().setStreet(updatedDetails.getAddress().getStreet());
                    existingDetails.getAddress().setCity(updatedDetails.getAddress().getCity());
                    existingDetails.getAddress().setState(updatedDetails.getAddress().getState());
                    existingDetails.getAddress().setPostalCode(updatedDetails.getAddress().getPostalCode());
                    existingDetails.getAddress().setCountry(updatedDetails.getAddress().getCountry());
                } else {
                    Address newAddress = updatedDetails.getAddress();
                    newAddress.setAadharDetails(existingDetails);
                    existingDetails.setAddress(newAddress);
                }
            } else if (existingDetails.getAddress() != null) {
                existingDetails.setAddress(null);
            }
            return aadharDetailsRepository.save(existingDetails);
        });
    }
    @Transactional
    public boolean deleteAadharDetails(String aadharNumber) {
        return aadharDetailsRepository.findByAadharNumber(aadharNumber).map(details -> {
            aadharDetailsRepository.deleteByAadharNumber(aadharNumber);
            return true;
        }).orElse(false);
    }
}
