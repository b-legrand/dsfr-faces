package fr.gouv.dsfr.faces.migrate;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Inventaire d'une application RichFaces, à lancer AVANT la migration : ce que le sed et
 * dsfr-faces-richfaces-compat prennent en charge, ce qui bloque (page qui ne se charge plus, code qui ne
 * compile plus sans les jars RichFaces) et ce qui est à vérifier (JavaScript, CSS, habillage, configuration).
 * Fonctionne aussi sur des pages déjà migrées : les balises sont reconnues par l'URI de leur espace de noms,
 * quel que soit le préfixe.
 */
final class Inventory {

    enum Category {
        TAG("Balises non prises en charge", true),
        FUNCTION("Fonctions EL non prises en charge", true),
        LIBRARY("Bibliothèques RichFaces non prises en charge (espace de noms)", true),
        JAVA("Classes Java RichFaces (ne compilent plus sans les jars RichFaces)", true),
        JS_API("API JavaScript RichFaces non fournie", false),
        JS_METHOD("Méthodes JavaScript de composants non fournies (#{rich:component('…')}.méthode())", false),
        JQUERY("jQuery (fourni par RichFaces, absent après migration)", false),
        CSS("Classes CSS RichFaces (rf-*, rich-*) : sans effet sur le rendu DSFR", false),
        SKIN("Habillage RichFaces (skins)", false),
        CONFIG("Configuration RichFaces (web.xml, faces-config.xml…)", false),
        BUILD("Dépendances RichFaces du build", false),
        ATTRIBUTE("Attributs non déclarés par la couche de compatibilité (acceptés, probablement sans effet)", false),
        SUPPORTED_TAG("Balises prises en charge", false),
        SUPPORTED_FUNCTION("Fonctions EL prises en charge", false);

        final String title;
        final boolean blocking;

        Category(String title, boolean blocking) {
            this.title = title;
            this.blocking = blocking;
        }
    }

    record Location(Path file, int line) {
        @Override
        public String toString() {
            return file + ":" + line;
        }
    }

    /** One inventoried item (a tag, a class, a CSS class…) and where it occurs. */
    static final class Finding {
        final String key;
        final String hint;
        final List<Location> locations = new ArrayList<>();
        final Set<Path> files = new LinkedHashSet<>();

        Finding(String key, String hint) {
            this.key = key;
            this.hint = hint;
        }
    }

    /** Hints for tags of RichFaces 3.3 / 4 that have a covered replacement. */
    private static final Map<String, String> HINTS = Map.ofEntries(
            Map.entry("rich:modalPanel", "RichFaces 3.3 : rich:popupPanel"),
            Map.entry("rich:simpleTogglePanel", "RichFaces 3.3 : rich:collapsiblePanel"),
            Map.entry("rich:datascroller", "RichFaces 3.3 : rich:dataScroller"),
            Map.entry("rich:jQuery", "JavaScript à réécrire sans jQuery"),
            Map.entry("rich:toolTip", "RichFaces 3.3 : rich:tooltip"),
            Map.entry("rich:comboBox", "RichFaces 3.3 : rich:select ou rich:autocomplete"),
            Map.entry("rich:suggestionbox", "RichFaces 3.3 : rich:autocomplete"),
            Map.entry("rich:spacer", "supprimer (marges DSFR fr-m*)"),
            Map.entry("rich:separator", "supprimer ou <hr/>"),
            Map.entry("rich:hotKey", "JavaScript à écrire"),
            Map.entry("a4j:support", "RichFaces 3.3 : a4j:ajax"),
            Map.entry("a4j:form", "RichFaces 3.3 : h:form"),
            Map.entry("a4j:keepAlive", "RichFaces 3.3 : @ViewScoped sur le bean"),
            Map.entry("a4j:loadScript", "RichFaces 3.3 : h:outputScript"),
            Map.entry("a4j:loadStyle", "RichFaces 3.3 : h:outputStylesheet"),
            Map.entry("a4j:include", "RichFaces 3.3 : ui:include"),
            Map.entry("a4j:htmlCommandLink", "RichFaces 3.3 : h:commandLink"),
            Map.entry("a4j:queue", "file d'attente : à ignorer (feuille de route)"),
            Map.entry("a4j:attachQueue", "file d'attente : à ignorer (feuille de route)"),
            Map.entry("a4j:log", "à supprimer"),
            // Java classes with a dsfr-faces equivalent (rich:fileUpload)
            Map.entry("org.richfaces.event.FileUploadEvent", "fr.gouv.dsfr.faces.event.FileUploadEvent"),
            Map.entry("org.richfaces.model.UploadedFile", "fr.gouv.dsfr.faces.model.UploadedFile"),
            Map.entry("org.richfaces.event.TreeSelectionChangeEvent", "fr.gouv.dsfr.faces.event.TreeSelectionChangeEvent"),
            Map.entry("org.richfaces.component.AbstractTree", "fr.gouv.dsfr.faces.component.DsfrTree"),
            Map.entry("org.richfaces.event.DropEvent", "fr.gouv.dsfr.faces.event.DropEvent"),
            Map.entry("org.richfaces.event.ItemChangeEvent", "fr.gouv.dsfr.faces.event.ItemChangeEvent"),
            Map.entry("org.richfaces.event.ItemChangeListener", "fr.gouv.dsfr.faces.event.ItemChangeListener"),
            Map.entry("org.richfaces.event.PanelToggleEvent", "fr.gouv.dsfr.faces.event.PanelToggleEvent"),
            Map.entry("org.richfaces.event.PanelToggleListener", "fr.gouv.dsfr.faces.event.PanelToggleListener"),
            Map.entry("org.richfaces.event.TreeToggleEvent", "fr.gouv.dsfr.faces.event.TreeToggleEvent"),
            Map.entry("org.richfaces.event.TreeToggleListener", "fr.gouv.dsfr.faces.event.TreeToggleListener"),
            Map.entry("org.richfaces.event.TreeSelectionChangeListener", "fr.gouv.dsfr.faces.event.TreeSelectionChangeListener"),
            Map.entry("org.richfaces.model.StringChartDataModel", "java.util.Map (x -> y) dans l'attribut data"));

