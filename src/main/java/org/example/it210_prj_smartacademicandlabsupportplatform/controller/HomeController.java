package org.example.it210_prj_smartacademicandlabsupportplatform.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({"/", "/home"})
    public String homePage() {
        return "home";
    }
}