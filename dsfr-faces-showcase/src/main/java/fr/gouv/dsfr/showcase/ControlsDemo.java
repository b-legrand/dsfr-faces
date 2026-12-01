package fr.gouv.dsfr.showcase;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;
import java.util.Locale;

/** Backing bean of richfaces/controles.xhtml (phase 3, first batch). */
@Named
@ViewScoped
public class ControlsDemo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private Communes communes;

    private String nickname;
    private String name;
    private String saved;
    private String step = "step1";
    private String city;
    private String commune;
    private String lastPrefix;

    public void save() {
        saved = "Enregistré : " + name + (nickname == null || nickname.isBlank() ? "" : " (" + nickname + ")");
    }

    /** rich:autocomplete autocompleteMethod: commune names starting with the prefix. */
    public List<String> cities(String prefix) {
        lastPrefix = prefix;
        String lower = prefix.toLowerCase(Locale.ROOT);
        return communes.getAll().stream().map(Commune::getName)
                .filter(n -> n.toLowerCase(Locale.ROOT).startsWith(lower)).toList();
    }

    public void noop() {
        // server round trip: shows the active step kept by the toggle panel
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSaved() {
        return saved;
    }

    public String getStep() {
        return step;
    }

    public void setStep(String step) {
        this.step = step;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCommune() {
        return commune;
    }

    public void setCommune(String commune) {
        this.commune = commune;
    }

    public String getLastPrefix() {
        return lastPrefix;
    }
}