    private static final Set<String> SKIPPED_DIRECTORIES = Set.of(".git", "target", "build", "node_modules",
            ".idea", ".gradle", ".svn");

    private static final Pattern COMMENT = Pattern.compile("<!--.*?-->", Pattern.DOTALL);
    private static final Pattern JAVA_CLASS = Pattern.compile(
            "\\b(org\\.(?:richfaces|ajax4jsf)(?:\\.[a-z_][\\w]*)*\\.(?:[A-Z]\\w*|\\*))");
    private static final Pattern RICHFACES_JS = Pattern.compile("\\bRich[Ff]aces\\.([\\w$]+)");
    private static final Pattern COMPONENT_METHOD = Pattern.compile(
            "(?:\\b[\\w-]+:component\\(\\s*['\"][^'\"]*['\"]\\s*\\)\\s*}|\\bRichFaces\\.(?:component|\\$)\\([^)]*\\))"
                    + "\\s*\\.\\s*([A-Za-z_]\\w*)");
    private static final Pattern JQUERY = Pattern.compile("\\bjQuery\\b|(?<![\\w$])\\$(?=\\s*[.(])");
    private static final Pattern CSS_CLASS = Pattern.compile("(?<![\\w-])((?:rf|rich)-[a-z][\\w-]*)");
    private static final Pattern SKIN_EL = Pattern.compile("\\b((?:richSkin|a4jSkin)(?:\\.\\w+)?)");
    private static final Pattern CONFIG = Pattern.compile("(org\\.(?:richfaces|ajax4jsf)[\\w.]*)");
    private static final Pattern PACKAGE = Pattern.compile("^\\s*package\\s+([\\w.]+)\\s*;", Pattern.MULTILINE);
    /** Maven dependency (groupId then artifactId) or Gradle coordinates of RichFaces. */
    private static final Pattern BUILD = Pattern.compile(
            "<groupId>\\s*([^<]*(?:richfaces|ajax4jsf)[^<]*?)\\s*</groupId>\\s*<artifactId>\\s*([^<]+?)\\s*</artifactId>"
                    + "|['\"]([\\w.]*(?:richfaces|ajax4jsf)[\\w.]*:[\\w.-]+)");

