package sample.vaadin.demo.dashboard.view.transactions;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

import com.google.common.eventbus.Subscribe;
import sample.vaadin.demo.dashboard.DashboardUI;
import sample.vaadin.demo.dashboard.domain.Transaction;
import sample.vaadin.demo.dashboard.event.DashboardEvent.BrowserResizeEvent;
import sample.vaadin.demo.dashboard.event.DashboardEvent.TransactionReportEvent;
import sample.vaadin.demo.dashboard.event.DashboardEventBus;
import sample.vaadin.demo.dashboard.view.DashboardViewType;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.featurepack.util.PageUtils;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.featurepack.ui.ValoTheme;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.featurepack.event.ShortcutAction;
import com.vaadin.featurepack.ui.FontAwesome;
import com.vaadin.flow.data.renderer.NumberRenderer;
import com.vaadin.flow.component.button.Button;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.event.ShortcutListener;

@SuppressWarnings("serial")
public final class TransactionsView extends VerticalLayout implements View {

    private final Grid<Transaction> grid;
    private SingleSelect<Transaction> singleSelect;
    private Button createReport;
    private String filterValue = "";
    private static final DateFormat DATEFORMAT = new SimpleDateFormat(
            "MM/dd/yyyy hh:mm:ss a");
    private static final DecimalFormat DECIMALFORMAT = new DecimalFormat(
            "#.##");
    private static final Set<Grid.Column<Transaction, ?>> collapsibleColumns = new LinkedHashSet<>();

    public TransactionsView() {
        setSizeFull();
        addStyleName("transactions");
        setMargin(false);
        setSpacing(false);
        DashboardEventBus.register(this);

        add(buildToolbar());

        grid = buildGrid();
        singleSelect = grid.asSingleSelect();
        add(grid);
        setExpandRatio(grid, 1);
    }

    @Override
    public void detach() {
        super.detach();
        // A new instance of TransactionsView is created every time it's
        // navigated to so we'll need to clean up references to it on detach.
        DashboardEventBus.unregister(this);
    }

    private Component buildToolbar() {
        HorizontalLayout header = new HorizontalLayout();
        header.addStyleName("viewheader");
        Responsive.makeResponsive(header);/* Auto-migration: Commented out. */

        Label title = new Label("Latest Transactions");
        title.setSizeUndefined();
        title.addStyleName(ValoTheme.LABEL_H1);
        title.addStyleName(ValoTheme.LABEL_NO_MARGIN);
        header.add(title);

        createReport = buildCreateReport();
        HorizontalLayout tools = new HorizontalLayout(buildFilter(),
                createReport);
        tools.addStyleName("toolbar");
        header.add(tools);

        return header;
    }

    private Button buildCreateReport() {
        final Button createReport = new Button("Create Report");
        createReport.setDescription(
                "Create a new report from the selected transactions");
        createReport.addClickListener(event -> createNewReportFromSelection());
        createReport.setEnabled(false);
        return createReport;
    }

    private Component buildFilter() {
        final TextField filter = new TextField();

        // TODO use new filtering API
        filter.addValueChangeListener(event -> {

            Collection<Transaction> transactions = DashboardUI.getDataProvider()
                    .getRecentTransactions(200).stream().filter(transaction -> {
                        filterValue = filter.getValue().trim().toLowerCase();
                        return passesFilter(transaction.getCountry())
                                || passesFilter(transaction.getTitle())
                                || passesFilter(transaction.getCity());
                    }).collect(Collectors.toList());

            ListDataProvider<Transaction> dataProvider = DataProvider
                    .ofCollection(transactions);
            dataProvider.addSortComparator(Comparator
                    .comparing(Transaction::getTime).reversed()::compare);
            grid.setDataProvider(dataProvider);
        });

        filter.setPlaceholder("Filter");
        filter.setIcon(FontAwesome.SEARCH);
        filter.addStyleName(ValoTheme.TEXTFIELD_INLINE_ICON);
        filter.addShortcutListener(
                new ShortcutListener("Clear", ShortcutAction.KeyCode.ESCAPE, null) {
                    @Override
                    public void handleAction(final Object sender,
                            final Object target) {
                        filter.setValue("");
                    }
                });
        return filter;
    }

