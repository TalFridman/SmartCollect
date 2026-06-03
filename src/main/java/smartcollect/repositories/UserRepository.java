package smartcollect.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import smartcollect.entities.UserEntity;

public interface UserRepository extends MongoRepository<UserEntity, String> {

}