    private final Support support;
    private final Map<Category, Map<String, Finding>> findings = new EnumMap<>(Category.class);
    private final Map<String, Integer> fileTypes = new TreeMap<>();
    /** Pages using RichFaces tags or functions, and those with at least one blocking finding. */
    private final Set<Path> richFacesPages = new LinkedHashSet<>();
    /** Packages declared by the scanned Java sources: the application's own classes are not RichFaces. */
    private final Set<String> ownPackages = new HashSet<>();
    private final List<String> errors = new ArrayList<>();
    private boolean ownJQuery;

    Inventory(Support support) {
        this.support = support;
    }

    // ------------------------------------------------------------------ scan

    void scan(Path input) throws IOException {
        if (Files.isRegularFile(input)) {
            scanFile(input);
            return;
        }
        List<Path> files = new ArrayList<>();
        Files.walkFileTree(input, new java.nio.file.SimpleFileVisitor<>() {
            @Override
            public java.nio.file.FileVisitResult preVisitDirectory(Path dir,
                    java.nio.file.attribute.BasicFileAttributes attrs) {
                return !dir.equals(input) && SKIPPED_DIRECTORIES.contains(dir.getFileName().toString())
                        ? java.nio.file.FileVisitResult.SKIP_SUBTREE
                        : java.nio.file.FileVisitResult.CONTINUE;
            }

            @Override
            public java.nio.file.FileVisitResult visitFile(Path file,
                    java.nio.file.attribute.BasicFileAttributes attrs) {
                files.add(file);
                return java.nio.file.FileVisitResult.CONTINUE;
            }
        });
        files.sort(Comparator.naturalOrder());
        for (Path file : files) {
            scanFile(file);
        }
    }

