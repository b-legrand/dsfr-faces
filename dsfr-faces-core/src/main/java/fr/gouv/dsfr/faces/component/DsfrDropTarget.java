package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.event.DropEvent;
import jakarta.el.MethodExpression;
import jakarta.faces.application.ResourceDependency;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;
import jakarta.faces.event.AbortProcessingException;
import jakarta.faces.event.FacesEvent;

/**
 * {@code <dsfr:dropTarget acceptedTypes="php" dropValue="PHP" dropListener="#{bean.drop}" render="list"/>}: makes
 * the enclosing element a drop zone for the {@code dsfr:dragSource} of the accepted types (separated by commas
 * or spaces; {@code @all}; empty: all; {@code @none}: none). A drop sends an ajax request executing the target
 * (and {@code execute}) and rendering {@code render} (RichFaces id lookup); {@code dropListener}
 * ({@code void m(DropEvent)}) is called in the invoke application phase (apply request values with
 * {@code immediate}), then {@code oncomplete} runs. {@code label}: name of the zone in the keyboard list
 * (default: the first heading of the zone). Replaces {@code rich:dropTarget}.
 */
@FacesComponent(DsfrDropTarget.COMPONENT_TYPE)
@ResourceDependency(library = "jakarta.faces", name = "faces.js")
public class DsfrDropTarget extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.DropTarget";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.DropTargetRenderer";

    public DsfrDropTarget() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }

    public MethodExpression getDropListener() {
        return (MethodExpression) getStateHelper().get("dropListener");
    }

    public void setDropListener(MethodExpression listener) {
        getStateHelper().put("dropListener", listener);
    }

    @Override
    public void broadcast(FacesEvent event) throws AbortProcessingException {
        super.broadcast(event);
        MethodExpression listener = getDropListener();
        if (event instanceof DropEvent && listener != null) {
            listener.invoke(getFacesContext().getELContext(), new Object[] {event});
        }
    }
}
