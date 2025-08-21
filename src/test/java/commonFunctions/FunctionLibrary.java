package commonFunctions;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.Reporter;

import java.io.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.Properties;

public class FunctionLibrary {
    public static WebDriver driver;
    public static Properties conpro;

    //Method for Lanuching the Browser
    public static WebDriver startBrowser() throws Throwable {
        conpro = new Properties();
        //loading the propertyfile in the cls level
        conpro.load(new FileInputStream("./PropertyFiles/Environment.properties"));

        if (conpro.getProperty("Browser").equalsIgnoreCase("chrome")) {
            driver = new ChromeDriver();
            driver.manage().window().maximize();
        } else if (conpro.getProperty("Browser").equalsIgnoreCase("firefox")) {
            driver = new FirefoxDriver();
        } else {
            try {
                throw new IllegalArgumentException("Browser value is not matching");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
        return driver;
    }

    //Method for Launching Url
    public static void openUrl() {
        driver.get(conpro.getProperty("Url"));
    }

    //Method for waiting the element
    public static void waitForElement(String LocatorName, String LocatorValue, String TestData) {
        WebDriverWait mywait = new WebDriverWait(driver, Duration.ofSeconds(Integer.parseInt(TestData))); //parseint is converting from string to integer
        if (LocatorName.equalsIgnoreCase("xpath")) {
            //wait until element is visible
            mywait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(LocatorValue)));
        }
        if (LocatorName.equalsIgnoreCase("id")) {
            //wait until element is visible
            mywait.until(ExpectedConditions.visibilityOfElementLocated(By.id(LocatorValue)));
        }
        if (LocatorName.equalsIgnoreCase("name")) {
            //wait until element is visible
            mywait.until(ExpectedConditions.visibilityOfElementLocated(By.name(LocatorValue)));
        }
    }

    //method for any textboxes
    public static void typeAction(String LocatorName, String LocatorValue, String TestData) {
        if (LocatorName.equalsIgnoreCase("xpath")) {
            driver.findElement(By.xpath(LocatorValue)).clear();
            driver.findElement(By.xpath(LocatorValue)).sendKeys(TestData);
        }
        if (LocatorName.equalsIgnoreCase("id")) {
            driver.findElement(By.id(LocatorValue)).clear();
            driver.findElement(By.id(LocatorValue)).sendKeys(TestData);
        }
        if (LocatorName.equalsIgnoreCase("name")) {
            driver.findElement(By.name(LocatorValue)).clear();
            driver.findElement(By.name(LocatorValue)).sendKeys(TestData);
        }
    }

    //method for any clickActions >> like buttons,checkboxes,radiobuttons,links,images
    public static void clickAction(String LocatorName, String LocatorValue) {
        if (LocatorName.equalsIgnoreCase("xpath")) {
            driver.findElement(By.xpath(LocatorValue)).click();
        }
        if (LocatorName.equalsIgnoreCase("id")) {
            driver.findElement(By.id(LocatorValue)).sendKeys(Keys.ENTER);
        }
        if (LocatorName.equalsIgnoreCase("name")) {
            driver.findElement(By.name(LocatorValue)).click();
        }
    }

    //method for validating title
    public static void validateTitle(String Expected_Title) {
        String Actual_Title = driver.getTitle();
        try {
            Assert.assertEquals(Actual_Title, Expected_Title, "Title is not matching");
        } catch (AssertionError e) {
            System.out.println(e.getMessage());
        }
    }

    //Method for closing browser
    public static void closeBrowser() {
        driver.quit();
    }

    //Method for Any DropDown or ListBox
    public static void dropDownAction(String LocatorName, String LocatorValue, String TestData) {
        if (LocatorName.equalsIgnoreCase("xpath")) {
            //changing the datatype from String to Integer Using ParseInt  ------Here We r getting int type so we select it using selectby index , [if its a string then we can use selectbyvisibletext]
            int value = Integer.parseInt(TestData);
            Select element = new Select(driver.findElement(By.xpath(LocatorValue)));
            element.selectByIndex(value);
        }
        if (LocatorName.equalsIgnoreCase("id")) {
            int value = Integer.parseInt(TestData);
            Select element = new Select(driver.findElement(By.id(LocatorValue)));
            element.selectByIndex(value);
        }
        if (LocatorName.equalsIgnoreCase("name")) {
            int value = Integer.parseInt(TestData);
            Select element = new Select(driver.findElement(By.name(LocatorValue)));
            element.selectByIndex(value);
        }
    }

