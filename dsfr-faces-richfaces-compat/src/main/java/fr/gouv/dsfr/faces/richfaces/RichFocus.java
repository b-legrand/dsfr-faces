package fr.gouv.dsfr.faces.richfaces;

import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <rich:focus/>}: puts the focus, when the page loads and after each ajax request (ajaxRendered by
 * default), on the first invalid field ({@code aria-invalid="true"}) of the enclosing form, otherwise on its
 * first field. Outside a form: the whole page. {@code preserve="true"}: after an ajax request, the focus
 * returns to the element focused before it, if it is still there. {@code validationAware="false"}: always
 * the first field.
 */
@FacesComponent(RichFocus.COMPONENT_TYPE)
public class RichFocus extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.richfaces.Focus";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.richfaces.Focus";
    public static final String FAMILY = "fr.gouv.dsfr.richfaces";

    public RichFocus() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return FAMILY;
    }

    /** Re-rendered (so applied again) by every ajax request, unless ajaxRendered="false". */
    public boolean isAjaxRendered() {
        Object value = getStateHelper().eval("ajaxRendered", Boolean.TRUE);
        return Boolean.TRUE.equals(value) || "true".equals(value);
    }

    public void setAjaxRendered(boolean ajaxRendered) {
        getStateHelper().put("ajaxRendered", ajaxRendered);
    }
}
