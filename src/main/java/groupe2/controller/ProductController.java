package groupe2.controller;


import groupe2.entity.Product;
import groupe2.service.ProductService;
import groupe2.service.TypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


import java.util.List;

@Controller
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private TypeService typeService;

    /** READ : liste de tous les produits (filtrable par type). */
    @GetMapping
    public String getList(@RequestParam(value = "typeId", required = false) Long typeId, Model model){
        List<Product> list = (typeId != null)
                ? productService.findByTypeId(typeId)
                : productService.findAll();

        model.addAttribute("products", list);
        model.addAttribute("types", typeService.findAll());
        model.addAttribute("selectedTypeId", typeId);
        return "product";
    }

    /** CREATE : affichage du formulaire de creation. */
    @GetMapping("/new")
    public String form(Model model){
        model.addAttribute("product", new Product());
        model.addAttribute("types", typeService.findAll());
        return "form-product";
    }

    /** READ : detail d'un produit. */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirect){
        Product product = productService.findById(id);

        if (product == null) {
            redirect.addFlashAttribute("error", "Produit introuvable (id=" + id + ")");
            return "redirect:/product";
        }
        model.addAttribute("product", product);
        return "detail-product";
    }

    /** CREATE + UPDATE : un id present dans le formulaire declenche une mise a jour. */
    @PostMapping
    public String save(@ModelAttribute Product product,
                       @RequestParam(value = "typeId", required = false) Long typeId,
                       RedirectAttributes redirect){
        boolean isUpdate = product.getId() != null;
        productService.save(product, typeId);
        redirect.addFlashAttribute("success", isUpdate
                ? "Produit modifie avec succes"
                : "Produit ajoute avec succes");
        return "redirect:/product";
    }

    /** DELETE. */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect){
        productService.delete(id);
        redirect.addFlashAttribute("success", "Produit supprime avec succes");
        return "redirect:/product";
    }

    /** UPDATE : affichage du formulaire pre-rempli. */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirect){
        Product product = productService.findById(id);

        if (product == null) {
            redirect.addFlashAttribute("error", "Produit introuvable (id=" + id + ")");
            return "redirect:/product";
        }
        model.addAttribute("product", product);
        model.addAttribute("types", typeService.findAll());
        return "form-product";
    }


}
