package com.resume.backend.resume_ai_backend.controller;

import com.resume.backend.resume_ai_backend.ResumeRequest;
import com.resume.backend.resume_ai_backend.service.ResumeService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/v1/resume")
public class ResumeController {

    private ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping("/generate")
    public ResponseEntity<Map<String,Object>> getResumeData(@RequestBody ResumeRequest resumeRequest) throws IOException {
        System.out.println("API HIT");
        Map<String,Object> stringObjectMap = resumeService.generateResumeResponse(
                resumeRequest.userDescription(),
                resumeRequest.jobDescription(),
                resumeRequest.template()
        );
        return new ResponseEntity<>(stringObjectMap, HttpStatus.OK);
    }

//    @PostMapping("/generate")
//    public ResponseEntity<Map<String,Object>> getResumeData(@RequestBody ResumeRequest resumeRequest) throws IOException {
//        Map<String, Object> response = new HashMap<>();
//
//        Map<String, Object> personal = new HashMap<>();
//        personal.put("fullName", "Syed Imran");
//        personal.put("email", "imran@example.com");
//        personal.put("phoneNumber", "9876543210");
//        personal.put("location", "Bangalore");
//        personal.put("linkedIn", "linkedin.com/in/imran");
//        personal.put("gitHub", "github.com/imran");
//        personal.put("portfolio", "");
//
//        response.put("personalInformation", personal);
//        response.put("summary", "Java developer with Spring Boot experience");
//
//        response.put("skills", List.of(
//                Map.of("title", "Java", "level", "Advanced"),
//                Map.of("title", "Spring Boot", "level", "Advanced")
//        ));
//
//        response.put("experience", List.of(
//                Map.of(
//                        "jobTitle", "Software Engineer",
//                        "company", "Virtusa",
//                        "location", "Bangalore",
//                        "duration", "2021-2024",
//                        "responsibility", "Worked on APIs"
//                ),
//                Map.of(
//                        "jobTitle", "Senior Software Engineer",
//                        "company", "TechM",
//                        "location", "Bangalore",
//                        "duration", "2024-Present",
//                        "responsibility", "Worked on APIs"
//                )
//        ));
//
//        response.put("education", "BE in EEE");
//        response.put("certifications", "AWS Cloud Practitioner");
//        response.put("projects", new ArrayList<>());
//        response.put("achievements", new ArrayList<>());
//        response.put("languages", new ArrayList<>());
//        response.put("interests", new ArrayList<>());
//
//        return new ResponseEntity<>(response, HttpStatus.OK);
//    }

    @GetMapping("/mock")
    public Map<String, Object> getMockResume() {

        Map<String, Object> response = new HashMap<>();

        Map<String, Object> personal = new HashMap<>();
        personal.put("fullName", "Syed Imran");
        personal.put("email", "imran@example.com");
        personal.put("phoneNumber", "9876543210");
        personal.put("location", "Bangalore");
        personal.put("linkedIn", "linkedin.com/in/imran");
        personal.put("gitHub", "github.com/imran");
        personal.put("portfolio", "");

        response.put("personalInformation", personal);
        response.put("summary", "Java developer with Spring Boot experience");

        response.put("skills", List.of(
                Map.of("title", "Java", "level", "Advanced"),
                Map.of("title", "Spring Boot", "level", "Advanced")
        ));

        response.put("experience", List.of(
                Map.of(
                        "jobTitle", "Software Engineer",
                        "company", "TCS",
                        "location", "Bangalore",
                        "duration", "2022-Present",
                        "responsibility", "Worked on APIs"
                )
        ));

        response.put("education", new ArrayList<>());
        response.put("certifications", new ArrayList<>());
        response.put("projects", new ArrayList<>());
        response.put("achievements", new ArrayList<>());
        response.put("languages", new ArrayList<>());
        response.put("interests", new ArrayList<>());

        return response;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleResumeGenerationError(Exception exception) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Resume generation failed. Ollama could not load the configured AI model. Try closing other apps or use a smaller Ollama model.");
        response.put("details", exception.getMessage());
        return new ResponseEntity<>(response, HttpStatus.SERVICE_UNAVAILABLE);
    }

}
