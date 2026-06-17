package com.example.ewdj_project.controller;

import com.example.ewdj_project.service.TeamScorebordService;
import com.example.ewdj_project.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/teams/scorebord")
public class ScoreBordController {

    private final TeamService teamService;
    private final TeamScorebordService teamScorebordService;

    @GetMapping("/{teamId}")
    public String showTeamScoreboard(@PathVariable Long teamId, Model model) {
        var team = teamService.getTeamById(teamId).orElse(null);
        var scorebord = teamScorebordService.getScorebordVanTeam(teamId);
        var besteSpeler = teamScorebordService.getBesteSpelerVanTeam(teamId).orElse(null);

//        System.out.println("TEAM = " + team);
//        System.out.println("SCOREBORD = " + scorebord);
//        System.out.println("BESTE SPELER = " + besteSpeler);

        model.addAttribute("team", team);
        model.addAttribute("scorebord", scorebord);
        model.addAttribute("besteSpeler", besteSpeler);
        return "teams/scorebord";
    }
}