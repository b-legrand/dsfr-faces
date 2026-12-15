package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.event.TreeSelectionChangeEvent;
import jakarta.faces.component.UIComponent;
import jakarta.faces.view.facelets.ComponentConfig;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.MetaRuleset;
import jakarta.faces.view.facelets.TagAttribute;

/**
 * Tag handler of {@code dsfr:tree} (and {@code rich:tree}): {@code selectionChangeListener} is a method
 * expression {@code void method(TreeSelectionChangeEvent)}, set portably; {@code toggleListener}: see
 * {@link DsfrEventSourceHandler}.
 */
public class DsfrTreeHandler extends DsfrEventSourceHandler {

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
        super.onComponentCreated(ctx, c, parent);
        if (listener != null && c instanceof DsfrTree tree) {
            tree.setSelectionChangeListener(listener.getMethodExpression(ctx, Void.TYPE,
                    new Class<?>[] {TreeSelectionChangeEvent.class}));
        }
    }
}
