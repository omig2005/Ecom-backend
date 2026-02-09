package com.omi.ecom.Service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServicesImpl implements FileServices{

    @Override
    public String uplodeImage(String path, MultipartFile image) throws IOException {

        //File name of current /original file
        String originalName=image.getOriginalFilename();

        //Generate a unique file Name

        String randomId= UUID.randomUUID().toString();

        // randomId =1234 and filename = maven.jpg  --->  1234.jpg
        String fileName =randomId.concat(originalName.substring(originalName.lastIndexOf(".")));
        String filePath=path+ File.separator+ fileName;

        //Check if the path exist and if not then create
        File folder=new File(path);
        if(!folder.exists()){
            folder.mkdir();
        }

        //Upload to server
        Files.copy(image.getInputStream(), Paths.get(filePath));

        //return fileName
        return fileName;

    }

}
