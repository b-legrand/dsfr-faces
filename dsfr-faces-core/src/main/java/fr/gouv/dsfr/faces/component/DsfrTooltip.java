package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:tooltip>}: DSFR tooltip ({@code fr-tooltip}) of the enclosing element, or of the component
 * {@code target}, shown on hover and focus. Replaces {@code rich:tooltip}. The content is the children, or
 * {@code value}. dsfr-faces.js adds {@code aria-describedby} to the target element; the DSFR JavaScript does
 * the rest.
 * <p>
 * Attributes read by the renderer: value, target, layout (inline (default) → {@code span}, block →
 * {@code div}), styleClass. {@code mode="ajax"} is rendered as client (content written with the page);
 * {@code showEvent}, {@code followMouse}, {@code showDelay}, {@code hideDelay}, {@code direction}… are
 * accepted and ignored.
 */
@FacesComponent(DsfrTooltip.COMPONENT_TYPE)
public class DsfrTooltip extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.Tooltip";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.TooltipRenderer";

    public DsfrTooltip() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
