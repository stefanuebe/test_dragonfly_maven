package sample.vaadin.demo.dashboard.component;

import java.util.Arrays;

import sample.vaadin.demo.dashboard.domain.User;
import sample.vaadin.demo.dashboard.event.DashboardEvent.CloseOpenWindowsEvent;
import sample.vaadin.demo.dashboard.event.DashboardEvent.ProfileUpdatedEvent;
import sample.vaadin.demo.dashboard.event.DashboardEventBus;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.featurepack.ui.Alignment;
import com.vaadin.featurepack.ui.ValoTheme;
import com.vaadin.flow.component.html.Image;
import com.vaadin.featurepack.event.ShortcutAction;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.featurepack.ui.MarginInfo;
import com.vaadin.featurepack.data.fieldgroup.BeanFieldGroup;
import com.vaadin.featurepack.ui.FormLayout;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.Unit;
import com.vaadin.featurepack.ui.FTabSheet;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.featurepack.data.fieldgroup.FieldGroup.CommitException;
import com.vaadin.featurepack.data.fieldgroup.FieldGroup;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.featurepack.ui.FontAwesome;
import com.vaadin.flow.component.button.Button;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.featurepack.server.UserError;

@SuppressWarnings("serial")
public class ProfilePreferencesWindow extends Dialog {

    public static final String ID = "profilepreferenceswindow";

    private final BeanFieldGroup<User> fieldGroup;
    /*
     * Fields for editing the User object are defined here as class members.
     * They are later bound to a FieldGroup by calling
     * fieldGroup.bindMemberFields(this). The Fields' values don't need to be
     * explicitly set, calling fieldGroup.setItemDataSource(user) synchronizes
     * the fields with the user object.
     */
    @PropertyId("firstName")
    private TextField firstNameField;
    @PropertyId("lastName")
    private TextField lastNameField;
    @PropertyId("title")
    private com.vaadin.modernization.component.Vaadin8ComboBox<String> titleField;
    @PropertyId("male")
    private RadioButtonGroup<Boolean> sexField;
    @PropertyId("email")
    private TextField emailField;
    @PropertyId("location")
    private TextField locationField;
    @PropertyId("phone")
    private TextField phoneField;
    @PropertyId("newsletterSubscription")
    private OptionalSelect<Integer> newsletterField;
    @PropertyId("website")
    private TextField websiteField;
    @PropertyId("bio")
    private TextArea bioField;

    private ProfilePreferencesWindow(final User user,
            final boolean preferencesTabOpen) {
        addStyleName("profile-window");
        setId(ID);
        Responsive.makeResponsive(this);/* Auto-migration: Commented out. */

        setModal(true);
        setCloseShortcut(ShortcutAction.KeyCode.ESCAPE, null);
        setResizable(false);
        V8Utils.setClosable(this, false);
        setHeight(90.0f, Unit.PERCENTAGE);

        VerticalLayout content = new VerticalLayout();
        content.setSizeFull();
        content.setMargin(new MarginInfo(true, false, false, false));
        content.setSpacing(false);
        setContent(content);

        FTabSheet detailsWrapper = new FTabSheet();
        detailsWrapper.setSizeFull();
        detailsWrapper.addStyleName(ValoTheme.TABSHEET_PADDED_TABBAR);
        detailsWrapper.addStyleName(ValoTheme.TABSHEET_ICONS_ON_TOP);
        detailsWrapper.addStyleName(ValoTheme.TABSHEET_CENTERED_TABS);
        content.add(detailsWrapper);
        content.setExpandRatio(detailsWrapper, 1f);

        detailsWrapper.add(new Tab("AUTO MIGRATION: default tab name"), buildProfileTab());
        detailsWrapper.add(new Tab("AUTO MIGRATION: default tab name"), buildPreferencesTab());

        if (preferencesTabOpen) {
            detailsWrapper.setSelectedIndex(1);
        }

        content.add(buildFooter());

        fieldGroup = new BeanFieldGroup<User>(User.class);
        fieldGroup.bindMemberFields(this);
        fieldGroup.setItemDataSource(user);
    }

    private Component buildPreferencesTab() {
        VerticalLayout root = new VerticalLayout();
        root.setCaption("Preferences");
        root.setIcon(FontAwesome.COGS);
        root.setSpacing(true);
        root.setMargin(true);
        root.setSizeFull();

        Label message = new Label("Not implemented in this demo");
        message.setSizeUndefined();
        message.addStyleName(ValoTheme.LABEL_LIGHT);
        root.add(message);
        root.setComponentAlignment(message, Alignment.MIDDLE_CENTER);

        return root;
    }

