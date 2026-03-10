package deim.urv.cat.homework2.model;

public class LoginModel {
    private String name;
    private String contrasenya;

    // Getters i setters per "username"
    public String getNom() {
        return name;
    }

    public void setNom(String name) {
        this.name = name;
    }

    // Getters i setters per "password"
    public String getContra() {
        return contrasenya;
    }

    public void setContra(String contrasenya) {
        this.contrasenya = contrasenya;
    }
}