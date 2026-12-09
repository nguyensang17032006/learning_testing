package com.mycompany._02;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TestHelper {

    private final WebDriver driver;
    private final String baseUrl;

    public TestHelper(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public WebElement findElementBySelector(String selector) {
        return driver.findElement(By.cssSelector(selector));
    }

    public List<WebElement> findElementsBySelector(String selector) {
        return driver.findElements(By.cssSelector(selector));
    }

    public void go(String path) {
        if (path == null || path.trim().isEmpty()) {
            driver.get(baseUrl);
            return;
        }
        String cleanBase = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String cleanPath = path.startsWith("/") ? path : "/" + path;
        driver.get(cleanBase + cleanPath);
    }

    public void waitForUrlContains(String fraction) {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains(fraction));
    }

    public void cleanDirectory(String dirPath) {
        File dir = new File(dirPath);
        if (dir.exists() && dir.listFiles() != null) {
            for (File f : dir.listFiles()) {
                f.delete();
            }
        } else {
            dir.mkdirs();
        }
    }

    public String captureScreenshot(String testName) {
        try {
            int index = 1;
            File destFile;
            do {
                String fileName = String.format("%s_%02d.png", testName, index++);
                destFile = new File("TestCaseFail/" + fileName);
            } while (destFile.exists());

            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(srcFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return destFile.getPath().replace("\\", "/");
        } catch (Exception e) {
            System.err.println("Không thể chụp ảnh màn hình: " + e.getMessage());
            return null;
        }
    }

    public Object[][] readCSV(String fileName) throws IOException {
        String filePath = "BlackBoxData/" + fileName;
        List<String[]> rows = new ArrayList<>();
        String csvSplitRegex = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                String[] columns = line.split(csvSplitRegex, -1);
                for (int i = 0; i < columns.length; i++) {
                    columns[i] = columns[i].trim().replaceAll("^\"|\"$", "");
                }
                rows.add(columns);
            }
        }
        return rows.toArray(new Object[0][]);
    }


    public void login(String username, String password) {
        go("account");

        WebElement usernameInput = findElementBySelector("#username");
        usernameInput.clear();
        usernameInput.sendKeys(username);

        WebElement passwordInput = findElementBySelector("#password");
        passwordInput.clear();
        passwordInput.sendKeys(password);

        findElementBySelector("button[name='login']").click();
    }


    public void search(String keyword) {
        go("store");

        WebElement searchInput = findElementBySelector("#woocommerce-product-search-field-0");
        searchInput.clear();
        searchInput.sendKeys(keyword);

        findElementBySelector("form.woocommerce-product-search button[type='submit']").click();
    }

    public void searchWithEnter(String keyword) {
        go("store");

        WebElement searchInput = findElementBySelector("#woocommerce-product-search-field-0");
        searchInput.clear();
        searchInput.sendKeys(keyword, Keys.ENTER);
    }


    public void addToCart(String productName) {
        go("store");
        for (WebElement product : findElementsBySelector("ul.products li.product")) {
            String title = product.findElement(By.cssSelector("h2.woocommerce-loop-product__title")).getText().trim();
            if (title.equalsIgnoreCase(productName.trim())) {
                WebElement addBtn = product.findElement(By.cssSelector("a.add_to_cart_button"));
                addBtn.click();
                new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.attributeContains(addBtn, "class", "added"));
                return;
            }
        }
        throw new RuntimeException("Không tìm thấy sản phẩm: " + productName);
    }

    public WebElement getCartRow(String productName) {
        for (WebElement row : findElementsBySelector("tr.woocommerce-cart-form__cart-item")) {
            String name = row.findElement(By.cssSelector("td.product-name a")).getText().trim();
            if (name.equalsIgnoreCase(productName.trim())) {
                return row;
            }
        }
        return null;
    }

    public boolean isProductInCart(String productName) {
        return getCartRow(productName) != null;
    }

    public int getCartRowCount() {
        return findElementsBySelector("tr.woocommerce-cart-form__cart-item").size();
    }

    public String getProductQuantityInCart(String productName) {
        return getCartRow(productName).findElement(By.cssSelector("td.product-quantity input.qty")).getAttribute("value").trim();
    }

    public String getProductSubtotalInCart(String productName) {
        return getCartRow(productName).findElement(By.cssSelector("td.product-subtotal")).getText().trim();
    }

    public void updateProductQuantityInCart(String productName, String quantity) {
        WebElement qtyInput = getCartRow(productName).findElement(By.cssSelector("td.product-quantity input.qty"));
        qtyInput.clear();
        qtyInput.sendKeys(quantity);

        WebElement updateBtn = findElementBySelector("button[name='update_cart']");
        
        if (updateBtn.isEnabled()) {
            updateBtn.click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.stalenessOf(updateBtn));
        }
    }

    public void removeProductFromCart(String productName) {
        WebElement row = getCartRow(productName);
        row.findElement(By.cssSelector("td.product-remove a.remove")).click();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.stalenessOf(row));
    }

    public String getCartTotalsSubtotal() {
        return findElementBySelector("tr.cart-subtotal td").getText().trim();
    }


    public void waitForCheckoutOverlayDone() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".blockUI.blockOverlay")));
    }

    public void fillBillingForm(String firstName, String lastName, String country,
            String address, String city, String state, String postcode, String phone, String email) {
        WebElement fnInput = findElementBySelector("#billing_first_name");
        fnInput.clear();
        fnInput.sendKeys(firstName);

        WebElement lnInput = findElementBySelector("#billing_last_name");
        lnInput.clear();
        lnInput.sendKeys(lastName);

        if (country != null && !country.trim().isEmpty()) {
            new Select(findElementBySelector("#billing_country")).selectByVisibleText(country.trim());
            waitForCheckoutOverlayDone();
        }

        WebElement addrInput = findElementBySelector("#billing_address_1");
        addrInput.clear();
        addrInput.sendKeys(address);

        WebElement cityInput = findElementBySelector("#billing_city");
        cityInput.clear();
        cityInput.sendKeys(city);

        if (state != null && !state.trim().isEmpty()) {
            List<WebElement> stateSelects = findElementsBySelector("select#billing_state");
            if (!stateSelects.isEmpty() && stateSelects.get(0).isDisplayed()) {
                new Select(stateSelects.get(0)).selectByVisibleText(state.trim());
            } else {
                List<WebElement> stateInputs = findElementsBySelector("input#billing_state");
                if (!stateInputs.isEmpty() && stateInputs.get(0).isDisplayed()) {
                    stateInputs.get(0).clear();
                    stateInputs.get(0).sendKeys(state);
                }
            }
            waitForCheckoutOverlayDone();
        }

        List<WebElement> zipInputs = findElementsBySelector("#billing_postcode");
        if (!zipInputs.isEmpty() && zipInputs.get(0).isDisplayed()) {
            zipInputs.get(0).clear();
            zipInputs.get(0).sendKeys(postcode);
        }

        WebElement phoneInput = findElementBySelector("#billing_phone");
        phoneInput.clear();
        phoneInput.sendKeys(phone);

        WebElement emailInput = findElementBySelector("#billing_email");
        emailInput.clear();
        emailInput.sendKeys(email);
    }

    public void fillDefaultValidBillingForm() {
        fillBillingForm(
                "Sang", "Nguyen", "United States (US)",
                "123 Main Street", "San Francisco", "California",
                "94105", "0901234567", "sangtest@gmail.com"
        );
    }

    public void selectPaymentMethod(String methodCode) {
        // methodCode trên askomdch.com: "bacs" (Direct bank transfer) hoặc "cod" (Cash on delivery)
        waitForCheckoutOverlayDone();
        WebElement radio = findElementBySelector("#payment_method_" + methodCode.trim());
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", radio);
        waitForCheckoutOverlayDone();
    }

    public void placeOrder() {
        waitForCheckoutOverlayDone();
        WebElement placeOrderBtn = findElementBySelector("#place_order");
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", placeOrderBtn);
    }

    public void applyCouponOnCheckout(String couponCode) {
        findElementBySelector("a.showcoupon").click();
        WebElement couponInput = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#coupon_code")));
        couponInput.clear();
        couponInput.sendKeys(couponCode);
        findElementBySelector("button[name='apply_coupon']").click();
        waitForCheckoutOverlayDone();
    }

    public String getCheckoutOrderTotal() {
        return findElementBySelector("tr.order-total td strong .woocommerce-Price-amount").getText().trim();
    }

    public String getCheckoutOrderSubtotal() {
        return findElementBySelector("tr.cart-subtotal td .woocommerce-Price-amount").getText().trim();
    }
}
