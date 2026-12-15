package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:dragIndicator id="ind">Déposez l'élément…</dsfr:dragIndicator>}: content shown under the pointer
 * while dragging a {@code dsfr:dragSource} whose {@code dragIndicator} designates it (image of the HTML drag).
 * Replaces {@code rich:dragIndicator}; {@code acceptClass}, {@code rejectClass}, {@code draggingClass} are
 * accepted and ignored.
 */
@FacesComponent(DsfrDragIndicator.COMPONENT_TYPE)
public class DsfrDragIndicator extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.DragIndicator";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.DragIndicatorRenderer";

    public DsfrDragIndicator() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
