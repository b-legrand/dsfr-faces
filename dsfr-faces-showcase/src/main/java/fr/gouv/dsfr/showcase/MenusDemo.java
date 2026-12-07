package fr.gouv.dsfr.showcase;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;

/** Backing bean of richfaces/menus.xhtml (phase 3, second batch). */
@Named
@ViewScoped
public class MenusDemo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String selection = "aucun";
    private String current;

    public void select(String choice) {
        selection = choice;
    }

    public String getSelection() {
        return selection;
    }

    public String getCurrent() {
        return current;
    }

    public void setCurrent(String current) {
        this.current = current;
    }
}
