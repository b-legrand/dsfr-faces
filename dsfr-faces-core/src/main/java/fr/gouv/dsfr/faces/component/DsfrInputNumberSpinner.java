package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;

/**
 * {@code <dsfr:inputNumberSpinner>}: DSFR number field ({@code fr-input} of type {@code number}, the browser
 * provides the arrows). Replaces {@code rich:inputNumberSpinner}.
 * <p>
 * Attributes read by the renderer, in addition to those of {@code dsfr:inputText}: minValue (default 0),
 * maxValue (default 100), step (default 1). {@code cycled} is accepted and ignored.
 */
@FacesComponent(DsfrInputNumberSpinner.COMPONENT_TYPE)
public class DsfrInputNumberSpinner extends DsfrInputText {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.InputNumberSpinner";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.InputNumberSpinnerRenderer";

    public DsfrInputNumberSpinner() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getType() {
        return "number";
    }
}
