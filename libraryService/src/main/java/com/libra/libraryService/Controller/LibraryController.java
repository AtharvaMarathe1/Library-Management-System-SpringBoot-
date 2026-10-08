
package com.libra.libraryService.Controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.libra.libraryService.Model.AssignLibrarianRequest;
import com.libra.libraryService.Model.Library;
import com.libra.libraryService.Model.LibraryCreateRequest;
import com.libra.libraryService.Model.LibraryResponse;
import com.libra.libraryService.Model.LibraryUpdateRequest;
import com.libra.libraryService.Model.PagedUserResponse;
import com.libra.libraryService.Model.UserResponse;
import com.libra.libraryService.Repo.LibraryRepository;


@RestController
@RequestMapping("/admin")
public class LibraryController {

    private final LibraryRepository libraryRepository;

    public LibraryController(LibraryRepository libraryRepository) {
        this.libraryRepository = libraryRepository;
    }

    @PostMapping("/libraries")
    @ResponseStatus(HttpStatus.CREATED)
    public LibraryResponse createLibrary(@RequestBody LibraryCreateRequest request) {
        Library library = new Library();
        library.setLibraryName(request.getLibraryName());
        library.setLibraryAddress(request.getLibraryAddress());
        Library saved = libraryRepository.save(library);
        return toResponse(saved);
    }

    @GetMapping("/libraries/{libraryId}")
    public LibraryResponse getLibrary(@PathVariable Long libraryId) {
        Library library = libraryRepository.findById(libraryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Library not found"));
        return toResponse(library);
    }

    @GetMapping("/libraries")
    public Page<LibraryResponse> listLibraries(@RequestParam(value = "name", required = false) String name,
                                               @RequestParam(value = "page", defaultValue = "0") int page,
                                               @RequestParam(value = "size", defaultValue = "20") int size,
                                               @RequestParam(value = "sort", defaultValue = "libraryName,asc") String sort) {
        Sort sortObj;
        if (sort.contains(",")) {
            String[] parts = sort.split(",");
            sortObj = Sort.by(Sort.Direction.fromString(parts[1]), parts[0]);
        } else {
            sortObj = Sort.by(Sort.Direction.ASC, sort);
        }
        Pageable pageable = PageRequest.of(page, size, sortObj);
        Page<Library> result;
        if (name != null && !name.isBlank()) {
            result = libraryRepository.findByLibraryNameContainingIgnoreCase(name, pageable);
        } else {
            result = libraryRepository.findAll(pageable);
        }
        return result.map(this::toResponse);
    }

    @PutMapping("/libraries/{libraryId}")
    public LibraryResponse updateLibrary(@PathVariable Long libraryId,
                                         @RequestBody LibraryUpdateRequest request) {
        Library library = libraryRepository.findById(libraryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Library not found"));
        library.setLibraryName(request.getLibraryName());
        library.setLibraryAddress(request.getLibraryAddress());
        if (request.getLibrarianId() != null) {
            UserResponse newLib = getUserById(request.getLibrarianId());
            if (newLib == null) throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "User lookup not available");
            if (newLib.getLibraryId() == null || !newLib.getLibraryId().equals(libraryId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "User not registered to this library");
            }
            Long oldLibId = library.getLibrarianId();
            if (oldLibId != null && !oldLibId.equals(request.getLibrarianId())) {
                updateUserRole(oldLibId, "User");
            }
            updateUserRole(request.getLibrarianId(), "Librarian");
            library.setLibrarianId(request.getLibrarianId());
        }
        Library saved = libraryRepository.save(library);
        return toResponse(saved);
    }

    @DeleteMapping("/libraries/{libraryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLibrary(@PathVariable Long libraryId) {
        Library library = libraryRepository.findById(libraryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Library not found"));
        if (library.getLibrarianId() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete library with librarian assigned");
        }
        PagedUserResponse users = getUsersByLibrary(libraryId, null, 0, 1);
        if (users != null && users.getTotalElements() > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete library with registered users");
        }
        libraryRepository.deleteById(libraryId);
    }

    @PostMapping("/libraries/{libraryId}/assign-librarian")
    public LibraryResponse assignLibrarian(@PathVariable Long libraryId,
                                           @RequestBody AssignLibrarianRequest request) {
        Library library = libraryRepository.findById(libraryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Library not found"));
        UserResponse user = getUserById(request.getUserId());
        if (user == null) throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "User lookup not available");
        if (user.getLibraryId() == null || !user.getLibraryId().equals(libraryId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User not registered to this library");
        }
        Long oldLibId = library.getLibrarianId();
        if (oldLibId != null && !oldLibId.equals(request.getUserId())) {
            updateUserRole(oldLibId, "User");
        }
        updateUserRole(request.getUserId(), "Librarian");
        library.setLibrarianId(request.getUserId());
        Library saved = libraryRepository.save(library);
        return toResponse(saved);
    }

    @GetMapping("/libraries/{libraryId}/eligible-users")
    public PagedUserResponse listEligibleUsers(@PathVariable Long libraryId,
                                               @RequestParam(value = "page", defaultValue = "0") int page,
                                               @RequestParam(value = "size", defaultValue = "20") int size) {
        return getUsersByLibrary(libraryId, "User", page, size);
    }

    private LibraryResponse toResponse(Library library) {
        return new LibraryResponse(library.getLibraryId(), library.getLibraryName(), library.getLibraryAddress(), library.getLibrarianId());
    }

    private UserResponse getUserById(Long userId) {
        return null;
    }

    private void updateUserRole(Long userId, String role) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Role update not available");
    }

    private PagedUserResponse getUsersByLibrary(Long libraryId, String role, int page, int size) {
        return null;
    }
}