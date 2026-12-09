package com.makersacademy.acebook.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class PlayController {


    @GetMapping("/play")
    public ModelAndView play() {
        return new ModelAndView("/play/index");
    }

    // Challenge a player to a brawl
    @PostMapping("/play/{id}/challenge")
    public RedirectView challengeFriend(@PathVariable Long id){


    }
}