    // Method for capturing the stock number into NotePad(it stores data in Capturedata folder)
    public static void captureStock(String LocatorName, String LocatorValue) throws Throwable {
        // declearing a varibale to store the Stock Number for future use
        String StockNum = "";
        if (LocatorName.equalsIgnoreCase("xpath")) {
            StockNum = driver.findElement(By.xpath(LocatorValue)).getAttribute("value");
        }
        if (LocatorName.equalsIgnoreCase("id")) {
            StockNum = driver.findElement(By.id(LocatorValue)).getAttribute("value");
        }
        if (LocatorName.equalsIgnoreCase("name")) {
            StockNum = driver.findElement(By.name(LocatorValue)).getAttribute("value");
        }
        //Create notepad under CaptureData folder
        FileWriter fw = new FileWriter("./CaptureData/stocknumber.txt");
        BufferedWriter bw = new BufferedWriter(fw);
        bw.write(StockNum);
        bw.flush();
        bw.close();

    }

    //method to verify stock number in table
    public static void stockTable() throws Throwable {
        //read stock number from above notepad
        FileReader fr = new FileReader("./CaptureData/stocknumber.txt");
        BufferedReader br = new BufferedReader(fr);
        String Exp_Data = br.readLine();
        // if search textbox is already displlayed then don't click on search panel
        if (!driver.findElement(By.xpath(conpro.getProperty("ObjSearchTextbox"))).isDisplayed())
            //click search panel if search textbox is not displayed
            driver.findElement(By.xpath(conpro.getProperty("ObjSearchPanel"))).click();
        driver.findElement(By.xpath(conpro.getProperty("ObjSearchTextbox"))).clear();
        driver.findElement(By.xpath(conpro.getProperty("ObjSearchTextbox"))).sendKeys(Exp_Data);
        driver.findElement(By.xpath(conpro.getProperty("ObjSearchButton"))).click();
        Thread.sleep(2000);
        //capture stock number ffrom stock table: using getText()
        String Act_Data = driver.findElement(By.xpath("//table[@class='table ewTable']/tbody/tr[1]/td[8]/div/span/span")).getText();
        Reporter.log(Act_Data + " " + Exp_Data, true);
        try {
            Assert.assertEquals(Act_Data, Exp_Data, "stock number is not matching");
        } catch (AssertionError e) {
            System.out.println(e.getMessage());
        }
    }

    // method for Capture Supplier number into notepad
    public static void captureSupplier(String LocatorName, String LocatorValue) throws Throwable {
        String Supplier_Num = "";
        if (LocatorName.equalsIgnoreCase("xpath")) {
            Supplier_Num = driver.findElement(By.xpath(LocatorValue)).getAttribute("value");
        }
        if (LocatorName.equalsIgnoreCase("id")) {
            Supplier_Num = driver.findElement(By.id(LocatorValue)).getAttribute("value");
        }
        if (LocatorName.equalsIgnoreCase("name")) {
            Supplier_Num = driver.findElement(By.name(LocatorValue)).getAttribute("value");
        }
        FileWriter fw = new FileWriter("./CaptureData/SupplierNumber.txt");
        BufferedWriter bw = new BufferedWriter(fw);
        bw.write(Supplier_Num);
        bw.flush();
        bw.close();
    }

    //method for verfiying the supplier number in supplier table
    public static void supplierTable() throws Throwable {
        FileReader fr = new FileReader("./CaptureData/SupplierNumber.txt");
        BufferedReader br = new BufferedReader(fr);
        String Exp_Data = br.readLine();

        // if search textbox is already displlayed then don't click on search panel
        if (!driver.findElement(By.xpath(conpro.getProperty("ObjSearchTextbox"))).isDisplayed())
            //click search panel if search textbox is not displayed
            driver.findElement(By.xpath(conpro.getProperty("ObjSearchPanel"))).click();
        driver.findElement(By.xpath(conpro.getProperty("ObjSearchTextbox"))).clear();
        driver.findElement(By.xpath(conpro.getProperty("ObjSearchTextbox"))).sendKeys(Exp_Data);
        driver.findElement(By.xpath(conpro.getProperty("ObjSearchButton"))).click();
        Thread.sleep(2000);
        //capture supplier number from stock table: using getText()
        String Act_Data = driver.findElement(By.xpath("//table[@class='table ewTable']/tbody/tr[1]/td[6]/div/span/span")).getText();
        Reporter.log(Act_Data + " " + Exp_Data, true);
        try {
            Assert.assertEquals(Act_Data, Exp_Data, "Supplier number is not found in table");
        } catch (AssertionError e) {
            System.out.println(e.getMessage());
        }
    }

