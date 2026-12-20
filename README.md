# GHA DISCOVERY - QA Automation Engineer - Homework Assignment

## Chosen task
**Option 4 - Booking flow**

## Tools and technologies
- Java 17
- Selenium 4
- TestNG
- Maven
- Page Object Model

## Flow covered
Search a hotel and dates -> open the first hotel -> select a room rate -> sign in -> payment page.

The tests stop on the payment page. Card details are never entered and no booking is made.

---

## 1. Setup

### Prerequisites
- JDK 17 or newer
- Maven 3.8 or newer
- Google Chrome (the driver is downloaded automatically by Selenium Manager)
- Internet access to https://www.ghadiscovery.com
- A free GHA DISCOVERY account (the booking flow needs a signed-in user)

### Dependencies (installed by Maven from `pom.xml`)
- selenium-java 4.27.0
- testng 7.10.2
- maven-surefire-plugin 3.5.2

### How to run (step by step)

1. **Check the prerequisites.** Run `java -version` (17 or newer) and `mvn -version` in a terminal. Google Chrome must be installed.
   Internet access is needed on the first run, because Maven downloads Selenium and TestNG.
2. **Open the project.**
   - IntelliJ IDEA: **File -> Open**, select the folder that contains `pom.xml`, and wait until the Maven import finishes.
   - Or open a terminal in that folder.
3. **Enter your own account details** in `src/main/resources/config.properties`:
   `login.email`, `login.password`, `guest.name` and `guest.member.number` (see section 2).
4. **Run the tests.**
   - In a terminal: `mvn clean test`
   - In IntelliJ: right-click `testng.xml` and choose **Run**.
   - Only the tests that need no account (`SearchTest`, `PricingTest`): in IntelliJ, right-click the test class and choose **Run**.
5. **Browser.** Chrome opens and the five tests run one after another. If a CAPTCHA appears during sign-in, solve it by hand
   in the browser window. The test waits up to 2 minutes.
6. **Results.**
   - The console prints one line per check, for example `PASS | Grand total | expected: 2272.62 | actual: 2272.62`.
   - The TestNG report is in `target/surefire-reports`.
   - When a test fails, a screenshot is saved in `target/screenshots`.

Any value in `config.properties` can be overridden with `-Dname=value`.

---

## 2. Credentials and test data

### Credentials (not included)
No credentials are included in this project. Before running, enter your own GHA DISCOVERY account details in
`src/main/resources/config.properties`:

| Setting               | Meaning                                              |
|-----------------------|------------------------------------------------------|
| `login.email`         | your account email                                   |
| `login.password`      | your account password                                |
| `guest.name`          | your full name, as shown on the payment page         |
| `guest.member.number` | your membership number, as shown on the payment page |

The same values can also be set as environment variables (`LOGIN_EMAIL`, `LOGIN_PASSWORD`, `GUEST_NAME`, `GUEST_MEMBER_NUMBER`)
or as `-D` options. The lookup order is: `-D` option, environment variable, `config.properties`.
If a value is missing, the sign-in tests stop with the message "Missing private setting: <name>". The search and pricing tests do not need an account.

### Test data (`config.properties`)
| Setting                 | Default                         | Meaning                                  |
|-------------------------|---------------------------------|------------------------------------------|
| `destination`           | Kempinski The Boulevard Dubai   | hotel typed in the search box            |
| `adults`                | 2                               | number of adults                         |
| `checkin.days.ahead`    | 20                              | check-in date = today + this many days   |
| `stay.nights`           | 1                               | check-out = check-in + this many nights  |
| `browser` / `headless`  | chrome / false                  | browser to use                           |
| `explicit.wait.seconds` | 20                              | maximum wait for page elements           |

Dates are calculated from today's date.

---

## 3. What is covered

| Test class        | Type     | Scenario and expected result                                                                                                  |
|-------------------|----------|-------------------------------------------------------------------------------------------------------------------------------|
| `SearchTest`      | Positive | After a search, the results page shows the searched hotel, check-in, check-out, number of nights and number of adults.       |
| `SearchTest`      | Negative | Search with an empty destination: the message "Please enter a city, country, brand or hotel to start searching." is shown and no results page opens. |
| `PricingTest`     | Positive | On the hotel details page, price per night and sub total match the results page, taxes = service charge + VAT + municipality fee, grand total = sub total + taxes. |
| `SignInTest`      | Negative | One wrong-password attempt: "Wrong username or password" is shown, the password field stays visible, the payment page is not reached. |
| `BookingFlowTest` | Positive | A signed-in user reaches the payment page, and hotel, dates, nights, adults, sub total, taxes, grand total and guest details (name, email, member number) match what was selected earlier. |

All checks use soft assertions, so one run reports every failed check. Each check prints a line such as
`PASS | Grand total | expected: 2272.62 | actual: 2272.62`. A screenshot is saved to `target/screenshots` when a test fails.

---

## 4. Framework and structure

Java with Selenium 4, TestNG and Maven, using the Page Object Model: locators and page actions are kept in one class per page,
and all assertions are in the test classes.

