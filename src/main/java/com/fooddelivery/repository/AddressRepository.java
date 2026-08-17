package com.fooddelivery.repository;

import com.fooddelivery.entity.Address;
import com.fooddelivery.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByUserOrderByIdAsc(User user);

    Optional<Address> findFirstByUserOrderByIdAsc(User user);
}
