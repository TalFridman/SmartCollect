package smartcollect.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import smartcollect.entities.CommandEntity;


public interface CommandRepository extends MongoRepository<CommandEntity, String> {

}
