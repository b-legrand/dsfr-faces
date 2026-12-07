package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.application.ResourceDependency;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;
import jakarta.faces.component.behavior.ClientBehaviorHolder;

import java.util.Collection;
import java.util.List;

/**
 * {@code <dsfr:progressBar value="#{…}" mode="ajax" interval="1000">}: progress bar (HTML {@code progress}
 * element; no DSFR equivalent). Replaces {@code rich:progressBar}.
 * <ul>
 *     <li>{@code mode="ajax"} (default): while {@code enabled} and not finished, the bar re-renders itself every
 *     {@code interval} ms with an ajax request (the bar must be in a form). Each request fires the
 *     {@code begin} behavior event: {@code <a4j:ajax event="begin" listener="…"/>} inside the bar.</li>
 *     <li>{@code mode="client"}: the value is set in the browser, {@code RichFaces.component(id).setValue(v)}
 *     ({@code getValue()}, {@code enable()}, {@code disable()} also).</li>
 * </ul>
 * Below {@code minValue} the facet {@code initial} is shown, from {@code maxValue} the facet {@code finish}
 * (or {@code complete}); otherwise the bar and its label (children, or the {@code label} attribute, where
 * {@code {value}}, {@code {minValue}} and {@code {maxValue}} are replaced in client mode).
 * <p>
 * Attributes read by the renderer: value, minValue (default 0), maxValue (default 100), mode, interval
 * (default 1000), enabled (default true), label, styleClass.
 */
@ResourceDependency(library = "jakarta.faces", name = "faces.js")
@FacesComponent(DsfrProgressBar.COMPONENT_TYPE)
public class DsfrProgressBar extends UIComponentBase implements ClientBehaviorHolder {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.ProgressBar";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.ProgressBarRenderer";

    private static final Collection<String> EVENT_NAMES = List.of("begin");

    public DsfrProgressBar() {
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
        return "begin";
    }
}
