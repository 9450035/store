package com.store.store.repository;

import com.store.store.model.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUserIdAndActiveTrue(Long userId);
    
    List<Address> findByUserId(Long userId);
    
    Optional<Address> findByUserIdAndId(Long userId, Long addressId);
    
    Optional<Address> findByUserIdAndDefaultAddressTrue(Long userId);
    
    boolean existsByUserIdAndId(Long userId, Long addressId);
}

