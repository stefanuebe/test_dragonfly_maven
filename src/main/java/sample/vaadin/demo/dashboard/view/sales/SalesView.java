package sample.vaadin.demo.dashboard.view.sales;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

import sample.vaadin.demo.dashboard.DashboardUI;
import sample.vaadin.demo.dashboard.domain.Movie;
import sample.vaadin.demo.dashboard.domain.MovieRevenue;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.featurepack.ui.ValoTheme;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.featurepack.event.ShortcutAction;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.charts.model.DataSeriesItem;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.charts.model.Legend;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.flow.component.charts.model.DataSeries;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.event.ShortcutListener;

@SuppressWarnings("serial")
public class SalesView extends VerticalLayout implements View {

    private final Chart timeline;
    private com.vaadin.modernization.component.Vaadin8ComboBox<Movie> movieSelect;
    private Collection<Movie> movies;

    public SalesView() {
        setSizeFull();
        addStyleName("sales");
        setMargin(false);
        setSpacing(false);

        add(buildHeader());

        timeline = buildTimeline();
        add(timeline);
        setExpandRatio(timeline, 1);

        initMovieSelect();
        // Add first 4 by default
        List<Movie> subList = new ArrayList<Movie>(
                DashboardUI.getDataProvider().getMovies()).subList(0, 4);
        for (Movie m : subList) {
            addDataSet(m);
        }
    }

    private void initMovieSelect() {
        movies = new HashSet<>(DashboardUI.getDataProvider().getMovies());
        movieSelect.setItems(movies);
    }

    private Component buildHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.addStyleName("viewheader");
        Responsive.makeResponsive(header);/* Auto-migration: Commented out. */

        Label titleLabel = new Label("Revenue by Movie");
        titleLabel.setSizeUndefined();
        titleLabel.addStyleName(ValoTheme.LABEL_H1);
        titleLabel.addStyleName(ValoTheme.LABEL_NO_MARGIN);
        header.add(titleLabel, buildToolbar());

        return header;
    }

    private Component buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.addStyleName("toolbar");

        movieSelect = new com.vaadin.modernization.component.Vaadin8ComboBox<>();
        movieSelect.setItemCaptionGenerator(Movie::getTitle);
        movieSelect.addShortcutListener(
                new ShortcutListener("Add", ShortcutAction.KeyCode.ENTER, null) {
                    @Override
                    public void handleAction(final Object sender,
                            final Object target) {
                        addDataSet(movieSelect.getValue());
                    }
                });

        final Button add = new Button("Add");
        add.setEnabled(false);
        add.addStyleName(ValoTheme.BUTTON_PRIMARY);

        Div group = new Div(movieSelect, add);
        group.addStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
        toolbar.add(group);

        movieSelect.addValueChangeListener(
                event -> add.setEnabled(event.getValue() != null));

        final Button clear = new Button("Clear");
        clear.addStyleName("clearbutton");
        clear.addClickListener(new ComponentEventListener<ClickEvent<Button>>() {
            @Override
            public void buttonClick(final ClickEvent<Button> event) {
                timeline.getConfiguration().setSeries(new ArrayList<>());
                timeline.drawChart();
                initMovieSelect();
                clear.setEnabled(false);
            }
        });
        toolbar.add(clear);

        add.addClickListener(new ComponentEventListener<ClickEvent<Button>>() {
            @Override
            public void buttonClick(final ClickEvent<Button> event) {
                addDataSet(movieSelect.getValue());
                clear.setEnabled(true);
            }
        });

        return toolbar;
    }

    private Chart buildTimeline() {
        Chart result = new Chart();
        result.setSizeFull();

        result.setTimeline(true);

        result.getConfiguration().getRangeSelector().setEnabled(false);

        Legend legend = result.getConfiguration().getLegend();
        legend.setAlign(HorizontalAlign.RIGHT);
        legend.setVerticalAlign(VerticalAlign.TOP);
        legend.setEnabled(true);
        return result;
    }

    private void addDataSet(final Movie movie) {
        movies.remove(movie);
        movieSelect.setValue(null);
        movieSelect.getDataProvider().refreshAll();

        Collection<MovieRevenue> revenues = DashboardUI.getDataProvider()
                .getDailyRevenuesByMovie(movie.getId());

        DataSeries movieSeries = new DataSeries();
        for (MovieRevenue revenue : revenues) {
            DataSeriesItem item = new DataSeriesItem();
            item.setX(revenue.getTimestamp());
            item.setY(revenue.getRevenue());
            movieSeries.add(item);
        }
        movieSeries.setName(movie.getTitle());
        timeline.getConfiguration().addSeries(movieSeries);
        timeline.drawChart();
    }

    @Override
    public void enter(final ViewChangeEvent event) {
    }
}