package com.omi.ecom.GlobleExceptions;


import com.omi.ecom.Payload.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.MethodValidationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

//👉This class catches errors thrown anywhere in your application
// and sends a clean, proper HTTP response to the client.

@RestControllerAdvice
public class MyGlobalExceptionHandler {


//👉 This happens when:
//
//    @NotBlank
//    @Size(min = 3)
//👉 Returns 400 BAD REQUEST


    @ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<Map<String,String>>MethodArgumentNotValidException(MethodArgumentNotValidException e){

    Map<String,String>hashMap=new HashMap<>();

   e.getBindingResult().getAllErrors().forEach(err-> {

       String fieldName=((FieldError)err).getField();
       String message=err.getDefaultMessage();

       hashMap.put(fieldName,message);

   });
   return new ResponseEntity<>(hashMap, HttpStatus.BAD_REQUEST);


}


@ExceptionHandler(ResourceNotFoundException.class)
public ResponseEntity<ApiResponse> myResourceNotFound(ResourceNotFoundException e){


        String message=e.getMessage();
        ApiResponse  apiResponseMessage=new ApiResponse(message,false);
        return new ResponseEntity<>(apiResponseMessage,HttpStatus.NOT_FOUND);

}

@ExceptionHandler(APIException.class)
    public ResponseEntity<ApiResponse> myAPIException(APIException e){

        String message=e.getMessage();
    ApiResponse  apiResponseMessage=new ApiResponse(message,false);
        return new ResponseEntity<>(apiResponseMessage,HttpStatus.NOT_FOUND);

    }
}
