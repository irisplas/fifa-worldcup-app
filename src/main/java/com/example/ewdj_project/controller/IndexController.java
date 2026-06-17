package com.example.ewdj_project.controller;

import com.example.ewdj_project.service.TeamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
@Slf4j
public class IndexController {

    private final TeamService teamService;

    @GetMapping("/")
    public String showHomePage() {
        log.info("GET / - redirecting to /wedstrijden");
        return "redirect:/wedstrijden";
    }

    @GetMapping("/top10")
    public String showTop10(Model model) {
        log.info("GET /top10 - loading public top 10 teams");
        model.addAttribute("teams", teamService.getTop10Teams());
        log.debug("Top 10 teams added to model");
        return "teams/top10";
    }

    @GetMapping("/login")
    public String login() {
        return "login";  // verwijst naar templates/login.html
    }



    @GetMapping("/403")
    public String accessDenied() {
        return "error/403";
    }
}