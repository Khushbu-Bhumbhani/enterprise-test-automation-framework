package com.qa.base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import com.qa.driver.DriverFactory;
import org.testng.annotations.BeforeMethod;

public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod
    protected void setUp()
    {
        driver=DriverFactory.createDriver();
        String url="https://www.saucedemo.com/";
        driver.get(url);
    }

    @AfterMethod
    protected void tearDown()
    {
        if(driver!=null)
        {
            driver.quit();
            driver=null;
        }
    }
}
