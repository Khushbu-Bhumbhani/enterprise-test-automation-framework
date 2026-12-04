package com.qa.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class TestDataReader {

    private static final String TEST_DATA_FILE="testdata/login-data.properties";

    public static String getProperty(String key)
    {
        Properties properties=new Properties();
        try(InputStream input= TestDataReader.class.
                getClassLoader().getResourceAsStream(TEST_DATA_FILE)) {
            if(input==null)
            {
                throw new IllegalStateException(
                        "Unable to find test data file:login-data.properties");
            }

            properties.load(input);
            String value=properties.getProperty(key);
            if(value == null)
            {
                throw new IllegalArgumentException(
                        "Missing Test Data property: "+key
                );
            }
            return value;
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load test data file:"+TEST_DATA_FILE
            );
        }

    }
}
