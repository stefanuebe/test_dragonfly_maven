package sample.vaadin.demo.dashboard.view.reports;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.google.common.eventbus.Subscribe;
import sample.vaadin.demo.dashboard.event.DashboardEvent.ReportsCountUpdatedEvent;
import sample.vaadin.demo.dashboard.event.DashboardEvent.TransactionReportEvent;
import sample.vaadin.demo.dashboard.event.DashboardEventBus;
import sample.vaadin.demo.dashboard.view.reports.ReportEditor.PaletteItemType;
import sample.vaadin.demo.dashboard.view.reports.ReportEditor.ReportEditorListener;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.featurepack.ui.Alignment;
import com.vaadin.featurepack.ui.ValoTheme;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.Component;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.featurepack.event.ShortcutAction;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.featurepack.event.LayoutEvents.LayoutClickEvent;
import com.vaadin.flow.component.button.Button;
import com.vaadin.featurepack.event.LayoutEvents.LayoutClickListener;
import com.vaadin.featurepack.event.LayoutEvents;
import com.vaadin.featurepack.ui.FTabSheet;
import com.vaadin.flow.component.Unit;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.flow.component.notification.Notification;

@SuppressWarnings("serial")
public final class ReportsView extends FTabSheet implements View, CloseHandler,
        ReportEditorListener {

    public static final String CONFIRM_DIALOG_ID = "confirm-dialog";

    public ReportsView() {
        setSizeFull();
        addStyleName("reports");
        addStyleName(ValoTheme.TABSHEET_PADDED_TABBAR);
        setCloseHandler(this);
        DashboardEventBus.register(this);

        add("AUTO MIGRATION: default tab name", buildDrafts());/* Auto-migration: icon removed, if there was one */
    }

    private Component buildDrafts() {
        final VerticalLayout allDrafts = new VerticalLayout();
        allDrafts.setSizeFull();
        allDrafts.setCaption("All Drafts");
        allDrafts.setMargin(false);
        allDrafts.setSpacing(false);

        VerticalLayout titleAndDrafts = new VerticalLayout();
        titleAndDrafts.setSizeUndefined();
        titleAndDrafts.setMargin(false);
        titleAndDrafts.addStyleName("drafts");
        allDrafts.add(titleAndDrafts);
        allDrafts
                .setComponentAlignment(titleAndDrafts, Alignment.MIDDLE_CENTER);

        Label draftsTitle = new Label("Drafts");
        draftsTitle.addStyleName(ValoTheme.LABEL_H1);
        draftsTitle.setSizeUndefined();
        titleAndDrafts.add(draftsTitle);
        titleAndDrafts.setComponentAlignment(draftsTitle, Alignment.TOP_CENTER);

        titleAndDrafts.add(buildDraftsList());

        return allDrafts;
    }

    private Component buildDraftsList() {
        HorizontalLayout drafts = new HorizontalLayout();

        drafts.add(buildDraftThumb());
        drafts.add(buildCreateBox());

        return drafts;
    }

    private Component buildDraftThumb() {
        VerticalLayout draftThumb = new VerticalLayout();
        draftThumb.setMargin(false);

        draftThumb.addStyleName("draft-thumb");
        Image draft = new Image(null, new ThemeResource(
                "img/draft-report-thumb.png"));
        draft.setWidth(160.0f, Unit.PIXELS);
        draft.setHeight(200.0f, Unit.PIXELS);
        draft.setDescription("Click to edit");
        draftThumb.add(draft);
        Label draftTitle = new Label(
                "Monthly revenue<br><span>Last modified 1 day ago</span>",
                ContentMode.HTML);
        draftTitle.setSizeUndefined();
        draftThumb.add(draftTitle);

        final Button delete = new Button("×");
        delete.setDescription("Delete draft");
        delete.setPrimaryStyleName("delete-button");
        delete.addClickListener(new ComponentEventListener<ClickEvent<Button>>() {
            @Override
            public void buttonClick(final ClickEvent<Button> event) {
                Notification.show("Not implemented in this demo");
            }
        });
        draftThumb.add(delete);

        draftThumb.addLayoutClickListener(new LayoutClickListener() {
            @Override
            public void layoutClick(final LayoutClickEvent event) {
                if (event.getButton() == MouseButton.LEFT
                        && event.getChildComponent() != delete) {
                    addReport(ReportType.MONTHLY, null);
                }
            }
        });

        return draftThumb;
    }

    private Component buildCreateBox() {
        VerticalLayout createBox = new VerticalLayout();
        createBox.setWidth(160.0f, Unit.PIXELS);
        createBox.setHeight(200.0f, Unit.PIXELS);
        createBox.addStyleName("create");
        createBox.setMargin(false);
        createBox.setSpacing(false);

        Button create = new Button("Create New");
        create.addStyleName(ValoTheme.BUTTON_PRIMARY);
        create.addClickListener(new ComponentEventListener<ClickEvent<Button>>() {
            @Override
            public void buttonClick(final ClickEvent<Button> event) {
                addReport(ReportType.EMPTY, null);
            }
        });

        createBox.add(create);
        createBox.setComponentAlignment(create, Alignment.MIDDLE_CENTER);
        return createBox;
    }

    public void addReport(final ReportType reportType, final Object prefillData) {
        ReportEditor reportEditor = new ReportEditor(this);
        add("AUTO MIGRATION: default tab name", reportEditor).setClosable(true);/* Auto-migration: icon removed, if there was one */

        if (reportType == ReportType.MONTHLY) {
            reportEditor.setTitle("Monthly revenue");
            reportEditor.addWidget(PaletteItemType.CHART, null);
            reportEditor.addWidget(PaletteItemType.TABLE, null);
        } else if (reportType == ReportType.EMPTY) {
            DateFormat df = new SimpleDateFormat("M/dd/yyyy");
            reportEditor.setTitle("Unnamed Report – " + (df.format(new Date()))
                    + " (" + this.getChildren().mapToInt(e->{return 1;}).sum() + ")");
        } else if (reportType == ReportType.TRANSACTIONS) {
            reportEditor
                    .setTitle("Generated report from selected transactions");
            reportEditor.addWidget(PaletteItemType.TEXT, "");
            reportEditor.addWidget(PaletteItemType.TRANSACTIONS, prefillData);
        }

        DashboardEventBus.post(new ReportsCountUpdatedEvent(
                getComponentCount() - 1));
        setSelectedTab(getComponentCount() - 1);
    }

    @Subscribe
    public void createTransactionReport(final TransactionReportEvent event) {
        addReport(ReportType.TRANSACTIONS, event.getTransactions());
    }

    @Override
    public void onTabClose(final FTabSheet tabsheet, final Component tabContent) {
        Label message = new Label(
                "You have not saved this report. Do you want to save or discard any changes you've made to this report?");
        message.setWidth("25em");

        final Dialog confirmDialog = new Dialog("Unsaved Changes");
        confirmDialog.setId(CONFIRM_DIALOG_ID);
        confirmDialog.setCloseShortcut(ShortcutAction.KeyCode.ESCAPE, null);
        confirmDialog.setModal(true);
        confirmDialog.setClosable(false);
        confirmDialog.setResizable(false);

        VerticalLayout root = new VerticalLayout();
        confirmDialog.setContent(root);

        HorizontalLayout footer = new HorizontalLayout();
        footer.addStyleName(ValoTheme.WINDOW_BOTTOM_TOOLBAR);
        footer.setWidth("100%");

        root.add(message, footer);

        Button ok = new Button("Save", new ComponentEventListener<ClickEvent<Button>>() {
            @Override
            public void buttonClick(final ClickEvent<Button> event) {
                confirmDialog.close();
                removeComponent(tabContent);
                DashboardEventBus.post(new ReportsCountUpdatedEvent(
                        getComponentCount() - 1));
                Notification
                        .show("The report was saved as a draft",
                                "Actually, the report was just closed and deleted forever. As this is only a demo, it doesn't persist any data.",
                                Type.TRAY_NOTIFICATION);
            }
        });
        ok.addStyleName(ValoTheme.BUTTON_PRIMARY);

        Button discard = new Button("Discard Changes", new ComponentEventListener<ClickEvent<Button>>() {
            @Override
            public void buttonClick(final ClickEvent<Button> event) {
                confirmDialog.close();
                removeComponent(tabContent);
                DashboardEventBus.post(new ReportsCountUpdatedEvent(
                        getComponentCount() - 1));
            }
        });
        discard.addStyleName(ValoTheme.BUTTON_DANGER);

        Button cancel = new Button("Cancel", new ComponentEventListener<ClickEvent<Button>>() {
            @Override
            public void buttonClick(final ClickEvent<Button> event) {
                confirmDialog.close();
            }
        });

        footer.add(discard, cancel, ok);
        footer.setExpandRatio(discard, 1);

        getUI().orElse(null).addWindow(confirmDialog);
        confirmDialog.focus();
    }

    @Override
    public void enter(final ViewChangeEvent event) {
    }

    @Override
    public void titleChanged(final String newTitle, final ReportEditor editor) {
        getTab(editor).setCaption(newTitle);
    }

    public enum ReportType {
        MONTHLY, EMPTY, TRANSACTIONS
    }

}