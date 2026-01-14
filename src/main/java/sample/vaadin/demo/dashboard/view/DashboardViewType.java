package sample.vaadin.demo.dashboard.view;

import sample.vaadin.demo.dashboard.view.dashboard.DashboardView;
import sample.vaadin.demo.dashboard.view.reports.ReportsView;
import sample.vaadin.demo.dashboard.view.sales.SalesView;
import sample.vaadin.demo.dashboard.view.schedule.ScheduleView;
import sample.vaadin.demo.dashboard.view.transactions.TransactionsView;

public enum DashboardViewType {
    DASHBOARD("dashboard", DashboardView.class, com.vaadin.featurepack.ui.FontAwesome.HOME, true), SALES(
            "sales", SalesView.class, com.vaadin.featurepack.ui.FontAwesome.BAR_CHART_O, false), TRANSACTIONS(
            "transactions", TransactionsView.class, com.vaadin.featurepack.ui.FontAwesome.TABLE, false), REPORTS(
            "reports", ReportsView.class, com.vaadin.featurepack.ui.FontAwesome.FILE_TEXT_O, true), SCHEDULE(
            "schedule", ScheduleView.class, com.vaadin.featurepack.ui.FontAwesome.CALENDAR_O, false);

    private final String viewName;
    private final Class<? extends View> viewClass;
    private final com.vaadin.featurepack.server.Resource icon;
    private final boolean stateful;

    private DashboardViewType(final String viewName,
            final Class<? extends View> viewClass, final com.vaadin.featurepack.server.Resource icon,
            final boolean stateful) {
        this.viewName = viewName;
        this.viewClass = viewClass;
        this.icon = icon;
        this.stateful = stateful;
    }

    public boolean isStateful() {
        return stateful;
    }

    public String getViewName() {
        return viewName;
    }

    public Class<? extends View> getViewClass() {
        return viewClass;
    }

    public com.vaadin.featurepack.server.Resource getIcon() {
        return icon;
    }

    public static DashboardViewType getByViewName(final String viewName) {
        DashboardViewType result = null;
        for (DashboardViewType viewType : values()) {
            if (viewType.getViewName().equals(viewName)) {
                result = viewType;
                break;
            }
        }
        return result;
    }

}
