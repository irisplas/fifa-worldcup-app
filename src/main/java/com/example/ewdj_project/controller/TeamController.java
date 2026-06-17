package com.example.ewdj_project.controller;

import com.example.ewdj_project.domein.User;
import com.example.ewdj_project.service.TeamService;
import com.example.ewdj_project.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/teams")
public class TeamController {

    private final TeamService teamService;
    private final UserService userService;

    // Hulpmethode: haal ingelogde User op via Authentication
    private User getIngelogdeUser(Authentication auth) {
        return userService.getUserByUsername(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Gebruiker niet gevonden: " + auth.getName()));
    }

    @GetMapping("/top10")
    public String showTop10(Model model) {
        model.addAttribute("teams", teamService.getTop10Teams());
        return "teams/top10";
    }

    @GetMapping("/aanmaken")
    public String showAanmakenFormulier() {
        return "teams/aanmaken";
    }

    @PostMapping("/aanmaken")
    public String verwerkAanmaken(@RequestParam String teamNaam,
                                  Authentication authentication,
                                  Model model) {
        if (teamService.teamNaamBestaatAl(teamNaam)) {
            model.addAttribute("foutmelding", "De teamnaam '" + teamNaam + "' is al in gebruik.");
            model.addAttribute("teamNaam", teamNaam);
            return "teams/aanmaken";
        }
        User user = getIngelogdeUser(authentication);
        teamService.teamAanmaken(teamNaam, user);
        return "redirect:/teams/mijn";
    }

    @GetMapping("/{id}")
    public String showTeam(@PathVariable Long id, Model model,
                           Authentication authentication) {
        User ingelogd = getIngelogdeUser(authentication);
        teamService.getTeamById(id).ifPresentOrElse(
                team -> {
                    model.addAttribute("team", team);
                    model.addAttribute("isEigenaar",
                            team.getEigenaar().getId().equals(ingelogd.getId()));
                    model.addAttribute("leden", teamService.getTeamLeden(id));
                },
                () -> model.addAttribute("fout", "Team niet gevonden")
        );
        return "teams/detail";
    }

    @GetMapping("/aansluiten")
    public String showAansluitenForm() {
        return "teams/aansluiten";
    }

    @PostMapping("/aansluiten")
    public String aansluiten(@RequestParam String inviteCode,
                             Authentication authentication) {
        User user = getIngelogdeUser(authentication);
        teamService.aansluiten(inviteCode, user);
        return "redirect:/teams/mijn";
    }

    @GetMapping("/mijn")
    public String showMijnTeams(Authentication authentication, Model model) {
        User user = getIngelogdeUser(authentication);
        var alleTeams = teamService.getTeamsVanGebruiker(user.getId());

        // Splits: teams waar de gebruiker eigenaar van is vs teams waar ze lid bij zijn
        var eigenTeams = alleTeams.stream()
                .filter(t -> t.getEigenaar().getId().equals(user.getId()))
                .toList();
        var gejoindTeams = alleTeams.stream()
                .filter(t -> !t.getEigenaar().getId().equals(user.getId()))
                .toList();

        model.addAttribute("eigenTeams", eigenTeams);
        model.addAttribute("gejoindTeams", gejoindTeams);
        model.addAttribute("heeftTeams", !alleTeams.isEmpty());
        return "teams/mijn";
    }


    @PostMapping("/{teamId}/leden/{teamLidId}/verwijderen")
    public String verwijderLid(@PathVariable Long teamId,
                               @PathVariable Long teamLidId,
                               Authentication authentication) {
        User ingelogd = getIngelogdeUser(authentication);
        teamService.getTeamById(teamId).ifPresent(team -> {
            if (team.getEigenaar().getId().equals(ingelogd.getId())) {
                teamService.lidVerwijderen(teamLidId);
            }
        });
        return "redirect:/teams/" + teamId;
    }


    @PostMapping("/{teamId}/verlaten")
    public String verlatenTeam(@PathVariable Long teamId,
                               Authentication authentication) {
        User ingelogd = getIngelogdeUser(authentication);
        teamService.getTeamById(teamId).ifPresent(team -> {
            // Eigenaar kan het team niet verlaten, maar wel verwijderen
            if (!team.getEigenaar().getId().equals(ingelogd.getId())) {
                teamService.teamVerlaten(teamId, ingelogd.getId());
            }
        });
        return "redirect:/teams/mijn";
    }


    @PostMapping("/{teamId}/verwijderen")
    public String verwijderenTeam(@PathVariable Long teamId,
                                  Authentication authentication) {
        User ingelogd = getIngelogdeUser(authentication);
        teamService.getTeamById(teamId).ifPresent(team -> {
            if (team.getEigenaar().getId().equals(ingelogd.getId())) {
                teamService.teamVerwijderen(teamId);
            }
        });
        return "redirect:/teams/mijn";
    }



    @PostMapping("/{teamId}/hergenereer-code")
    public String hergenereerCode(@PathVariable Long teamId,
                                  Authentication authentication) {
        User ingelogd = getIngelogdeUser(authentication);
        teamService.getTeamById(teamId).ifPresent(team -> {
            if (team.getEigenaar().getId().equals(ingelogd.getId())) {
                teamService.hergenereerCode(teamId);
            }
        });
        return "redirect:/teams/" + teamId;
    }
}