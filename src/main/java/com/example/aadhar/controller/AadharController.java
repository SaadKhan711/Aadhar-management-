package com.example.aadhar.controller;
// ... (no changes here, code is the same)
import com.example.aadhar.entity.AadharDetails;
import com.example.aadhar.service.AadharService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/aadhar")
@Tag(name = "Aadhar Card Management API", description = "APIs for managing Aadhar card details")
@CrossOrigin(origins = "*") 
public class AadharController {
    @Autowired private AadharService aadharService;
    @PostMapping @Operation(summary = "Create a new Aadhar card detail")
    public AadharDetails createAadharDetails(@RequestBody AadharDetails aadharDetails) { return aadharService.createAadharDetails(aadharDetails);
     }
     
    @GetMapping("/{aadharNumber}") @Operation(summary = "Get Aadhar card detail by Aadhar Number")
    public ResponseEntity<AadharDetails> getAadharDetailsByAadharNumber(@PathVariable String aadharNumber) { return aadharService.getAadharDetailsByAadharNumber(aadharNumber).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); 
     }
    
    @GetMapping @Operation(summary = "View a list of all Aadhar card details")
    public List<AadharDetails> getAllAadharDetails() { return aadharService.getAllAadharDetails(); 
     }
    
    @PutMapping("/{aadharNumber}") @Operation(summary = "Update an Aadhar card detail by Aadhar Number")
    public ResponseEntity<AadharDetails> updateAadharDetails(@PathVariable String aadharNumber, @RequestBody AadharDetails aadharDetails) { return aadharService.updateAadharDetails(aadharNumber, aadharDetails).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); 
     }
    
    @DeleteMapping("/{aadharNumber}") @Operation(summary = "Delete an Aadhar card detail by Aadhar Number")
    public ResponseEntity<Void> deleteAadharDetails(@PathVariable String aadharNumber) { if (aadharService.deleteAadharDetails(aadharNumber)) { return ResponseEntity.noContent().build(); } else { return ResponseEntity.notFound().build(); 
      } 
    }
}
