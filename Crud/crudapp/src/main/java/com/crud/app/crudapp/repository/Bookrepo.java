package com.crud.app.crudapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crud.app.crudapp.model.Book;

@Repository
public interface Bookrepo extends JpaRepository<Book, Long> {
    
}
