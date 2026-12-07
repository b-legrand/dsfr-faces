package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrList;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIData;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * <pre>{@code
 * <ul id="form-list" class="dsfr-faces-list"><li>…</li><li>…</li></ul>
 * <dl id="form-list" class="dsfr-faces-list"><dt>term facet</dt><dd>…</dd>…</dl>
 * }</pre>
 */
@FacesRenderer(componentFamily = UIData.COMPONENT_FAMILY, rendererType = DsfrList.RENDERER_TYPE)
public class DsfrListRenderer extends DsfrIterationRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        UIData list = (UIData) component;
        String type = str(list, "type");
        boolean definitions = "definitions".equals(type);
        String element = definitions ? "dl" : "ordered".equals(type) ? "ol" : "ul";
        String[] rowClasses = rowClasses(list);
        ResponseWriter w = context.getResponseWriter();
        w.startElement(element, list);
        w.writeAttribute("id", list.getClientId(context), null);
        w.writeAttribute("class", classes("dsfr-faces-list", str(list, "styleClass")), null);
        forEachRow(context, list, index -> {
            String rowClass = rowClasses.length == 0 ? null : rowClasses[index % rowClasses.length];
            if (definitions) {
                UIComponent term = list.getFacet("term");
                if (term != null && term.isRendered()) {
                    w.startElement("dt", null);
                    attr(w, "class", rowClass);
                    term.encodeAll(context);
                    w.endElement("dt");
                }
                w.startElement("dd", null);
            } else {
                w.startElement("li", null);
            }
            attr(w, "class", rowClass);
            encodeRowChildren(context, list);
            w.endElement(definitions ? "dd" : "li");
        });
        w.endElement(element);
    }

    private static String[] rowClasses(UIComponent component) {
        String classes = str(component, "rowClasses");
        if (isBlank(classes)) {
            classes = str(component, "rowClass");
        }
        return isBlank(classes) ? new String[0] : classes.trim().split("\\s*,\\s*");
    }
}