```
src/main/java/com/gha/framework
    config/ConfigReader        reads config.properties, -D options and environment variables
    driver/DriverFactory       creates Chrome, Firefox or Edge
    pages/BasePage             shared waits, clicks and text-reading helpers
    pages/HomePage             search form, calendar, guests, Search button
    pages/SearchResultsPage    results list, first hotel
    pages/HotelDetailsPage     room rates, price and fees panel
    pages/SignInModal          sign-in popup, manual CAPTCHA wait
    pages/PaymentPage          booking summary and guest information
    utils/ScreenshotUtil       screenshot on failure
src/main/resources/config.properties
src/test/java/com/gha/tests    BaseTest + SearchTest, PricingTest, SignInTest, BookingFlowTest
testng.xml                     runs the tests one after another
```

---

## 5. Working on the live website

- Tests run one after another (`parallel="none"`). There are no loops over test runs and no load.
- A full run makes 4 hotel searches and 2 sign-in attempts (1 wrong password, 1 correct). Every test starts a fresh browser.
- `SignInTest` makes exactly one failed attempt.
- Bot protection is not bypassed (see reCAPTCHA below).
- No booking or payment is made. No card details are entered.
- No passwords, tokens or personal data are stored in the project. Failure screenshots can show personal data, so `target/` is not part of the submission.

---

## 6. Bugs, observations and restrictions

**Confirmed bugs:** none found.

**Observations**
1. **Rounded price on the results page (minor, needs product confirmation).** The results page shows the first hotel at
   AED 1,855, while the hotel details page shows AED 1,855.20 for the same room and dates. The results page appears to show a
   whole-number price. `PricingTest` therefore allows a difference of up to 1 AED between the two pages, and compares the
   details page with itself exactly (taxes and grand total match to 0.01). In a test environment I would ask the product team
   whether the rounding is intended and tighten the check if it is not.

   ![Results page: AED 1,855](docs/evidence/price-results-page.png)

   ![Hotel details page: AED 1,855.20](docs/evidence/price-details-page.png)

2. **Location permission popup.** The browser asks for location access on first load. A fresh automated browser has no saved
   answer, so it appears on every run. The framework grants the permission before opening the site (Chrome and Edge only).

3. **Generic sign-in error.** A wrong password shows one message, "Wrong username or password. Please try to reset password",
   inside the same popup. The email and password are checked together, so there is no separate "invalid email" test.
   This does not reveal whether an account exists.

**Restrictions**
- **reCAPTCHA on sign-in.** When a CAPTCHA appears, a person has to solve it in the browser window (the test waits up to 2 minutes).
  It is not bypassed. Because of this, the sign-in tests cannot run unattended or headless.
- **Live data.** Hotel availability and prices change, and the tests depend on the first hotel having a bookable rate for the chosen dates.
- **Payment page is the end.** The tests do not enter card details or complete a booking, as the assignment requires.

**Incomplete checks and known weak spots**
- The hotel-name check is not fully independent: the locator is built from the searched name, so it proves the hotel is shown but not that it is the first result.
- Some payment page locators depend on the order of elements (for example the "guest information" rows) and may break if the layout changes.
- Only Chrome has been used for runs. Firefox and Edge are supported in the code but not verified.
- Positive sign-in is covered only as part of the booking flow. Sign-out and other negative sign-in cases (invalid email format, empty fields, locked account) are not covered.

**How I would verify these in a test environment**
- Use test accounts and a test sign-in with the CAPTCHA switched off or replaced by Google's test keys, so sign-in can run unattended and in a pipeline.
- Use a stubbed payment step, so a booking can go all the way through safely.
- Use fixed test hotels and fixed prices, so price checks can be exact.
- Test sign-in lock-out and rate limits with a dedicated account, which is not safe on production.

---

## 7. What I would improve next
1. Ask for stable test attributes (`data-testid`) so locators do not depend on class names and element order.
2. Add a test report (Allure or ExtentReports) and run the suite in CI.
3. Add more negative tests: invalid email format, empty sign-in fields, past dates, no availability.
4. Run several hotels and destinations from a data file.
5. Check prices through the API as well as the UI, and add unit tests for the date and price parsing helpers.
6. Add a sign-out test and a separate positive sign-in test.

---

## 8. AI tools used

**Claude (Anthropic)** was used for:
1. **Creating the basic framework.** Claude generated the first version of the project structure and the first Page Object classes.
   After that, the framework was rewritten into a simpler version that is easier to read and explain.
2. **Writing unique XPaths.** I copied the web elements (HTML) from the pages and asked Claude to write unique XPath locators for them.
3. **Cleaning the code.** I asked Claude to clean up the code: remove unused methods, remove duplicated code and simplify complicated parts.
4. Reviewing the project against the assignment text (for example, checking that no credentials or personal data are in the submitted files).
5. Explaining and fixing errors during development (missing credentials, the location popup, the price rounding difference).

**How I checked the output**
- I ran every test against the live website and read each PASS/FAIL line.
- I ran the tests to confirm that every locator works on the real pages, and fixed the ones that did not.
- I compared the printed values with what I saw on the pages in the browser.
- I investigated failures instead of changing the checks until they passed. For example, the price difference was traced to rounding on the
  results page, written down as an observation, and handled with a deliberate 1 AED tolerance.
- I checked that no credentials or personal data are in the submitted files.
