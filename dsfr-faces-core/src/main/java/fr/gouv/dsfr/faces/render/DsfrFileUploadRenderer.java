package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrFileUpload;
import fr.gouv.dsfr.faces.event.FileUploadEvent;
import fr.gouv.dsfr.faces.model.UploadedFile;
import jakarta.faces.FacesException;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * DSFR file upload:
 * <pre>{@code
 * <div id="form-upload" class="fr-upload-group dsfr-faces-file-upload" data-dsfr-faces-file-upload
 *      data-accepted=".jpg,.png" data-max-files="5" data-onuploadcomplete="…ajax…">
 *   <label class="fr-label" for="form-upload-input">Ajouter des fichiers
 *     <span class="fr-hint-text">Formats acceptés : jpg, png. Jusqu'à 5 fichiers.</span></label>
 *   <input class="fr-upload" type="file" id="form-upload-input" name="form-upload" multiple accept=".jpg,.png"
 *          aria-describedby="form-upload-messages">
 *   <div class="fr-messages-group" id="form-upload-messages" aria-live="polite"></div>
 * </div>
 * }</pre>
 * Decode: each part named after the client id (multipart request) becomes a {@link FileUploadEvent}, unless its
 * format or size is refused (error message for the client id).
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrFileUpload.RENDERER_TYPE)
public class DsfrFileUploadRenderer extends DsfrRendererBase {

    @Override
    public void decode(FacesContext context, UIComponent component) {
        if (bool(component, "disabled")) {
            return;
        }
        decodeBehaviors(context, component);
        String contentType = context.getExternalContext().getRequestContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("multipart/")
                || !(context.getExternalContext().getRequest() instanceof HttpServletRequest request)) {
            return;
        }
        String id = component.getClientId(context);
        List<String> accepted = acceptedTypes(component);
        long maxSize = maxFileSize(component);
        try {
            for (Part part : request.getParts()) {
                String name = fileName(part.getSubmittedFileName());
                if (!id.equals(part.getName()) || name.isEmpty()) {
                    continue;
                }
                if (!accepted.isEmpty() && !isAccepted(accepted, name, part.getContentType())) {
                    error(context, id, "Format de fichier non accepté : " + name);
                    continue;
                }
                if (maxSize > 0 && part.getSize() > maxSize) {
                    error(context, id, "Fichier trop volumineux : " + name);
                    continue;
                }
                byte[] data;
                try (InputStream in = part.getInputStream()) {
                    data = in.readAllBytes();
                }
                component.queueEvent(new FileUploadEvent(component, new UploadedFile(name, part.getContentType(), data)));
            }
        } catch (IOException | ServletException e) {
            throw new FacesException(e);
        }
    }

    private static void error(FacesContext context, String id, String text) {
        context.addMessage(id, new FacesMessage(FacesMessage.SEVERITY_ERROR, text, text));
    }

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        String id = component.getClientId(context);
        List<String> accepted = acceptedTypes(component);
        int maxFiles = maxFiles(component);
        List<FacesMessage> messages = context.getMessageList(id);
        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", component);
        w.writeAttribute("id", id, null);
        w.writeAttribute("class", classes("fr-upload-group dsfr-faces-file-upload", str(component, "styleClass")),
                null);
        w.writeAttribute("data-dsfr-faces-file-upload", "", null);
        attr(w, "data-accepted", String.join(",", accepted));
        if (maxFiles > 0) {
            w.writeAttribute("data-max-files", String.valueOf(maxFiles), null);
        }
        attr(w, "data-onuploadcomplete", behaviorScript(context, component, "uploadcomplete", id));
        attr(w, "data-ontyperejected", str(component, "ontyperejected"));

        String label = str(component, "label");
        if (isBlank(label)) {
            label = str(component, "addLabel");
        }
        w.startElement("label", null);
        w.writeAttribute("class", "fr-label", null);
        w.writeAttribute("for", id + "-input", null);
        w.writeText(isBlank(label) ? "Ajouter des fichiers" : label, null);
        String hint = str(component, "hint");
        if (isBlank(hint)) {
            hint = defaultHint(accepted, maxFiles);
        }
        if (!isBlank(hint)) {
            w.startElement("span", null);
            w.writeAttribute("class", "fr-hint-text", null);
            w.writeText(hint, null);
            w.endElement("span");
        }
        w.endElement("label");

        w.startElement("input", null);
        w.writeAttribute("class", "fr-upload", null);
        w.writeAttribute("type", "file", null);
        w.writeAttribute("id", id + "-input", null);
        w.writeAttribute("name", id, null);
        if (maxFiles != 1) {
            w.writeAttribute("multiple", "multiple", null);
        }
        attr(w, "accept", String.join(",", accepted));
        w.writeAttribute("aria-describedby", id + "-messages", null);
        if (hasError(messages)) {
            w.writeAttribute("aria-invalid", "true", null);
        }
        if (bool(component, "disabled")) {
            w.writeAttribute("disabled", "disabled", null);
        }
        w.endElement("input");
        writeMessagesGroup(w, null, id + "-messages", null, messages);
        w.endElement("div");
    }

    private static String defaultHint(List<String> accepted, int maxFiles) {
        StringBuilder hint = new StringBuilder();
        if (!accepted.isEmpty()) {
            hint.append("Formats acceptés : ")
                    .append(String.join(", ", accepted.stream().map(t -> t.startsWith(".") ? t.substring(1) : t).toList()))
                    .append('.');
        }
        if (maxFiles > 1) {
            hint.append(hint.isEmpty() ? "" : " ").append("Jusqu'à ").append(maxFiles).append(" fichiers.");
        }
        return hint.toString();
    }

    /** Accepted types: ".ext" (extension, lower case) or MIME type; RichFaces allows "jpg" or ".jpg". */
    static List<String> acceptedTypes(UIComponent component) {
        List<String> result = new ArrayList<>();
        String types = str(component, "acceptedTypes");
        if (isBlank(types)) {
            return result;
        }
        for (String type : types.trim().split("[\\s,;]+")) {
            if (type.isEmpty()) {
                continue;
            }
            type = type.toLowerCase(Locale.ROOT);
            result.add(type.contains("/") || type.startsWith(".") ? type : "." + type);
        }
        return result;
    }

    private static boolean isAccepted(List<String> accepted, String name, String contentType) {
        String lower = name.toLowerCase(Locale.ROOT);
        String mime = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT);
        for (String type : accepted) {
            if (type.startsWith(".") ? lower.endsWith(type)
                    : type.endsWith("/*") ? mime.startsWith(type.substring(0, type.length() - 1)) : mime.equals(type)) {
                return true;
            }
        }
        return false;
    }

    private static String fileName(String submitted) {
        if (submitted == null) {
            return "";
        }
        int slash = Math.max(submitted.lastIndexOf('/'), submitted.lastIndexOf('\\'));
        return submitted.substring(slash + 1).trim();
    }

    private static int maxFiles(UIComponent component) {
        Object value = component.getAttributes().get("maxFilesQuantity");
        try {
            return value == null ? 0 : Integer.parseInt(value.toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static long maxFileSize(UIComponent component) {
        Object value = component.getAttributes().get("maxFileSize");
        try {
            return value == null ? 0 : Long.parseLong(value.toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
