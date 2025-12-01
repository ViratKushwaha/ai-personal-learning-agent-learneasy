package com.kaggle.capstone.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class SpaController {

    @RequestMapping(value = {
            "/{path:^(?!api$)[^\\.]*}",
            "/**/{path:^(?!api)(?!.*\\.).*$}"
    })
    public String forwardAngularRoutes() {
        // Forward to index.html for Angular to handle routing
        return "forward:/index.html";
    }
}