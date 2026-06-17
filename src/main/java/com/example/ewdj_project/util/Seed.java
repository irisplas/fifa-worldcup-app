package com.example.ewdj_project.util;

import com.example.ewdj_project.domein.*;
import com.example.ewdj_project.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.Month;

@Component
@RequiredArgsConstructor
public class Seed implements CommandLineRunner {

    private final WedstrijdRepository wedstrijdRepository;
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final TeamLidRepository teamLidRepository;
    private final PrognoseRepository prognoseRepository;
    private final PasswordEncoder passwordEncoder;


    @Override
    public void run(String... args) {
        if (!wedstrijdRepository.findAllByOrderByDatumAsc().isEmpty()) {
            return;
        }

        User admin  = new User("admin",  "admin@fifa.com",   passwordEncoder.encode("admin123"),  Role.ADMIN);
        User iris   = new User("iris",   "iris@fifa.com",    passwordEncoder.encode("iris123"),   Role.USER);
        User lena   = new User("lena",   "lena@fifa.com",    passwordEncoder.encode("lena123"),   Role.USER);
        User tibo   = new User("tibo",   "tibo@fifa.com",    passwordEncoder.encode("tibo123"),   Role.USER);
        User maxime = new User("maxime", "maxime@fifa.com",  passwordEncoder.encode("maxime123"), Role.USER);
        User guest  = new User("guest",  "guest@fifa.com",   passwordEncoder.encode("guest123"),  Role.GUEST);

        userRepository.save(admin);
        userRepository.save(iris);
        userRepository.save(lena);
        userRepository.save(tibo);
        userRepository.save(maxime);
        userRepository.save(guest);



        Wedstrijd w1 = new Wedstrijd("Belgium",   "France",    LocalDateTime.of(2026, Month.JUNE, 11, 15, 0),  "Boston",      "Fenway Park",      "1234");
        Wedstrijd w2 = new Wedstrijd("Finland",   "Germany",   LocalDateTime.of(2026, Month.JUNE, 11, 18, 0),  "New York",    "MetLife Stadium",  "1235");
        Wedstrijd w3 = new Wedstrijd("Bulgaria",  "England",   LocalDateTime.of(2026, Month.JUNE, 12, 21, 0),  "Dallas",      "AT&T Stadium",     "1236");
        Wedstrijd w4 = new Wedstrijd("Romania",   "Turkey",    LocalDateTime.of(2026, Month.JUNE, 13, 15, 0),  "Dallas",      "AT&T Stadium",     "1237");
        Wedstrijd w5 = new Wedstrijd("Brazil",    "Argentina", LocalDateTime.of(2026, Month.JUNE, 14, 21, 0),  "Los Angeles", "SoFi Stadium",     "1238");
        Wedstrijd w6 = new Wedstrijd("Spain",     "Portugal",  LocalDateTime.of(2026, Month.JUNE, 15, 18, 0),  "Miami",       "Hard Rock Stadium","1239");
        Wedstrijd w7 = new Wedstrijd("Netherlands","Japan",    LocalDateTime.of(2026, Month.JUNE, 16, 15, 0),  "Seattle",     "Lumen Field",      "1240");
        Wedstrijd w8 = new Wedstrijd("USA",       "Mexico",    LocalDateTime.of(2026, Month.JUNE, 17, 21, 0),  "New York",    "MetLife Stadium",  "1241");

        wedstrijdRepository.save(w1);
        wedstrijdRepository.save(w2);
        wedstrijdRepository.save(w3);
        wedstrijdRepository.save(w4);
        wedstrijdRepository.save(w5);
        wedstrijdRepository.save(w6);
        wedstrijdRepository.save(w7);
        wedstrijdRepository.save(w8);

        // Stel een officiële score in voor al gespeelde wedstrijden
        w1.setOfficieleScore(2, 1);
        w2.setOfficieleScore(0, 3);
        w3.setOfficieleScore(1, 1);
        wedstrijdRepository.save(w1);
        wedstrijdRepository.save(w2);
        wedstrijdRepository.save(w3);

        Team teamAlpha = new Team("Team Alpha",   iris,   "ALPHA01");
        Team teamBeta  = new Team("Team Beta",    lena,   "BETA002");
        Team teamGamma = new Team("Team Gamma",   tibo,   "GAMMA03");
        Team teamDelta = new Team("Team Delta",   maxime, "DELTA04");
        Team teamEpsilon = new Team("Team Epsilon", admin, "EPSI005");

        teamAlpha.setTotaalScore(87);
        teamBeta.setTotaalScore(74);
        teamGamma.setTotaalScore(65);
        teamDelta.setTotaalScore(58);
        teamEpsilon.setTotaalScore(42);

        teamRepository.save(teamAlpha);
        teamRepository.save(teamBeta);
        teamRepository.save(teamGamma);
        teamRepository.save(teamDelta);
        teamRepository.save(teamEpsilon);

        TeamLid lid1 = new TeamLid(iris,   teamAlpha); lid1.setScore(32);
        TeamLid lid2 = new TeamLid(lena,   teamAlpha); lid2.setScore(28);
        TeamLid lid3 = new TeamLid(tibo,   teamAlpha); lid3.setScore(27);
        TeamLid lid4 = new TeamLid(lena,   teamBeta);  lid4.setScore(40);
        TeamLid lid5 = new TeamLid(maxime, teamBeta);  lid5.setScore(34);
        TeamLid lid6 = new TeamLid(tibo,   teamGamma); lid6.setScore(35);
        TeamLid lid7 = new TeamLid(iris,   teamGamma); lid7.setScore(30);
        TeamLid lid8 = new TeamLid(maxime, teamDelta); lid8.setScore(58);
        TeamLid lid9 = new TeamLid(admin,  teamEpsilon); lid9.setScore(42);
        TeamLid lid10 = new TeamLid(guest, teamBeta);  lid10.setScore(0);

        teamLidRepository.save(lid1);
        teamLidRepository.save(lid2);
        teamLidRepository.save(lid3);
        teamLidRepository.save(lid4);
        teamLidRepository.save(lid5);
        teamLidRepository.save(lid6);
        teamLidRepository.save(lid7);
        teamLidRepository.save(lid8);
        teamLidRepository.save(lid9);
        teamLidRepository.save(lid10);

        Prognose p1 = new Prognose(iris,   w1, 2, 1); p1.setPunten(10); // exact goed
        Prognose p2 = new Prognose(lena,   w1, 1, 0); p2.setPunten(5);  // winnaar goed
        Prognose p3 = new Prognose(tibo,   w1, 0, 2); p3.setPunten(0);  // fout
        Prognose p4 = new Prognose(maxime, w1, 2, 0); p4.setPunten(5);  // winnaar goed

        Prognose p5 = new Prognose(iris,   w2, 1, 2); p5.setPunten(5);  // winnaar goed
        Prognose p6 = new Prognose(lena,   w2, 0, 3); p6.setPunten(10); // exact goed
        Prognose p7 = new Prognose(tibo,   w2, 2, 2); p7.setPunten(0);  // fout
        Prognose p8 = new Prognose(maxime, w2, 0, 1); p8.setPunten(5);  // winnaar goed

        Prognose p9  = new Prognose(iris,   w3, 1, 1); p9.setPunten(10);  // exact goed
        Prognose p10 = new Prognose(tibo,   w3, 2, 0); p10.setPunten(0);  // fout
        Prognose p11 = new Prognose(maxime, w3, 0, 0); p11.setPunten(5);  // gelijkspel goed

        Prognose p12 = new Prognose(iris,   w4, 2, 1);
        Prognose p13 = new Prognose(lena,   w4, 0, 1);
        Prognose p14 = new Prognose(tibo,   w5, 3, 2);
        Prognose p15 = new Prognose(maxime, w5, 1, 1);
        Prognose p16 = new Prognose(guest,  w6, 2, 0);

        prognoseRepository.save(p1);  prognoseRepository.save(p2);
        prognoseRepository.save(p3);  prognoseRepository.save(p4);
        prognoseRepository.save(p5);  prognoseRepository.save(p6);
        prognoseRepository.save(p7);  prognoseRepository.save(p8);
        prognoseRepository.save(p9);  prognoseRepository.save(p10);
        prognoseRepository.save(p11); prognoseRepository.save(p12);
        prognoseRepository.save(p13); prognoseRepository.save(p14);
        prognoseRepository.save(p15); prognoseRepository.save(p16);
    }
}