package fr.gouv.dsfr.faces.richfaces;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <rich:jQuery selector="#gallery img" query="addClass('x')" event="mouseover"/>}: jQuery call written
 * in the page, as RichFaces did. dsfr-faces does not provide jQuery (RichFaces did): the application must load
 * it itself, otherwise the call is skipped with a warning in the console. {@code selector}, {@code query},
 * {@code event} (bound to it instead of running at once), {@code timing} ({@code domready} by default,
 * {@code immediate}), {@code name} (defines a JavaScript function {@code name(element)} instead).
 */
@FacesComponent(RichJQuery.COMPONENT_TYPE)
public class RichJQuery extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.richfaces.JQuery";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.richfaces.JQuery";

    public RichJQuery() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
