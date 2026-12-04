package com.qa.tests;

import com.qa.base.BaseTest;
import com.qa.pages.LoginPage;
import com.qa.utils.TestDataReader;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginTests extends BaseTest {
    private LoginPage loginPage;

    @BeforeMethod
    public void initializePage()
    {
        loginPage=new LoginPage(driver);
    }

    @Test
    public void testLogin()
    {
        String username= TestDataReader.getProperty("standard.username");
        String password= TestDataReader.getProperty("standard.password");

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



}
