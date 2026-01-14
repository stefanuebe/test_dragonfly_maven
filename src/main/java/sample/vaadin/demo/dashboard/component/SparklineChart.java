package sample.vaadin.demo.dashboard.component;

import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.ArrayUtils;

import sample.vaadin.demo.dashboard.data.dummy.DummyDataGenerator;
import com.vaadin.featurepack.ui.Alignment;
import com.vaadin.featurepack.ui.ValoTheme;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.charts.model.PlotOptionsLine;
import com.vaadin.flow.component.charts.model.Marker;
import com.vaadin.flow.component.charts.model.XAxis;
import com.vaadin.flow.component.charts.model.Labels;
import com.vaadin.flow.component.charts.model.Configuration;
import com.vaadin.flow.component.charts.model.DataSeriesItem;
import com.vaadin.flow.component.charts.model.DataLabels;
import com.vaadin.flow.component.charts.model.style.Color;
import com.vaadin.flow.component.charts.model.Legend;
import com.vaadin.flow.component.charts.model.AxisTitle;
import com.vaadin.flow.component.charts.model.DataSeries;
import com.vaadin.flow.component.charts.model.YAxis;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.flow.component.charts.model.style.SolidColor;

@SuppressWarnings("serial")
public class SparklineChart extends VerticalLayout {

    public SparklineChart(final String name, final String unit,
            final String prefix, final Color color, final int howManyPoints,
            final int min, final int max) {
        setSizeUndefined();
        addStyleName("spark");
        setMargin(false);
        setSpacing(false);
        setDefaultComponentAlignment(Alignment.TOP_CENTER);

        int[] values = DummyDataGenerator.randomSparklineValues(howManyPoints,
                min, max);

        Label current = new Label(prefix + values[values.length - 1] + unit);
        current.setSizeUndefined();
        current.addStyleName(ValoTheme.LABEL_HUGE);
        add(current);

        Label title = new Label(name);
        title.setSizeUndefined();
        title.addStyleName(ValoTheme.LABEL_SMALL);
        title.addStyleName(ValoTheme.LABEL_LIGHT);
        add(title);

        add(buildSparkline(values, color));

        List<Integer> vals = Arrays.asList(ArrayUtils.toObject(values));
        Label highLow = new Label(
                "High <b>" + java.util.Collections.max(vals)
                        + "</b> &nbsp;&nbsp;&nbsp; Low <b>"
                        + java.util.Collections.min(vals) + "</b>",
                ContentMode.HTML);
        highLow.addStyleName(ValoTheme.LABEL_TINY);
        highLow.addStyleName(ValoTheme.LABEL_LIGHT);
        highLow.setSizeUndefined();
        add(highLow);

    }

    private Component buildSparkline(final int[] values, final Color color) {
        Chart spark = new Chart();
        spark.getConfiguration().setTitle("");
        spark.getConfiguration().getChart().setType(ChartType.LINE);
        spark.getConfiguration().getChart().setAnimation(false);
        spark.setWidth("120px");
        spark.setHeight("40px");

        DataSeries series = new DataSeries();
        for (int i = 0; i < values.length; i++) {
            DataSeriesItem item = new DataSeriesItem("", values[i]);
            series.add(item);
        }
        spark.getConfiguration().setSeries(series);
        spark.getConfiguration().getTooltip().setEnabled(false);

        Configuration conf = series.getConfiguration();
        Legend legend = new Legend();
        legend.setEnabled(false);
        conf.setLegend(legend);

        Credits c = new Credits("");
        spark.getConfiguration().setCredits(c);

        PlotOptionsLine opts = new PlotOptionsLine();
        opts.setAllowPointSelect(false);
        opts.setColor(color);
        opts.setDataLabels(new DataLabels(false));
        opts.setLineWidth(1);
        opts.setShadow(false);
        opts.setDashStyle(DashStyle.SOLID);
        opts.setMarker(new Marker(false));
        opts.setEnableMouseTracking(false);
        opts.setAnimation(false);
        spark.getConfiguration().setPlotOptions(opts);

        XAxis xAxis = spark.getConfiguration().getxAxis();
        YAxis yAxis = spark.getConfiguration().getyAxis();

        SolidColor transparent = new SolidColor(0, 0, 0, 0);

        xAxis.setLabels(new Labels(false));
        xAxis.setTickWidth(0);
        xAxis.setLineWidth(0);

        yAxis.setTitle(new AxisTitle(""));
        yAxis.setAlternateGridColor(transparent);
        yAxis.setLabels(new Labels(false));
        yAxis.setLineWidth(0);
        yAxis.setGridLineWidth(0);

        return spark;
    }
}
