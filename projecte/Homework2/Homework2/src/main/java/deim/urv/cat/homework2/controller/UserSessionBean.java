package deim.urv.cat.homework2.controller;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import jakarta.mvc.binding.MvcBinding;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

@SessionScoped
@Named("userSessionBean")
public class UserSessionBean implements Serializable {
    
    @NotBlank
    @MvcBinding
    private String user;

    @NotBlank
    @MvcBinding
    private String password;
    
    @NotBlank
    @MvcBinding
    private String id;
    
    public UserSessionBean(){
        
    }
    
    //Constructor classe
    @PostConstruct
    public void init(){
        this.user = null;
        this.password = null;
    }
    
    // Getters i setters per les propietats
    public void setCredentials (String user, String password, String id){
        this.user = user;
        this.password = password;
        this.id = id;
    }
    
    public String getUser (){
        return this.user;
    }
    public void setUser(String user) {
        this.user = user;
    }
    
    public String getId (){
        return this.id;
    }
    public void setId(String user) {
        this.id = user;
    }

    
    public String getPassword(){
        return this.password;
    }
    public void setPassword (String password) {
        this.password = password;
    }
    
    public boolean esBuit(){
        if(user!=null){
            return false;
        }
        else{
            return true;
        }
    }
}