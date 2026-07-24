package groupe2.controller;

import groupe2.service.ProductService;
import groupe2.service.TypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private ProductService productService;

    @Autowired
    private TypeService typeService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("nbProducts", productService.findAll().size());
        model.addAttribute("nbTypes", typeService.findAll().size());
        return "home";
    }
}
