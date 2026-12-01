package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.UIComponent;
import jakarta.faces.view.facelets.ComponentConfig;
import jakarta.faces.view.facelets.ComponentHandler;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.MetaRuleset;
import jakarta.faces.view.facelets.TagAttribute;

/**
 * Tag handler of {@code dsfr:autocomplete} (and {@code rich:autocomplete}): {@code autocompleteMethod} is a
 * method expression {@code Object method(String prefix)}, set portably (Facelets only handles the standard
 * method attributes itself).
 */
public class DsfrAutocompleteHandler extends ComponentHandler {

    private final TagAttribute method;

    public DsfrAutocompleteHandler(ComponentConfig config) {
        super(config);
        this.method = getAttribute("autocompleteMethod");
    }

    @Override
    protected MetaRuleset createMetaRuleset(Class type) {
        return super.createMetaRuleset(type).ignore("autocompleteMethod");
    }

    @Override
    public void onComponentCreated(FaceletContext ctx, UIComponent c, UIComponent parent) {
        if (method != null && c instanceof DsfrAutocomplete auto) {
            auto.setAutocompleteMethod(method.getMethodExpression(ctx, Object.class, new Class<?>[] {String.class}));
        }
    }
}
