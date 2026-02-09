package com.omi.ecom.Service;


import com.omi.ecom.Model.User;
import com.omi.ecom.Payload.AddressDTO;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface AddressService {
    AddressDTO createAddressForUser(@Valid AddressDTO addressDTO, User user);

    List<AddressDTO> getAllAddresses();

    AddressDTO getAllAddressesByID(Long addressId);

    List<AddressDTO> getAllAddressesByUser(User user);

    AddressDTO updateAddresses(Long addressId, @Valid AddressDTO addressDTO);

    String deleteAddresses(Long addressId);
}
