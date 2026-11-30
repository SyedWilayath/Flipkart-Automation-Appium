# IMDb Mobile Automation Framework

A production‑ready mobile automation framework built with **Java 17**, **Appium 2.x**, **TestNG**, **Maven**, **Page Object Model (POM)**, **Extent Reports**, and **Log4j2**.

---

## Table of Contents
1. [Project Structure](#project-structure)
2. [Prerequisites](#prerequisites)
3. [Setup](#setup)
4. [Running the Tests](#running-the-tests)
5. [Test Reports](#test-reports)
6. [Logging](#logging)
7. [Extending the Framework](#extending-the-framework)
8. [Troubleshooting](#troubleshooting)

---

## Project Structure
```
src/test/java
 ├── base
 │    └── BaseTest.java
 ├── driver
 │    └── DriverFactory.java
 ├── pages
 │    ├── HomePage.java
 │    ├── SearchPage.java
 │    ├── MovieDetailsPage.java
 │    ├── SignInPage.java
 │    └── TopChartsPage.java
 ├── tests
 │    ├── Scenario1_SignInToIMDb.java
 │    ├── Scenario2_VerifyTop10Movie.java
 │    └── Scenario3_CompareMovieRatings.java
 ├── utils
 │    ├── ConfigReader.java
 │    ├── WaitUtils.java
 │    ├── ReportManager.java
 │    ├── ScreenshotUtils.java
 │    ├── LoggerUtils.java
 │    └── (future utilities …)
 └── resources
       └── config.properties

testng.xml               // TestNG suite definition
pom.xml                  // Maven build descriptor
```

---

## Prerequisites
| Tool | Minimum version | How to install |
|------|----------------|----------------|
| **Java** | 17 | https://jdk.java.net/17 |
| **Maven** | 3.8+ | `choco install maven` (Windows) |
| **Android SDK** | API 30 (or higher) | Install via Android Studio or `sdkmanager` |
| **Appium Server** | 2.x | `npm i -g appium` → `appium` |
| **Emulator** (optional) | Pixel 4 API 30 is referenced in `config.properties` | Create via Android Studio `AVD Manager` |
| **Device** (optional) | Real Android device with USB debugging enabled | Ensure `adb devices` lists it |

---

## Setup
1. **Clone the repository** (or copy the generated folder to your workspace).
2. **Open a terminal** at `d:\Appium Mobile`.
3. **Install Maven dependencies**
   ```bash
   mvn clean compile
   ```
4. **Edit `src/test/java/resources/config.properties`** if you:
   - Want to run on a real device (set `emulator=false` and provide `device.name`/`device.udid`).
   - Change the Appium server URL, app package/activity, or explicit‑wait timeout.
5. **Start Appium server** (default URL `http://127.0.0.1:4723/wd/hub`):
   ```bash
   appium
   ```
6. **Launch the emulator** (if using the emulator) or connect your device.

---

## Running the Tests
Execute the full suite with TestNG via Maven:
```bash
mvn test
```
The `testng.xml` suite runs the three scenarios in parallel (2 threads). Adjust `parallel`/`thread-count` in `testng.xml` as needed.

---

## Test Reports
- **Location:** `reports/ExtentReport.html`
- The report contains:
  - Test name & description
  - Step‑by‑step logs (captured via `test.log(Status.INFO, ...)`)
  - Pass/Fail status
  - Screenshots on failure (saved under `reports/screenshots/`)
  - Device details & timestamps (added by `ReportManager`)

Open the HTML file in any browser to view the results.

---

## Logging
Log4j2 is configured through the default `log4j2.xml` placed on the classpath (Maven includes it automatically). All framework classes obtain a logger via:
```java
private static final Logger logger = LoggerUtils.getLogger(MyClass.class);
```
Log statements are emitted for driver lifecycle, page navigation, element interactions, assertions, and failures.

---

## Extending the Framework
1. **Add new page objects** following the same pattern (locators → actions → validation). Keep test logic out of page classes.
2. **Reusable utilities** belong in `src/test/java/utils`. Example: a `JsonReader` for API data.
3. **New test scenarios** can be added under `src/test/java/tests` and referenced in `testng.xml`.
4. **Custom reporting** – extend `ReportManager` or add listeners.

---

## Troubleshooting
- **Driver not starting** – Verify `config.properties` values (device name, udid, app package/activity). Ensure the Appium server is running.
- **Element not found** – Check the resource IDs in the real app; the current IDs are placeholders.
- **Report not generated** – Ensure the `report.path` property points to a writable location and that the `reports/` folder exists (Maven will create it on first run).
- **Logging missing** – Confirm `log4j2.xml` is on the classpath (`src/main/resources` or `src/test/resources`).

---

*Happy testing!*