package com.libra.libraryService.Repo;

import com.libra.libraryService.Model.Library;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LibraryRepository extends JpaRepository<Library, Long> {
	Page<Library> findByLibraryNameContainingIgnoreCase(String libraryName, Pageable pageable);
}

