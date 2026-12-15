package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.application.ResourceDependency;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;
import jakarta.faces.component.behavior.ClientBehaviorHolder;

import java.util.Collection;
import java.util.List;

/**
 * {@code <dsfr:hotKey key="ctrl+s" selector="#form-x"><f:ajax …/></dsfr:hotKey>}: keyboard shortcut running
 * {@code onkeydown} / {@code onkeyup} and the behaviors of these events ({@code keydown} by default:
 * {@code a4j:ajax}, {@code rich:componentControl}…). Replaces {@code rich:hotKey}.
 * <p>
 * {@code key}: modifiers ({@code ctrl}, {@code alt}, {@code shift}, {@code meta}) and a key joined by {@code +}:
 * a character, or {@code left}, {@code right}, {@code up}, {@code down}, {@code home}, {@code end},
 * {@code pageup}, {@code pagedown}, {@code return}, {@code esc}, {@code space}, {@code tab}, {@code del},
 * {@code backspace}, {@code insert}, {@code f1}…{@code f12}. {@code selector}: only when the focus is in an
 * element matching this CSS selector ({@code #id}: component id, RichFaces lookup); default: the whole page.
 * {@code enabledInInput} (default false): also in text fields. {@code preventDefault} (default true).
 * Shortcuts must not take the keys of assistive technologies (RGAA): prefer combinations with modifiers.
 */
@FacesComponent(DsfrHotKey.COMPONENT_TYPE)
@ResourceDependency(library = "jakarta.faces", name = "faces.js")
public class DsfrHotKey extends UIComponentBase implements ClientBehaviorHolder {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.HotKey";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.HotKeyRenderer";

    private static final Collection<String> EVENT_NAMES = List.of("keydown", "keyup");

    public DsfrHotKey() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }

    @Override
    public Collection<String> getEventNames() {
        return EVENT_NAMES;
    }

    @Override
    public String getDefaultEventName() {
        return "keydown";
    }
}
