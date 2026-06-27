package ambient_invisible_intelligence.repositories;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import ambient_invisible_intelligence.data.ObjectEntity;


public interface ObjectRepository extends MongoRepository<ObjectEntity, String> {
	List<ObjectEntity> findByChildrenContaining(String childInternalId);
}
