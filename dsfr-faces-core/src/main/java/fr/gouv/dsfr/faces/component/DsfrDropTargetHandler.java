package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.event.DropEvent;
import jakarta.faces.component.UIComponent;
import jakarta.faces.view.facelets.ComponentConfig;
import jakarta.faces.view.facelets.ComponentHandler;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.MetaRuleset;
import jakarta.faces.view.facelets.TagAttribute;

/** Tag handler of {@code dsfr:dropTarget}: {@code dropListener} ({@code void m(DropEvent)}), set portably. */
public class DsfrDropTargetHandler extends ComponentHandler {

    private final TagAttribute listener;

    public DsfrDropTargetHandler(ComponentConfig config) {
        super(config);
        this.listener = getAttribute("dropListener");
    }

    @Override
    protected MetaRuleset createMetaRuleset(Class type) {
        return super.createMetaRuleset(type).ignore("dropListener");
    }

    @Override
    public void onComponentCreated(FaceletContext ctx, UIComponent c, UIComponent parent) {
        if (listener != null && c instanceof DsfrDropTarget target) {
            target.setDropListener(listener.getMethodExpression(ctx, Void.TYPE, new Class<?>[] {DropEvent.class}));
        }
    }
}
