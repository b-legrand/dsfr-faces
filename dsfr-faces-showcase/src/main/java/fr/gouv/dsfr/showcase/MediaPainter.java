package fr.gouv.dsfr.showcase;

import fr.gouv.dsfr.faces.model.UploadedFile;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * createContent methods of the a4j:mediaOutput of richfaces/medias.xhtml. As with RichFaces, they are called
 * by a resource request, outside the view: the bean must not be view scoped, the state comes with the data.
 */
@Named
@ApplicationScoped
public class MediaPainter {

    /** The uploaded file given as data. */
    public void paint(OutputStream out, Object data) throws IOException {
        if (data instanceof UploadedFile file) {
            out.write(file.getData());
        }
    }

    /** An SVG square of the color given as data. */
    public void drawSquare(OutputStream out, Object data) throws IOException {
        String svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"80\" height=\"80\">"
                + "<rect width=\"80\" height=\"80\" fill=\"" + data + "\"/></svg>";
        out.write(svg.getBytes(StandardCharsets.UTF_8));
    }
}
