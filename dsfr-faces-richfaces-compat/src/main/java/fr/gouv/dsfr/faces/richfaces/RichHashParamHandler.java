package fr.gouv.dsfr.faces.richfaces;

import jakarta.faces.component.UIComponent;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.FaceletHandler;
import jakarta.faces.view.facelets.TagConfig;
import jakarta.faces.view.facelets.TagHandler;

/**
 * {@code <rich:hashParam>} in a {@code rich:componentControl}: its {@code a4j:param} / {@code f:param}
 * children (name, value, {@code noEscape}) become the properties of one JavaScript object, passed as the next
 * argument of the operation ({@code show(event, {top: …, left: …})}). Read by {@link RichControlHandler};
 * elsewhere it does nothing.
 */
public class RichHashParamHandler extends TagHandler {

    public RichHashParamHandler(TagConfig config) {
        super(config);
    }

    /** Handlers of the children (the parameters). */
    FaceletHandler children() {
        return nextHandler;
    }

    @Override
    public void apply(FaceletContext ctx, UIComponent parent) {
        // read by rich:componentControl
    }
}
