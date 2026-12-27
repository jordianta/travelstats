package com.trebol.travelstats.repositories;

import com.trebol.travelstats.domainobjects.Place;
import com.trebol.travelstats.domainobjects.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface PlaceRepository extends JpaRepository<Place, Long> {

    List<Place> findByUser(User user);

    @Transactional
    void deleteByIdAndUser(Long id, User user);
}
