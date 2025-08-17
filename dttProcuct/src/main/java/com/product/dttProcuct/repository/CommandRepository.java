package com.product.dttProcuct.repository;

import com.product.dttProcuct.enums.CommandStatus;
import com.product.dttProcuct.model.Command;
import com.product.dttProcuct.model.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

@Repository
public interface CommandRepository extends JpaRepository<Command,Long>{
    // This method is already provided by JpaRepository
    Optional<Command> findById(Long aLong);
    Optional<List<Command>> findAllByPersonId(Long personId);

    Page<Command> findByStatus(CommandStatus status, Pageable pageable);

    // Corriger ici aussi
    Page<Command> findByPerson(Person person, Pageable pageable);
}