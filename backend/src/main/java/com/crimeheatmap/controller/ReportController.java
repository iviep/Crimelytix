
package com.crimeheatmap.controller;

import com.crimeheatmap.model.Report;
import com.crimeheatmap.model.User;
import com.crimeheatmap.repository.ReportRepository;
import com.crimeheatmap.repository.UserRepository;
import com.crimeheatmap.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private Optional<Claims> parseToken(String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) return Optional.empty();
            String t = authHeader.substring(7);
            Claims c = jwtUtil.parseClaims(t);
            return Optional.of(c);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @PostMapping
    public ResponseEntity<?> createReport(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                          @RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        String description = (String) body.get("description");
        Double lat = Double.parseDouble(body.get("latitude").toString());
        Double lng = Double.parseDouble(body.get("longitude").toString());
        String severity = (String) body.get("severity");

        Report r = new Report();
        r.setTitle(title);
        r.setDescription(description);
        r.setLatitude(lat);
        r.setLongitude(lng);
        r.setSeverity(severity);
        r.setStatus("PENDING");
        Optional<Claims> oc = parseToken(authHeader);
        if (oc.isPresent()) {
            Claims c = oc.get();
            Object uid = c.get("uid"); Long userId = null;
            if (uid instanceof Integer) userId = ((Integer)uid).longValue();
            else if (uid instanceof Long) userId = (Long)uid;
            else userId = Long.valueOf(uid.toString());
            r.setReportedBy(userId);
        } else {
            r.setReportedBy(null); // anonymous
        }
        reportRepository.save(r);
        return ResponseEntity.ok(Map.of("message", "report submitted"));
    }

    @GetMapping
    public ResponseEntity<?> listReports(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                         @RequestParam(value = "status", required = false) String status) {
        // If status is provided, return reports with that status, else only APPROVED reports public
        List<Report> reps;
        Optional<Claims> oc = parseToken(authHeader);
        boolean isAdmin = false;
        if (oc.isPresent()) {
            String role = (String) oc.get().get("role"); if ("ADMIN".equals(role)) isAdmin = true;
        }
        if (status != null && isAdmin) {
            reps = reportRepository.findByStatus(status);
        } else {
            reps = reportRepository.findByStatus("APPROVED");
        }
        // anonymize response: do not expose reportedBy
        List<Map<String, Object>> out = new ArrayList<>();
        for (Report r : reps) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("title", r.getTitle());
            m.put("description", r.getDescription());
            m.put("latitude", r.getLatitude());
            m.put("longitude", r.getLongitude());
            m.put("severity", r.getSeverity());
            m.put("status", r.getStatus());
            m.put("createdAt", r.getCreatedAt());
            out.add(m);
        }
        return ResponseEntity.ok(out);
    }

    @GetMapping("/my")
    public ResponseEntity<?> myReports(@RequestHeader(value = "Authorization") String authHeader) {
        Optional<Claims> oc = parseToken(authHeader);
        if (oc.isEmpty()) return ResponseEntity.status(401).body(Map.of("error", "unauthorized"));
        Object uid = oc.get().get("uid"); Long userId = null;
        if (uid instanceof Integer) userId = ((Integer) uid).longValue();
        else if (uid instanceof Long) userId = (Long) uid;
        else userId = Long.valueOf(uid.toString());
        List<Report> reps = reportRepository.findByReportedBy(userId);
        List<Map<String,Object>> out = new ArrayList<>();
        for (Report r : reps) {
            Map<String,Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("title", r.getTitle());
            m.put("description", r.getDescription());
            m.put("latitude", r.getLatitude());
            m.put("longitude", r.getLongitude());
            m.put("severity", r.getSeverity());
            m.put("status", r.getStatus());
            m.put("createdAt", r.getCreatedAt());
            out.add(m);
        }
        return ResponseEntity.ok(out);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> changeStatus(@RequestHeader(value = "Authorization") String authHeader,
                                          @PathVariable Long id,
                                          @RequestParam("status") String status) {
        Optional<Claims> oc = parseToken(authHeader);
        if (oc.isEmpty()) return ResponseEntity.status(401).body(Map.of("error", "unauthorized"));
        String role = (String) oc.get().get("role"); if (!"ADMIN".equals(role)) return ResponseEntity.status(403).body(Map.of("error","forbidden"));
        Optional<Report> or = reportRepository.findById(id);
        if (or.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error","report not found"));
        Report r = or.get();
        r.setStatus(status);
        reportRepository.save(r);
        return ResponseEntity.ok(Map.of("message","status updated"));
    }
}
