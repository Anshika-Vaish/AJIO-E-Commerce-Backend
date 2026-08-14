package com.ajio.respository;

import com.ajio.entity.Address;
import com.ajio.entity.User;
import com.ajio.enums.AddressType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    Optional<Address> findByAddressTypeAndUser(
            AddressType addressType,
            User user
    );

}
