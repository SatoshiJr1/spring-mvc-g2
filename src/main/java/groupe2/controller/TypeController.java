package groupe2.controller;


import groupe2.entity.Type;
import groupe2.service.TypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/type")
public class TypeController {

    @Autowired
    private TypeService typeService;

    /** READ : liste de tous les types. */
    @GetMapping
    public String getList(Model model){
        List<Type> list = typeService.findAll();
        model.addAttribute("types", list);
        return "type";
    }

    /** CREATE : affichage du formulaire de creation. */
    @GetMapping("/new")
    public String form(Model model){
        model.addAttribute("type", new Type());
        return "form-type";
    }

    /** READ : detail d'un type avec la liste de ses produits (cote One de la relation OneToMany). */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirect){
        Type type = typeService.findByIdWithProducts(id);

        if (type == null) {
            redirect.addFlashAttribute("error", "Type introuvable (id=" + id + ")");
            return "redirect:/type";
        }
        model.addAttribute("type", type);
        model.addAttribute("products", type.getProducts());
        return "detail-type";
    }

    /** CREATE + UPDATE. */
    @PostMapping
    public String save(@ModelAttribute Type type, RedirectAttributes redirect){
        boolean isUpdate = type.getId() != null;
        typeService.save(type);
        redirect.addFlashAttribute("success", isUpdate
                ? "Type modifie avec succes"
                : "Type ajoute avec succes");
        return "redirect:/type";
    }

    /** UPDATE : affichage du formulaire pre-rempli. */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirect){
        Type type = typeService.findById(id);

        if (type == null) {
            redirect.addFlashAttribute("error", "Type introuvable (id=" + id + ")");
            return "redirect:/type";
        }
        model.addAttribute("type", type);
        return "form-type";
    }

    /** DELETE : supprime aussi les produits rattaches (cascade). */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect){
        long nbProducts = typeService.countProducts(id);
        typeService.delete(id);
        redirect.addFlashAttribute("success", nbProducts > 0
                ? "Type supprime avec succes (" + nbProducts + " produit(s) associe(s) supprime(s))"
                : "Type supprime avec succes");
        return "redirect:/type";
    }
}
