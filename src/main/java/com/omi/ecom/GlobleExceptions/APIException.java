package com.omi.ecom.GlobleExceptions;

public class APIException  extends  RuntimeException {

//   public  static  final  long serialVersion=1L;

    public APIException(){
    }
    public APIException(String message){
       super(message);
    }


}