    private void scanFile(Path file) throws IOException {
        String name = file.getFileName().toString();
        String lower = name.toLowerCase(Locale.ROOT);
        String extension = lower.contains(".") ? lower.substring(lower.lastIndexOf('.') + 1) : "";
        if (lower.startsWith("jquery") && extension.equals("js")) {
            ownJQuery = true;
            count("js");
            return;
        }
        if (!Set.of("xhtml", "java", "js", "css", "ecss", "xml", "gradle", "kts").contains(extension)) {
            return;
        }
        String source;
        try {
            source = Files.readString(file, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            source = Files.readString(file, StandardCharsets.ISO_8859_1);
        }
        count(extension);
        Lines lines = new Lines(source);
        switch (extension) {
            case "xhtml" -> scanPage(file, source, lines);
            case "java" -> {
                Matcher pkg = PACKAGE.matcher(source);
                if (pkg.find()) {
                    ownPackages.add(pkg.group(1));
                }
                regex(Category.JAVA, JAVA_CLASS, file, source, lines);
            }
            case "js" -> {
                if (!lower.endsWith(".min.js")) {
                    scanScript(file, source, lines);
                }
            }
            case "css" -> regex(Category.CSS, CSS_CLASS, file, source, lines);
            case "ecss" -> {
                add(Category.SKIN, "fichiers .ecss (CSS paramétrées par le skin)", file, 1);
                regex(Category.CSS, CSS_CLASS, file, source, lines);
            }
            case "gradle", "kts" -> build(file, source, lines);
            default -> { // xml
                if (lower.equals("pom.xml")) {
                    build(file, blankComments(source), lines);
                } else {
                    scanConfig(file, blankComments(source), lines);
                }
            }
        }
    }

    private void count(String extension) {
        fileTypes.merge(extension, 1, Integer::sum);
    }

    private void scanPage(Path file, String source, Lines lines) {
        XmlLite.Document doc;
        try {
            doc = XmlLite.parse(source);
        } catch (XmlLite.ParseException e) {
            errors.add(file + " : non analysé (" + e.getMessage() + ")");
            return;
        }
        Set<String> functionPrefixes = new HashSet<>();
        for (XmlLite.Element element : doc.allElements()) {
            for (Map.Entry<String, String> attribute : element.attributes.entrySet()) {
                if (attribute.getKey().startsWith("xmlns:") && Support.RICH.equals(attribute.getValue())) {
                    functionPrefixes.add(attribute.getKey().substring(6));
                }
            }
            String uri = element.namespace();
            int line = lines.of(element.start);
            if (Support.isRichFacesUri(uri)) {
                richFacesPages.add(file);
                String tag = Support.prefixOf(uri) + ":" + element.localName();
                if (support.hasTag(uri, element.localName())) {
                    add(Category.SUPPORTED_TAG, tag, file, line);
                    for (String attribute : element.attributes.keySet()) {
                        if (!attribute.contains(":") && !attribute.equals("xmlns")
                                && !support.hasAttribute(uri, element.localName(), attribute)) {
                            add(Category.ATTRIBUTE, tag + " " + attribute, file, line);
                        }
                    }
                } else {
                    add(Category.TAG, tag, file, line);
                }
            } else if (Support.isOtherRichFacesUri(uri)) {
                richFacesPages.add(file);
                add(Category.LIBRARY, uri + " (" + element.localName() + ")", file, line);
            }
        }

        String text = blankComments(source);
        for (String prefix : functionPrefixes) {
            Matcher m = Pattern.compile("(?<![<\\w/:.-])" + Pattern.quote(prefix) + ":([A-Za-z]\\w*)\\s*\\(")
                    .matcher(text);
            while (m.find()) {
                richFacesPages.add(file);
                String function = "rich:" + m.group(1) + "()";
                boolean supported = support.hasFunction(Support.RICH, m.group(1));
                add(supported ? Category.SUPPORTED_FUNCTION : Category.FUNCTION, function, file,
                        lines.of(m.start()));
            }
        }
        scanScript(file, text, lines);
        regex(Category.CSS, CSS_CLASS, file, text, lines);
        regex(Category.SKIN, SKIN_EL, file, text, lines);
    }

    private void scanScript(Path file, String text, Lines lines) {
        Matcher api = RICHFACES_JS.matcher(text);
        while (api.find()) {
            if (!Support.RICHFACES_API.contains(api.group(1))) {
                add(Category.JS_API, "RichFaces." + api.group(1), file, lines.of(api.start()));
            }
        }
        Matcher method = COMPONENT_METHOD.matcher(text);
        while (method.find()) {
            if (!Support.COMPONENT_METHODS.contains(method.group(1))) {
                add(Category.JS_METHOD, "." + method.group(1) + "()", file, lines.of(method.start(1)));
            }
        }
        Matcher jquery = JQUERY.matcher(text);
        while (jquery.find()) {
            add(Category.JQUERY, jquery.group().equals("$") ? "$" : "jQuery", file, lines.of(jquery.start()));
        }
    }

    private void scanConfig(Path file, String text, Lines lines) {
        Matcher m = CONFIG.matcher(text);
        while (m.find()) {
            String key = m.group(1);
            Category category = key.toLowerCase(Locale.ROOT).contains("skin") ? Category.SKIN : Category.CONFIG;
            add(category, key, file, lines.of(m.start()));
        }
    }

    private void regex(Category category, Pattern pattern, Path file, String text, Lines lines) {
        Matcher m = pattern.matcher(text);
        while (m.find()) {
            add(category, m.group(1), file, lines.of(m.start()));
        }
    }

    private void build(Path file, String text, Lines lines) {
        Matcher m = BUILD.matcher(text);
        while (m.find()) {
            String key = m.group(1) != null ? m.group(1) + ":" + m.group(2) : m.group(3);
            add(Category.BUILD, key, file, lines.of(m.start()));
        }
    }

    private void add(Category category, String key, Path file, int line) {
        Finding finding = findings.computeIfAbsent(category, c -> new TreeMap<>())
                .computeIfAbsent(key, k -> new Finding(k, HINTS.get(k)));
        finding.locations.add(new Location(file, line));
        finding.files.add(file);
    }

    /** Comments replaced by spaces, line breaks kept (so that offsets and lines do not move). */
    private static String blankComments(String source) {
        Matcher m = COMMENT.matcher(source);
        StringBuilder out = new StringBuilder(source.length());
        int last = 0;
        while (m.find()) {
            out.append(source, last, m.start());
            for (int i = m.start(); i < m.end(); i++) {
                out.append(source.charAt(i) == '\n' ? '\n' : ' ');
            }
            last = m.end();
        }
        return out.append(source, last, source.length()).toString();
    }

    /** Offset -> line number. */
    private static final class Lines {
        private final List<Integer> starts = new ArrayList<>();

        Lines(String source) {
            starts.add(0);
            for (int i = 0; i < source.length(); i++) {
                if (source.charAt(i) == '\n') {
                    starts.add(i + 1);
                }
            }
        }

        int of(int offset) {
            int low = 0;
            int high = starts.size() - 1;
            while (low < high) {
                int mid = (low + high + 1) >>> 1;
                if (starts.get(mid) <= offset) {
                    low = mid;
                } else {
                    high = mid - 1;
                }
            }
            return low + 1;
        }
    }

    // ------------------------------------------------------------------ results

    /**
     * Findings of a category. Java classes and configuration entries of the application's own packages
     * (declared by the scanned sources, e.g. an application under org.richfaces.demo) are left out.
     */
    Map<String, Finding> findings(Category category) {
        Map<String, Finding> map = findings.getOrDefault(category, Map.of());
        if (category != Category.JAVA && category != Category.CONFIG || ownPackages.isEmpty()) {
            return map;
        }
        Map<String, Finding> filtered = new TreeMap<>();
        map.forEach((key, finding) -> {
            String name = key.endsWith(".") ? key.substring(0, key.length() - 1) : key;
            String pkg = name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;
            if (!ownPackages.contains(pkg) && !ownPackages.contains(name)) {
                filtered.put(key, finding);
            }
        });
        return filtered;
    }

    /** file -> blocking items ("rich:autocomplete", "org.richfaces.component.SortOrder"…) */
    private Map<Path, Set<String>> blockingByFile() {
        Map<Path, Set<String>> byFile = new TreeMap<>();
        for (Category category : Category.values()) {
            if (category.blocking) {
                for (Finding finding : findings(category).values()) {
                    for (Path file : finding.files) {
                        byFile.computeIfAbsent(file, f -> new TreeSet<>()).add(finding.key);
                    }
                }
            }
        }
        return byFile;
    }

    boolean hasBlocking() {
        return !blockingByFile().isEmpty();
    }

    List<String> errors() {
        return errors;
    }

    // ------------------------------------------------------------------ report

    /** Categories listed with their locations; the others (CSS, attributes…) as a compact list. */
    private static final Set<Category> DETAILED = Set.of(Category.TAG, Category.FUNCTION, Category.LIBRARY,
            Category.JAVA, Category.JS_API, Category.JS_METHOD, Category.JQUERY);
    private static final int COMPACT_LIMIT = 15;

    void print(PrintStream out, boolean all) {
        int scanned = fileTypes.values().stream().mapToInt(Integer::intValue).sum();
        out.println("Inventaire RichFaces : " + scanned + " fichier(s) analysé(s)"
                + (fileTypes.isEmpty() ? "" : " (" + String.join(", ", fileTypes.entrySet().stream()
                .map(e -> e.getValue() + " ." + e.getKey()).toList()) + ")"));

        section(out, "BLOQUANT : la page ne se charge plus, ou le code ne compile plus sans RichFaces", all, true);
        section(out, "À VÉRIFIER : fonctionne, mais le comportement ou le rendu peut différer", all, false);

        out.println();
        out.println("== PRIS EN CHARGE");
        for (Category category : List.of(Category.SUPPORTED_TAG, Category.SUPPORTED_FUNCTION)) {
            Map<String, Finding> map = findings(category);
            if (!map.isEmpty()) {
                out.println();
                out.println(category.title + " :");
                for (Finding f : sorted(map)) {
                    out.println("  " + pad(f.key) + summary(f));
                }
            }
        }
        summary(out);
    }

    private void summary(PrintStream out) {
        Map<Path, Set<String>> blocking = blockingByFile();
        out.println();
        out.println("== RÉSUMÉ");
        long blockedPages = richFacesPages.stream().filter(blocking::containsKey).count();
        out.println(richFacesPages.size() + " page(s) utilisent RichFaces : "
                + (richFacesPages.size() - blockedPages) + " migrable(s) par le sed seul, "
                + blockedPages + " bloquée(s).");

        // what to cover first: the blocking items of the most pages; "seule cause" = would unblock the page
        Map<String, int[]> pages = new TreeMap<>(); // key -> {pages, pages where it is the only blocking item}
        for (Path page : richFacesPages) {
            Set<String> keys = blocking.get(page);
            if (keys != null) {
                for (String key : keys) {
                    int[] counts = pages.computeIfAbsent(key, k -> new int[2]);
                    counts[0]++;
                    if (keys.size() == 1) {
                        counts[1]++;
                    }
                }
            }
        }
        if (!pages.isEmpty()) {
            out.println("Priorités (pages bloquées ; entre parenthèses, pages où c'est la seule cause) :");
            pages.entrySet().stream()
                    .sorted(Comparator.<Map.Entry<String, int[]>>comparingInt(e -> -e.getValue()[1])
                            .thenComparingInt(e -> -e.getValue()[0])
                            .thenComparing(Map.Entry::getKey))
                    .limit(10)
                    .forEach(e -> out.println("  " + pad(e.getKey()) + e.getValue()[0] + " page(s) ("
                            + e.getValue()[1] + ")"));
        }
        long javaFiles = blocking.keySet().stream().filter(p -> p.toString().endsWith(".java")).count();
        if (javaFiles > 0) {
            out.println(javaFiles + " fichier(s) Java référencent des classes RichFaces.");
        }
        if (ownJQuery) {
            out.println("Un fichier jquery*.js est fourni par l'application : les usages de jQuery sont à vérifier"
                    + " seulement s'il est chargé par les pages.");
        }
        for (String error : errors) {
            out.println("Erreur : " + error);
        }
    }

    private void section(PrintStream out, String title, boolean all, boolean blocking) {
        List<Category> categories = new ArrayList<>();
        for (Category category : Category.values()) {
            if (category.blocking == blocking && category != Category.SUPPORTED_TAG
                    && category != Category.SUPPORTED_FUNCTION && !findings(category).isEmpty()) {
                categories.add(category);
            }
        }
        out.println();
        out.println("== " + title);
        if (categories.isEmpty()) {
            out.println("(rien)");
            return;
        }
        for (Category category : categories) {
            out.println();
            out.println(category.title + " :");
            List<Finding> list = sorted(findings(category));
            boolean detailed = all || DETAILED.contains(category);
            int limit = all || detailed ? list.size() : Math.min(COMPACT_LIMIT, list.size());
            for (Finding f : list.subList(0, limit)) {
                out.println("  " + pad(f.key) + summary(f)
                        + (f.hint == null || f.hint.isEmpty() ? "" : "  -> " + f.hint));
                if (detailed) {
                    out.println("      " + locations(f, all));
                }
            }
            if (limit < list.size()) {
                out.println("  … " + (list.size() - limit) + " autre(s), voir --all");
            }
        }
    }

    private static String locations(Finding f, boolean all) {
        int shown = all ? f.locations.size() : Math.min(3, f.locations.size());
        StringBuilder where = new StringBuilder();
        for (int i = 0; i < shown; i++) {
            where.append(i == 0 ? "" : ", ").append(f.locations.get(i));
        }
        if (shown < f.locations.size()) {
            where.append(", … (").append(f.locations.size() - shown).append(" autre(s), voir --all)");
        }
        return where.toString();
    }

    /** Most files first (what breaks the most pages), then most occurrences, then name. */
    private static List<Finding> sorted(Map<String, Finding> map) {
        return map.values().stream()
                .sorted(Comparator.<Finding>comparingInt(f -> -f.files.size())
                        .thenComparingInt(f -> -f.locations.size())
                        .thenComparing(f -> f.key))
                .toList();
    }

    private static String summary(Finding f) {
        return f.locations.size() + " occurrence(s), " + f.files.size() + " fichier(s)";
    }

    private static String pad(String key) {
        return key.length() >= 28 ? key + "  " : key + " ".repeat(30 - key.length());
    }

    /** {@code --inventory [--all] <dossier|fichier>...} */
    static int run(List<String> args, PrintStream out, PrintStream err) throws IOException {
        boolean all = false;
        List<Path> inputs = new ArrayList<>();
        for (String arg : args) {
            if ("--all".equals(arg)) {
                all = true;
            } else {
                inputs.add(Path.of(arg));
            }
        }
        if (inputs.isEmpty()) {
            err.println("usage : java -jar dsfr-faces-migrate.jar --inventory [--all] <dossier|fichier>...");
            return 2;
        }
        Inventory inventory = new Inventory(Support.load());
        for (Path input : inputs) {
            if (!Files.exists(input)) {
                err.println(input + " : introuvable");
                return 2;
            }
            inventory.scan(input);
        }
        inventory.print(out, all);
        return inventory.errors().isEmpty() ? 0 : 1;
    }
}
