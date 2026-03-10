package model.entities;

import java.io.Serializable;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.util.*;
import jakarta.json.bind.annotation.JsonbTransient;


@XmlRootElement
@Entity

//GET 1
@NamedQuery(name = "LlistatCustomers", query = "SELECT c FROM Customer c")

public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @SequenceGenerator(name="Customer_Gen", allocationSize=1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "Customer_Gen") 
    private Long id;
    private String customername;
    private String email;
    private String contrasenya;
    private String lastModelId;
    
    //Relació ManyToMany amb Model
    @ManyToMany
    private List<Model> models;

    public List<Model> getModels() {
        return models;
    }

    public void setModels(List<Model> models) {
        this.models = models;
    }

    //Constructor
    public Customer(){ }
    
    public Customer(String customername, String email, String contrasenya){
        this.customername = customername;
        this.email = email;
        this.contrasenya = contrasenya;
    }
    
    //Setters & Getters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    
    public String getCustomername() {
        return customername;
    }

    public void setCustomername(String customername) {
        this.customername = customername;
    }
    
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    
    @JsonbTransient
    public String getContrasenya() {
        return contrasenya;
    }

    public void setContrasenya(String contrasenya) {
        this.contrasenya = contrasenya;
    }
    
    public String getLastModelId() {
        return lastModelId;
    }

    public void setLastModelId(String lastModelId) {
        this.lastModelId = lastModelId;
    }
    
    
    
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Customer)) {
            return false;
        }
        Customer other = (Customer) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Customer[ id=" + id + ", customername=" + customername + ", email=" + email + ", contrasenya=" + contrasenya + " ]";
    }
}
