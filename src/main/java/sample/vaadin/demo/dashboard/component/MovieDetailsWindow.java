package sample.vaadin.demo.dashboard.component;

import java.text.SimpleDateFormat;
import java.util.Date;

import sample.vaadin.demo.dashboard.domain.Movie;
import sample.vaadin.demo.dashboard.event.DashboardEvent.CloseOpenWindowsEvent;
import sample.vaadin.demo.dashboard.event.DashboardEventBus;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.featurepack.ui.Alignment;
import com.vaadin.featurepack.ui.ValoTheme;
import com.vaadin.flow.component.html.Image;
import com.vaadin.featurepack.event.ShortcutAction;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.featurepack.ui.Panel;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.button.Button;
import com.vaadin.featurepack.ui.FormLayout;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.Unit;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.featurepack.ui.Label;

@SuppressWarnings("serial")
public final class MovieDetailsWindow extends Dialog {

    private final Label synopsis = new Label();

    private MovieDetailsWindow(final Movie movie, final Date startTime,
            final Date endTime) {
        addStyleName("moviedetailswindow");
        Responsive.makeResponsive(this);/* Auto-migration: Commented out. */

        setCaption(movie.getTitle());
        V8Utils.center(this);
        setCloseShortcut(ShortcutAction.KeyCode.ESCAPE, null);
        setResizable(false);
        V8Utils.setClosable(this, false);
        setHeight(90.0f, Unit.PERCENTAGE);

        VerticalLayout content = new VerticalLayout();
        content.setSizeFull();
        setContent(content);
        content.setMargin(false);
        content.setSpacing(false);

        Panel detailsWrapper = new Panel(buildMovieDetails(movie, startTime,
                endTime));
        detailsWrapper.setSizeFull();
        detailsWrapper.addStyleName(ValoTheme.PANEL_BORDERLESS);
        detailsWrapper.addStyleName("scroll-divider");
        content.add(detailsWrapper);
        content.setExpandRatio(detailsWrapper, 1f);

        content.add(buildFooter());
    }

    private Component buildFooter() {
        HorizontalLayout footer = new HorizontalLayout();
        footer.addStyleName(ValoTheme.WINDOW_BOTTOM_TOOLBAR);
        footer.setWidth(100.0f, Unit.PERCENTAGE);
        footer.setSpacing(false);

        Button ok = new Button("Close");
        ok.addStyleName(ValoTheme.BUTTON_PRIMARY);
        ok.addClickListener(new ComponentEventListener<ClickEvent<Button>>() {
            @Override
            public void buttonClick(final ClickEvent<Button> event) {
                close();
            }
        });
        ok.focus();
        footer.add(ok);
        footer.setComponentAlignment(ok, Alignment.TOP_RIGHT);
        return footer;
    }

    private Component buildMovieDetails(final Movie movie,
            final Date startTime, final Date endTime) {
        HorizontalLayout details = new HorizontalLayout();
        details.setWidth(100.0f, Unit.PERCENTAGE);
        details.addStyleName(ValoTheme.LAYOUT_HORIZONTAL_WRAPPING);
        details.setMargin(true);

        final Image coverImage = new Image(null, new ExternalResource(
                movie.getThumbUrl()));
        coverImage.addStyleName("cover");
        details.add(coverImage);

        Component detailsForm = buildDetailsForm(movie, startTime, endTime);
        details.add(detailsForm);
        details.setExpandRatio(detailsForm, 1);

        return details;
    }

    private Component buildDetailsForm(final Movie movie, final Date startTime,
            final Date endTime) {
        FormLayout fields = new FormLayout();
        fields.setSpacing(false);
        fields.setMargin(false);

        Label label;
        SimpleDateFormat df = new SimpleDateFormat();
        if (startTime != null) {
            df.applyPattern("dd-mm-yyyy");
            label = new Label(df.format(startTime));
            label.setSizeUndefined();
            label.setCaption("Date");
            fields.add(label);

            df.applyPattern("hh:mm a");
            label = new Label(df.format(startTime));
            label.setSizeUndefined();
            label.setCaption("Starts");
            fields.add(label);
        }

        if (endTime != null) {
            label = new Label(df.format(endTime));
            label.setSizeUndefined();
            label.setCaption("Ends");
            fields.add(label);
        }

        label = new Label(movie.getDuration() + " minutes");
        label.setSizeUndefined();
        label.setCaption("Duration");
        fields.add(label);

        synopsis.setData(movie.getSynopsis());
        synopsis.setCaption("Synopsis");
        updateSynopsis(movie, false);
        fields.add(synopsis);

        final Button more = new Button("More…");
        more.addStyleName(ValoTheme.BUTTON_LINK);
        fields.add(more);
        more.addClickListener(new ComponentEventListener<ClickEvent<Button>>() {
            @Override
            public void buttonClick(final ClickEvent<Button> event) {
                updateSynopsis(null, true);
                event.getFButton().setVisible(false);
                MovieDetailsWindow.this.focus();
            }
        });

        return fields;
    }

    private void updateSynopsis(final Movie m, final boolean expand) {
        String synopsisText = synopsis.getData().toString();
        if (m != null) {
            synopsisText = m.getSynopsis();
            synopsis.setData(m.getSynopsis());
        }
        if (!expand) {
            synopsisText = synopsisText.length() > 300 ? synopsisText
                    .substring(0, 300) + "…" : synopsisText;

        }
        synopsis.setValue(synopsisText);
    }

    public static void open(final Movie movie, final Date startTime,
            final Date endTime) {
        DashboardEventBus.post(new CloseOpenWindowsEvent());
        Dialog w = new MovieDetailsWindow(movie, startTime, endTime);
        V8Utils.addWindow(UI.getCurrent(), w);
        w.focus();
    }
}