package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;
import jakarta.faces.component.behavior.ClientBehaviorHolder;

import java.util.Collection;
import java.util.List;

/**
 * {@code <dsfr:chart title="…"><dsfr:chartSeries label="…"><dsfr:chartPoint x="…" y="…"/></dsfr:chartSeries></dsfr:chart>}:
 * replaces {@code rich:chart} by a DSFR table of its data (the core DSFR has no chart): a row per x value, a
 * column per series, caption: {@code title}. Series and points may come from {@code a4j:repeat} /
 * {@code ui:repeat}; a series may also give its points as a map ({@code data}, x to y). {@code dsfr:chartXAxis}
 * label: header of the first column; {@code dsfr:chartYAxis} label: added to the caption. The chart events
 * ({@code plotclick}…, {@code plotClickListener}) are never fired; {@code dsfr:chartLegend}, series types and
 * styles are ignored.
 */
@FacesComponent(DsfrChart.COMPONENT_TYPE)
public class DsfrChart extends UIComponentBase implements ClientBehaviorHolder {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.Chart";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.ChartRenderer";
    public static final String SERIES_TYPE = "fr.gouv.dsfr.ChartSeries";
    public static final String POINT_TYPE = "fr.gouv.dsfr.ChartPoint";
    public static final String X_AXIS_TYPE = "fr.gouv.dsfr.ChartXAxis";
    public static final String Y_AXIS_TYPE = "fr.gouv.dsfr.ChartYAxis";
    public static final String LEGEND_TYPE = "fr.gouv.dsfr.ChartLegend";

    private static final Collection<String> EVENT_NAMES = List.of("plotclick", "mouseover", "mouseout");

    public DsfrChart() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }

    @Override
    public Collection<String> getEventNames() {
        return EVENT_NAMES;
    }

    @Override
    public String getDefaultEventName() {
        return "plotclick";
    }
}
