package model.entities;

import java.io.Serializable;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.persistence.ManyToMany;
import java.util.List;


@XmlRootElement
@Entity

//POST 
@NamedQuery(name = "ModelPerNom", query = "SELECT m FROM Model m WHERE m.name = :nom")
@NamedQuery(name = "ProviderPerNom", query = "SELECT p FROM Model p WHERE p.provider = :provider")

public class Model implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @SequenceGenerator(name="Model_Gen", allocationSize=1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "Model_Gen")
    private Long id; 
    
    private String name;
    private String provider;
    private String capabilities;
    private String license;
    private String trainingData;
    private String version;
    private Boolean isPrivate;
    private String description;
    private Integer contextLength;
    private Double qualityIndex;
    private String inputType;
    private String outputType;
    private String lastUpdate;
    private String publisher;
    private String languages;    
    
      
    //Relació ManyToMany amb Customer
    @ManyToMany(mappedBy = "models")
    private List<Customer> usuarisAmbAcces;

    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    
    public List<Customer> getUsuarisAmbAcces() {
        return usuarisAmbAcces;
    }

    public void setUsuarisAmbAcces(List<Customer> usuarisAmbAcces) {
        this.usuarisAmbAcces = usuarisAmbAcces;
    }
    
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProvider(){
        return provider;
    }
    
    public void setProvider(String provider){
        this.provider = provider;
    }
    
    public String getCapabilities(){
        return capabilities;
    }
    
    public void setCapabilities(String capabilities){
        this.capabilities = capabilities;
    }
    
    public String getLicense(){
        return license;
    }
    
    public void setLicense(String license){
        this.license = license;
    }
    
    public String getTrainingData(){
        return trainingData;
    }
    
    public void setTrainingData (String trainingData){
        this.trainingData = trainingData;
    }
    
    public String getVersion(){
        return version;
    }
    
    public void setVersion(String version){
        this.version = version;
    }
    
    public Boolean getIsPrivate() {
        return isPrivate;
    }
    
    public void setIsPrivate(Boolean isPrivate) {
        this.isPrivate = isPrivate;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getContextLength() {
        return contextLength;
    }
    
    public void setContextLength(Integer contextLength) {
        this.contextLength = contextLength;
    }
    
    public Double getQualityIndex() {
        return qualityIndex;
    }
    
    public void setQualityIndex(Double qualityIndex) {
        this.qualityIndex = qualityIndex;
    }
    
    public String getInputType() {
        return inputType;
    }
    
    public void setInputType(String inputType) {
        this.inputType = inputType;
    }
    
    public String getOutputType() {
        return outputType;
    }
    
    public void setOutputType(String outputType) {
        this.outputType = outputType;
    }
    
    public String getLastUpdate(){
        return lastUpdate;
    }
    
    public void setLastUpdate (String lastUpdate){
        this.lastUpdate = lastUpdate;
    }
    
    public String getPublisher(){
        return publisher;
    }
    
    public void setPublisher(String publisher){
        this.publisher = publisher;
    }
    
    public String getLanguages() {
        return languages;
    }
    
    public void setLanguages(String languages) {
        this.languages = languages;
    }
    
    
    
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Model)) {
            return false;
        }
        Model other = (Model) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "MODEL -> "+"id: " + id + "\nname: " + name + "\nprovider: " + provider + "\ncapabilities: " + capabilities + "\nlicense: " + license + "\ntrainingData: " + trainingData + "\nversion=" + version;
    }
}
