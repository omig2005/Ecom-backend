package com.omi.ecom.Controller;


import com.omi.ecom.Model.User;
import com.omi.ecom.Payload.AddressDTO;
import com.omi.ecom.Service.AddressService;
import com.omi.ecom.Util.AuthUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AddressController {

    @Autowired
    AddressService addressService;

    @Autowired
    AuthUtil authUtil;

    @PostMapping("/addresses")
    public ResponseEntity<AddressDTO> createAddress (@Valid @RequestBody AddressDTO addressDTO){

        User user =authUtil.loggedInUser();

        AddressDTO addedAddress=addressService.createAddressForUser(addressDTO,user);

        return new ResponseEntity<AddressDTO>(addressDTO , HttpStatus.CREATED);

    }

    @GetMapping("/addresses")
    public ResponseEntity<List<AddressDTO>> getAllAddresses (){

        List<AddressDTO> savedAddressDTO =addressService.getAllAddresses();

        return new ResponseEntity<List<AddressDTO>>(savedAddressDTO , HttpStatus.OK);

    }

    @GetMapping("/addresses/{addressId}")
    public ResponseEntity<AddressDTO> getAddressByAddressId (@PathVariable Long addressId){
        AddressDTO savedAddressDTO =addressService.getAllAddressesByID(addressId);

        return new ResponseEntity<AddressDTO>(savedAddressDTO , HttpStatus.OK);

    }

    @GetMapping("/users/addresses")
    public ResponseEntity<List<AddressDTO>> getAddressesByUser(){

        User user =authUtil.loggedInUser();

        List<AddressDTO> savedAddressDTO =addressService.getAllAddressesByUser(user);

        return new ResponseEntity<List<AddressDTO>>(savedAddressDTO , HttpStatus.OK);

    }

    @PutMapping("/addresses/{addressId}")
    public ResponseEntity<AddressDTO> updateAddressByAddressId (@PathVariable Long addressId,@Valid @RequestBody AddressDTO addressDTO){
        AddressDTO savedAddressDTO =addressService.updateAddresses(addressId,addressDTO);

        return new ResponseEntity<AddressDTO>(savedAddressDTO , HttpStatus.OK);

    }

    @DeleteMapping("/addresses/{addressId}")
    public ResponseEntity<String> deleteAddressByAddressId (@PathVariable Long addressId){
        String message =addressService.deleteAddresses(addressId);

        return new ResponseEntity<String>(message , HttpStatus.OK);

    }

}
