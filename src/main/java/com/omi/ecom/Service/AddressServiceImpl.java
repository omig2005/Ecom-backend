package com.omi.ecom.Service;


import com.omi.ecom.GlobleExceptions.APIException;
import com.omi.ecom.GlobleExceptions.ResourceNotFoundException;
import com.omi.ecom.Model.Address;
import com.omi.ecom.Model.User;
import com.omi.ecom.Payload.AddressDTO;
import com.omi.ecom.Repository.AddressRepository;
import com.omi.ecom.Util.AuthUtil;
import com.omi.ecom.security.services.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AddressServiceImpl implements AddressService{

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    AddressRepository addressRepository;

    @Autowired
    AuthUtil authUtil;

    @Autowired
    UserRepository userRepository;


    @Override
    public AddressDTO createAddressForUser(AddressDTO addressDTO, User user) {

        Address address=modelMapper.map(addressDTO,Address.class);

        List<Address> addressList =user.getAddresses();
        addressList.add(address);
        user.setAddresses(addressList);

        address.setUser(user);

        Address saverAddress=addressRepository.save(address);


        return modelMapper.map(saverAddress ,AddressDTO.class);
    }

    @Override
    public List<AddressDTO> getAllAddresses() {

        List<Address>savedAddress=addressRepository.findAll();

        List<AddressDTO> savedAddressDTO=savedAddress.stream().map( address-> modelMapper.map(address ,AddressDTO.class)
        ).collect(Collectors.toList());

        return savedAddressDTO;
    }

    @Override
    public AddressDTO getAllAddressesByID(Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(()->new ResourceNotFoundException("Address " ,"addressId" ,addressId));

        AddressDTO savedAddressDTO = modelMapper.map(address, AddressDTO.class);


        return savedAddressDTO;
    }

    @Override
    public List<AddressDTO> getAllAddressesByUser(User user) {


        Long userId=user.getUserId();
        List<Address>savedAddress=addressRepository.findAddressByUserId(userId);

        List<AddressDTO> savedAddressDTO=savedAddress.stream().map( address-> modelMapper.map(address ,AddressDTO.class)
        ).collect(Collectors.toList());

        return savedAddressDTO;


    }

    @Override
    public AddressDTO updateAddresses(Long addressId, AddressDTO addressDTO) {

        Address address=addressRepository.findById(addressId)
                .orElseThrow(()->new ResourceNotFoundException("Address ","addressId",addressId));

        address.setCity(addressDTO.getCity());
        address.setState(addressDTO.getState());
        address.setCountry(addressDTO.getCountry());
        address.setPincode(addressDTO.getPincode());
        address.setStreet(addressDTO.getStreet());
        address.setBuildingName(addressDTO.getBuildingName());



        Address udatedAddress =addressRepository.save(address);

        User user=address.getUser();
        user.getAddresses().removeIf(address1 ->address1.getAddressId().equals(addressId) );
        user.getAddresses().add(address);

        userRepository.save(user);


        return modelMapper.map(udatedAddress,AddressDTO.class);
    }

    @Override
    public String deleteAddresses(Long addressId) {

        Address address=addressRepository.findById(addressId).orElseThrow( ()->new ResourceNotFoundException("Address" ,"addressId",addressId));


        User user=address.getUser();

        if (user == null) {
            throw new APIException("Address has no user assigned. Database is inconsistent.");
        }
        user.getAddresses().removeIf(address1 ->address1.getAddressId().equals(addressId) );
        userRepository.save(user);

        addressRepository.delete(address);

        return "Successfully deleted user Address"+addressId;

    }
}
