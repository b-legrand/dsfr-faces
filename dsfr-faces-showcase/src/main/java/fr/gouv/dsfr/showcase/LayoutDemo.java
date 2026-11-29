package fr.gouv.dsfr.showcase;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

/** Backing bean of layout.xhtml: search of the header. */
@Named
@RequestScoped
public class LayoutDemo {

    private String query;
    private String result;

    public void search() {
        result = "Résultats pour « " + query + " »";
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public String getResult() {
        return result;
    }
}
