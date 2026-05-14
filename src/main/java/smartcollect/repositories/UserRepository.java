package smartcollect.repositories;

import org.springframework.data.repository.CrudRepository;

import smartcollect.boundaries.UserBoundary;

public interface UserRepository extends CrudRepository<UserBoundary, String> {

}
