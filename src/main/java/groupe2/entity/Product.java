package groupe2.entity;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String libelle;

    private double prix;

    /**
     * Cote "Many" de la relation OneToMany : plusieurs Products pour un seul Type.
     * La cle etrangere type_id est stockee dans la table products.
     *
     * L'association est volontairement facultative (type_id nullable) : un produit
     * peut etre saisi avant que sa categorie n'existe, il apparait alors comme
     * "Non classe". Pour la rendre obligatoire il faudrait
     * @ManyToOne(optional = false) et @JoinColumn(nullable = false).
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "type_id")
    @JsonIgnoreProperties({"products", "hibernateLazyInitializer", "handler"})
    private Type type;

    public Product() {
    }

    public Product(Long id, String libelle, double prix) {
        this.id = id;
        this.libelle = libelle;
        this.prix = prix;
    }

    public Product(Long id, String libelle, double prix, Type type) {
        this.id = id;
        this.libelle = libelle;
        this.prix = prix;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", libelle='" + libelle + '\'' +
                ", prix=" + prix +
                ", type=" + (type != null ? type.getLibelle() : "null") +
                '}';
    }
}
