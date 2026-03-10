package deim.urv.cat.homework2.controller;

import deim.urv.cat.homework2.model.*;
import deim.urv.cat.homework2.service.LoginService;
import deim.urv.cat.homework2.model.AlertMessage;
import jakarta.mvc.binding.BindingResult;
import jakarta.mvc.binding.ParamError;
import jakarta.mvc.security.CsrfProtected;
import jakarta.mvc.UriRef;
import jakarta.mvc.*;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.enterprise.context.SessionScoped;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.util.logging.*;

@Controller
@Path("login")
@SessionScoped
public class LoginController implements Serializable {

    @Inject private transient BindingResult bindingResult;
    @Inject private transient Logger log;
    @Inject private transient UserSessionBean userSessionBean;
    @Inject private transient LoginService loginService;
    @Inject private transient SignUpAttempts attempts;
    @Inject private transient HttpServletRequest request;
    
    
    @GET
    public String showLoginForm(@QueryParam("logout") String logout) {
        // Si venim de tancar sessió, afegim el missatge d'èxit
        if ("true".equals(logout)) {
            request.setAttribute("logoutMsg", "La teva sessió s'ha tancat correctament!");
        }
        return "login.jsp";
    }
    
    
    
    
    @GET
    @Path("profile")
    public String showProfile() {
        // Verifiquem per seguretat que hi hagi usuari loguejat
        if (userSessionBean.getUser() == null) {
            return "redirect:/login";
        }
        // Si tot està bé, mostrem la nova JSP
        return "userProfile.jsp";
    }

    
    
    
    @POST
    @UriRef("log-in")
    @CsrfProtected
    public String submitLoginForm(@FormParam("username") String user, @FormParam("password") String password, @FormParam("redirectUrl") String redirectUrl) {

        if (bindingResult.isFailed()) {
            AlertMessage alert = AlertMessage.danger("Validation failed!");
            bindingResult.getAllErrors()
                    .stream()
                    .forEach((ParamError t) -> {
                        alert.addError(t.getParamName(), "", t.getMessage());
                    });
            log.log(Level.WARNING, "Data binding for loginForm failed.");
            return "signup-form.jsp";
        }

        if (attempts.hasExceededMaxAttempts()) {
            return "Error404.jsp";
        }

        log.log(Level.INFO, "User: {0}", user);
        log.log(Level.INFO, "Password {0}", password);

        String id = loginService.login(user, password);

        if (id != null) {
            userSessionBean.setCredentials(user, password, id);
            HttpSession session = request.getSession();
            session.setAttribute("user", userSessionBean);
            log.log(Level.INFO, "User {0} successfully logged in.", user);
            attempts.reset();
            
            // Si el formulari ens ha pasat una URL de destí, anem allí.
            if (redirectUrl != null && !redirectUrl.trim().isEmpty()) {
                log.log(Level.INFO, "Redirigint a: {0}", redirectUrl);
                return "redirect:/" + redirectUrl; 
            }
            
            // Si no hi ha redirecció específica, anem a la pàgina principal
            return "redirect:/Models";
        } else {
            log.log(Level.INFO, "Login failed for user: {0}", user);
            userSessionBean.init();
            request.setAttribute("error", "Error: Usuari o contrasenya incorrectes.");
            
            // Si falla el login, és important mantindre el redirectUrl pel següent intent
            // (Passem el valor novament a la vista per a que no es perdi)
            request.setAttribute("redirectUrl", redirectUrl);
            
            return "login.jsp";
        }
    }
    
    
    
    
    @GET
    @Path("logout")
    public String tancar() {
        log.log(Level.INFO, "Sessio Tancada");
        // Invalidar la sessió HTTP real
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        // Netejar el bean per si de cas
        userSessionBean.init();
        // Redirigir al login amb paràmetre per mostrar missatge
        return "redirect:/Models";
    }
}