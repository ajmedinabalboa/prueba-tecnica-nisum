package com.nisum.repository;

import com.nisum.entity.Phone;
import com.nisum.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository para entidad Phone
 * Extiende JpaRepository para operaciones CRUD básicas
 * Implementa patrón Repository para abstracción de datos
 */
@Repository
public interface PhoneRepository extends JpaRepository<Phone, Long> {

    /**
     * Busca teléfonos por usuario
     */
    List<Phone> findByUser(User user);

    /**
     * Busca teléfonos por ID de usuario
     */
    List<Phone> findByUserId(String userId);

    /**
     * Busca un teléfono específico por número completo
     */
    Optional<Phone> findByNumberAndCitycodeAndCountrycode(String number, String citycode, String countrycode);

    /**
     * Verifica si existe un teléfono con el número completo dado
     */
    boolean existsByNumberAndCitycodeAndCountrycode(String number, String citycode, String countrycode);

    /**
     * Busca teléfonos por código de país
     */
    List<Phone> findByCountrycode(String countrycode);

    /**
     * Busca teléfonos por código de ciudad
     */
    List<Phone> findByCitycode(String citycode);

    /**
     * Busca teléfonos por número (independientemente de códigos)
     */
    List<Phone> findByNumber(String number);

    /**
     * Cuenta teléfonos por usuario
     */
    @Query("SELECT COUNT(p) FROM Phone p WHERE p.user.id = :userId")
    long countByUserId(@Param("userId") String userId);

    /**
     * Busca teléfonos únicos por combinación de códigos
     */
    @Query("SELECT p FROM Phone p WHERE p.citycode = :citycode AND p.countrycode = :countrycode")
    List<Phone> findByCitycodeAndCountrycode(@Param("citycode") String citycode,
            @Param("countrycode") String countrycode);

    /**
     * Elimina todos los teléfonos de un usuario
     */
    void deleteByUserId(String userId);

    /**
     * Busca teléfonos duplicados (mismo número, código de ciudad y país)
     * Útil para validaciones de integridad
     */
    @Query("SELECT p1 FROM Phone p1 WHERE EXISTS " +
            "(SELECT p2 FROM Phone p2 WHERE p2.id != p1.id AND " +
            "p2.number = p1.number AND p2.citycode = p1.citycode AND p2.countrycode = p1.countrycode)")
    List<Phone> findDuplicatePhones();
}