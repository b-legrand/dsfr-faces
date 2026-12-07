package fr.gouv.dsfr.faces.richfaces;

import jakarta.faces.view.facelets.TagConfig;

/**
 * {@code <rich:validator event="change">}: RichFaces client-side validation, degraded to server-side
 * validation with an ajax request ({@code execute="@this"}) on {@code change} by default. Nested in a field,
 * or around fields (every field of the body supporting the event). The messages are updated by
 * {@code rich:message} / {@code rich:messages} (ajaxRendered). The validators are those of the fields
 * ({@code f:validate…}, {@code required}, Bean Validation).
 */
public class RichValidatorHandler extends A4jAjaxHandler {

    public RichValidatorHandler(TagConfig config) {
        super(config);
    }

    @Override
    protected String defaultEvent() {
        return "change";
    }
}
