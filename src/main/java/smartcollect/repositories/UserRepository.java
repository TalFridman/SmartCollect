package smartcollect.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import smartcollect.boundaries.UserBoundary;

public interface UserRepository extends MongoRepository<UserBoundary, String> {

}
