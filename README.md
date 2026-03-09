# Amazon.in Automation Framework

![Java](https://img.shields.io/badge/Java-11%2B-blue)
![Selenium](https://img.shields.io/badge/Selenium-4.x-brightgreen)
![TestNG](https://img.shields.io/badge/TestNG-Framework-orange)
![Maven](https://img.shields.io/badge/Build-Maven-red)

End-to-end UI automation framework for Amazon.in built with Selenium, TestNG, and Maven using Page Object Model (POM).

## Overview

This framework covers key Amazon.in user journeys including homepage validation, search scenarios, login checks, and signup initiation flow with dynamic data from configuration.

## Tech Stack

- Java 11+
- Selenium 4
- TestNG
- Maven
- WebDriverManager

## Repository Structure

```text
pom.xml
testng.xml
src/
  main/
    java/
      base/
        BaseClass.java
      config/
        ConfigReader.java
      Pages/
        Homepage.java
        LoginPage.java
        Signuppage.java
    resources/
      config.properties
  test/
    java/
      amazon/
        HomePageTC.java
        LoginPageTC.java
        SuiteExecutionListener.java
```

## Prerequisites

- Java JDK 11 or later
- Maven 3.8+
- Google Chrome (latest stable recommended)
- Internet connection (tests run against live `https://www.amazon.in/`)

## Configuration

All runtime values are controlled via:
`src/main/resources/config.properties`

Example:

```properties
browser=chrome
baseUrl=https://www.amazon.in/
implicitWaitSeconds=10
pageLoadTimeoutSeconds=30

searchProduct=iphone
validEmail=testuser@example.com
validPassword=Password@123
invalidEmail=wronguser@example.com
invalidPassword=WrongPassword@123
signupMobileNumber=9782017696
```

## Scenarios Covered

- Homepage load and primary UI checks
- Product search (positive and negative)
- Navigation menu, cart, footer, language validation
- Login page navigation and invalid login behavior
- Signup start flow: `Account & Lists -> Start here`
- Dynamic mobile number entry from `config.properties`
- Continue click and next-step validation (OTP/CVF/sign-in/register)

## Manual OTP Step

OTP verification is intentionally manual.

Framework behavior:
- Enters configured mobile number
- Clicks Continue
- Validates navigation to next expected step
- Prints message for manual OTP handover

## Run Tests

Run full suite:

```bash
mvn clean test
```

Run homepage tests only:

```bash
mvn -Dtest=amazon.HomePageTC test
```

Run login tests only:

```bash
mvn -Dtest=amazon.LoginPageTC test
```

## Execution Messages

Custom execution logs are enabled:

- After homepage class completion:
`===== HomePage Test Cases Completed Successfully =====`
- After full suite completion:
`===== Complete Test Run Finished =====`

## Troubleshooting

- If signup/login flow redirects unexpectedly, re-run once. Amazon can intermittently trigger anti-bot checks.
- Keep browser and driver compatibility updated.
- If locators fail after UI updates, revise page object locators in `src/main/java/Pages/`.

## Disclaimer

This project automates publicly accessible UI flows for learning and testing purposes. Respect target site terms and usage policies.
