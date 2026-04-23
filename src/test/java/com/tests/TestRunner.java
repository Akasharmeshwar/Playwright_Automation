package com.tests;

import org.junit.platform.suite.api.IncludeTags;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Playwright Automation Test Suite")
@SelectPackages("com.tests") // Scans this package for tests
@IncludeTags("Regression")    // Change this to "Smoke" or "Regression" as needed
public class TestRunner {
    // This class remains empty. It is used only as a holder for the annotations above.
}