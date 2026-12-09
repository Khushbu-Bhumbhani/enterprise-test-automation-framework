package com.qa.tests;

import com.qa.base.BaseTest;
import com.qa.pages.LoginPage;
import com.qa.utils.TestDataReader;
import org.testng.Assert;
import org.testng.ITest;
import org.slf4j.Logger;
import com.qa.utils.LoggerUtil;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;

public class LoginTests extends BaseTest implements ITest {
    private LoginPage loginPage;
    private String testName;

    private static final Logger logger= LoggerUtil.getLogger(LoginTests.class);

    @BeforeMethod
    public void initializePage() {
        loginPage = new LoginPage(driver);
    }

    @Override
    public String getTestName() {
        return testName;
    }

    @DataProvider(name = "loginScenarios")
    public Object[][] loginScenarios() {
        String invalidUsername = TestDataReader.getProperty("invalid.username");
        String commonPassword = TestDataReader.getProperty("common.password");
        String standardUsername = TestDataReader.getProperty("standard.username");
        String invalidPassword = TestDataReader.getProperty("invalid.password");
        String lockoutUsername = TestDataReader.getProperty("lockedout.username");

        return new Object[][]{
                {"Invalid username", invalidUsername, commonPassword,"Epic sadface: Username and password do not match any user in this service"},
                {"Invalid password", standardUsername, invalidPassword,"Epic sadface: Username and password do not match any user in this service"},
                {"Empty username","",commonPassword,"Epic sadface: Username is required"},
                {"Empty password",standardUsername,"","Epic sadface: Password is required"},
                {"Empty username and password","","","Epic sadface: Username is required"},
                {"Locked-out user", lockoutUsername,commonPassword,"Epic sadface: Sorry, this user has been locked out."}

        };
    }

    @Test
    public void testLogin() {
        String username = TestDataReader.getProperty("standard.username");
        String password = TestDataReader.getProperty("common.password");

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

    @Test(dataProvider = "loginScenarios")
    public void testLoginScenarios(String scenario, String username, String password,String expectedErrorMessage) {
        testName=scenario;
        logger.info("Running scenario: {}",scenario);


        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLogin();

        Assert.assertEquals(loginPage.getErrorMessage(),
                expectedErrorMessage,
                "unexpected error message from scenario:"+scenario);
    }
}
