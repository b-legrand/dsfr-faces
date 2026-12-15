package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.event.TreeSelectionChangeEvent;
import jakarta.faces.component.UIComponent;
import jakarta.faces.view.facelets.ComponentConfig;
import jakarta.faces.view.facelets.ComponentHandler;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.MetaRuleset;
import jakarta.faces.view.facelets.TagAttribute;

/**
 * Tag handler of {@code dsfr:tree} (and {@code rich:tree}): {@code selectionChangeListener} is a method
 * expression {@code void method(TreeSelectionChangeEvent)}, set portably.
 */
public class DsfrTreeHandler extends ComponentHandler {

    private final TagAttribute listener;

    public DsfrTreeHandler(ComponentConfig config) {
        super(config);
        this.listener = getAttribute("selectionChangeListener");
    }

    @Override
    protected MetaRuleset createMetaRuleset(Class type) {
        return super.createMetaRuleset(type).ignore("selectionChangeListener");
    }

    @Override
    public void onComponentCreated(FaceletContext ctx, UIComponent c, UIComponent parent) {
        if (listener != null && c instanceof DsfrTree tree) {
            tree.setSelectionChangeListener(listener.getMethodExpression(ctx, Void.TYPE,
                    new Class<?>[] {TreeSelectionChangeEvent.class}));
        }
    }
}
