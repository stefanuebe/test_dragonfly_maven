package sample.vaadin.demo.dashboard.tb.pageobjects;

import org.openqa.selenium.WebDriver;
import com.vaadin.testbench.BrowserTestBase;

public class TBDashboardEdit extends BrowserTestBase {
    private final WindowElement scope;

    public TBDashboardEdit(WebDriver driver) {
        setDriver(driver);
        scope = $(WindowElement.class).caption("Edit Dashboard").first();
    }

    public void setDashboardTitle(String newName) {
        scope.$(TextFieldElement.class).first().setValue(newName);
    }

    public void save() {
        scope.$(ButtonElement.class).caption("Save").first().click();
    }

}
