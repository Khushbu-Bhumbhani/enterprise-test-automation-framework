package com.qa.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
public class FrameworkSetupTest {

    @Test
    public void firstTest()
    {
        System.out.println("Automation Framework is initialized!");
        Assert.assertEquals("SDET","SDET","Framework role validation failed");

    }
}
