package smartcollect.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import smartcollect.entities.ObjectEntity;


public interface ObjectRepository extends MongoRepository<ObjectEntity, String> {

}