    private Component buildProfileTab() {
        HorizontalLayout root = new HorizontalLayout();
        root.setCaption("Profile");
        root.setIcon(FontAwesome.USER);
        root.setWidth(100.0f, Unit.PERCENTAGE);
        root.setMargin(true);
        root.addStyleName("profile-form");

        VerticalLayout pic = new VerticalLayout();
        pic.setSizeUndefined();
        pic.setSpacing(true);
        Image profilePic = new Image(null,
                new ThemeResource("img/profile-pic-300px.jpg"));
        profilePic.setWidth(100.0f, Unit.PIXELS);
        pic.add(profilePic);

        Button upload = new Button("Change…", new ComponentEventListener<ClickEvent<Button>>() {
            @Override
            public void buttonClick(ClickEvent<Button> event) {
                Notification.show("Not implemented in this demo");
            }
        });
        upload.addStyleName(ValoTheme.BUTTON_TINY);
        pic.add(upload);

        root.add(pic);

        FormLayout details = new FormLayout();
        details.addStyleName(ValoTheme.FORMLAYOUT_LIGHT);
        root.add(details);
        root.setExpandRatio(details, 1);

        firstNameField = new TextField("First Name");
        details.add(firstNameField);
        lastNameField = new TextField("Last Name");
        details.add(lastNameField);

        titleField = new com.vaadin.modernization.component.Vaadin8ComboBox<>("Title",
                Arrays.asList("Mr.", "Mrs.", "Ms."));
        titleField.setPlaceholder("Please specify");
        details.add(titleField);

        sexField = new RadioButtonGroup<>("Sex", Arrays.asList(true, false));
        sexField.setItemCaptionGenerator(item -> item ? "Male" : "Female");
        sexField.addStyleName("horizontal");
        details.add(sexField);

        Label section = new Label("Contact Info");
        section.addStyleName(ValoTheme.LABEL_H4);
        section.addStyleName(ValoTheme.LABEL_COLORED);
        details.add(section);

        emailField = new TextField("Email");
        emailField.setWidth("100%");
        emailField.setRequiredIndicatorVisible(true);
        // TODO add validation that not empty, use binder
        details.add(emailField);

        locationField = new TextField("Location");
        locationField.setWidth("100%");
        locationField
                .setComponentError(new UserError("This address doesn't exist"));
        details.add(locationField);

        phoneField = new TextField("Phone");
        phoneField.setWidth("100%");
        details.add(phoneField);

        newsletterField = new OptionalSelect<Integer>();
        newsletterField.addOption(0, "Daily");
        newsletterField.addOption(1, "Weekly");
        newsletterField.addOption(2, "Monthly");
        details.add(newsletterField);

        section = new Label("Additional Info");
        section.addStyleName(ValoTheme.LABEL_H4);
        section.addStyleName(ValoTheme.LABEL_COLORED);
        details.add(section);

        websiteField = new TextField("Website");
        websiteField.setPlaceholder("http://");
        websiteField.setWidth("100%");
        details.add(websiteField);

        bioField = new TextArea("Bio");
        bioField.setWidth("100%");
        bioField.setRows(4);
        details.add(bioField);

        return root;
    }

    private Component buildFooter() {
        HorizontalLayout footer = new HorizontalLayout();
        footer.addStyleName(ValoTheme.WINDOW_BOTTOM_TOOLBAR);
        footer.setWidth(100.0f, Unit.PERCENTAGE);
        footer.setSpacing(false);

        Button ok = new Button("OK");
        ok.addStyleName(ValoTheme.BUTTON_PRIMARY);
        ok.addClickListener(new ComponentEventListener<ClickEvent<Button>>() {
            @Override
            public void buttonClick(ClickEvent<Button> event) {
                try {
                    fieldGroup.commit();
                    // Updated user should also be persisted to database. But
                    // not in this demo.

                    Notification success = new Notification(
                            "Profile updated successfully");
                    success.setDelayMsec(2000);
                    success.setStyleName("bar success small");
                    success.setPosition(Position.BOTTOM_CENTER);
                    success.show(UI.getCurrent().getPage());

                    DashboardEventBus.post(new ProfileUpdatedEvent());
                    close();
                } catch (CommitException e) {
                    Notification.show("Error while updating profile",
                            Type.ERROR_MESSAGE);
                }

            }
        });
        ok.focus();
        footer.addComponent(ok);
        footer.setComponentAlignment(ok, Alignment.TOP_RIGHT);
        return footer;
    }

    public static void open(final User user,
            final boolean preferencesTabActive) {
        DashboardEventBus.post(new CloseOpenWindowsEvent());
        Dialog w = new ProfilePreferencesWindow(user, preferencesTabActive);
        UI.getCurrent().addWindow(w);
        w.focus();
    }
}