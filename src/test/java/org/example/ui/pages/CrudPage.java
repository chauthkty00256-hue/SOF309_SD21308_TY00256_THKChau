package org.example.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

/**
 * Page Object cho màn hình CRUD Kho Sản phẩm & Dịch vụ của Quản lý (/manager/kho-dich-vu).
 * Bao phủ đầy đủ 4 thao tác: Create (Thêm mới), Read (Tìm kiếm), Update (Chỉnh sửa), Delete (Xóa mềm).
 */
public class CrudPage extends BasePage {

    private static final String PATH = "/manager/kho-dich-vu";

    // Search / Read
    private static final By SEARCH_INPUT = By.cssSelector("input[name='search']");
    private static final By SEARCH_FORM_SUBMIT = By.cssSelector("form[action$='/manager/kho-dich-vu'][method='GET'] button[type='submit']");

    // Create (#addModal)
    private static final By OPEN_ADD_MODAL_BTN = By.cssSelector("button[onclick='openAddModal()']");
    private static final By ADD_MODAL = By.id("addModal");
    private static final By ADD_SKU = By.id("addSkuCode");
    private static final By ADD_NAME = By.cssSelector("#addModal input[name='tenSanPham']");
    private static final By ADD_CATEGORY = By.cssSelector("#addModal select[name='danhMucID']");
    private static final By ADD_UNIT = By.cssSelector("#addModal input[name='donViTinh']");
    private static final By ADD_IMPORT_PRICE = By.cssSelector("#addModal input[name='giaNhap']");
    private static final By ADD_SALE_PRICE = By.cssSelector("#addModal input[name='donGia']");
    private static final By ADD_STOCK = By.cssSelector("#addModal input[name='soLuongTon']");
    private static final By ADD_DESC = By.cssSelector("#addModal input[name='moTa']");
    private static final By ADD_SUBMIT_BTN = By.cssSelector("#addModal button[type='submit']");

    // Update (#editModal)
    private static final By FIRST_EDIT_BTN = By.cssSelector("button[onclick*='openEditModal']");
    private static final By EDIT_MODAL = By.id("editModal");
    private static final By EDIT_NAME = By.id("editTenSanPham");
    private static final By EDIT_SALE_PRICE = By.id("editDonGia");
    private static final By EDIT_SUBMIT_BTN = By.cssSelector("#editModal button[type='submit']");

    // Delete (#customConfirmModal)
    private static final By FIRST_DELETE_BTN = By.cssSelector("button[onclick*='confirmDelete']");
    private static final By CONFIRM_DELETE_BTN = By.id("customConfirmSubmitBtn");

    public CrudPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public CrudPage open() {
        openPath(PATH);
        waitVisible(SEARCH_INPUT);
        return this;
    }

    public CrudPage search(String keyword) {
        type(SEARCH_INPUT, keyword);
        jsClick(SEARCH_FORM_SUBMIT);
        waitVisible(SEARCH_INPUT);
        return this;
    }

    public CrudPage createProduct(String sku, String name, String unit,
                                  int importPrice, int salePrice, int stock, String description) {
        jsClick(OPEN_ADD_MODAL_BTN);
        waitVisible(ADD_MODAL);

        type(ADD_SKU, sku);
        type(ADD_NAME, name);

        WebElement catSelectEl = waitVisible(ADD_CATEGORY);
        Select catSelect = new Select(catSelectEl);
        if (catSelect.getOptions().size() > 1) {
            catSelect.selectByIndex(1);
        } else if (!catSelect.getOptions().isEmpty()) {
            catSelect.selectByIndex(0);
        }

        type(ADD_UNIT, unit);
        type(ADD_IMPORT_PRICE, String.valueOf(importPrice));
        type(ADD_SALE_PRICE, String.valueOf(salePrice));
        type(ADD_STOCK, String.valueOf(stock));
        type(ADD_DESC, description);

        jsClick(ADD_SUBMIT_BTN);
        wait.until(d -> d.getCurrentUrl().contains(PATH));
        waitVisible(SEARCH_INPUT);
        return this;
    }

    public CrudPage editFirstProduct(String updatedName, int updatedSalePrice) {
        jsClick(FIRST_EDIT_BTN);
        waitVisible(EDIT_MODAL);

        type(EDIT_NAME, updatedName);
        type(EDIT_SALE_PRICE, String.valueOf(updatedSalePrice));

        jsClick(EDIT_SUBMIT_BTN);
        wait.until(d -> d.getCurrentUrl().contains(PATH));
        waitVisible(SEARCH_INPUT);
        return this;
    }

    public CrudPage deleteFirstProduct(String expectedRemovedText) {
        jsClick(FIRST_DELETE_BTN);
        waitVisible(CONFIRM_DELETE_BTN);
        jsClick(CONFIRM_DELETE_BTN);

        // KhoDichVu.jsp chờ 1200ms trước khi submit form xóa mềm -> đợi trang tải lại và không còn tên sản phẩm
        wait.until(d -> {
            String src = d.getPageSource();
            return src != null && !src.contains(expectedRemovedText);
        });
        waitVisible(SEARCH_INPUT);
        return this;
    }

    public boolean containsProductText(String text) {
        return getPageSource().contains(text);
    }
}
