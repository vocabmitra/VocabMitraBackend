package com.PixBrew.vocabMitra.controller;

import com.PixBrew.vocabMitra.dto.HiddenFieldVocabResponseDto;
import com.PixBrew.vocabMitra.dto.VocabCardResponseDto;
import com.PixBrew.vocabMitra.dto.VocabResponse;
import com.PixBrew.vocabMitra.service.VocabsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/vocabs")
@RequiredArgsConstructor
public class VocabController {

    private final VocabsService vocabsService;

//    page of vocabularies
    @GetMapping("/public/all")
    public ResponseEntity<Page<VocabResponse>> allVocabs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id", required = false) String sortBy
    ){
        try {
            return ResponseEntity.ok(vocabsService.getAllPublicVocabs(page, size, sortBy));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    //Vocabs Page for USER(tailored for them with full access)
    @GetMapping("/private/all")
    public ResponseEntity<Page<VocabCardResponseDto>> allVocabs(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy
    ){
        try {
            return ResponseEntity.ok(vocabsService.getAllVocabsForuser(authentication, page, size, sortBy));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
//    vocabs page for USER role


//    private search feature to search any vocab
    @GetMapping("/private/search")
    public ResponseEntity<List<VocabResponse>> privateSearchVocabularies(
            @RequestParam("query") String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        // Prevent empty searches from hitting the database
        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList());
        }

        List<VocabResponse> searchResults = vocabsService.getVocabsByQuery(query, page, size);
        return ResponseEntity.ok(searchResults);
    }

    //    public search feature to search any vocab with limited details
    @GetMapping("/public/search")
    public ResponseEntity<List<HiddenFieldVocabResponseDto>> publicSearchVocabularies(
            @RequestParam("query") String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        // Prevent empty searches from hitting the database
        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList());
        }

        List<HiddenFieldVocabResponseDto> searchResults = vocabsService.publicGetVocabsByQuery(query, page, size);
        return ResponseEntity.ok(searchResults);
    }
}
