
package codexbuilder.repository;

import java.util.List;
import java.util.Optional;

import codexbuilder.model.UnitDescription;

public interface UnitRepository {

    /**
     * Retrieve all Units from the database.
     *
     * @return a list of all Units
     */
    List<UnitDescription> findAll();

    /**
     * Retrieve a Unit by its ID.
     *
     * @param id Unit ID
     * @return matching Unit, or Optional.empty()
     */
    Optional<UnitDescription> findById(Long id);

    /**
     * Save a new or existing Unit.
     *
     * @param unit Unit to save
     * @return persisted Unit
     */
    UnitDescription save(UnitDescription unit);

    /**
     * Delete a Unit from the database.
     *
     * @param unit Unit to delete
     */
    void delete(UnitDescription unit);
}
