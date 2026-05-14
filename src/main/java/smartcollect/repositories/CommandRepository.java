package smartcollect.repositories;

import org.springframework.data.repository.CrudRepository;

import smartcollect.boundaries.CommandBoundary;


public interface CommandRepository extends CrudRepository<CommandBoundary, String> {

}
