package driverFactory;

import com.relevantcodes.extentreports.ExtentReports;
import com.relevantcodes.extentreports.ExtentTest;
import com.relevantcodes.extentreports.LogStatus;
import commonFunctions.FunctionLibrary;
import org.apache.poi.ss.formula.functions.T;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;
import utils.ExcelFileUtils;

public class AppTest {
   String fileinputpath = "./DataTables/DataEngine.xlsx";
   String fileoutputpath = "./DataTables/HybridResults.xlsx";
   ExtentReports reports;
   ExtentTest logger;
   String TCSheet = "MasterTestCases";
   WebDriver driver;

   @Test
   public void startTest() throws Throwable {
      String Module_Pass = "";
      String Module_Fail="";

      //create obj for excelfileutils class
      ExcelFileUtils xl = new ExcelFileUtils(fileinputpath);
      int rc = xl.rowCount(TCSheet);
      //iterate all rows in TCSheet(mastertestcase)
      for (int i = 0; i <= rc; i++) {
         if (xl.getCellData(TCSheet, i, 2).equalsIgnoreCase("Y")) {
            //read testcases from from tcsheet(mastertestcases)
            String TCModule = xl.getCellData(TCSheet, i, 1);

            // define html path
            reports = new ExtentReports("./target/ExtentReports/" + TCModule +"---"+ FunctionLibrary.generateDate()+ ".html");
            logger = reports.startTest(TCModule);

            //iterate all rows in TCModule(iterating each and every stp in each testcase)
            for (int j = 1; j <= xl.rowCount(TCModule); j++)
            {
               //call cells from TCModule
               String Description = xl.getCellData(TCModule, j, 0);
               String ObjectType = xl.getCellData(TCModule, j, 1);
               String LName = xl.getCellData(TCModule, j, 2);
               String LValue = xl.getCellData(TCModule, j, 3);
               String TData = xl.getCellData(TCModule, j, 4);

               try {

                  if (ObjectType.equalsIgnoreCase("startBrowser")) {
                     driver = FunctionLibrary.startBrowser();
                     logger.log(LogStatus.INFO, Description);
                  }
                  if (ObjectType.equalsIgnoreCase("openUrl")) {
                     FunctionLibrary.openUrl();
                     logger.log(LogStatus.INFO, Description);
                  }
                  if (ObjectType.equalsIgnoreCase("")) {
                     FunctionLibrary.waitForElement(LName, LValue, TData);
                     logger.log(LogStatus.INFO, Description);
                  }
                  if (ObjectType.equalsIgnoreCase("typeAction")) {
                     FunctionLibrary.typeAction(LName, LValue, TData);
                     logger.log(LogStatus.INFO, Description);
                  }
                  if (ObjectType.equalsIgnoreCase("clickAction")) {
                     FunctionLibrary.clickAction(LName, LValue);
                     logger.log(LogStatus.INFO, Description);
                  }
                  if (ObjectType.equalsIgnoreCase("validateTitle")) {
                     FunctionLibrary.validateTitle(TData);
                     logger.log(LogStatus.INFO, Description);
                  }
                  if (ObjectType.equalsIgnoreCase("closeBrowser")) {
                     FunctionLibrary.closeBrowser();
                     logger.log(LogStatus.INFO, Description);
                  }
                  if (ObjectType.equalsIgnoreCase("dropDownAction")) {
                     FunctionLibrary.dropDownAction(LName,LValue, TData);
                     logger.log(LogStatus.INFO, Description);
                  }
                  if (ObjectType.equalsIgnoreCase("captureStock")) {
                     FunctionLibrary.captureStock(LName,LValue);
                     logger.log(LogStatus.INFO, Description);
                  }
                  if (ObjectType.equalsIgnoreCase("stockTable")) {
                     FunctionLibrary.stockTable();
                     logger.log(LogStatus.INFO, Description);
                  }
                  if (ObjectType.equalsIgnoreCase("captureSupplier")) {
                     FunctionLibrary.captureSupplier(LName,LValue);
                     logger.log(LogStatus.INFO, Description);
                  }
                  if (ObjectType.equalsIgnoreCase("supplierTable")) {
                     FunctionLibrary.supplierTable();
                     logger.log(LogStatus.INFO, Description);
                  }
                  if (ObjectType.equalsIgnoreCase("captureCustomer")) {
                     FunctionLibrary.captureCustomer(LName,LValue);
                     logger.log(LogStatus.INFO, Description);
                  }
                  if (ObjectType.equalsIgnoreCase("customerTable")) {
                     FunctionLibrary.customerTable();
                     logger.log(LogStatus.INFO, Description);
                  }


                  //write as pass into TCModule sheet for method
                  xl.setCelldata(TCModule,j,5,"Pass",fileoutputpath);
                  logger.log(LogStatus.PASS, Description);
                  Module_Pass="True";

               } catch (Exception e)
               {
                  System.out.println(e.getMessage());
                  //write as fail into TCModule sheet for method
                  xl.setCelldata(TCModule,j,5,"Fail",fileoutputpath);
                  logger.log(LogStatus.FAIL, Description);
                  Module_Fail="False";
               }
               if(Module_Pass.equalsIgnoreCase("True"))
               {
                  //write as pass into tcsheet if all test steps are passed in  testcase(tcmodule)
                  xl.setCelldata(TCSheet, i,3, "Pass", fileoutputpath);
               }
               if(Module_Fail.equalsIgnoreCase("False"))
               {
                  //write as pass into tcsheet if all test steps are passed in  testcase(tcmodule)
                  xl.setCelldata(TCSheet, i,3, "Fail", fileoutputpath);

               }
               reports.endTest(logger);
               reports.flush();
            }

         }
         else
         {
            //which ever testcase is flag to N write as blocked in TCSheet(mastertestcase)
            xl.setCelldata(TCSheet, i, 3, "Blocked", fileoutputpath);
         }
      }


   }

}

/*
This program is a Hybrid Framework Test Execution Engine that runs automated test cases based on instructions
written in an Excel file. The class AppTest first defines paths for input (DataEngine.xlsx) and output (HybridResults.xlsx)
 Excel files, as well as report generation using ExtentReports for HTML reports.
 The startTest() method begins execution by creating an object of ExcelFileUtils to read the master test case sheet
 (MasterTestCases). For each row in the master sheet, if the flag is marked as “Y” (Yes), it means that test case should
 be executed. The program then picks the corresponding test case module (a sheet inside the Excel) and creates a new Extent
 Report for that module. It reads each test step from the sheet, such as the step description, object type
 (what action to perform), locator name, locator value, and test data. Based on the ObjectType,
 it dynamically calls the respective method from the FunctionLibrary class
 (like startBrowser, openUrl, typeAction, clickAction, dropDownAction, validateTitle, captureStock, etc.).
  Each step is logged in the Extent Report and also updated in the output Excel sheet as Pass or Fail depending on whether
  the action was executed successfully or an exception occurred. If all steps in a module pass, the master test case sheet
 is marked as Pass; otherwise, it is marked as Fail. If a test case is flagged as “N” in the master sheet,
 it is not executed and instead marked as Blocked. Finally, all reports are flushed, meaning saved as HTML files.
 In short, this program is the driver script that controls execution of test cases, logs results, generates reports,
  and updates Excel sheets, making it the heart of a data-driven hybrid test automation framework.
 */
