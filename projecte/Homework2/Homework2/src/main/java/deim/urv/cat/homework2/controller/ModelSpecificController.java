package deim.urv.cat.homework2.controller;

import deim.urv.cat.homework2.service.ModelService;
import jakarta.inject.Inject;
import jakarta.mvc.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Context;
import java.util.logging.Logger;
import java.util.Map;

@Controller
@Path("ModelDetall")
public class ModelSpecificController {

    @Inject private Logger log;
    @Inject private UserSessionBean userSessionBean;
    @Context private HttpServletRequest request;
    @Inject private ModelService modelService;

    @GET
    @Path("{id}")
    public String showModelDetail(@PathParam("id") Long id) {
        // 1. Intent de búsqueda anònima
        Map<String, Object> model = modelService.findModelById(id);

        if (model == null) {
            return "error.jsp"; 
        }

        // 2. Comprovar Privacitat
        Object isPrivateObj = model.get("isPrivate"); 
        boolean isPrivate = false;
        if (isPrivateObj != null) isPrivate = Boolean.parseBoolean(isPrivateObj.toString());

        boolean isUserLoggedIn = (userSessionBean.getUser() != null);

        // CAS A: Privat y SENSE Login -> ACCÉS DENEGAT
        if (isPrivate && !isUserLoggedIn) {
            log.info("Accés denegat. Redirigint a avís.");
            request.setAttribute("targetId", id);
            return "accesDenegat.jsp"; 
        }

        // CAS B: Privat y AMB Login -> NECESSITEM LES DADES REALS
        // Com la primera búsqueda ha retornat un mapa buit (només isPrivate), 
        // ara fem la búsqueda autenticada per omplir les dades
        if (isPrivate && isUserLoggedIn) {
            log.info("Usuari autoritzat. Recuperant dades xifrades del backend...");
            model = modelService.findModelByIdAuthenticated(id);
            
            // Seguretat extra: si falla la segona petició
            if (model == null) return "error.jsp";
        }

        // 3. Enviem les dades (sigui públic o privat desbloquejat) a la vista
        request.setAttribute("model", model);
        
        return "modelEspecific.jsp";
    }
}