package ambient_invisible_intelligence.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import ambient_invisible_intelligence.data.UserEntity;

public interface UserRepository extends MongoRepository<UserEntity, String> {

}
