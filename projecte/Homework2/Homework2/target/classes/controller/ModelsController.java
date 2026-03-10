package deim.urv.cat.homework2.controller;
import deim.urv.cat.homework2.service.ModelService;

import jakarta.inject.Inject;
import jakarta.mvc.Controller;
import jakarta.mvc.Models;
import jakarta.mvc.binding.BindingResult;
import jakarta.mvc.security.CsrfProtected;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
@Path("Models")
public class ModelsController {

    @Inject
    private BindingResult bindingResult;

    private static final List<Object> users = new ArrayList<>();

    @Inject
    private Models models;
    @Inject
    private ModelService modelService;


    @GET
    @Controller
    public String showModels(@QueryParam("capability") List<String> capability, @QueryParam("provider") String provider) {
        // 1. Cridem al servei passant els filtres (poden ser nuls)
        List<Object> llistaModels = modelService.obtenirModelsFiltrats(capability, provider);
        
        // 2. Passem la llista a la vista amb el nom "models" 
        // (coincideix amb <c:forEach var="model" items="${models}">)
        models.put("models", llistaModels);
        
        // 3. Tornem a la pàgina principal
        return "paginaPrincipal.jsp";
    }


    @POST
    @Controller
    @CsrfProtected
    public String saveUser(@Valid @BeanParam Object user) {
        if (bindingResult.isFailed()) {
            models.put("errors", bindingResult.getAllErrors());
            return "user.jsp";
        }
        String id = UUID.randomUUID().toString();
        users.add(user);
        return "redirect:users/success";
    }

    
    @GET
    @Controller
    @Path("success")
    public String saveUserSuccess() {
        return "signup-success.jsp";
    }

    
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Object> getUsers() {
        return users;
    }
}