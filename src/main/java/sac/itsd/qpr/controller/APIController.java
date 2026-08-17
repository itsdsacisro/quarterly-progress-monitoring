package sac.itsd.qpr.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sac.itsd.qpr.login.UserProfile;
import sac.itsd.qpr.login.UserProfileRepository;

@RestController
@RequestMapping("/api")
public class APIController {

    @Autowired
    private UserProfileRepository userProfileRepository;

    @GetMapping("/user-by-egd")
    public List<UserProfile> getUserByEgd(@RequestParam String egd) {
        return userProfileRepository.findAllByEgdAndEmployeeTypeAndIsRetiredFalseAndInServiceTrueOrderByFullNameAsc(egd, "EMP");
    }

    @GetMapping("/head-by-egd")
    public List<UserProfile> getHeadByEgd(@RequestParam String egd) {
        // Only return heads that have a system User account
        return userProfileRepository.findAllByIsHeadTrueAndIsRetiredFalseAndEgdAndHasUser(egd);
    }

    @GetMapping("/heads-by-egd")
    public List<UserProfile> getHeadsByEgd(@RequestParam String egd) {

        String[] parts = egd.split("/");

        List<String> resultEgds = new ArrayList<>();
        String current = "";
        for (String part : parts) {
            current = current.isEmpty() ? part : current + "/" + part;
            resultEgds.add(current);
        }
        return userProfileRepository.findAllByIsHeadTrueAndIsRetiredFalseAndEgdIn(resultEgds);
    }

    @GetMapping("/user-profile")
    public ResponseEntity<UserProfile> getUserProfile(@RequestParam String username) {
        UserProfile profile = userProfileRepository.findByUsername(username);
        if (profile == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(profile);
    }
}
