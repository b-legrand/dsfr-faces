package fr.gouv.dsfr.showcase;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;

import java.util.Objects;

/** Backing bean of the rich:graphValidator form (cross-field constraint). */
@Named
@RequestScoped
public class PasswordDemo {

    @Size(min = 8, message = "Au moins 8 caractères.")
    private String password;
    private String confirm;

    @AssertTrue(message = "Les deux mots de passe doivent être identiques.")
    public boolean isPasswordsEqual() {
        return Objects.equals(password, confirm);
    }

    public void store() {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Mot de passe modifié", null));
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirm() {
        return confirm;
    }

    public void setConfirm(String confirm) {
        this.confirm = confirm;
    }
}
