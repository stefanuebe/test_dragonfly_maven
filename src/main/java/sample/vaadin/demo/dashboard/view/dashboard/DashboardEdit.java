package sample.vaadin.demo.dashboard.view.dashboard;

import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.featurepack.ui.Alignment;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.Component;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.featurepack.event.ShortcutAction;
import com.vaadin.flow.component.Unit;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.textfield.TextField;

/**
 * Simple name editor Window.
 */
@SuppressWarnings("serial")
public class DashboardEdit extends Dialog {

    private final TextField nameField = new TextField("Name");
    private final DashboardEditListener listener;

    public DashboardEdit(final DashboardEditListener listener,
            final String currentName) {
        this.listener = listener;
        setCaption("Edit Dashboard");
        setModal(true);
        V8Utils.setClosable(this, false);
        setResizable(false);
        setWidth(300.0f, Unit.PIXELS);

        addStyleName("edit-dashboard");

        setContent(buildContent(currentName));
    }

    private Component buildContent(final String currentName) {
        VerticalLayout result = new VerticalLayout();

        nameField.setValue(currentName);
        nameField.addStyleName("caption-on-left");
        nameField.focus();

        result.add(nameField);
        result.add(buildFooter());

        return result;
    }

    private Component buildFooter() {
        HorizontalLayout footer = new HorizontalLayout();
        footer.addStyleName(ValoTheme.WINDOW_BOTTOM_TOOLBAR);
        footer.setWidth(100.0f, Unit.PERCENTAGE);

        Button cancel = new Button("Cancel");
        cancel.addClickListener(new ComponentEventListener<ClickEvent<Button>>() {
            @Override
            public void buttonClick(final ClickEvent<Button> event) {
                close();
            }
        });
        cancel.setClickShortcut(ShortcutAction.KeyCode.ESCAPE, null);

        Button save = new Button("Save");
        save.addStyleName(ValoTheme.BUTTON_PRIMARY);
        save.addClickListener(new ComponentEventListener<ClickEvent<Button>>() {
            @Override
            public void buttonClick(final ClickEvent<Button> event) {
                listener.dashboardNameEdited(nameField.getValue());
                close();
            }
        });
        save.setClickShortcut(ShortcutAction.KeyCode.ENTER, null);

        footer.add(cancel, save);
        footer.setExpandRatio(cancel, 1);
        footer.setComponentAlignment(cancel, Alignment.TOP_RIGHT);
        return footer;
    }

    public interface DashboardEditListener {
        void dashboardNameEdited(String name);
    }
}
