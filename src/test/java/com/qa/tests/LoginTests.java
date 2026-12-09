package com.qa.tests;

import com.qa.base.BaseTest;
import com.qa.pages.LoginPage;
import com.qa.utils.TestDataReader;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;

public class LoginTests extends BaseTest {
    private LoginPage loginPage;

    @BeforeMethod
    public void initializePage()
    {
        loginPage=new LoginPage(driver);
    }

    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginData()
    {
        String username_data_1=TestDataReader.getProperty("invalid.username");
        String password_data_1=TestDataReader.getProperty("common.password");
        String username_data_2=TestDataReader.getProperty("standard.username");
        String password_data_2=TestDataReader.getProperty("invalid.password");

        return new Object[][]{
                {username_data_1,password_data_1},
                {username_data_2,password_data_2}
        };
    }

    @Test
    public void testLogin()
    {
        String username= TestDataReader.getProperty("standard.username");
        String password= TestDataReader.getProperty("common.password");

        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLogin();

        Assert.assertTrue(
                loginPage.getCurrentUrl().contains("/inventory.html"),
                "Login Failed: unexpected url"
        );

        Assert.assertTrue(
                loginPage.isInventoryPageDisplayed(),
                "inventory page heading was not displayed"
        );

    }

    @Test(dataProvider = "invalidLoginData")
    public void testInvalidLoginData(String username,String password)
    {
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLogin();

        Assert.assertEquals(loginPage.getErrorMessage(),
                "Epic sadface: Username and password do not match any user in this service",
                "Login Failed: Invalid user name or password");
    }
}
