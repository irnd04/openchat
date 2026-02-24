package com.openchat.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping({"/", "/login", "/lobby", "/chat/**"})
    public String forward() {
        return "forward:/index.html";
    }
}
