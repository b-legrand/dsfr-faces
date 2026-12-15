package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.UIComponentBase;

/** Part of a {@code dsfr:chart} (series, point, axis, legend): data only, rendered by the chart. */
public abstract class DsfrChartPart extends UIComponentBase {

    protected DsfrChartPart() {
        setRendererType(null);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
