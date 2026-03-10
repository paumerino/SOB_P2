package deim.urv.cat.homework2.service;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Base64;

public class ModelService {
    
    private static final String API_URL = "http://localhost:8080/Homework1/webresources/rest/api/v1/model";
    
    // Mètode intern per obtenir la llista incial de models
    public List<Object> obtenirModelsFiltrats(List<String> capabilities, String provider) {
        Client client = ClientBuilder.newClient();
        WebTarget target = client.target(API_URL);
        
        // Si hi ha capability seleccionada, la afegim a la URL com QueryParam
        if (capabilities != null && !capabilities.isEmpty()) {
            for (String cap : capabilities) {
                if (!cap.trim().isEmpty()) {
                    target = target.queryParam("capability", cap);
                }
            }
        }
        
        // Si hi ha provider seleccionat, l'afegim a la URL
        if (provider != null && !provider.trim().isEmpty()) {
            target = target.queryParam("provider", provider);
        }

        try {
            // Fem la petició GET
            Response response = target.request(MediaType.APPLICATION_JSON).get();
            
            // Si retorna 200 OK, retornem la llista
            if (response.getStatus() == Response.Status.OK.getStatusCode()) {
                return response.readEntity(new GenericType<List<Object>>() {});
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Si falla o no hi ha models (404), retornem llista buida para evitar errors a la JSP
        return new ArrayList<>();
    }
     
    
    public Map<String, Object> findModelById(Long id) {
        Client client = ClientBuilder.newClient();
        WebTarget target = client.target(API_URL).path(String.valueOf(id));
        
        try {
            Response response = target.request(MediaType.APPLICATION_JSON).get();
            
            // 200 OK -> és públic i tenim dades
            if (response.getStatus() == Response.Status.OK.getStatusCode()) {
                return response.readEntity(new GenericType<Map<String, Object>>() {});
            }

            // 401 -> és privat. Retornem mapa "fals" per avisar al controlador
            if (response.getStatus() == Response.Status.UNAUTHORIZED.getStatusCode()) {
                Map<String, Object> privateModel = new HashMap<>();
                privateModel.put("isPrivate", true);
                privateModel.put("id", id);
                return privateModel;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
    
    
    public Map<String, Object> findModelByIdAuthenticated(Long id) {
        Client client = ClientBuilder.newClient();
        WebTarget target = client.target(API_URL).path(String.valueOf(id));
        
        try {
            // Generem la capçalera "Basic sob:sob"
            String auth = "sob:sob";
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            String authHeader = "Basic " + encodedAuth;

            // Fem la petició INCLOENT la capçalera Authorization
            Response response = target.request(MediaType.APPLICATION_JSON)
                                      .header("Authorization", authHeader)
                                      .get();
            
            if (response.getStatus() == Response.Status.OK.getStatusCode()) {
                return response.readEntity(new GenericType<Map<String, Object>>() {});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
}