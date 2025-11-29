package com.testinium.Tests;

import com.testinium.Step.Steps;
import com.testinium.base.BaseTest;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

public class ExampleTest extends BaseTest {

    Steps steps = new Steps();

    @Test
    public void SuccessBasic() {
        steps.goToPage("https://www.amazon.com.tr/");
        steps.clickElement("mainPage");
        steps.sendKeys("searchBox", "laptop");
        steps.waitSeconds(2);
        steps.sendKeys("searchBox", "telefon");
    }

    @Test
    public void Success() {
        steps.goToPage("https://www.amazon.com.tr/");
        steps.clickElement("mainPage");
        steps.sendKeys("searchBox", "laptop");
        steps.waitSeconds(2);
        steps.sendKeys("searchBox", "telefon");
        steps.goToPage("https://testinium.io/");
        steps.waitSeconds(2);
        steps.sendKeys("usernameTestinium", "qa@testinium.io");
        steps.sendKeys("passwordTestinium", "Q6XpZ?6GsMbA");
        steps.clickElement("loginTestinium");
        steps.waitForPageToLoad();
    }

    @Test
    public void Fail() {
        steps.goToPage("https://www.amazon.com.tr/");
        steps.clickElement("mainPage");
        steps.sendKeys("searchBox", "laptop");
        steps.waitSeconds(2);
        steps.sendKeys("searchBox", "telefon");
        steps.goToPage("https://testinium.io/");
        steps.clickElement("mainPage");
    }
}
