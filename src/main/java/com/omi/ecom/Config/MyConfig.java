package com.omi.ecom.Config;
import com.omi.ecom.Model.Category;
import com.omi.ecom.Payload.CategoryDTO;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MyConfig {

//    @Bean
//public ModelMapper modelMapper(){
//
//    return new ModelMapper();
//}

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();

        // IMPORTANT FIX → skip categoryId during mapping
        mapper.typeMap(CategoryDTO.class, Category.class)
                .addMappings(m -> m.skip(Category::setCategoryId));

        return mapper;
    }

}
