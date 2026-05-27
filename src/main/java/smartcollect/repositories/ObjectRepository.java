package smartcollect.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import smartcollect.boundaries.ObjectBoundary;


public interface ObjectRepository extends MongoRepository<ObjectBoundary, String> {

}
