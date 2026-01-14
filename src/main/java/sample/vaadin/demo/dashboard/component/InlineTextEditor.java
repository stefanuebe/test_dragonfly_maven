package sample.vaadin.demo.dashboard.component;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.richtexteditor.RichTextEditor;
import com.vaadin.flow.component.Unit;
import com.vaadin.flow.component.html.Div;
import com.vaadin.featurepack.ui.FontAwesome;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.ui.CustomComponent;

@SuppressWarnings("serial")
public class InlineTextEditor extends CustomComponent {

    private final Component editor;
    private final Component readOnly;
    private final Label text = new Label();

    public InlineTextEditor(final String initialValue) {
        setWidth(100.0f, Unit.PERCENTAGE);
        addStyleName("inline-text-editor");

        if (initialValue != null) {
            editor = buildEditor(initialValue);
            readOnly = buildReadOnly(initialValue);
        } else {
            editor = buildEditor("Enter text here...");
            readOnly = buildReadOnly("Enter text here...");
        }

        setCompositionRoot(editor);
    }

    private Component buildReadOnly(final String initialValue) {
        text.setValue(initialValue);
        text.setContentMode(ContentMode.HTML);

        Button editButton = new Button(FontAwesome.EDIT);
        editButton.addStyleName(ValoTheme.BUTTON_SMALL);
        editButton.addStyleName(ValoTheme.BUTTON_ICON_ONLY);
        editButton.addClickListener(event -> setCompositionRoot(editor));

        Div result = new Div(text, editButton);
        result.addStyleName("text-editor");
        result.setSizeFull();
        result.addClickListener(event -> {
            if (event.getChildComponent() == text && event.isDoubleClick()) {
                setCompositionRoot(editor);
            }
        });
        return result;
    }

    private Component buildEditor(final String initialValue) {
        final RichTextEditor rta = new RichTextEditor(initialValue);
        rta.addValueChangeListener(event -> text.setValue(event.getValue()));
        rta.setWidth(100.0f, Unit.PERCENTAGE);
        rta.addLegacyAttachListener(event -> {
            rta.focus();
            rta.selectAll();
        });

        Button save = new Button("Save");
        save.setDescription("Edit");
        save.addStyleName(ValoTheme.BUTTON_PRIMARY);
        save.addStyleName(ValoTheme.BUTTON_SMALL);
        save.addClickListener(event -> setCompositionRoot(readOnly));

        Div result = new Div(rta, save);
        result.addStyleName("edit");
        result.setSizeFull();
        return result;
    }

}
