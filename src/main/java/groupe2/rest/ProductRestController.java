package groupe2.rest;


import groupe2.entity.Product;
import groupe2.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/product")
public class ProductRestController {

    @Autowired
    private ProductService productService;

    /** GET /api/product - liste des produits (filtrable par ?typeId=). */
    @GetMapping
    public List<Product> getList(@RequestParam(value = "typeId", required = false) Long typeId){
        return (typeId != null)
                ? productService.findByTypeId(typeId)
                : productService.findAll();
    }

    /** GET /api/product/{id} - detail d'un produit. */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable Long id){
        Product product = productService.findById(id);

        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Produit introuvable (id=" + id + ")"));
        }
        return ResponseEntity.ok(product);
    }

    /** POST /api/product - creation. Le type se passe via {"type": {"id": 1}} ou ?typeId=1. */
    @PostMapping
    public ResponseEntity<Product> save(@RequestBody Product product,
                                        @RequestParam(value = "typeId", required = false) Long typeId){
        Long resolvedTypeId = (typeId != null)
                ? typeId
                : (product.getType() != null ? product.getType().getId() : null);

        product.setId(null);
        Product created = productService.save(product, resolvedTypeId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** PUT /api/product/{id} - mise a jour complete. */
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @RequestBody Product product,
                                    @RequestParam(value = "typeId", required = false) Long typeId){
        Product existing = productService.findById(id);

        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Produit introuvable (id=" + id + ")"));
        }

        Long resolvedTypeId = (typeId != null)
                ? typeId
                : (product.getType() != null ? product.getType().getId() : null);

        product.setId(id);
        return ResponseEntity.ok(productService.save(product, resolvedTypeId));
    }

    /** DELETE /api/product/{id}. */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id){
        Product existing = productService.findById(id);

        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Produit introuvable (id=" + id + ")"));
        }
        productService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Produit supprime avec succes"));
    }
}
