package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;

/**
 * {@code <dsfr:inplaceSelect value="#{bean.choice}" defaultLabel="Choisir">}: replaces
 * {@code rich:inplaceSelect} by a DSFR select always editable ({@code dsfr:selectOneMenu};
 * {@code defaultLabel}: first empty option). {@code editEvent}, {@code showControls}, {@code saveOnSelect},
 * {@code saveOnBlur}, {@code openOnEdit}… are accepted and ignored.
 */
@FacesComponent(DsfrInplaceSelect.COMPONENT_TYPE)
public class DsfrInplaceSelect extends DsfrSelectOneMenu {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.InplaceSelect";
}
