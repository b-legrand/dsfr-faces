package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;

/**
 * {@code <dsfr:inplaceInput value="#{bean.name}" defaultLabel="Cliquez pour saisir"/>}: replaces
 * {@code rich:inplaceInput} by a DSFR text field always editable (the DSFR has no in-place editing: a label
 * turning into a field on click is neither visible nor reachable by keyboard). {@code defaultLabel} is the
 * placeholder and, without {@code label}, the accessible name of the field. Same attributes as
 * {@code dsfr:inputText}; {@code editEvent}, {@code showControls}, {@code saveOnBlur}… are accepted and ignored.
 */
@FacesComponent(DsfrInplaceInput.COMPONENT_TYPE)
public class DsfrInplaceInput extends DsfrInputText {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.InplaceInput";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.InplaceInputRenderer";

    public DsfrInplaceInput() {
        setRendererType(RENDERER_TYPE);
    }

    /** {@code placeholder}, or the RichFaces attribute {@code defaultLabel}. */
    @Override
    public String getPlaceholder() {
        String placeholder = super.getPlaceholder();
        if (placeholder == null || placeholder.isBlank()) {
            Object defaultLabel = getAttributes().get("defaultLabel");
            return defaultLabel == null ? null : defaultLabel.toString();
        }
        return placeholder;
    }
}
