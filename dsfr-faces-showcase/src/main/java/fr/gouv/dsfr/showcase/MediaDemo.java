package fr.gouv.dsfr.showcase;

import fr.gouv.dsfr.faces.event.FileUploadEvent;
import fr.gouv.dsfr.faces.model.UploadedFile;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Backing bean of richfaces/medias.xhtml (phase 3, third batch): upload, context menu (images: MediaPainter). */
@Named
@ViewScoped
public class MediaDemo implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<UploadedFile> files = new ArrayList<>();
    private String color = "#000091";
    private String action = "aucune";
    private int zoom = 100;

    /** fileUploadListener (the Java signature changes from org.richfaces.event.FileUploadEvent). */
    public void listener(FileUploadEvent event) {
        files.add(event.getUploadedFile());
    }

    public void clear() {
        files.clear();
    }

    public void act(String name) {
        action = name;
    }

    public List<UploadedFile> getFiles() {
        return files;
    }

    public int getSize() {
        return files.size();
    }

    public long getTimeStamp() {
        return System.currentTimeMillis();
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getAction() {
        return action;
    }

    public int getZoom() {
        return zoom;
    }

    public void setZoom(int zoom) {
        this.zoom = zoom;
    }
}
