package com.PixBrew.vocabMitra.controller;

import com.PixBrew.vocabMitra.dto.*;
import com.PixBrew.vocabMitra.service.ReferralClaimService;
import com.PixBrew.vocabMitra.service.UserVocabProgressBookMarkService;
import com.PixBrew.vocabMitra.service.UsersService;
import com.PixBrew.vocabMitra.service.VocabsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UsersController {

    private final UsersService usersService;
    private final VocabsService vocabsService;
    private final UserVocabProgressBookMarkService userVocabProgressBookMarkService;
    private final ReferralClaimService referralClaimService;

    @GetMapping("/public/profile")
    public ResponseEntity<ProfileResponseDto> userProfile(Authentication auth){
            return ResponseEntity.ok(usersService.loadUserProfile(auth));
    }
    @PatchMapping("/public/update")
    public ResponseEntity<ProfileResponseDto> userUpdate(Authentication authentication,
                                                         @RequestBody Map<String, Object> updates) {
            return ResponseEntity.status(HttpStatus.CREATED).body(usersService.updateUserProfile(authentication, updates));
    }
    @DeleteMapping("/public/delete")
    public ResponseEntity<Void> deleteUser(Authentication auth) {
            usersService.delete(auth);
            return ResponseEntity.noContent().build();
    }
    @PostMapping("/public/bookmarkVocab")
    public ResponseEntity<String> bookmarkVocab(Authentication auth,
                                                @RequestParam(name = "vocabId") Long vocabId){
            userVocabProgressBookMarkService.bookMarkVocab(auth, vocabId);
            return ResponseEntity.ok("Bookmarked Successfully");
    }

    @PostMapping("/public/markVocabIsLearned")
    public ResponseEntity<String> markVocabIsLearned(Authentication auth,
                                                @RequestParam(name = "vocabId") Long vocabId){
            userVocabProgressBookMarkService.markVocabAsLearned(auth, vocabId);
            return ResponseEntity.ok("vocab Successfully marked as is learned");
    }
//    page of All the vocabularies  bookmarked by the user
    @GetMapping("/private/bookmarkedVocabs")
    public ResponseEntity<Page<VocabResponse>> allBookmarkedVocabsByUser(Authentication auth,
                                                                         @RequestParam(defaultValue = "0") int page,
                                                                         @RequestParam(defaultValue = "10") int size) {
            return ResponseEntity.ok(userVocabProgressBookMarkService.getAllBookmarkedVocabs(auth, page, size));
    }
//     page of all the vocabularies learned by user
    @GetMapping("/private/learnedVocabs")
    public ResponseEntity<Page<VocabResponse>> allLearnedVocabsByUser(Authentication auth,
                                                                      @RequestParam(defaultValue = "0") int page,
                                                                      @RequestParam(defaultValue = "10") int size) {
            return ResponseEntity.ok(userVocabProgressBookMarkService.getAllLearnedVocabs(auth, page,size));
    }
//    @PreAuthorize("hasRole('USER')")
    @GetMapping("/private/filterVocab")
    public ResponseEntity<Page<VocabCardResponseDto>> filterVocabByUseCaseTag(
            Authentication authentication,
            @RequestParam(name = "useCaseTag") String useCaseTag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy)
    {
        return ResponseEntity.ok(vocabsService.getVocabsByUseCaseTag(authentication, useCaseTag, page, size, sortBy));
    }

//    method to filter through vocabulary type:: to be written below
    @GetMapping("/private/filterByType")
    public ResponseEntity<List<VocabCardResponseDto>> privateFilterByVocabType(Authentication auth,
                                                                        @RequestParam(name = "vocabType") String vocabType,
                                                                        @RequestParam(name = "page", defaultValue = "0")int page,
                                                                        @RequestParam(name = "size", defaultValue = "10")int size,
                                                                        @RequestParam(name = "sortBy", defaultValue = "id")String sortBy){
        List<VocabCardResponseDto> searchResults = vocabsService.privateGetVocabsByVocabType(auth, vocabType, page, size, sortBy);
        return ResponseEntity.ok(searchResults);
    }
    @GetMapping("/public/filterByType")
    public ResponseEntity<List<VocabCardResponseDto>> publicFilterByVocabType(Authentication auth,
                                                                               @RequestParam(name = "vocabType") String vocabType,
                                                                       @RequestParam(name = "page", defaultValue = "0")int page,
                                                                       @RequestParam(name = "size", defaultValue = "10")int size,
                                                                       @RequestParam(name = "sortBy", defaultValue = "id")String sortBy){
        List<VocabCardResponseDto> searchResult = vocabsService.publicGetVocabsByVocabType(auth, vocabType, page, size, sortBy);
        return ResponseEntity.ok(searchResult);
    }
    @PostMapping("/public/claimReferralPoint")
    public ResponseEntity<PaymentVerificationResponseDto> claimSubscriptionByReferralPoint(Authentication authentication,
                                                                                           @RequestBody @Valid SubscriptionRequestDto requestDto) {
        PaymentVerificationResponseDto response = referralClaimService.claimSubscriptionUsingPoints(authentication,
                requestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }
}
