package com.example.demo.service;
import java.util.Optional;
import com.example.demo.dto.AddressRequest;
import com.example.demo.entity.Address;
import com.example.demo.entity.User;
import com.example.demo.repository.AddressRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AddressService {
    
    @Autowired
    private AddressRepository addressRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Fetch user addresses
    public List<Address> fetchUserAddresses(Long userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDesc(userId);
    }
    
    // Add address
    @Transactional
    public Address addAddress(Long userId, AddressRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // If this is default, clear other defaults
        if (request.getIsDefault()) {
            addressRepository.clearDefaultAddresses(userId);
        }
        
        Address address = new Address();
        address.setUser(user);
        address.setFullName(request.getFullName());
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry() != null ? request.getCountry() : "USA");
        address.setPhone(request.getPhone());
        address.setAddressType(request.getAddressType() != null ? request.getAddressType().toLowerCase() : "shipping");
        address.setIsDefault(request.getIsDefault());
        
        return addressRepository.save(address);
    }
    
    // Delete address
    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
            .orElseThrow(() -> new RuntimeException("Address not found"));
        addressRepository.delete(address);
    }
    
    // Set default address
    @Transactional
    public Address setDefaultAddress(Long userId, Long addressId) {
        addressRepository.clearDefaultAddresses(userId);
        
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
            .orElseThrow(() -> new RuntimeException("Address not found"));
        
        address.setIsDefault(true);
        return addressRepository.save(address);
    }
}