package sample.vaadin.demo.dashboard.tb.pageobjects;

import org.openqa.selenium.WebDriver;
import com.vaadin.testbench.BrowserTestBase;
import com.vaadin.testbench.ElementQuery;

public class TBLoginView extends BrowserTestBase {

    public TBLoginView(WebDriver driver) {
        setDriver(driver);
    }

    public TBMainView login() {
        getLoginButton().first().click();
        return new TBMainView(driver);
    }

    public boolean isDisplayed() {
        return getLoginButton().exists();
    }

    private ElementQuery<ButtonElement> getLoginButton() {
        return $(ButtonElement.class).caption("Sign In");
    }
}
