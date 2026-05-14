package smartcollect.repositories;

import org.springframework.data.repository.CrudRepository;

import smartcollect.boundaries.ObjectBoundary;


public interface ObjectRepository extends CrudRepository<ObjectBoundary, String> {

}
