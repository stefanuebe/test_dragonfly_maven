package sample.vaadin.demo.dashboard.component;

import java.util.Iterator;
import com.vaadin.featurepack.data.util.MethodProperty;
import com.vaadin.featurepack.ui.FCheckBox;
import com.vaadin.featurepack.ui.FComboBox;
import com.vaadin.featurepack.ui.Alignment;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Unit;
import com.vaadin.featurepack.data.Property;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.CustomField;

/*
 * This component extends a CustomField and implements all the necessary
 * functionality so that it can be used just like any other Field.
 */
@SuppressWarnings({ "serial", "unchecked" })
public final class OptionalSelect<T> extends CustomField<T> {

    private final FCheckBox checkBox;
    private final FComboBox comboBox;
    private final HorizontalLayout content;

    @Override
    protected Component initContent() {
        return content;
    }

    public OptionalSelect() {
        content = new HorizontalLayout();
        content.addStyleName(ValoTheme.LAYOUT_HORIZONTAL_WRAPPING);
        content.setDefaultComponentAlignment(Alignment.MIDDLE_LEFT);

        comboBox = new FComboBox();
        comboBox.setTextInputAllowed(false);
        comboBox.setNullSelectionAllowed(false);
        comboBox.addStyleName(ValoTheme.COMBOBOX_SMALL);
        comboBox.setWidth(10.0f, Unit.EM);
        comboBox.setEnabled(false);
        comboBox.addValueChangeListener(new Property.ValueChangeListener() {
            @Override
            public void valueChange(
                    final Property.ValueChangeEvent event) {
                setValue((T) event.getProperty().getValue());
            }
        });
        content.add(comboBox);

        checkBox = new FCheckBox("Subscribe to newsletter", false);
        checkBox.setPropertyDataSource(
                new MethodProperty<Boolean>(comboBox, "enabled"));
        checkBox.addValueChangeListener(new Property.ValueChangeListener() {
            @Override
            public void valueChange(
                    final Property.ValueChangeEvent event) {
                if ((Boolean) event.getProperty().getValue()) {
                    if (comboBox.getValue() == null) {
                        Iterator<?> iterator = comboBox.getItemIds().iterator();
                        if (iterator.hasNext()) {
                            comboBox.setValue(iterator.next());
                        }
                    }
                } else {
                    setValue(null);
                }
            }
        });

        content.addComponentAtIndex(0, checkBox);
    }

    @Override
    protected void setInternalValue(final T newValue) {
        super.setInternalValue(newValue);
        comboBox.setValue(newValue);
        checkBox.setValue(newValue != null);
    }

    public void addOption(final T itemId, final String caption) {
        comboBox.addItem(itemId);
        comboBox.setItemCaption(itemId, caption);
    }

    @Override
    public Class<? extends T> getType() {
        return (Class<? extends T>) Object.class;
    }

}
