package com.omi.ecom.Util;
import com.omi.ecom.Model.User;
import com.omi.ecom.security.services.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class AuthUtil {

    @Autowired
    UserRepository userRepository;

    public String loggedInEmail(){
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();

        User user=userRepository
                .findByUserName(authentication.getName())
                .orElseThrow(()->new UsernameNotFoundException("UserNot found "));

        return user.getEmail();

    }

    public User loggedInUser() {
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();

        User user=userRepository
                .findByUserName(authentication.getName())
                .orElseThrow(()->new UsernameNotFoundException("UserNot found "));
        return user;

    }
    public Long loggedInUserId() {
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();

        User user=userRepository
                .findByUserName(authentication.getName())
                .orElseThrow(()->new UsernameNotFoundException("UserNot found "));
        return user.getUserId();

    }




}
