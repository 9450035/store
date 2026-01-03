package com.store.store.service;

import com.store.store.dto.AddressResponse;
import com.store.store.mapper.AddressMapper;
import com.store.store.model.Address;
import com.store.store.model.User;
import com.store.store.repository.AddressRepository;
import com.store.store.repository.UserRepository;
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

    @Autowired
    private AddressMapper addressMapper;

    /**
     * Get all active addresses for a user
     */
    public List<AddressResponse> getUserAddresses(Long userId) {
        List<Address> addresses = addressRepository.findByUserIdAndActiveTrue(userId);
        return addressMapper.toResponseList(addresses);
    }

    /**
     * Get a specific address by ID (only if it belongs to the user)
     */
    public AddressResponse getAddressById(Long userId, Long addressId) {
        Address address = addressRepository.findByUserIdAndId(userId, addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        return addressMapper.toResponse(address);
    }

    /**
     * Create a new address for a user
     */
    @Transactional
    public AddressResponse createAddress(Long userId, String state, String city, String street,
                                         String homeNumber, String postalCode, String description,
                                         Boolean isDefault) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Address address = new Address();
        address.setUser(user);
        address.setState(state);
        address.setCity(city);
        address.setStreet(street);
        address.setHomeNumber(homeNumber);
        address.setPostalCode(postalCode);
        address.setDescription(description);
        address.setActive(true);

        // If this is set as default, unset other default addresses
        if (isDefault != null && isDefault) {
            setAsDefaultAddress(userId, address);
        } else {
            address.setDefaultAddress(false);
        }

        address = addressRepository.save(address);
        return addressMapper.toResponse(address);
    }

    /**
     * Update an existing address
     */
    @Transactional
    public AddressResponse updateAddress(Long userId, Long addressId, String state, String city,
                                        String street, String homeNumber, String postalCode,
                                        String description, Boolean isDefault) {
        Address address = addressRepository.findByUserIdAndId(userId, addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        if (state != null) {
            address.setState(state);
        }
        if (city != null) {
            address.setCity(city);
        }
        if (street != null) {
            address.setStreet(street);
        }
        if (homeNumber != null) {
            address.setHomeNumber(homeNumber);
        }
        if (postalCode != null) {
            address.setPostalCode(postalCode);
        }
        if (description != null) {
            address.setDescription(description);
        }

        // Handle default address change
        if (isDefault != null) {
            if (isDefault && !address.getDefaultAddress()) {
                // Set this as default and unset others
                setAsDefaultAddress(userId, address);
            } else if (!isDefault && address.getDefaultAddress()) {
                // Unset this as default
                address.setDefaultAddress(false);
            }
        }

        address = addressRepository.save(address);
        return addressMapper.toResponse(address);
    }

    /**
     * Delete (soft delete) an address
     */
    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByUserIdAndId(userId, addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        
        // If this was the default address, we can optionally set another one as default
        // For now, we'll just deactivate it
        address.setActive(false);
        addressRepository.save(address);
    }

    /**
     * Set an address as default (and unset others)
     */
    @Transactional
    public AddressResponse setDefaultAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByUserIdAndId(userId, addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        
        setAsDefaultAddress(userId, address);
        address = addressRepository.save(address);
        return addressMapper.toResponse(address);
    }

    /**
     * Get the default address for a user
     */
    public AddressResponse getDefaultAddress(Long userId) {
        Address address = addressRepository.findByUserIdAndDefaultAddressTrue(userId)
                .orElseThrow(() -> new RuntimeException("No default address found"));
        return addressMapper.toResponse(address);
    }

    /**
     * Helper method to set an address as default and unset others
     */
    private void setAsDefaultAddress(Long userId, Address address) {
        // Unset all other default addresses for this user
        List<Address> defaultAddresses = addressRepository.findByUserId(userId).stream()
                .filter(Address::getDefaultAddress)
                .toList();
        
        for (Address addr : defaultAddresses) {
            if (!addr.getId().equals(address.getId())) {
                addr.setDefaultAddress(false);
                addressRepository.save(addr);
            }
        }
        
        address.setDefaultAddress(true);
    }
}

