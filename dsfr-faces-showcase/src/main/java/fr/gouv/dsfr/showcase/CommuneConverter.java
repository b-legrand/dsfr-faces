package fr.gouv.dsfr.showcase;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

/** Commune by name (the instances of {@link Communes}). By id only: the other pages are unchanged. */
@FacesConverter("communeConverter")
public class CommuneConverter implements Converter<Commune> {

    @Override
    public Commune getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return new Communes().getAll().stream().filter(c -> c.getName().equals(value)).findFirst().orElse(null);
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Commune value) {
        return value == null ? "" : value.getName();
    }
}
