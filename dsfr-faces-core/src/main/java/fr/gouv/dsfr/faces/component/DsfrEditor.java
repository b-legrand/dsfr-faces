package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * {@code <dsfr:editor value="#{bean.html}"/>}: replaces {@code rich:editor} (CKEditor) by a DSFR multi-line
 * field ({@code textarea.fr-input}, 10 lines by default). The DSFR has no rich text editor: the value (HTML)
 * is edited as text. Same attributes as {@code dsfr:inputTextarea} ({@code label}, {@code hint}, {@code rows}…);
 * the {@code config} facet, {@code toolbar}, {@code skin}, {@code lang}, {@code width}, {@code height} are
 * accepted and ignored. Client behavior events: those of the fields, plus {@code dirty} (RichFaces: content
 * modified), sent on each input.
 */
@FacesComponent(DsfrEditor.COMPONENT_TYPE)
public class DsfrEditor extends DsfrInputTextarea {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.Editor";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.EditorRenderer";

    private static final Collection<String> EVENT_NAMES;

    static {
        List<String> names = new ArrayList<>(FieldEvents.NAMES);
        names.add("dirty");
        EVENT_NAMES = List.copyOf(names);
    }

    public DsfrEditor() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public Collection<String> getEventNames() {
        return EVENT_NAMES;
    }
}
