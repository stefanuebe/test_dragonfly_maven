package sample.vaadin.demo.dashboard.tb.pageobjects;

import org.openqa.selenium.WebDriver;

import sample.vaadin.demo.dashboard.view.dashboard.DashboardView;
import sample.vaadin.demo.dashboard.view.dashboard.DashboardView.NotificationsButton;
import com.vaadin.testbench.BrowserTestBase;

public class TBDashboardView extends BrowserTestBase {

    public TBDashboardView(WebDriver driver) {
        setDriver(driver);

    }

    public TBDashboardEdit openDashboardEdit() {
        $(ButtonElement.class).id(DashboardView.EDIT_ID).click();
        return new TBDashboardEdit(driver);
    }

    public String getDashboardTitle() {
        return $(LabelElement.class).id(DashboardView.TITLE_ID).getText();
    }

    public int getUnreadNotificationsCount() {
        int result = 0;
        String caption = $(ButtonElement.class).id(NotificationsButton.ID)
                .getCaption();
        if (caption != null && !caption.isEmpty()) {
            result = Integer.parseInt(caption);
        }
        return result;
    }

    public void openNotifications() {
        $(ButtonElement.class).id(NotificationsButton.ID).click();
    }

}
