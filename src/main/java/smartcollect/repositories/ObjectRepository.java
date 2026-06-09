package smartcollect.repositories;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import smartcollect.entities.ObjectEntity;


public interface ObjectRepository extends MongoRepository<ObjectEntity, String> {
	List<ObjectEntity> findByChildrenContaining(String childInternalId);
}
