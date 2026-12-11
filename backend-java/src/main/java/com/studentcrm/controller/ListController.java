package com.studentcrm.controller;

import com.studentcrm.model.LeadsList;
import com.studentcrm.service.LeadsListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/lists")
@CrossOrigin(origins = "*")
public class ListController {

    @Autowired
    private LeadsListService leadsListService;

    @GetMapping
    public ResponseEntity<?> getAllLists() {
        try {
            List<LeadsList> lists = leadsListService.getAllLists();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("lists", lists);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to fetch lists: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping
    public ResponseEntity<?> createList(@RequestBody LeadsList leadsList) {
        try {
            LeadsList savedList = leadsListService.createList(leadsList);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "List created successfully");
            response.put("list", savedList);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to create list: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{listId}")
    public ResponseEntity<?> updateList(@PathVariable Long listId, @RequestBody LeadsList listDetails) {
        try {
            LeadsList updatedList = leadsListService.updateList(listId, listDetails);

            if (updatedList != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "List updated successfully");
                response.put("list", updatedList);

                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "List not found");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to update list: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{listId}")
    public ResponseEntity<?> deleteList(@PathVariable Long listId) {
        try {
            boolean deleted = leadsListService.deleteList(listId);

            if (deleted) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "List deleted successfully");

                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("success", "false");
                error.put("message", "List not found");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");
            error.put("message", "Failed to delete list: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
