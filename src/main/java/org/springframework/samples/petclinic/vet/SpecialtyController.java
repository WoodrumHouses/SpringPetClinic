/*
 * Copyright 2012-2018 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.vet;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * REST controller for managing veterinary specialties.
 *
 * @author Vitaliy Fedoriv
 */
@RestController
@RequestMapping("/api/specialties")
class SpecialtyController {

    private final SpecialtyRepository specialties;

    public SpecialtyController(SpecialtyRepository specialties) {
        this.specialties = specialties;
    }

    @InitBinder
    public void setAllowedFields(WebDataBinder dataBinder) {
        dataBinder.setDisallowedFields("id");
    }

    /**
     * Get all specialties
     * @return list of all specialties
     */
    @GetMapping
    public ResponseEntity<List<Specialty>> getAllSpecialties() {
        List<Specialty> specialties = this.specialties.findAll();
        if (specialties.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(specialties, HttpStatus.OK);
    }

    /**
     * Get specialty by ID
     * @param specialtyId the id of the specialty
     * @return the specialty if found
     */
    @GetMapping("/{specialtyId}")
    public ResponseEntity<Specialty> getSpecialty(@PathVariable("specialtyId") int specialtyId) {
        Specialty specialty = this.specialties.findById(specialtyId).orElse(null);
        if (specialty == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(specialty, HttpStatus.OK);
    }

    /**
     * Create a new specialty
     * @param specialty the specialty to create
     * @param result validation result
     * @return the created specialty
     */
    @PostMapping
    public ResponseEntity<Specialty> createSpecialty(@Valid @RequestBody Specialty specialty, BindingResult result) {
        if (result.hasErrors()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        this.specialties.save(specialty);
        return new ResponseEntity<>(specialty, HttpStatus.CREATED);
    }

    /**
     * Update an existing specialty
     * @param specialtyId the id of the specialty to update
     * @param specialty the updated specialty data
     * @param result validation result
     * @return the updated specialty
     */
    @PutMapping("/{specialtyId}")
    public ResponseEntity<Specialty> updateSpecialty(@PathVariable("specialtyId") int specialtyId,
                                                      @Valid @RequestBody Specialty specialty,
                                                      BindingResult result) {
        if (result.hasErrors()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        Specialty currentSpecialty = this.specialties.findById(specialtyId).orElse(null);
        if (currentSpecialty == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        currentSpecialty.setName(specialty.getName());
        this.specialties.save(currentSpecialty);
        return new ResponseEntity<>(currentSpecialty, HttpStatus.OK);
    }

    /**
     * Delete a specialty
     * @param specialtyId the id of the specialty to delete
     * @return no content if successful
     */
    @DeleteMapping("/{specialtyId}")
    public ResponseEntity<Void> deleteSpecialty(@PathVariable("specialtyId") int specialtyId) {
        Specialty specialty = this.specialties.findById(specialtyId).orElse(null);
        if (specialty == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        this.specialties.deleteById(specialtyId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