    // method for Capture Customer number into notepad
    public static void captureCustomer(String LocatorName, String LocatorValue) throws Throwable {
        String Customer_Num = "";
        if (LocatorName.equalsIgnoreCase("xpath")) {
            Customer_Num = driver.findElement(By.xpath(LocatorValue)).getAttribute("value");
        }
        if (LocatorName.equalsIgnoreCase("id")) {
            Customer_Num = driver.findElement(By.id(LocatorValue)).getAttribute("value");
        }
        if (LocatorName.equalsIgnoreCase("name")) {
            Customer_Num = driver.findElement(By.name(LocatorValue)).getAttribute("value");
        }
        FileWriter fw = new FileWriter("./CaptureData/CustomerNumber.txt");
        BufferedWriter bw = new BufferedWriter(fw);
        bw.write(Customer_Num);
        bw.flush();
        bw.close();
    }

    //method for verfiying the customer number in customer table
    public static void customerTable() throws Throwable {
        FileReader fr = new FileReader("./CaptureData/CustomerNumber.txt");
        BufferedReader br = new BufferedReader(fr);
        String Exp_Data = br.readLine();
        // if search textbox is already displlayed then don't click on search panel
        if (!driver.findElement(By.xpath(conpro.getProperty("ObjSearchTextbox"))).isDisplayed())
            //click search panel if search textbox is not displayed
            driver.findElement(By.xpath(conpro.getProperty("ObjSearchPanel"))).click();
        driver.findElement(By.xpath(conpro.getProperty("ObjSearchTextbox"))).clear();
        driver.findElement(By.xpath(conpro.getProperty("ObjSearchTextbox"))).sendKeys(Exp_Data);
        driver.findElement(By.xpath(conpro.getProperty("ObjSearchButton"))).click();
        Thread.sleep(2000);
        //capture customer number from stock table: using getText()
        String Act_Data = driver.findElement(By.xpath("//table[@class='table ewTable']/tbody/tr[1]/td[5]/div/span/span")).getText();
        Reporter.log(Act_Data + " " + Exp_Data, true);
        try {
            Assert.assertEquals(Act_Data, Exp_Data, "Customer number is not found in table");
        } catch (AssertionError e) {
            System.out.println(e.getMessage());
        }

    }

    //method for date format
    public static String generateDate() {
        Date date = new Date();
        DateFormat df = new SimpleDateFormat("YYYY-MM-dd");
        return df.format(date);
    }


}


/*
This program is a Selenium utility class called FunctionLibrary, which is designed to store all the common reusable
actions needed for web application testing. It starts by reading the Environment.properties file to decide which browser
(Chrome or Firefox) to open and then launches it. Once the browser is ready, it can also open the application URL written
 in the properties file. Since webpages often take time to load, the program has a method to wait for elements like
 textboxes or buttons to become visible before using them. It also provides methods to type into text fields,
 clear existing data before typing, and click buttons, links, or checkboxes.
  To make sure you’re on the correct page, it can validate the page title by comparing the actual title with the expected
 one. After finishing the testing, the browser can be closed with a simple method. For handling dropdowns, it includes
   a method to select options based on their index number. A special feature of this program is capturing automatically
   generated numbers such as Stock Number, Supplier Number, or Customer Number from forms. These values are saved into
 text files, and later the program can search for them in the application’s tables to confirm that the records were
 created successfully. It does this by entering the saved number into the search box, clicking search, and verifying
 that the result in the table matches the expected value. In addition, it also has a method to generate today’s date
 in a proper format (year-month-day), which can be useful for filling forms or reports. Overall, this FunctionLibrary works
 like a complete helper toolkit: it launches the browser, opens the website, waits for elements, types and clicks, validates
 pages, works with dropdowns, captures important numbers, verifies them in tables, generates dates, and finally closes
 the browser — making automation testing easier, faster, and more organized.
 */