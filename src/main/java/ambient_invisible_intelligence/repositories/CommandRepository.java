package ambient_invisible_intelligence.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import ambient_invisible_intelligence.data.CommandEntity;


public interface CommandRepository extends MongoRepository<CommandEntity, String> {

}
