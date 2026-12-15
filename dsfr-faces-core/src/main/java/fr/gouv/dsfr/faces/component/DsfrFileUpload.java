package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.event.FileUploadEvent;
import jakarta.el.MethodExpression;
import jakarta.faces.application.ResourceDependency;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;
import jakarta.faces.component.behavior.ClientBehaviorHolder;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.AbortProcessingException;
import jakarta.faces.event.FacesEvent;

import java.util.Collection;
import java.util.List;

/**
 * {@code <dsfr:fileUpload fileUploadListener="#{bean.listener}" acceptedTypes="jpg, png" maxFilesQuantity="5">}:
 * DSFR file upload ({@code fr-upload-group}). Replaces {@code rich:fileUpload}. The files chosen are sent at
 * once by an ajax request (multipart: dsfr-faces.js gives the form the {@code multipart/form-data} encoding),
 * then the {@code uploadcomplete} behaviors run ({@code a4j:ajax event="uploadcomplete" render="…"}).
 * {@code fileUploadListener} ({@code void method(fr.gouv.dsfr.faces.event.FileUploadEvent)}) is called once per
 * file.
 * <p>
 * Attributes read by the renderer: label (or addLabel; default "Ajouter des fichiers"), hint (default: the
 * accepted formats), acceptedTypes (extensions or MIME types, separated by commas or spaces; checked in the
 * browser and on the server), maxFilesQuantity (in the browser), maxFileSize (bytes, on the server), disabled,
 * styleClass, ontyperejected (JavaScript run when a file has another format). The servlet must accept
 * multipart requests: the standard {@code FacesServlet} is annotated with {@code @MultipartConfig}.
 * {@code listHeight}, {@code immediateUpload}, {@code noDuplicate}… are accepted and ignored.
 */
@FacesComponent(DsfrFileUpload.COMPONENT_TYPE)
@ResourceDependency(library = "jakarta.faces", name = "faces.js")
public class DsfrFileUpload extends UIComponentBase implements ClientBehaviorHolder {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.FileUpload";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.FileUploadRenderer";

    private static final Collection<String> EVENT_NAMES = List.of("uploadcomplete");

    public DsfrFileUpload() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }

    @Override
    public Collection<String> getEventNames() {
        return EVENT_NAMES;
    }

    @Override
    public String getDefaultEventName() {
        return "uploadcomplete";
    }

    public MethodExpression getFileUploadListener() {
        return (MethodExpression) getStateHelper().get("fileUploadListener");
    }

    public void setFileUploadListener(MethodExpression listener) {
        getStateHelper().put("fileUploadListener", listener);
    }

    @Override
    public void broadcast(FacesEvent event) throws AbortProcessingException {
        super.broadcast(event);
        MethodExpression listener = getFileUploadListener();
        if (event instanceof FileUploadEvent && listener != null) {
            FacesContext context = getFacesContext();
            listener.invoke(context.getELContext(), new Object[] {event});
        }
    }
}
