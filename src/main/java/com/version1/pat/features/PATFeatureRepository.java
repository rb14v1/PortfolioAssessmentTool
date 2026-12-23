package com.version1.pat.features;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;

@Repository
@Transactional
public interface PATFeatureRepository extends JpaRepository<PATFeature, Long> {

    PATFeature findByName(Feature featureName);
}
