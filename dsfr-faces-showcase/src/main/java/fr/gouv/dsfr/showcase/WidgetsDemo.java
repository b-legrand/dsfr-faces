package fr.gouv.dsfr.showcase;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

/** Backing bean of richfaces/affichage.xhtml (phase 3, second batch). */
@Named
@ViewScoped
public class WidgetsDemo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer volume = 30;
    private Integer quantity = 2;
    private String code;
    private String summary;
    private int counter;
    private int progress = -1;
    private boolean progressEnabled;
    private int increments;

    public List<String> getDepartments() {
        return List.of("Finistère", "Loire-Atlantique", "Rhône", "Tarn");
    }

    public void apply() {
        summary = "Volume " + volume + ", quantité " + quantity + ", code " + code;
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Préférences appliquées", summary));
    }

    public void count() {
        counter++;
    }

    /** a4j:commandButton of the initial / finish facets of the ajax progress bar. */
    public void startProgress() {
        progress = 0;
        progressEnabled = true;
    }

    /** a4j:ajax event="begin": each polling request of the progress bar. */
    public void increment() {
        increments++;
        progress = Math.min(100, progress + 25);
        progressEnabled = progress < 100;
    }

    public Integer getVolume() {
        return volume;
    }

    public void setVolume(Integer volume) {
        this.volume = volume;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getSummary() {
        return summary;
    }

    public int getCounter() {
        return counter;
    }

    public int getProgress() {
        return progress;
    }

    public boolean isProgressEnabled() {
        return progressEnabled;
    }

    public int getIncrements() {
        return increments;
    }
}
