package com.mycompany._02;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import static org.testng.Assert.assertEquals;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class EcommerceTest {

    WebDriver driver;
    ExtentReports extent;
    ExtentTest test;
    TestHelper helper;

    private final String BASE_URL = "https://askomdch.com/";

    @BeforeClass
    public void setUpClass() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        helper = new TestHelper(driver, BASE_URL);
        helper.cleanDirectory("TestCaseFail");
        new File("Reports").mkdirs();

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter("Reports/TestReport.html");
        sparkReporter.config().setTheme(Theme.STANDARD);
        sparkReporter.config().setDocumentTitle("Automation Test Report");
        sparkReporter.config().setReportName("Kết quả kiểm thử tự động - EcommerceTest");

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);
    }

    @BeforeMethod
    public void setUpMethod(Method method, Object[] testData) {
        String testName = method.getName();
        if (testData != null && testData.length > 0) {
            testName += " - Data: " + Arrays.toString(testData);
        }
        test = extent.createTest(testName);

        driver.manage().deleteAllCookies();
        driver.get(BASE_URL);
    }

    @DataProvider(name = "Data_TC01")
    public Object[][] getDataTC01() throws IOException {
        return helper.readCSV("FileData_TC01.csv");
    }

    // Đăng nhập thành công bằng username
    @Test(dataProvider = "Data_TC01")
    public void testCase01(String username, String password) {
        helper.login(username, password);

        String act = helper.findElementBySelector(".woocommerce-MyAccount-content p:first-of-type").getText().trim();
        assertEquals(act, "Hello " + username + " (not " + username + "? Log out)");
    }

    @DataProvider(name = "Data_TC02")
    public Object[][] getDataTC02() throws IOException {
        return helper.readCSV("FileData_TC02.csv");
    }

    // Sai mật khẩu
    @Test(dataProvider = "Data_TC02")
    public void testCase02(String username, String password) {
        helper.login(username, password);

        String act = helper.findElementBySelector(".woocommerce-error li").getText().trim();
        assertEquals(act, "Error: The password you entered for the username " + username + " is incorrect. Lost your password?");
    }

    @DataProvider(name = "Data_TC03")
    public Object[][] getDataTC03() throws IOException {
        return helper.readCSV("FileData_TC03.csv");
    }

    // Username không tồn tại
    @Test(dataProvider = "Data_TC03")
    public void testCase03(String username, String password) {
        helper.login(username, password);

        String act = helper.findElementBySelector(".woocommerce-error li").getText().trim();
        assertEquals(act, "Unknown username. Check again or try your email address.");
    }

    // Bỏ trống username
    @Test
    public void testCase04() {
        helper.login("", "Test@12345");

        String act = helper.findElementBySelector(".woocommerce-error li").getText().trim();
        assertEquals(act, "Error: Username is required.");
    }

    // Bỏ trống password
    @Test
    public void testCase05() {
        helper.login("testuser01", "");

        String act = helper.findElementBySelector(".woocommerce-error li").getText().trim();
        assertEquals(act, "Error: The password field is empty.");
    }

    // Bỏ trống username và password
    @Test
    public void testCase06() {
        helper.login("", "");

        String act = helper.findElementBySelector(".woocommerce-error li").getText().trim();
        assertEquals(act, "Error: Username is required.");
    }

    // Username chỉ chứa khoảng trắng
    @Test
    public void testCase07() {
        helper.login("  ", "Test@12345");

        String act = helper.findElementBySelector(".woocommerce-error li").getText().trim();
        assertEquals(act, "Error: Username is required.");
    }

    // Password chỉ chứa khoảng trắng
    @Test
    public void testCase08() {
        String username = "testuser01";
        helper.login(username, "  ");

        String act = helper.findElementBySelector(".woocommerce-error li").getText().trim();
        assertEquals(act, "Error: The password you entered for the username " + username + " is incorrect. Lost your password?");
    }

    @DataProvider(name = "Data_TC09")
    public Object[][] getDataTC09() throws IOException {
        return helper.readCSV("FileData_TC09.csv");
    }

    // Username có khoảng trắng ở đầu hoặc cuối
    @Test(dataProvider = "Data_TC09")
    public void testCase09(String username, String password) {
        helper.login(username, password);

        String cleanUser = username.trim();
        String act = helper.findElementBySelector(".woocommerce-MyAccount-content p:first-of-type").getText().trim();
        assertEquals(act, "Hello " + cleanUser + " (not " + cleanUser + "? Log out)");
    }

    @DataProvider(name = "Data_TC10")
    public Object[][] getDataTC10() throws IOException {
        return helper.readCSV("FileData_TC10.csv");
    }

    // Password có khoảng trắng ở đầu hoặc cuối
    @Test(dataProvider = "Data_TC10")
    public void testCase10(String username, String password) {
        helper.login(username, password);

        String act = helper.findElementBySelector(".woocommerce-error li").getText().trim();
        assertEquals(act, "Error: The password you entered for the username " + username + " is incorrect. Lost your password?");
    }

    @DataProvider(name = "Data_TC11")
    public Object[][] getDataTC11() throws IOException {
        return helper.readCSV("FileData_TC11.csv");
    }

    // Username không phân biệt hoa/thường
    @Test(dataProvider = "Data_TC11")
    public void testCase11(String username, String password) {
        helper.login(username, password);

        String act = helper.findElementBySelector(".woocommerce-MyAccount-content p:first-of-type").getText().trim();
        assertEquals(act, "Hello " + username.toLowerCase() + " (not " + username.toLowerCase() + "? Log out)");
    }


    @DataProvider(name = "Data_TC12")
    public Object[][] getDataTC12() throws IOException {
        return helper.readCSV("FileData_TC12.csv");
    }

    // Tìm tên sản phẩm chính xác
    @Test(dataProvider = "Data_TC12")
    public void testCase12(String keyword) {
        helper.search(keyword);

        String act = helper.findElementBySelector("h1.product_title").getText().trim();
        assertEquals(act, keyword.trim());
    }

    @DataProvider(name = "Data_TC13")
    public Object[][] getDataTC13() throws IOException {
        return helper.readCSV("FileData_TC13.csv");
    }

    // Tìm một phần tên sản phẩm
    @Test(dataProvider = "Data_TC13")
    public void testCase13(String keyword) {
        helper.search(keyword);
        helper.waitForUrlContains("?s=");

        List<WebElement> products = helper.findElementsBySelector("ul.products li.product h2.woocommerce-loop-product__title");
        boolean isAllMatch = !products.isEmpty();
        for (WebElement product : products) {
            if (!product.getText().trim().toLowerCase().contains(keyword.trim().toLowerCase())) {
                isAllMatch = false;
                break;
            }
        }
        assertEquals(isAllMatch, true);
    }

    @DataProvider(name = "Data_TC14")
    public Object[][] getDataTC14() throws IOException {
        return helper.readCSV("FileData_TC14.csv");
    }

    // Tìm kiếm sản phẩm không tồn tại
    @Test(dataProvider = "Data_TC14")
    public void testCase14(String keyword) {
        helper.search(keyword);

        String act = helper.findElementBySelector(".woocommerce-info").getText().trim();
        assertEquals(act, "No products were found matching your selection.");
    }

    // Bỏ trống ô tìm kiếm
    @Test
    public void testCase15() {
        helper.search("");
        helper.waitForUrlContains("?s=");

        int actProductCount = helper.findElementsBySelector("ul.products li.product").size();
        assertEquals(actProductCount, 0);
    }

    @DataProvider(name = "Data_TC16")
    public Object[][] getDataTC16() throws IOException {
        return helper.readCSV("FileData_TC16.csv");
    }

    // Tìm kiếm có khoảng trắng đầu/cuối
    @Test(dataProvider = "Data_TC16")
    public void testCase16(String keyword) {
        helper.search(keyword);

        String act = helper.findElementBySelector("h1.product_title").getText().trim();
        assertEquals(act, keyword.trim());
    }

    @DataProvider(name = "Data_TC17")
    public Object[][] getDataTC17() throws IOException {
        return helper.readCSV("FileData_TC17.csv");
    }

    // Tìm kiếm không phân biệt hoa/thường
    @Test(dataProvider = "Data_TC17")
    public void testCase17(String keyword) {
        helper.search(keyword);

        String act = helper.findElementBySelector("h1.product_title").getText().trim();
        assertEquals(act, "Blue Shoes");
    }

    // Tìm kiếm chỉ chứa khoảng trắng
    @Test
    public void testCase18() {
        helper.search("  ");
        helper.waitForUrlContains("?s=");

        int actProductCount = helper.findElementsBySelector("ul.products li.product").size();
        assertEquals(actProductCount, 0);
    }

    @DataProvider(name = "Data_TC19")
    public Object[][] getDataTC19() throws IOException {
        return helper.readCSV("FileData_TC19.csv");
    }

    // Tìm kiếm bằng ký tự đặc biệt
    @Test(dataProvider = "Data_TC19")
    public void testCase19(String keyword) {
        helper.search(keyword);

        String act = helper.findElementBySelector(".woocommerce-info").getText().trim();
        assertEquals(act, "No products were found matching your selection.");
    }

    // Tìm kiếm bằng phím Enter
    @Test
    public void testCase20() {
        helper.searchWithEnter("Anchor Bracelet");

        String act = helper.findElementBySelector(".woocommerce-info").getText().trim();
        assertEquals(act, "No products were found matching your selection.");
    }

    // Thêm một sản phẩm vào giỏ
    @Test
    public void testCase21() {
        helper.addToCart("Anchor Bracelet");
        helper.go("cart");

        assertEquals(helper.getCartRowCount(), 2);
    }

    // Thêm nhiều sản phẩm khác nhau
    @Test
    public void testCase22() {
        helper.addToCart("Basic Blue Jeans");
        helper.addToCart("Anchor Bracelet");
        helper.go("cart");

        boolean actual = helper.isProductInCart("Basic Blue Jeans") && helper.isProductInCart("Anchor Bracelet");
        assertEquals(actual, true);
    }

    @DataProvider(name = "Data_TC23")
    public Object[][] getDataTC23() throws IOException {
        return helper.readCSV("FileData_TC23.csv");
    }

    // Thêm cùng một sản phẩm nhiều lần
    @Test(dataProvider = "Data_TC23")
    public void testCase23(String productName, String timesStr) {
        int times = Integer.parseInt(timesStr.trim());
        for (int i = 0; i < times; i++) {
            helper.addToCart(productName);
        }
        helper.go("cart");

        assertEquals(helper.getCartRowCount(), 1);
        assertEquals(helper.getProductQuantityInCart(productName), String.valueOf(times));
    }

    @DataProvider(name = "Data_TC24")
    public Object[][] getDataTC24() throws IOException {
        return helper.readCSV("FileData_TC24.csv");
    }

    // Cập nhật số lượng hợp lệ
    @Test(dataProvider = "Data_TC24")
    public void testCase24(String productName, String newQty, String expectedSubtotal) {
        helper.addToCart(productName);
        helper.go("cart");

        helper.updateProductQuantityInCart(productName, newQty);

        String actMsg = helper.findElementBySelector(".woocommerce-message").getText().trim();
        assertEquals(actMsg, "Cart updated.");
        assertEquals(helper.getProductQuantityInCart(productName), newQty.trim());
        assertEquals(helper.getProductSubtotalInCart(productName), expectedSubtotal.trim());
    }

    @DataProvider(name = "Data_TC25")
    public Object[][] getDataTC25() throws IOException {
        return helper.readCSV("FileData_TC25.csv");
    }

    // Cập nhật số lượng không hợp lệ
    @Test(dataProvider = "Data_TC25")
    public void testCase25(String invalidQty, String expectedInputValue, String expectedValidationMsg, String expectedSubtotal) {
        String productName = "Anchor Bracelet";
        helper.addToCart(productName);
        helper.go("cart");

        WebElement qtyInput = helper.getCartRow(productName).findElement(By.cssSelector("td.product-quantity input.qty"));
        qtyInput.clear();
        qtyInput.sendKeys(invalidQty);

        WebElement updateBtn = helper.findElementBySelector("button[name='update_cart']");
        if (updateBtn.isEnabled()) {
            updateBtn.click();
        }

        // Lấy giá trị thực tế trong ô input và thông báo HTML5 validation (nếu có)
        String actInputValue = qtyInput.getAttribute("value").trim();
        String actValidationMsg = qtyInput.getAttribute("validationMessage").trim();

        assertEquals(actInputValue, expectedInputValue.trim());
        assertEquals(actValidationMsg, expectedValidationMsg.trim());
        assertEquals(helper.getProductSubtotalInCart(productName), expectedSubtotal.trim());
    }

    // Xóa một sản phẩm khỏi giỏ
    @Test
    public void testCase26() {
        helper.addToCart("Basic Blue Jeans");
        helper.addToCart("Anchor Bracelet");
        helper.go("cart");

        helper.removeProductFromCart("Basic Blue Jeans");

        String actMsg = helper.findElementBySelector(".woocommerce-message").getText().trim();
        assertEquals(actMsg.contains("“Basic Blue Jeans” removed."), true);
        assertEquals(helper.isProductInCart("Basic Blue Jeans"), false);
        assertEquals(helper.isProductInCart("Anchor Bracelet"), true);
        assertEquals(helper.getProductQuantityInCart("Anchor Bracelet"), "1");
        assertEquals(helper.getProductSubtotalInCart("Anchor Bracelet"), "$10.00");
    }

    // Xóa sản phẩm cuối cùng
    @Test
    public void testCase27() {
        helper.addToCart("Anchor Bracelet");
        helper.go("cart");

        helper.removeProductFromCart("Anchor Bracelet");

        String actEmptyMsg = helper.findElementBySelector(".cart-empty.woocommerce-info").getText().trim();
        boolean hasReturnBtn = helper.findElementBySelector(".return-to-shop a").isDisplayed();

        assertEquals(actEmptyMsg, "No items in your cart.");
        assertEquals(hasReturnBtn, true);
    }

    // Hoàn tác việc xóa sản phẩm (Undo)
    @Test
    public void testCase28() {
        helper.addToCart("Basic Blue Jeans");
        helper.addToCart("Anchor Bracelet");
        helper.go("cart");

        helper.removeProductFromCart("Basic Blue Jeans");

        WebElement undoLink = helper.findElementBySelector(".woocommerce-message a.restore-item");
        undoLink.click();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.stalenessOf(undoLink));

        assertEquals(helper.isProductInCart("Basic Blue Jeans"), true);
        assertEquals(helper.getProductQuantityInCart("Basic Blue Jeans"), "1");
        assertEquals(helper.getCartTotalsSubtotal(), "$40.00");
    }

    // Kiểm tra subtotal của một sản phẩm
    @Test
    public void testCase29() {
        helper.addToCart("Basic Blue Jeans");
        helper.addToCart("Basic Blue Jeans");
        helper.go("cart");

        assertEquals(helper.getProductSubtotalInCart("Basic Blue Jeans"), "$60.00");
    }

    // Kiểm tra tổng tiền khi có nhiều sản phẩm
    @Test
    public void testCase30() {
        helper.addToCart("Basic Blue Jeans");
        helper.addToCart("Anchor Bracelet");
        helper.addToCart("Anchor Bracelet");
        helper.go("cart");

        assertEquals(helper.getProductSubtotalInCart("Basic Blue Jeans"), "$30.00");
        assertEquals(helper.getProductSubtotalInCart("Anchor Bracelet"), "$20.00");
        assertEquals(helper.getCartTotalsSubtotal(), "$50.00");
    }

    // Kiểm tra tổng tiền sau khi xóa sản phẩm
    @Test
    public void testCase31() {
        helper.addToCart("Basic Blue Jeans");
        helper.addToCart("Anchor Bracelet");
        helper.addToCart("Anchor Bracelet");
        helper.go("cart");

        helper.removeProductFromCart("Basic Blue Jeans");

        assertEquals(helper.getCartTotalsSubtotal(), "$20.00");
    }

    // Giỏ hàng trống
    @Test
    public void testCase32() {
        helper.go("cart");

        String act = helper.findElementBySelector(".cart-empty.woocommerce-info").getText().trim();
        assertEquals(act, "Your cart is currently empty.");
    }

    // Nút Return to shop
    @Test
    public void testCase33() {
        helper.go("cart");

        helper.findElementBySelector(".return-to-shop a").click();

        assertEquals(driver.getCurrentUrl(), "https://askomdch.com/");
    }

    // Giữ giỏ hàng khi chuyển trang
    @Test
    public void testCase34() {
        helper.addToCart("Anchor Bracelet");
        helper.go("cart");
        helper.go("store");
        helper.go("cart");

        assertEquals(helper.getCartRowCount(), 1);
    }

    // Giữ giỏ hàng sau khi tải lại trang
    @Test
    public void testCase35() {
        helper.addToCart("Anchor Bracelet");
        helper.go("cart");

        helper.updateProductQuantityInCart("Anchor Bracelet", "2");
        driver.navigate().refresh();

        assertEquals(helper.getProductQuantityInCart("Anchor Bracelet"), "3");
    }

    // Biểu tượng giỏ hàng cập nhật số lượng
    @Test
    public void testCase36() {
        helper.addToCart("Anchor Bracelet");
        helper.addToCart("Blue Shoes");
        helper.go("cart");

        String badgeCount = helper.findElementBySelector(".ast-cart-menu-wrap .count").getText().trim();
        assertEquals(badgeCount, "3");
    }

    // Đi đến Checkout từ giỏ hàng
    @Test
    public void testCase37() {
        helper.addToCart("Anchor Bracelet");
        helper.go("cart");

        helper.findElementBySelector(".wc-proceed-to-checkout a.checkout-button").click();

        assertEquals(driver.getCurrentUrl(), "https://askomdch.com/checkout/");
    }

    @DataProvider(name = "Data_TC38")
    public Object[][] getDataTC38() throws IOException {
        return helper.readCSV("FileData_TC38.csv");
    }

    // Thiếu thông tin bắt buộc
    @Test(dataProvider = "Data_TC38")
    public void testCase38(String firstName, String lastName, String address,
            String city, String postcode, String phone, String email, String expectedError) {
        helper.addToCart("Anchor Bracelet");
        helper.go("checkout");

        helper.fillBillingForm(firstName, lastName, "United States (US)",
                address, city, "California", postcode, phone, email);
        helper.placeOrder();

        String actError = helper.findElementBySelector("ul.woocommerce-error li").getText().trim();
        assertEquals(actError, expectedError.trim());
    }

    @DataProvider(name = "Data_TC39")
    public Object[][] getDataTC39() throws IOException {
        return helper.readCSV("FileData_TC39.csv");
    }

    // Email sai định dạng
    @Test(dataProvider = "Data_TC39")
    public void testCase39(String invalidEmail) {
        helper.addToCart("Anchor Bracelet");
        helper.go("checkout");

        helper.fillDefaultValidBillingForm();
        WebElement emailInput = helper.findElementBySelector("#billing_email");
        emailInput.clear();
        emailInput.sendKeys(invalidEmail);
        helper.placeOrder();

        String actError = helper.findElementBySelector("ul.woocommerce-error li").getText().trim();
        assertEquals(actError, "Invalid billing email address");
    }

    @DataProvider(name = "Data_TC40")
    public Object[][] getDataTC40() throws IOException {
        return helper.readCSV("FileData_TC40.csv");
    }

    // Số điện thoại sai định dạng
    @Test(dataProvider = "Data_TC40")
    public void testCase40(String invalidPhone, String expectedError) {
        helper.addToCart("Anchor Bracelet");
        helper.go("checkout");

        helper.fillDefaultValidBillingForm();
        WebElement phoneInput = helper.findElementBySelector("#billing_phone");
        phoneInput.clear();
        phoneInput.sendKeys(invalidPhone);
        helper.placeOrder();

        String actError = helper.findElementBySelector("ul.woocommerce-error li").getText().trim();
        assertEquals(actError, expectedError.trim());
    }

    @DataProvider(name = "Data_TC41")
    public Object[][] getDataTC41() throws IOException {
        return helper.readCSV("FileData_TC41.csv");
    }

    // Mã ZIP/Postcode không hợp lệ
    @Test(dataProvider = "Data_TC41")
    public void testCase41(String invalidPostcode, String expectedError) {
        helper.addToCart("Anchor Bracelet");
        helper.go("checkout");

        helper.fillDefaultValidBillingForm();
        WebElement zipInput = helper.findElementBySelector("#billing_postcode");
        zipInput.clear();
        zipInput.sendKeys(invalidPostcode);
        helper.placeOrder();

        String actError = helper.findElementBySelector("ul.woocommerce-error li").getText().trim();
        assertEquals(actError, expectedError.trim());
    }

    // Mã giảm giá không hợp lệ
    @Test
    public void testCase42() {
        helper.addToCart("Anchor Bracelet");
        helper.go("checkout");

        String totalBefore = helper.getCheckoutOrderTotal();
        helper.applyCouponOnCheckout("INVALID2026");

        String actError = helper.findElementBySelector("ul.woocommerce-error li").getText().trim();
        String totalAfter = helper.getCheckoutOrderTotal();

        assertEquals(actError, "Coupon \"invalid2026\" does not exist!");
        assertEquals(totalAfter, totalBefore);
    }

    // Áp dụng mã giảm giá khi để trống
    @Test
    public void testCase43() {
        helper.addToCart("Anchor Bracelet");
        helper.go("checkout");

        String totalBefore = helper.getCheckoutOrderTotal();
        helper.applyCouponOnCheckout("");

        String actError = helper.findElementBySelector("ul.woocommerce-error li").getText().trim();
        String totalAfter = helper.getCheckoutOrderTotal();

        assertEquals(actError, "Coupon code is required.");
        assertEquals(totalAfter, totalBefore);
    }

    // Kiểm tra thông tin đơn hàng trên Checkout khớp với Cart
    @Test
    public void testCase44() {
        helper.addToCart("Basic Blue Jeans");
        helper.addToCart("Anchor Bracelet");
        helper.addToCart("Anchor Bracelet");
        helper.go("checkout");

        List<WebElement> items = helper.findElementsBySelector("tr.cart_item");
        assertEquals(items.size(), 2);

        String item1Name = items.get(0).findElement(By.cssSelector("td.product-name")).getText().replaceAll("\\s+", " ").trim();
        String item1Sub = items.get(0).findElement(By.cssSelector("td.product-total")).getText().trim();

        String item2Name = items.get(1).findElement(By.cssSelector("td.product-name")).getText().replaceAll("\\s+", " ").trim();
        String item2Sub = items.get(1).findElement(By.cssSelector("td.product-total")).getText().trim();

        assertEquals(item1Name, "Basic Blue Jeans × 1");
        assertEquals(item1Sub, "$30.00");
        assertEquals(item2Name, "Anchor Bracelet × 2");
        assertEquals(item2Sub, "$20.00");
        assertEquals(helper.getCheckoutOrderSubtotal(), "$50.00");
    }

    // Kiểm tra tổng đơn hàng
    @Test
    public void testCase45() {
        helper.addToCart("Anchor Bracelet");
        helper.go("checkout");

        assertEquals(helper.getCheckoutOrderTotal(), "$999.00");
    }

    @DataProvider(name = "Data_TC46")
    public Object[][] getDataTC46() throws IOException {
        return helper.readCSV("FileData_TC46.csv");
    }

    // Chọn phương thức thanh toán
    @Test(dataProvider = "Data_TC46")
    public void testCase46(String methodCode, String expectedDesc) {
        helper.addToCart("Anchor Bracelet");
        helper.go("checkout");

        helper.selectPaymentMethod(methodCode);

        boolean isSelected = helper.findElementBySelector("#payment_method_" + methodCode.trim()).isSelected();
        String actDesc = helper.findElementBySelector("div.payment_method_" + methodCode.trim() + " p").getText().trim();

        assertEquals(isSelected, true);
        assertEquals(actDesc, expectedDesc.trim());
    }

    @DataProvider(name = "Data_TC47")
    public Object[][] getDataTC47() throws IOException {
        return helper.readCSV("FileData_TC47.csv");
    }

    // Đặt hàng thành công
    @Test(dataProvider = "Data_TC47")
    public void testCase47(String firstName, String lastName, String country, String address,
            String city, String state, String postcode, String phone, String email, String paymentCode) {
        helper.addToCart("Anchor Bracelet");
        helper.go("checkout");

        helper.fillBillingForm(firstName, lastName, country, address, city, state, postcode, phone, email);
        helper.selectPaymentMethod(paymentCode);
        helper.placeOrder();

        helper.waitForUrlContains("order-received");

        String actThankYou = helper.findElementBySelector(".woocommerce-thankyou-order-received").getText().trim();
        String orderNumber = helper.findElementBySelector("li.woocommerce-order-overview__order strong").getText().trim();

        assertEquals(actThankYou, "Thank you. Your order has been received.");
        assertEquals(!orderNumber.isEmpty(), true);
    }

    // Thông tin trên trang xác nhận đơn hàng
    @Test
    public void testCase48() {
        helper.addToCart("Anchor Bracelet");
        helper.go("checkout");

        helper.fillDefaultValidBillingForm();
        helper.selectPaymentMethod("cod");
        helper.placeOrder();

        helper.waitForUrlContains("order-received");

        String orderNumber = helper.findElementBySelector("li.woocommerce-order-overview__order strong").getText().trim();
        String orderDate = helper.findElementBySelector("li.woocommerce-order-overview__date strong").getText().trim();
        String orderTotal = helper.findElementBySelector("li.woocommerce-order-overview__total strong").getText().trim();
        String paymentMethod = helper.findElementBySelector("li.woocommerce-order-overview__payment-method strong").getText().trim();
        String productLine = helper.findElementBySelector("table.order_details td.product-name").getText().replaceAll("\\s+", " ").trim();

        assertEquals(!orderNumber.isEmpty(), true);
        assertEquals(!orderDate.isEmpty(), true);
        assertEquals(orderTotal.contains("$10.00"), true);
        assertEquals(paymentMethod, "Cash on delivery");
        assertEquals(productLine, "Anchor Bracelet × 1");
    }

    // Giỏ hàng được làm trống sau khi đặt hàng thành công
    @Test
    public void testCase49() {
        helper.addToCart("Anchor Bracelet");
        helper.go("checkout");

        helper.fillDefaultValidBillingForm();
        helper.selectPaymentMethod("cod");
        helper.placeOrder();

        helper.waitForUrlContains("order-received");
        helper.go("cart");

        String actEmptyMsg = helper.findElementBySelector(".cart-empty.woocommerce-info").getText().trim();
        String badgeCount = helper.findElementBySelector(".ast-cart-menu-wrap .count").getText().trim();

        assertEquals(actEmptyMsg, "Your cart is currently empty.");
        assertEquals(badgeCount, "0");
    }

    // Không đặt hàng khi giỏ rỗng
    @Test
    public void testCase50() {
        helper.go("checkout");

        int checkoutFormCount = helper.findElementsBySelector("form.checkout").size();
        String actEmptyMsg = helper.findElementBySelector(".cart-empty.woocommerce-info").getText().trim();

        assertEquals(checkoutFormCount, 0);
        assertEquals(actEmptyMsg, "Your cart is currently empty.");
    }

    @AfterMethod
    public void tearDownMethod(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            String screenshotPath = helper.captureScreenshot(result.getName());

            test.log(Status.FAIL, "Test Case FAILED: " + result.getName());
            test.log(Status.FAIL, result.getThrowable());
            if (screenshotPath != null) {
                test.addScreenCaptureFromPath("../" + screenshotPath);
            }
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            test.log(Status.PASS, "Test Case PASSED: " + result.getName());
        } else if (result.getStatus() == ITestResult.SKIP) {
            test.log(Status.SKIP, "Test Case SKIPPED: " + result.getName());
        }
    }

    @AfterClass
    public void tearDownClass() {
        if (driver != null) {
            driver.quit();
        }
        if (extent != null) {
            extent.flush();
        }
    }
}
