package fr.gouv.dsfr.faces.richfaces;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.render.DsfrRendererBase;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * <pre>{@code
 * <script>RichFaces.jQuery('#gallery img', 'mouseover', function (event) {
 *   jQuery(this).stop().animate({width:'180px'})
 * }, false);</script>
 * }</pre>
 * (richfaces.js; {@code name}: a global function). Without {@code event}, the query is a method call on the
 * selection ({@code jQuery(selector).query}).
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = RichJQuery.RENDERER_TYPE)
public class RichJQueryRenderer extends DsfrRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        String selector = str(component, "selector");
        String query = str(component, "query");
        if (isBlank(query)) {
            return;
        }
        String event = str(component, "event");
        String name = str(component, "name");
        boolean immediate = "immediate".equals(str(component, "timing"));
        String code;
        if (!isBlank(name)) {
            code = "window[" + jsString(name) + "]=function(element,options){return RichFaces.jQueryCall("
                    + "function($){return $(element)." + query + ";});};";
        } else if (!isBlank(event)) {
            code = "RichFaces.jQuery(" + jsString(selector == null ? "" : selector) + "," + jsString(event)
                    + ",function(event){" + query + "\n}," + immediate + ");";
        } else {
            code = "RichFaces.jQuery(" + jsString(selector == null ? "" : selector) + ",null,function($,selection){"
                    + "return selection." + query + ";}," + immediate + ");";
        }
        ResponseWriter w = context.getResponseWriter();
        w.startElement("script", component);
        w.writeAttribute("id", component.getClientId(context), null);
        w.writeText("", null);
        w.write(code);
        w.endElement("script");
    }
}
