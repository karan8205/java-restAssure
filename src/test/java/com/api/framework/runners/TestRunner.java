package com.api.framework.runners;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(features = "src/test/java/com/api/framework/features", glue = "com.api.framework.stepdefinitions", plugin = {
        "pretty", "html:target/cucumber-reports.html", "json:target/cucumber.json" }, monochrome = true)
public class TestRunner {
}
