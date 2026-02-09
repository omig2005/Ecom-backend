package com.omi.ecom.Controller;


import com.omi.ecom.Model.AppRole;
import com.omi.ecom.Model.Role;
import com.omi.ecom.Model.User;
import com.omi.ecom.Repository.RoleRepository;
import com.omi.ecom.security.jwt.JwtUtils;
import com.omi.ecom.security.request.LoginRequest;

import com.omi.ecom.security.request.SignupRequest;
import com.omi.ecom.security.response.MessageResponse;
import com.omi.ecom.security.response.UserLoginResponse;
import com.omi.ecom.security.services.UserDetailsImpl;
import com.omi.ecom.security.services.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;



@RestController
@RequestMapping("/api/auth")
public class AuthController {


    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    RoleRepository roleRepository;


    @PostMapping("/signin")  //pahiley pasun aahay just authinticating the user

    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest){

        Authentication authentication;
//        The line of code:
//        authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
//        is a formal way of saying: "Please Check the User's ID and Password."
//
//        Line-by-Line Breakdown:
//
//* new UsernamePasswordAuthenticationToken(username, password):
//    * Analogy: Creating a ticket with the raw username and password the user just typed in.
//    * Purpose: It's the unverified input token.
//
//                * authenticationManager.authenticate(...):
//    * Analogy: Handing that ticket to the Head Security Guard (the Authentication Manager).
//    * Purpose: The Security Guard checks the ticket against the official user list (your database).
//
//                * authentication = ...:
//    * Success: If the check is successful, the Guard stamps the ticket as "VERIFIED!" and hands it back. This authenticated token is stored in the 'authentication' variable.
//                * Failure: If the check fails, the Guard throws an error (AuthenticationException).


//        for checking behind it uses AuthenticationProvider  as DaoAuthenticationProvider

        try {

//   If it gets authenticated it will populate other info as well in authentication object
            authentication=authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );


        }catch(AuthenticationException e){

            Map<String ,Object> map=new HashMap<>();
            map.put("message","bad credential");
            map.put("status ",false);
            map.put("error",e.getMessage());

            return new ResponseEntity<>(map, HttpStatus.NOT_FOUND);
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);
         UserDetailsImpl  userDetails= (UserDetailsImpl) authentication.getPrincipal();
//        String jwt = jwtUtils.generateTokenFromUserName(userDetails);
        ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(userDetails);
        List<String> roles =userDetails.getAuthorities().stream().map(item->item.getAuthority()).collect(Collectors.toList());

        UserLoginResponse loginResponse=new UserLoginResponse(userDetails.getId() ,loginRequest.getUsername() , roles);

//        return new ResponseEntity<>(loginResponse,HttpStatus.OK);
        return  ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,jwtCookie.toString()).body(loginResponse);

    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody  SignupRequest signupRequest){

        if(userRepository.existsByUserName(signupRequest.getUsername())){
           return ResponseEntity.badRequest().body(new MessageResponse("Error :Username is already taken"));
        }

        if(userRepository.existsByEmail(signupRequest.getUsername())){
            return ResponseEntity.badRequest().body(new MessageResponse("Error :Email is already taken"));
        }

        User user =new User(signupRequest.getUsername(),
                             signupRequest.getEmail(),
                             encoder.encode(signupRequest.getPassword())
                             );

        Set<String> strRoles=signupRequest.getRole();

        Set<Role> roles=new HashSet<>();

        if(strRoles ==null ){
             Role userRole=roleRepository.findByRoleName(AppRole.ROLE_USER).orElseThrow(()->new RuntimeException("Error :Role is not found"));
             roles.add(userRole);
        }
        else {
       //admin --> ROLE_ADMIN;
       //seller -->ROLE_SELLER;
            strRoles.forEach(role->{

                switch (role) {

                    case "admin":
                        Role adminRole = roleRepository
                                .findByRoleName(AppRole.ROLE_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Error :Role is not found"));
                        roles.add(adminRole);
                        break;

                    case "seller":
                        Role sellerRole = roleRepository
                                .findByRoleName(AppRole.ROLE_SELLER)
                                .orElseThrow(() -> new RuntimeException("Error :Role is not found"));
                        roles.add(sellerRole);
                        break;

                    default:
                        Role userRole = roleRepository.findByRoleName(AppRole.ROLE_USER).orElseThrow(() -> new RuntimeException("Error :Role is not found"));
                        roles.add(userRole);
                        break;

                }

            });

        }
        user.setRoleSet(roles);
        userRepository.save(user);
        return ResponseEntity.ok((new MessageResponse("User Registration Successfully")));
    }

    @GetMapping("/user")
    public ResponseEntity<?> currentUserName(Authentication authentication){

        UserDetailsImpl  userDetails= (UserDetailsImpl) authentication.getPrincipal();
//        String jwt = jwtUtils.generateTokenFromUserName(userDetails);

        List<String> roles =userDetails.getAuthorities().stream().map(item->item.getAuthority()).collect(Collectors.toList());

        UserLoginResponse loginResponse=new UserLoginResponse(userDetails.getId() ,userDetails.getUsername() , roles);

//        return new ResponseEntity<>(loginResponse,HttpStatus.OK);
        return  ResponseEntity.ok()
               .body(loginResponse);



    }

    @PostMapping("/signout")
    public ResponseEntity<?> signoutUser(){

        ResponseCookie cleanCookie=jwtUtils.generateCleanCookie();

        return  ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,cleanCookie.toString()).body(new MessageResponse("You've have been signed out !!"));

    }






}




//---------------------------------------------------
//                FLOW DIAGRAM
//---------------------------------------------------


//                        +----------------+
//                        |   User Login   |
//                        +----------------+
//        |
//v
//          +-------------------------------+
//                  | AuthController (/signin)      |
//          +-------------------------------+
//        |
//v
//        +--------------------------------------+
//                | AuthenticationManager.authenticate() |
//        +--------------------------------------+
//        |
//v
//        +-----------------------------------+
//                | DaoAuthenticationProvider         |
//        | - loads user from DB              |
//        | - checks password (BCrypt)        |
//        +-----------------------------------+
//        |
//v
//          +------------------------------+
//                  | SecurityContextHolder set    |
//        +------------------------------+
//        |
//v
//          +------------------------------+
//                  |    JwtUtils generates JWT    |
//        +------------------------------+
//        |
//v
//          +------------------------------+
//                  |     Response with Token      |
//        +------------------------------+
//
//        ============================================
//
//For protected requests:
//
//User → Sends Request + JWT
//Filter chain activated:
//
//        +----------------------------+
//        |     AuthTokenFilter        |
//        +----------------------------+
//        |
//
//Extract JWT → Validate → Load User
//→ put in SecurityContext
//→ CONTROLLER RUNS

