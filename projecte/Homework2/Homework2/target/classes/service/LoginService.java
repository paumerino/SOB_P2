package deim.urv.cat.homework2.service;

import deim.urv.cat.homework2.controller.UserSessionBean;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Base64;


public class LoginService {
    private final Client client;
    private final WebTarget webTarget;

    public LoginService() {
        this.client = ClientBuilder.newClient();
        this.webTarget = client.target("http://localhost:8080/Homework1/webresources/rest/api/v1/customer");
    }
    

    public String login(String nom, String contrasenya) {
        // Codifica les credencials en Base64 per a l'encapçalament Authorization
        String base64Credentials = Base64.getEncoder().encodeToString((nom + ":" + contrasenya).getBytes());
        // Construeix l'objecte JSON buit (l'autenticació viatja al header)
        JsonObject jsonInput = Json.createObjectBuilder().build();

        // Realitza la crida POST
        Invocation.Builder builder = webTarget.path("login").request(MediaType.APPLICATION_JSON);
        
        try (Response response = builder.header("Authorization", "Basic " + base64Credentials)
                                         .get()) {

            int resposta = response.getStatus();
            System.out.println(resposta);
            // Si el backend retorna 200 OK, l'usuari és vàlid
            if (resposta == Response.Status.OK.getStatusCode()) {
                // Obtenim l'ID de l'usuari retornat pel backend
                String id = response.readEntity(String.class);
                return id;
            }
        } catch (Exception e) {
            // Gestió d'errors de connexió
            System.out.println(e);
            return null;
        }
        return null;
    }
    
    
    public boolean addUser(UserSessionBean user) {
        Response response = webTarget.request(MediaType.APPLICATION_JSON)
            .post(Entity.entity(user, MediaType.APPLICATION_JSON));
            
        return response.getStatus() == Response.Status.CREATED.getStatusCode();
    }

    
    public void close() {
        if (client != null) {
            client.close();
        }
    }
}