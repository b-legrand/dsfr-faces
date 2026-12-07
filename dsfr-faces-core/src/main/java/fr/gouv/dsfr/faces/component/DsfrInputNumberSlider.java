package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIInput;
import jakarta.faces.component.behavior.ClientBehaviorHolder;

import java.util.Collection;
import java.util.List;

/**
 * {@code <dsfr:inputNumberSlider>}: DSFR range slider ({@code fr-range-group}). Replaces
 * {@code rich:inputNumberSlider}. The value is converted by type (Integer, Double...) like the other fields.
 * <p>
 * Attributes read by the renderer: label, hint, minValue (default 0), maxValue (default 100), step (default 1),
 * showBoundaryValues (default true), size (sm), disabled, styleClass. RichFaces-only attributes (showInput,
 * showArrows, showTooltip, enableManualInput...) are accepted and ignored: the DSFR slider always shows its value.
 */
@FacesComponent(DsfrInputNumberSlider.COMPONENT_TYPE)
public class DsfrInputNumberSlider extends UIInput implements ClientBehaviorHolder {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.InputNumberSlider";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.InputNumberSliderRenderer";

    private static final Collection<String> EVENT_NAMES =
            List.of("valueChange", "change", "input", "blur", "focus", "click");

    public DsfrInputNumberSlider() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public Collection<String> getEventNames() {
        return EVENT_NAMES;
    }

    @Override
    public String getDefaultEventName() {
        return "valueChange";
    }
}
