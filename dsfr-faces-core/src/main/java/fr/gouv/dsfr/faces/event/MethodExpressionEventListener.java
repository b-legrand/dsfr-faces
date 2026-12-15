package fr.gouv.dsfr.faces.event;

import jakarta.el.ELContext;
import jakarta.el.MethodExpression;
import jakarta.el.MethodNotFoundException;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.FacesEvent;

import java.io.Serializable;

/**
 * {@code itemChangeListener}, {@code toggleListener}, {@code listener="#{bean.method}"}… : the method may
 * take the event or no argument, as with RichFaces.
 */
public class MethodExpressionEventListener implements ItemChangeListener, PanelToggleListener, TreeToggleListener,
        TreeSelectionChangeListener, Serializable {

    private static final long serialVersionUID = 1L;

    private Class<? extends FacesEvent> eventType;
    private MethodExpression oneArg;
    private MethodExpression noArg;

    /** For state restoring. */
    public MethodExpressionEventListener() {
    }

    /**
     * @param eventType the events this listener receives (a component may send several kinds, e.g. the tree:
     *                  toggle and selection change)
     */
    public MethodExpressionEventListener(Class<? extends FacesEvent> eventType, MethodExpression oneArg,
                                         MethodExpression noArg) {
        this.eventType = eventType;
        this.oneArg = oneArg;
        this.noArg = noArg;
    }

    private void invoke(FacesEvent event) {
        if (!eventType.isInstance(event)) {
            return;
        }
        ELContext el = FacesContext.getCurrentInstance().getELContext();
        try {
            oneArg.invoke(el, new Object[] {event});
        } catch (MethodNotFoundException e) {
            if (noArg == null) {
                throw e;
            }
            noArg.invoke(el, new Object[0]);
        }
    }

    @Override
    public void processItemChange(ItemChangeEvent event) {
        invoke(event);
    }

    @Override
    public void processPanelToggle(PanelToggleEvent event) {
        invoke(event);
    }

    @Override
    public void processTreeToggle(TreeToggleEvent event) {
        invoke(event);
    }

    @Override
    public void processTreeSelectionChange(TreeSelectionChangeEvent event) {
        invoke(event);
    }
}
