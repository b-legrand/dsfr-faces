package fr.gouv.dsfr.faces.event;

import fr.gouv.dsfr.faces.model.UploadedFile;
import jakarta.faces.component.UIComponent;
import jakarta.faces.event.FacesEvent;
import jakarta.faces.event.FacesListener;

/**
 * A file received by {@code dsfr:fileUpload}, passed to its {@code fileUploadListener} (replaces
 * {@code org.richfaces.event.FileUploadEvent}). One event per file.
 */
public class FileUploadEvent extends FacesEvent {

    private static final long serialVersionUID = 1L;

    private final UploadedFile uploadedFile;

    public FileUploadEvent(UIComponent component, UploadedFile uploadedFile) {
        super(component);
        this.uploadedFile = uploadedFile;
    }

    public UploadedFile getUploadedFile() {
        return uploadedFile;
    }

    @Override
    public boolean isAppropriateListener(FacesListener listener) {
        return false;
    }

    @Override
    public void processListener(FacesListener listener) {
        // only the fileUploadListener method expression, called by the component
    }
}
