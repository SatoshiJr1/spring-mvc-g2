package groupe2.rest;


import groupe2.entity.Product;
import groupe2.entity.Type;
import groupe2.service.ProductService;
import groupe2.service.TypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/type")
public class TypeRestController {

    @Autowired
    private TypeService typeService;

    @Autowired
    private ProductService productService;

    /** GET /api/type - liste des types. */
    @GetMapping
    public List<Type> getList(){
        return typeService.findAll();
    }

    /** GET /api/type/{id} - detail d'un type. */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable Long id){
        Type type = typeService.findById(id);

        if (type == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Type introuvable (id=" + id + ")"));
        }
        return ResponseEntity.ok(type);
    }

    /** GET /api/type/{id}/products - cote One de la relation OneToMany. */
    @GetMapping("/{id}/products")
    public ResponseEntity<?> getProducts(@PathVariable Long id){
        Type type = typeService.findById(id);

        if (type == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Type introuvable (id=" + id + ")"));
        }
        List<Product> products = productService.findByTypeId(id);
        return ResponseEntity.ok(products);
    }

    /** POST /api/type - creation. */
    @PostMapping
    public ResponseEntity<Type> save(@RequestBody Type type){
        type.setId(null);
        Type created = typeService.save(type);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** PUT /api/type/{id} - mise a jour. */
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Type type){
        Type existing = typeService.findById(id);

        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Type introuvable (id=" + id + ")"));
        }
        type.setId(id);
        return ResponseEntity.ok(typeService.save(type));
    }

    /** DELETE /api/type/{id} - supprime aussi les produits rattaches (cascade). */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id){
        Type existing = typeService.findById(id);

        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Type introuvable (id=" + id + ")"));
        }
        long nbProducts = typeService.countProducts(id);
        typeService.delete(id);
        return ResponseEntity.ok(Map.of(
                "message", "Type supprime avec succes",
                "produitsSupprimes", nbProducts));
    }
}
