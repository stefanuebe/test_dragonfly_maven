package sample.vaadin.demo.dashboard.tb.pageobjects;

import org.openqa.selenium.WebDriver;

import sample.vaadin.demo.dashboard.view.reports.ReportsView;
import com.vaadin.testbench.BrowserTestBase;

public class TBConfirmDialog extends BrowserTestBase {

    private final WindowElement scope;

    public TBConfirmDialog(WebDriver driver) {
        setDriver(driver);
        scope = $(WindowElement.class).id(ReportsView.CONFIRM_DIALOG_ID);
    }

    public void discard() {
        $(ButtonElement.class).caption("Discard Changes").first().click();
    }

}
