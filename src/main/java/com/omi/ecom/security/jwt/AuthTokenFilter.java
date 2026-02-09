package com.omi.ecom.security.jwt;

import com.omi.ecom.security.services.UserDetailServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AuthTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailServiceImpl userDetailsService;

     private static final Logger logger= LoggerFactory.getLogger(AuthTokenFilter.class);



    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        logger.debug("AuthTokenFilter called for URI ;{} ",request.getRequestURI());

      try{

       String jwt=parseJwt(request);
       if(jwt!=null&& jwtUtils.validateJwtToken(jwt)){

           String username=jwtUtils.getUserNameFromJwtToken(jwt);
           UserDetails userDetails=userDetailsService.loadUserByUsername(username);
             //  USED TO GET THE ROLES OF THE USER ----> userDetails.getAuthorities()
           UsernamePasswordAuthenticationToken authenticationObj =new UsernamePasswordAuthenticationToken
                   (userDetails,null,userDetails.getAuthorities() );

//           Adds request-specific details (IP, session ID, etc.) to the authentication object.
           authenticationObj
                   .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

           SecurityContextHolder.getContext().setAuthentication(authenticationObj);
           logger.debug("Roles ");
       }

   }catch (Exception e){

       logger.error("Cannot set user authentication :{}  ",e.getMessage());

   }
   filterChain.doFilter(request,response);


    }

   public  String parseJwt(HttpServletRequest request){
//        String jwt=jwtUtils.getJwtFromHeader(request);
       String jwt=jwtUtils.getJwtFromCookies(request);


       logger.debug("AuthTokenFilter .java :{} ",jwt);

        return jwt;

   }
}
