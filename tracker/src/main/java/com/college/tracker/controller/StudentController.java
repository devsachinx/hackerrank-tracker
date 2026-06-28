package com.college.tracker.controller;

import com.college.tracker.model.Student;
import com.college.tracker.model.Score;
import com.college.tracker.model.ScoreHistory;
import com.college.tracker.repository.StudentRepository;
import com.college.tracker.repository.ScoreRepository;
import com.college.tracker.repository.ScoreHistoryRepository;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.InputStreamReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ScoreRepository scoreRepository;

    @Autowired
    private ScoreHistoryRepository scoreHistoryRepository; // Autowired history tracking engine

    // 1. Displays your index.html page when you go to http://localhost:8080/
    @GetMapping("/")
    public String showForm() {
        return "index";
    }

    // 2. Updated Leaderboard View Router with Dynamic Sorting & Live Timestamp Formatting
    @GetMapping("/leaderboard")
    public String showLeaderboard(
            @RequestParam(value = "track", defaultValue = "problem-solving") String track,
            @RequestParam(value = "sortBy", defaultValue = "score") String sortBy,
            Model model) {

        List<Student> students = studentRepository.findAll();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

        // Map the points and formatted timestamps from the database to each student's transient fields
        for (Student student : students) {
            Optional<Score> scoreOpt = scoreRepository.findByStudentDdNumberAndSubjectName(student.getDdNumber(), track);

            int scorePoints = scoreOpt.map(Score::getPoints).orElse(0);
            student.setScore(scorePoints + " Points");

            String timeText = scoreOpt.map(Score::getLastUpdated)
                    .map(dt -> dt.format(formatter))
                    .orElse("Never Updated");
            student.setLastUpdatedText(timeText);
        }

        // Perform conditional sorting based on user dropdown choice
        if (sortBy.equalsIgnoreCase("dd")) {
            // Sort Alphabetically / Alphanumerically by DD Number (e.g., DD01, DD02)
            students.sort((s1, s2) -> s1.getDdNumber().compareToIgnoreCase(s2.getDdNumber()));
        } else {
            // SAFE SORT: Default sorting by numeric points value descending
            students.sort((s1, s2) -> {
                String digits1 = s1.getScore().replaceAll("[^0-9]", "");
                String digits2 = s2.getScore().replaceAll("[^0-9]", "");

                int p1 = digits1.isEmpty() ? 0 : Integer.parseInt(digits1);
                int p2 = digits2.isEmpty() ? 0 : Integer.parseInt(digits2);

                return Integer.compare(p2, p1);
            });
        }

        model.addAttribute("students", students);
        model.addAttribute("selectedSubject", track);
        model.addAttribute("sortBy", sortBy); // Keeps the dropdown position locked on reload
        return "leaderboard";
    }

    // 3. Complete College Curriculum API Fetcher Loop Engine with Timestamp & Analytics History Persistence
    @GetMapping("/fetch-scores")
    public String fetchScores(
            @RequestParam(value = "track", defaultValue = "problem-solving") String track,
            @RequestParam(value = "sortBy", defaultValue = "score") String sortBy) {

        List<Student> students = studentRepository.findAll();
        RestTemplate restTemplate = new RestTemplate();

        // Map UI track keys to official HackerRank JSON badge names
        String targetBadgeName = "Problem Solving";
        if (track.equalsIgnoreCase("c")) targetBadgeName = "C";
        if (track.equalsIgnoreCase("cpp")) targetBadgeName = "C++";
        if (track.equalsIgnoreCase("java")) targetBadgeName = "Java";
        if (track.equalsIgnoreCase("python")) targetBadgeName = "Python";
        if (track.equalsIgnoreCase("sql")) targetBadgeName = "SQL";

        for (Student student : students) {
            int pointsScraped = 0;
            try {
                String url = "https://www.hackerrank.com/rest/hackers/" + student.getHackerrankId().trim() + "/badges";

                org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
                headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
                headers.set("Accept", "application/json, text/plain, */*");

                org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);
                ResponseEntity<Map> response = restTemplate.exchange(url, org.springframework.http.HttpMethod.GET, entity, Map.class);
                Map<String, Object> body = response.getBody();

                if (body != null && body.containsKey("models")) {
                    List<Map<String, Object>> badgesList = (List<Map<String, Object>>) body.get("models");

                    // Loop through available profile badges
                    for (Map<String, Object> badge : badgesList) {
                        if (badge.containsKey("badge_name") && badge.get("badge_name").toString().equalsIgnoreCase(targetBadgeName)) {
                            if (badge.containsKey("current_points")) {
                                pointsScraped = ((Number) badge.get("current_points")).intValue();
                                break;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                pointsScraped = 0; // Fallback to 0 if track isn't started yet by student
            }

            // Save or Update the live score entry with a fresh timestamp tracking point
            Score scoreRecord = scoreRepository.findByStudentDdNumberAndSubjectName(student.getDdNumber(), track)
                    .orElse(new Score(student.getDdNumber(), track, 0, LocalDateTime.now()));

            scoreRecord.setPoints(pointsScraped);
            scoreRecord.setLastUpdated(LocalDateTime.now()); // Overwrites tracking time on update
            scoreRepository.save(scoreRecord);

            // Save a permanent tracking milestone to the history repository for line graph analytics
            scoreHistoryRepository.save(new ScoreHistory(
                    student.getDdNumber(),
                    track,
                    pointsScraped,
                    LocalDateTime.now()
            ));
        }

        return "redirect:/leaderboard?track=" + track + "&sortBy=" + sortBy;
    }

    // 4. Handles Option 1: CSV File Upload
    @PostMapping("/save-csv")
    public String saveCsvStudents(@RequestParam("class_file") MultipartFile file, RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid CSV file.");
            return "redirect:/";
        }

        int savedCount = 0;
        try (CSVReader csvReader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            String[] nextLine;
            boolean isHeader = true;

            while ((nextLine = csvReader.readNext()) != null) {
                if (isHeader) { // Skips CSV header row
                    isHeader = false;
                    continue;
                }
                if (nextLine.length >= 3) {
                    String dd = nextLine[0].trim();
                    String name = nextLine[1].trim();
                    String hrId = nextLine[2].trim().replace("@", "");

                    if (!dd.isEmpty() && !name.isEmpty() && !hrId.isEmpty()) {
                        Student student = new Student(dd, name, hrId);
                        studentRepository.save(student);
                        savedCount++;
                    }
                }
            }
            redirectAttributes.addFlashAttribute("successMessage", "Successfully saved " + savedCount + " students from CSV!");
        } catch (IOException | CsvValidationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error parsing CSV: " + e.getMessage());
        }

        return "redirect:/";
    }

    // 5. Handles Option 2: Manual Entry (+) Rows
    @PostMapping("/save-manual")
    public String saveManualStudents(
            @RequestParam("ddNumber[]") List<String> ddNumbers,
            @RequestParam("studentName[]") List<String> names,
            @RequestParam("hackerrankId[]") List<String> hackerrankIds,
            RedirectAttributes redirectAttributes) {

        int savedCount = 0;

        for (int i = 0; i < ddNumbers.size(); i++) {
            String dd = ddNumbers.get(i).trim();
            String name = names.get(i).trim();
            String hrId = hackerrankIds.get(i).trim().replace("@", "");

            if (!dd.isEmpty() && !name.isEmpty() && !hrId.isEmpty()) {
                Student student = new Student(dd, name, hrId);
                studentRepository.save(student); // Inserts into MySQL
                savedCount++;
            }
        }

        redirectAttributes.addFlashAttribute("successMessage", "Successfully registered " + savedCount + " students manually!");
        return "redirect:/";
    }
}