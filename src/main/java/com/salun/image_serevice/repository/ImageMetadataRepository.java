package com.salun.image_serevice.repository;


import com.salun.image_serevice.entity.ImageMetadata;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class ImageMetadataRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public ImageMetadata save(ImageMetadata metadata) {
        if (metadata.getId() == null) {
            entityManager.persist(metadata);
            return metadata;
        } else {
            return entityManager.merge(metadata);
        }
    }

    public Optional<ImageMetadata> findById(Long id) {
        return Optional.ofNullable(entityManager.find(ImageMetadata.class, id));
    }

    public List<ImageMetadata> findAll() {
        return entityManager.createQuery("SELECT m FROM ImageMetadata m", ImageMetadata.class)
                .getResultList();
    }

    public void deleteById(Long id) {
        ImageMetadata metadata = entityManager.find(ImageMetadata.class, id);
        if (metadata != null) {
            entityManager.remove(metadata);
        }
    }

    public List<ImageMetadata> findByCaptainId(String captainId) {
        return entityManager.createQuery("SELECT m FROM ImageMetadata m WHERE m.captainId = :captainId", ImageMetadata.class)
                .setParameter("captainId", captainId)
                .getResultList();
    }

    public List<ImageMetadata> findByAdminId(String adminId) {
        return entityManager.createQuery("SELECT m FROM ImageMetadata m WHERE m.adminId = :adminId", ImageMetadata.class)
                .setParameter("adminId", adminId)
                .getResultList();
    }
}