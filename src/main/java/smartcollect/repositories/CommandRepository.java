package smartcollect.repositories;

import org.springframework.data.repository.MongoRepository;

import smartcollect.boundaries.CommandBoundary;


public interface CommandRepository extends MongoRepository<CommandBoundary, String> {

}
