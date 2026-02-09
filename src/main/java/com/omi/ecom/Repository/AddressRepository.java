package com.omi.ecom.Repository;

import com.omi.ecom.Model.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AddressRepository extends JpaRepository<Address ,Long> {

    @Query("SELECT a FROM Address a JOIN FETCH a.user u WHERE u.id= ?1")
    List<Address> findAddressByUserId(Long userId);
}
