package sample.vaadin.demo.dashboard.view;

import sample.vaadin.demo.dashboard.DashboardNavigator;
import com.vaadin.flow.component.html.Div;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.ComponentContainer;

/*
 * Dashboard MainView is a simple HorizontalLayout that wraps the menu on the
 * left and creates a simple container for the navigator on the right.
 */
@SuppressWarnings("serial")
public class MainView extends HorizontalLayout {

    public MainView() {
        setSizeFull();
        addStyleName("mainview");
        setSpacing(false);

        add(new DashboardMenu());

        ComponentContainer content = new Div();
        content.addClassNames("view-content");
        content.setSizeFull();
        add(content);
        setExpandRatio(content, 1.0f);

        new DashboardNavigator(content);
    }
}
