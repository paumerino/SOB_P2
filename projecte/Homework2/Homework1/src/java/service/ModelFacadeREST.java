package service;

import model.entities.Model;
import authn.Secured;
import java.util.*;
import jakarta.ejb.*;
import jakarta.persistence.*;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import jakarta.transaction.*;
import jakarta.servlet.http.HttpServletRequest;


@Stateless
@Path("rest/api/v1/model")
public class ModelFacadeREST extends AbstractFacade<Model> {

    @PersistenceContext(unitName = "Sob22PU")
    private EntityManager em;

    public ModelFacadeREST() {
        super(Model.class);
    }
    
    @Override
    protected EntityManager getEntityManager(){
        return em;
    }
    
    
    
    
    //GET /rest/api/v1/models?capability=${capability}&provider=${provider} (Llista tots els models disponibles, ordenats per nom)
    @GET
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, })
    public Response llistatModels(@QueryParam("capability") List<String> capabilities, @QueryParam("provider") String provider){
        try {
            // Validar paràmetres d'entrada
            if (capabilities != null && capabilities.size() > 2) {
                return Response.status(Response.Status.BAD_REQUEST).entity("Error: Màxim 2 capabilities permesos").build();
            }
        
            if (capabilities != null) {
                for (String capability : capabilities) {
                    if (capability != null && capability.trim().isEmpty()) {
                        return Response.status(Response.Status.BAD_REQUEST).entity("Error: El paràmetre capability no pot estar buit").build();
                    }
                }
            }
        
            if (provider != null && provider.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST).entity("Error: El paràmetre provider no pot estar buit").build();
            }
        
            // Creem consulta base
            String baseQuery = "SELECT m FROM Model m WHERE 1=1";       //Sempre cert
            StringBuilder queryBuilder = new StringBuilder(baseQuery);
        
            // Afegir filtres de capabilities (máx 2)
            if (capabilities != null && !capabilities.isEmpty()) {
                for (int i = 0; i < Math.min(capabilities.size(), 2); i++) {
                    //Utilitzar LIKE per una cerca parcial
                    queryBuilder.append(" AND m.capabilities LIKE :capability").append(i);
                }
            }
        
            // Afegir filtre de provider
            if (provider != null && !provider.trim().isEmpty()) {
                queryBuilder.append(" AND m.provider = :provider");
            }
       
            // Ordenar els resultats alfabèticament
            queryBuilder.append(" ORDER BY m.name");
        
            // Crear y executar la consulta
            TypedQuery<Model> query = em.createQuery(queryBuilder.toString(), Model.class);
        
            // Assignació de paràmetres
            if (capabilities != null && !capabilities.isEmpty()) {
                for (int i = 0; i < Math.min(capabilities.size(), 2); i++) {
                    //%cadena% busca en qualsevol part del camp capabilities
                    query.setParameter("capability" + i, "%" + capabilities.get(i) + "%");
                }
            }
        
            // Cerca exacta per provider
            if (provider != null && !provider.trim().isEmpty()) {
                query.setParameter("provider", provider);
            }
        
            // Executar la consulta i retornar la llista de models
            List<Model> models = query.getResultList();
        
            // Verificar si s'han trobat resultats
            if (models.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND).entity("No s'han trobat models amb els criteris de cerca especificats").build();
            }
        
            return Response.ok(models).build();
        
        } catch (Exception e) {
            // Capturar qualsevol altra excepció inesperada
            return Response.status(Response.Status.BAD_REQUEST).entity("Error en processar la sol·licitud: " + e.getMessage()).build();
        }
    }
    
    
    
    
    //GET /rest/api/v1/models/${id} (Detalls complets del model)
    @GET
    @Path("/{id}")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response detallsModel(@PathParam("id") Long id, @Context HttpServletRequest request) {
        //Buscar el model a la base de dades
        Model model = super.find(id);       //Utilitzar find() heretat per buscar el model pel seu ID
    
        // Verificar si el model existeix
        if (model == null) {
            // Si no es troba el model, retorna error 404 Not Found
            return Response.status(Response.Status.NOT_FOUND).build();
        }
     
        // Verificar si el model és privat
        // Només requereix autentificació si el model està marcat com a privat (1)
        if (model.getIsPrivate() != null && model.getIsPrivate()) {
            // Obtenir el header Authorization de la petició HTTP
            String authHeader = request.getHeader("Authorization");
       
            //S i no hi ha header Authorization o no és del tipus Basic, solicitem autentificació
            if (authHeader == null || !authHeader.startsWith("Basic ")) {
                // Solicitar autentificació amb Basic Auth
                return Response.status(Response.Status.UNAUTHORIZED).build();
            }
        
            // Verificar credencials
            try {
                // DECODIFICAR CREDENCIALS
                // 1. Eliminar "Basic " del header
                String encodedCredentials = authHeader.substring("Basic ".length());
                // 2. Decodificar de Base64 a String
                String credentials = new String(java.util.Base64.getDecoder().decode(encodedCredentials), "UTF-8");
                // 3. Separar usuari i contrasenya (format "usuari:contrasenya")
                String[] parts = credentials.split(":", 2);
            
                // Verificar usuari i contrasenya (han de ser "sob:sob")
                if (parts.length != 2 || !"sob".equals(parts[0]) || !"sob".equals(parts[1])) {
                    return Response.status(Response.Status.UNAUTHORIZED).build();
                }
            } catch (Exception e) {
                // Si hi ha error al decodificar, es considera autentificació invàlida
                return Response.status(Response.Status.UNAUTHORIZED).build();
            }
        }
        
        // Models públics: sempre
        // Models privats: només amb autentificació correcta
        return Response.ok(model).build();
    }
    
    
    
    
    //POST /rest/api/v1/models (Registrar nou model al catàleg)
    @POST
    @Secured
    @Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    @Transactional 
    public Response registrarModel(Model model){
        // Verifiquem si ja existeix un model amb el mateix nom
        List<Model> resultats = em.createNamedQuery("ModelPerNom", Model.class).setParameter("nom", model.getName()).getResultList();
        
        if (!resultats.isEmpty()) {
            return Response.status(Response.Status.CONFLICT).build();
        }
        
        // Validar que el proveïdor existeix (que l'usuari hagi posat algo)
        if (model.getProvider() == null || model.getProvider().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        
        // Verificar si el proveïdor existeix a la base de dades
        try {
            List<Model> providers = em.createNamedQuery("ProviderPerNom", Model.class).setParameter("provider", model.getProvider().trim()).getResultList();

            if (providers.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST).entity("El proveïdor no existeix").build();
            }
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        
        // Validar les capacitats
        if (model.getCapabilities() != null && !model.getCapabilities().isEmpty()) {
            String capacitat = model.getCapabilities();
            if (!capacitat.equals("chat-completion") &&
                !capacitat.equals("code-generation") &&
                !capacitat.equals("audio-generation") &&
                !capacitat.equals("text-to-image") &&
                !capacitat.equals("text-to-speech") &&
                !capacitat.equals("reasoning") &&
                !capacitat.equals("multilingual") &&
                !capacitat.equals("coding")) {
                return Response.status(Response.Status.BAD_REQUEST).build();
            }
        }
        
        // Validar valors raonables
        if (model.getContextLength() == null || model.getContextLength() < 0) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        if (model.getQualityIndex() == null || model.getQualityIndex() < 0 || model.getQualityIndex() > 1) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        
        // Si tot és correcte, creem el model
        em.persist(model);
        
        // Retornem codi 201 Created amb ID del model
        return Response.status(Response.Status.CREATED).entity("{\"id\": " + model.getId() + "}").build();
    }
    
    
    
    
    //PUT /rest/api/v1/models/{id} (Modifica info d'un model existent)
    @PUT
    @Secured
    @Path("/{id}")
    @Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    @Transactional
    public Response modificarInfoModel(@PathParam("id") Long id, Model modelActualitzat) {
        try {
            // Verificar que el mètode existeix
            Model modelExistent = em.find(Model.class, id);
            if(modelExistent == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
        
            // Assignar ID per assegurar que actualitza el correcte
            modelActualitzat.setId(id);
        
            // Usar el mètode edit del AbstractFacade
            super.edit(modelActualitzat);
        
            return Response.status(Response.Status.OK).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    
    
    
    //DELETE /rest/api/v1/models/{id} (Esborrar model)
    @DELETE
    @Path("/{id}")
    @Transactional
    @Secured
    public Response esborrarModel(@PathParam("id") Long id) {
        // Buscar el model pel seu id
        Model model = em.find(Model.class, id);
        
        // Eliminar el model de la BD
        if (model != null) {
            em.remove(model);
            return Response.status(Response.Status.OK).build();
        }
        
        return Response.status(Response.Status.NOT_FOUND).build();
    }
}