    private Grid<Transaction> buildGrid() {
        final Grid<Transaction> grid = new Grid<>();
        grid.setSelectionMode(SelectionMode.SINGLE);
        grid.setSizeFull();

        Grid.Column<Transaction> time = grid.addColumn(
                transaction -> DATEFORMAT.format(transaction.getTime()));
        time.setKey("Time").setHidable(true);/* Auto-migration: TODO Grid supports only programmatic hiding with setVisible(false) */

        collapsibleColumns
                .add(grid.addColumn(Transaction::getCountry).setKey("Country"));
        collapsibleColumns
                .add(grid.addColumn(Transaction::getCity).setKey("City"));
        collapsibleColumns
                .add(grid.addColumn(Transaction::getTheater).setKey("Theater"));
        collapsibleColumns
                .add(grid.addColumn(Transaction::getRoom).setKey("Room"));
        collapsibleColumns
                .add(grid.addColumn(Transaction::getRoom).setKey("Title"));
        collapsibleColumns
                .add(V8Utils.addColumn(grid, Transaction::getSeats, new NumberRenderer(ValueProvider.identity(), java.util.Locale.getDefault()))
                        .setKey("Seats"));
        grid.addColumn(transaction -> "$"/* Auto-migration: TODO Grid supports only programmatic hiding with setVisible(false) */
                + DECIMALFORMAT.format(transaction.getPrice())).setKey("Price")
                .setHidable(true);

        grid.setColumnReorderingAllowed(true);

        ListDataProvider<Transaction> dataProvider = DataProvider
                .ofCollection(DashboardUI.getDataProvider()
                        .getRecentTransactions(200));
        dataProvider.addSortComparator(
                Comparator.comparing(Transaction::getTime).reversed()::compare);
        grid.setDataProvider(dataProvider);

        // TODO either add these to grid or do it with style generators here
        // grid.setColumnAlignment("seats", Align.RIGHT);
        // grid.setColumnAlignment("price", Align.RIGHT);

        // TODO add when footers implemented in v8
        // grid.setFooterVisible(true);
        // grid.setColumnFooter("time", "Total");
        // grid.setColumnFooter("price", "$" + DECIMALFORMAT
        // .format(DashboardUI.getDataProvider().getTotalSum()));

        // TODO add this functionality to grid?
        // grid.addActionHandler(new TransactionsActionHandler());

        grid.addSelectionListener(
                event -> createReport.setEnabled(!singleSelect.isEmpty()));
        return grid;
    }

    private boolean defaultColumnsVisible() {
        boolean result = true;
        for (Grid.Column<Transaction> column : collapsibleColumns) {
            if (V8Utils.isHidden(column) == PageUtils
                    .getBrowserWindowWidth(UI.getCurrent().getPage()) < 800) {
                result = false;
            }
        }
        return result;
    }

    @Subscribe
    public void browserResized(final BrowserResizeEvent event) {
        // Some columns are collapsed when browser window width gets small
        // enough to make the table fit better.

        if (defaultColumnsVisible()) {
            for (Grid.Column<Transaction> column : collapsibleColumns) {
                column.setVisible(
                        !Page.getCurrent().getBrowserWindowWidth() < 800);
            }
        }
    }

    void createNewReportFromSelection() {
        if (!singleSelect.isEmpty()) {
            UI.getCurrent().getNavigator()
                    .navigateTo(DashboardViewType.REPORTS.getViewName());
            DashboardEventBus.post(new TransactionReportEvent(
                    Collections.singletonList(singleSelect.getValue())));
        }
    }

    private boolean passesFilter(String subject) {
        if (subject == null) {
            return false;
        }
        return subject.trim().toLowerCase().contains(filterValue);
    }

    @Override
    public void enter(final ViewChangeEvent event) {
    }
}