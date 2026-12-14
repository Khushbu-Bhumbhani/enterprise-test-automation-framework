package com.qa.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class APIConfig {
    public static final String BASE_URL= "https://restful-booker.herokuapp.com";

    public static String getProperty(String key)
    {
        Properties properties=new Properties();
        try (InputStream inputStream=APIConfig.class.getClassLoader()
                .getResourceAsStream("config.properties")){

            properties.load(inputStream);
            String value = properties.getProperty(key);
            if(value==null || value.isBlank())
            {
                throw new RuntimeException("Missing or empty property: "+key);
            }
            return value;
        } catch (IOException e) {
            throw new RuntimeException("config.properties not found");
        }
    }
}
