package fr.gouv.dsfr.showcase;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

/** Folders of the tree with model adaptors (richfaces/arbres.xhtml). */
@Named
@ApplicationScoped
public class FolderDemo {

    /** A folder: sub-folders (recursive adaptor) and files (model adaptor). */
    public static final class Folder implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String shortPath;
        private final List<Folder> directories;
        private final List<String> files;
        public Folder(String shortPath, List<Folder> directories, List<String> files) {
            this.shortPath = shortPath;
            this.directories = directories;
            this.files = files;
        }
        public String getShortPath() {
            return shortPath;
        }
        public List<Folder> getDirectories() {
            return directories;
        }
        public List<String> getFiles() {
            return files;
        }
    }

    private final List<Folder> roots = List.of(
            new Folder("src", List.of(
                    new Folder("main", List.of(new Folder("java", List.of(), List.of("App.java", "Bean.java"))),
                            List.of("pom.xml")),
                    new Folder("test", List.of(), List.of("AppTest.java"))),
                    List.of("README.md")),
            new Folder("docs", List.of(), List.of("guide.md")));

    public List<Folder> getSourceRoots() {
        return roots;
    }
}
