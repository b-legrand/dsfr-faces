package fr.gouv.dsfr.faces.model;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.util.Locale;

/**
 * A file received by {@code dsfr:fileUpload} (replaces {@code org.richfaces.model.UploadedFile}): name (without
 * path), content type sent by the browser, size and content (read in memory).
 */
public class UploadedFile implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String name;
    private final String contentType;
    private final byte[] data;

    public UploadedFile(String name, String contentType, byte[] data) {
        this.name = name;
        this.contentType = contentType;
        this.data = data;
    }

    /** File name, without the path some browsers send. */
    public String getName() {
        return name;
    }

    public String getContentType() {
        return contentType;
    }

    public long getSize() {
        return data.length;
    }

    /** Content (the array itself, not a copy). */
    public byte[] getData() {
        return data;
    }

    public InputStream getInputStream() {
        return new ByteArrayInputStream(data);
    }

    /** Extension in lower case, without dot ("" if none). */
    public String getFileExtension() {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
