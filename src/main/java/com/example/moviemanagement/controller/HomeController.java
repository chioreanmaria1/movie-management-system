package com.example.moviemanagement.controller;

import com.example.moviemanagement.DemoApplication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {
    @GetMapping("/home")
    public String home(Model model){
        model.addAttribute("activeProfile", DemoApplication.getCurrentProfile());
        model.addAttribute("restarting", DemoApplication.isRestarting());
        return "home/index";
    }

    @PostMapping("/home/switch-profile")
    public String switchProfile(@RequestParam String profile, RedirectAttributes redirectAttributes) {
        DemoApplication.switchProfileAsync(profile);
        redirectAttributes.addFlashAttribute("statusMessage", "Switching profile to " + profile + "... wait 2-3 seconds and refresh if needed.");  //un flash attribute este păstrat scurt (de regulă în sesiune) doar până la următoarea cerere (GET /home), este pus automat în Model-ul acelei cereri și apoi este șters automat, ca să nu rămână blocat la un refresh ulterior. Flash attribute-mecanism din Spring MVC gandit special pt redirect uri
        return "redirect:/home";
    }
}
