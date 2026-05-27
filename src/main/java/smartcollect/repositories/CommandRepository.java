package smartcollect.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import smartcollect.boundaries.CommandBoundary;


public interface CommandRepository extends MongoRepository<CommandBoundary, String> {

}
