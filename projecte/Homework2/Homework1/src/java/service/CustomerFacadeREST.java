package service;

import model.entities.Customer;
import model.entities.Model;
import authn.Secured;
import java.util.*;
import jakarta.ejb.*;
import jakarta.persistence.*;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import jakarta.json.*;


@Stateless
@Path("rest/api/v1/customer")
public class CustomerFacadeREST extends AbstractFacade<Customer> {

    @PersistenceContext(unitName = "Sob22PU")
    private EntityManager em;

    public CustomerFacadeREST() {
        super(Customer.class);
    }
    
    @Override
    protected EntityManager getEntityManager(){
        return em;
    }
    
    
    
    
    //GET /rest/api/v1/customer (Llistat JSON dels usuaris)
    @GET
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response llistatCustomers(){
        try {
            // Consulta que agafa TOTS els customers de la base de dades
            List<Customer> customers = em.createNamedQuery("LlistatCustomers", Customer.class).getResultList();

            // Crear array JSON manualment per incloure lastModelId
            JsonArrayBuilder jsonArray = Json.createArrayBuilder();
        
            for (Customer customer : customers) {
                JsonObjectBuilder customerJson = Json.createObjectBuilder().add("id", customer.getId()).add("customername", customer.getCustomername()).add("email", customer.getEmail());
                // Incloure lastModelId sempre, inclus si es null
                if (customer.getLastModelId() != null) {
                    customerJson.add("lastModelId", customer.getLastModelId());
                } else {
                    customerJson.add("lastModelId", JsonValue.NULL);
                }
            
                jsonArray.add(customerJson);
            }

            // Retornem el resultat amb lastModelId incluido
            return Response.ok(jsonArray.build()).build();
        
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error en obtenir el llistat de customers: " + e.getMessage()).build();
        }
    }
    
    
    
    
    //GET /rest/api/v1/customer/${id} (Informació d'usuari amb identificador X)
    @GET
    @Path("{id}")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response infoCustomer(@PathParam("id") Long id){
        try {
            // Buscar customer a la base de dades mitjançant el seu ID
            Customer customer = em.find(Customer.class, id);
            
            // Verificar que el customer existeix
            if (customer == null) {
                // Si no existeix, retornem error 404 Not Found
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            
            // Construim resposta JSON manualment (no incloure contransenya)
            JsonObjectBuilder json = Json.createObjectBuilder().add("id", customer.getId()).add("customername", customer.getCustomername()).add("email", customer.getEmail());
            
            // Afegim l'enllaç HATEOAS a l'últim model consultat
            if (customer.getLastModelId() != null) {
                json.add("links", Json.createObjectBuilder().add("model", "rest/api/v1/model/" + customer.getLastModelId()));
            } else {
                json.add("links", Json.createObjectBuilder().add("model", JsonValue.NULL));
            }
            
            // Retornem codi 200 OK
            return Response.ok(json.build()).type(MediaType.APPLICATION_JSON).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error en obtenir la informació del customer: " + e.getMessage()).build();
        }
    }
    
    
    @GET
    @Path("/login")
    @Secured
    public Response loginCustomer() {
        return Response.status(Response.Status.OK).build();
    }
    
    
    
    //PUT /rest/api/v1/customer/${id} (Modificar dades client amb identificador X)
    @PUT
    @Path("/{id}")
    @Secured
    @Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response updateCustomer(@PathParam("id") Long id, Customer dadesEntrada) {
        try {
            // Busquem el customer pel seu id
            Customer customer = em.find(Customer.class, id);
            
            // Si no s'ha trobat, retornem codi d'error 404 Not Found
            if (customer == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            
            // Actualitzar contrasenya, nom i email
            if (dadesEntrada.getContrasenya() != null) {
                customer.setContrasenya(dadesEntrada.getContrasenya());
            }
            if (dadesEntrada.getCustomername() != null) {
                customer.setCustomername(dadesEntrada.getCustomername());
            }
            if (dadesEntrada.getEmail() != null) {
            customer.setEmail(dadesEntrada.getEmail());
            }
            
            // Actualitzar contrasenya si es proporciona
            if (dadesEntrada.getContrasenya() != null && !dadesEntrada.getContrasenya().trim().isEmpty()) {
                customer.setContrasenya(dadesEntrada.getContrasenya());
            }
            
            // Actualitzar models si es proporcionen
            if (dadesEntrada.getModels() != null) {
                // Netejar els models actuals i afegir els nous
                customer.getModels().clear();
                for (Model modelInput : dadesEntrada.getModels()) {
                    Model managedModel = em.find(Model.class, modelInput.getId());
                    if (managedModel != null) {
                        customer.getModels().add(managedModel);
                    }
                }
            }
            
            em.merge(customer);
        
            return Response.ok(customer).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error en actualitzar el customer: " + e.getMessage()).build();
        }
    }
}
