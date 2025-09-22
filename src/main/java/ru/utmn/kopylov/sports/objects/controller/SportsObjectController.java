package ru.utmn.kopylov.sports.objects.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SportsObjectController {

    @GetMapping("/hello")
    public String hello(){
        return "Hello World";
    }
}
