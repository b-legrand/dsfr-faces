package fr.gouv.dsfr.faces.richfaces;

import fr.gouv.dsfr.faces.render.DsfrRendererBase;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIOutput;
import jakarta.faces.component.UIParameter;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * {@code <img id="form-img" src="/ctx/jakarta.faces.resource/dsfr-faces-media.xhtml?ln=dsfr-faces-media&k=…&t=…" alt="">},
 * {@code <a href="…">children</a>}, {@code <object data="…" type="…">children</object>}… (see
 * {@link MediaResources}).
 */
@FacesRenderer(componentFamily = UIOutput.COMPONENT_FAMILY, rendererType = A4jMediaOutput.RENDERER_TYPE)
public class A4jMediaOutputRenderer extends DsfrRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        A4jMediaOutput media = (A4jMediaOutput) component;
        String id = media.getClientId(context);
        String element = str(media, "element");
        element = isBlank(element) ? "a" : element.toLowerCase(Locale.ROOT);
        String mimeType = str(media, "mimeType");
        boolean cacheable = bool(media, "cacheable");
        StringBuilder url = new StringBuilder(MediaResources.register(context, id,
                new MediaResources.Entry(media.getCreateContent(), media.getValue(), mimeType, cacheable)));
        for (UIComponent child : media.getChildren()) {
            if (child instanceof UIParameter param && !param.isDisable() && !isBlank(param.getName())) {
                url.append('&').append(URLEncoder.encode(param.getName(), StandardCharsets.UTF_8)).append('=')
                        .append(URLEncoder.encode(String.valueOf(param.getValue()), StandardCharsets.UTF_8));
            }
        }
        if (!cacheable) {
            url.append("&t=").append(System.nanoTime());
        }
        String uri = context.getExternalContext().encodeResourceURL(url.toString());
        String uriAttribute = str(media, "uriAttribute");
        if (isBlank(uriAttribute)) {
            uriAttribute = switch (element) {
                case "a" -> "href";
                case "object" -> "data";
                default -> "src";
            };
        }

        ResponseWriter w = context.getResponseWriter();
        w.startElement(element, media);
        w.writeAttribute("id", id, null);
        w.writeURIAttribute(uriAttribute, uri, null);
        if ("object".equals(element) || "embed".equals(element)) {
            attr(w, "type", mimeType);
        }
        if ("img".equals(element)) {
            String alt = str(media, "alt");
            w.writeAttribute("alt", alt == null ? "" : alt, null);
        }
        attr(w, "class", str(media, "styleClass"));
        attr(w, "style", str(media, "style"));
        attr(w, "title", str(media, "title"));
        if (!"img".equals(element)) {
            for (UIComponent child : media.getChildren()) {
                if (!(child instanceof UIParameter)) {
                    child.encodeAll(context);
                }
            }
        }
        w.endElement(element);
    }
}
