package fr.gouv.dsfr.faces.richfaces;

import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIPanel;
import jakarta.faces.component.behavior.ClientBehaviorHolder;

import java.util.Collection;
import java.util.List;

/**
 * {@code <a4j:outputPanel id="p" ajaxRendered="true" layout="block">}: a {@code span} (or a {@code div}
 * with {@code layout="block"}) always rendered with its id, so that it can be an ajax render target, and
 * re-rendered by every ajax request when {@code ajaxRendered="true"}. Accepts client behaviors on mouse and
 * keyboard events ({@code rich:toggleControl}, {@code rich:componentControl}, {@code a4j:ajax}), click by default.
 */
@FacesComponent(A4jOutputPanel.COMPONENT_TYPE)
public class A4jOutputPanel extends UIPanel implements ClientBehaviorHolder {

    private static final Collection<String> EVENTS = List.of("click", "dblclick", "mousedown", "mouseup",
            "mouseover", "mousemove", "mouseout", "keydown", "keypress", "keyup");

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.richfaces.OutputPanel";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.richfaces.OutputPanel";

    public A4jOutputPanel() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public Collection<String> getEventNames() {
        return EVENTS;
    }

    @Override
    public String getDefaultEventName() {
        return "click";
    }
}
