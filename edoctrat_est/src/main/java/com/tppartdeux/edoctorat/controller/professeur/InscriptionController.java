package com.tppartdeux.edoctorat.controller.professeur;

import com.tppartdeux.edoctorat.model.auth.User;
import com.tppartdeux.edoctorat.model.candidat.Candidat;
import com.tppartdeux.edoctorat.model.candidat.Diplome;
import com.tppartdeux.edoctorat.model.professeur.Inscription;
import com.tppartdeux.edoctorat.model.professeur.Sujet;
import com.tppartdeux.edoctorat.security.JwtTokenService;
import com.tppartdeux.edoctorat.service.auth.UserService;
import com.tppartdeux.edoctorat.service.candidat.CandidatService;
import com.tppartdeux.edoctorat.service.candidat.DiplomeService;
import com.tppartdeux.edoctorat.service.professeur.InscriptionService;
import com.tppartdeux.edoctorat.service.professeur.SujetService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InscriptionController {

    @Autowired
    private final InscriptionService inscriptionService;
    @Autowired
    private final SujetService sujetService;
    @Autowired
    private final CandidatService candidatService;
    @Autowired
    private final UserService userService;
    @Autowired
    private final JwtTokenService jwtTokenService;
    @Autowired
    private final DiplomeService diplomeService;

    // Create
    @PostMapping("/professeur/inscriptions")
    public ResponseEntity<Inscription> create(@RequestBody Inscription inscription) {
        Inscription created = inscriptionService.create(inscription);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    // Read All
    @GetMapping("/professeur/inscriptions")
    public ResponseEntity<List<Inscription>> findAll() {
        List<Inscription> inscriptions = inscriptionService.findAll();
        return ResponseEntity.ok(inscriptions);
    }

    // Read By ID
    @GetMapping("/professeur/inscriptions/{id}")
    public ResponseEntity<Inscription> findById(@PathVariable Long id) {
        return inscriptionService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Read By Candidat
    @GetMapping("/professeur/inscriptions/candidat/{candidatId}")
    public ResponseEntity<List<Inscription>> findByCandidat(@PathVariable Long candidatId) {
        List<Inscription> inscriptions = inscriptionService.findByCandidat(
                Candidat.builder().id(candidatId).build()
        );
        return ResponseEntity.ok(inscriptions);
    }

    // Read By Sujet
    @GetMapping("/professeur/inscriptions/sujet/{sujetId}")
    public ResponseEntity<List<Inscription>> findBySujet(@PathVariable Long sujetId) {
        List<Inscription> inscriptions = inscriptionService.findBySujet(
                Sujet.builder().id(sujetId).build()
        );
        return ResponseEntity.ok(inscriptions);
    }

    // Read By Valider
    @GetMapping("/professeur/inscriptions/valider/{valider}")
    public ResponseEntity<List<Inscription>> findByValider(@PathVariable Boolean valider) {
        List<Inscription> inscriptions = inscriptionService.findByValider(valider);
        return ResponseEntity.ok(inscriptions);
    }

    // Read By Candidat And Sujet
    @GetMapping("/professeur/inscriptions/candidat/{candidatId}/sujet/{sujetId}")
    public ResponseEntity<Inscription> findByCandidatAndSujet(
            @PathVariable Long candidatId, 
            @PathVariable Long sujetId) {
        return inscriptionService.findByCandidatAndSujet(
                Candidat.builder().id(candidatId).build(),
                Sujet.builder().id(sujetId).build()
        )
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update
    @PutMapping("/professeur/inscriptions/{id}")
    public ResponseEntity<Inscription> update(@PathVariable Long id, @RequestBody Inscription inscription) {
        try {
            Inscription updated = inscriptionService.update(id, inscription);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete
    @DeleteMapping("/professeur/inscriptions/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            inscriptionService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete All
    @DeleteMapping("/professeur/inscriptions")
    public ResponseEntity<Void> deleteAll() {
        inscriptionService.deleteAll();
        return ResponseEntity.noContent().build();
    }

    // Count
    @GetMapping("/professeur/inscriptions/count")
    public ResponseEntity<Long> count() {
        return ResponseEntity.ok(inscriptionService.count());
    }

    // Add Inscription
    @PostMapping("/add-inscription/{sujetId}")
    public ResponseEntity<Inscription> sendSubjectChosen(@PathVariable Long sujetId, @RequestBody Sujet sujetDetails) {
        // Assuming the user is authenticated and we can get the candidat from the security context
        // This part needs to be implemented based on the security configuration
        // For now, let's assume we have a way to get the current user's candidat id.
        // Long currentCandidatId = ... ;
        // Candidat candidat = candidatService.findById(currentCandidatId).orElse(null);
        
        // Using a placeholder candidat for now
        Candidat candidat = candidatService.findById(1L).orElse(null);

        if (candidat == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Sujet sujet = sujetService.findById(sujetId).orElse(null);
        if (sujet == null) {
            return ResponseEntity.notFound().build();
        }

        Inscription inscription = new Inscription();
        inscription.setCandidat(candidat);
        inscription.setSujet(sujet);
        inscription.setDateDiposeDossier(LocalDate.now());
        inscription.setValider(false); // Default value

        Inscription createdInscription = inscriptionService.create(inscription);
        return new ResponseEntity<>(createdInscription, HttpStatus.CREATED);
    }
    
    // Get detailed inscription information for demande d'inscription form
    @GetMapping("/demande-inscription-info")
    public ResponseEntity<Map<String, Object>> getDemandeInscriptionInfo(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String username = jwtTokenService.getUsernameFromToken(token);
            User user = userService.findByUsername(username).orElse(null);
            if (user == null) {
                return ResponseEntity.status(401).build();
            }
                
            // Get candidat associated with the user
            Candidat candidat = candidatService.findByUser(user).orElse(null);
            if (candidat == null) {
                return ResponseEntity.status(404).build();
            }
                
            // Get related inscriptions for this candidat
            List<Inscription> inscriptions = inscriptionService.findByCandidat(candidat);
            Inscription inscription = null;
            if (!inscriptions.isEmpty()) {
                // Get the latest inscription
                inscription = inscriptions.get(0);
            }
                
            // Build response with all required information
            Map<String, Object> response = new HashMap<>();
                
            // Add candidat info
            response.put("candidat", candidat);
                
            // Add candidat pays name
            if (candidat.getPays() != null) {
                response.put("nom_pays", candidat.getPays().getNom());
            }
                
            // Add date info
            response.put("date_today", LocalDate.now().toString());
            response.put("year1", LocalDate.now().getYear());
            response.put("year2", LocalDate.now().getYear() + 1);
                
            // If we have an inscription, add related information
            if (inscription != null && inscription.getSujet() != null) {
                Sujet sujet = inscription.getSujet();
                    
                // Add sujet info
                response.put("intitule_these", sujet.getTitre());
                    
                // Add formationDoctorale info
                if (sujet.getFormationDoctorale() != null) {
                    response.put("formation_doctorale", sujet.getFormationDoctorale().getTitre());
                        
                    // Add CED info
                    if (sujet.getFormationDoctorale().getCed() != null) {
                        response.put("ced", sujet.getFormationDoctorale().getCed().getTitre());
                    }
                }
                    
                // Add professeur info (main supervisor)
                if (sujet.getProfesseur() != null) {
                    // Access user details through the professeur's user relationship
                    if (sujet.getProfesseur().getUser() != null) {
                        User profUser = sujet.getProfesseur().getUser();
                        response.put("directeur", profUser.getLastName() + " " + profUser.getFirstName());
                        response.put("email_directeur", profUser.getEmail());
                    }
                    // Access professeur details
                    response.put("tel_directeur", sujet.getProfesseur().getTelProfesseur());
                }
                    
                // Add codirecteur info
                if (sujet.getCoDirecteur() != null) {
                    if (sujet.getCoDirecteur().getUser() != null) {
                        User coDirUser = sujet.getCoDirecteur().getUser();
                        response.put("codirecteur", coDirUser.getLastName() + " " + coDirUser.getFirstName());
                        response.put("email_codirecteur", coDirUser.getEmail());
                    }
                    response.put("tel_codirecteur", sujet.getCoDirecteur().getTelProfesseur());
                }
                    
                // Add laboratoire info
                if (sujet.getProfesseur() != null && sujet.getProfesseur().getLabo() != null) {
                    response.put("lab", sujet.getProfesseur().getLabo().getNomLaboratoire());
                }
                    
                // Add etablissement info
                if (sujet.getProfesseur() != null && sujet.getProfesseur().getEtablissementId() != null) {
                    response.put("etablissement", sujet.getProfesseur().getEtablissementId());
                }
            }
                
            // Add diplome info if available
            List<Diplome> diplomes = diplomeService.findByCandidat(candidat);
            if (!diplomes.isEmpty()) {
                // Get the most recent diplome
                Diplome diplome = diplomes.get(diplomes.size() - 1);
                response.put("titre_diplome", diplome.getIntitule());
                response.put("specialite", diplome.getSpecialite());
                response.put("annee_obtention", diplome.getDateCommission() != null ? diplome.getDateCommission().getYear() : null);
                response.put("mention", diplome.getMention());
            }
                
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(401).build();
        }
    }
}
