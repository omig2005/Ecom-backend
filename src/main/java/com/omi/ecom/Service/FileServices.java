package com.omi.ecom.Service;

import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public interface FileServices {
    String uplodeImage(String path, MultipartFile image) throws IOException;
}
